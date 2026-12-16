#!/usr/bin/env python3
"""Live debug authentication, account isolation, offline/reinstall and sync tests.

Use an unlocked USB phone, Wi-Fi on, cellular data off, and matching debug/test
APK signatures. Private account JSON files contain the original uid/email and a
QA email/password fixture. Snapshots and credentials stay outside the checkout.
QA records are retained for review; the original account is restored after auth
tests. Never pass real passwords on the command line.
"""
import argparse
from contextlib import contextmanager
from datetime import datetime
import json
from pathlib import Path
import re
import shlex
import sqlite3
import threading
import time
import uuid
import xml.etree.ElementTree as ET
from debug_smoke import Smoke, PACKAGE, DATA_TABLES
from workout_smoke import editors, add_catalog_exercise, fill_sets
from firestore_cache import cache_file, pending_count


def stable_click(selector):
    assert selector.wait(timeout=15),"Expected control is unavailable"
    previous=None;stable=0
    for _ in range(20):
        bounds=selector.info.get("bounds")
        stable=stable+1 if bounds==previous else 0
        if stable>=3:break
        previous=bounds;time.sleep(.25)
    assert stable>=3,"Control did not settle before clicking"
    selector.click()


def sign_out(s):
    s.wait("Start New Workout")
    for _ in range(5):
        if s.device(description="Logout").exists:break
        s.swipe(up=False)
    stable_click(s.device(description="Logout"));s.wait("Sign up with Google")


def google_sign_in(s, original, cancel_first=False):
    stable_click(s.device(packageName=PACKAGE,text="Sign up with Google"))
    account=s.device(packageName="com.google.android.gms",text=original["email"])
    assert account.wait(timeout=15),"Original account unavailable in Google chooser"
    if cancel_first:
        s.back();s.wait("Sign up with Google");s.dump()
        assert not s.nodes(**{"class":"android.widget.ProgressBar"})
        s.record("google_cancel","Cancelling One Tap returns to usable login")
        stable_click(s.device(packageName=PACKAGE,text="Sign up with Google"))
        assert account.wait(timeout=15)
    stable_click(account)
    deadline=time.monotonic()+25
    while time.monotonic()<deadline:
        if s.device(text="Sign in to trenvo").exists and s.device(textStartsWith="Continue as ").exists:
            tree=ET.fromstring(s.device.dump_hierarchy(compressed=True))
            expected=original["email"].strip().casefold()
            assert any(expected in n.get("text","").strip().casefold()
                       for n in tree.iter("node") if n.get("package")=="com.google.android.gms"),"Google consent account differs from the intended account"
            stable_click(s.device(textStartsWith="Continue as "))
        if s.device(packageName=PACKAGE,text="Start New Workout").exists:break
        time.sleep(.4)
    s.wait("Start New Workout",timeout=5)


def email_login(s, fixture, password=None):
    s.dump();s.field(editors(s)[0],fixture["email"]);s.hide_keyboard();s.dump()
    s.field(editors(s)[1],password or fixture["password"]);s.hide_keyboard();s.tap("Login",1)


def make_workout(s, name, exercise="Bench Press"):
    s.tap("Start New Workout");s.wait("Create Workout");s.dump()
    s.field(editors(s)[0],name);s.hide_keyboard();s.dump()
    s.field(editors(s)[-1],exercise);s.hide_keyboard();s.wait(exercise)
    add_catalog_exercise(s,exercise);s.dump()
    forward=[n for n in s.nodes(clickable="true") if s.bounds(n)[0]>s.device.info["displayWidth"]*.7 and s.bounds(n)[1]<300]
    s.click(max(forward,key=lambda n:s.bounds(n)[2]));s.wait("0/3 Sets Completed");fill_sets(s,3)


def auth_and_isolation(s, original, fixture):
    sign_out(s);s.record("sign_out","Original account reaches login")
    s.back();s.launch();s.wait("Sign up with Google")
    s.record("logout_back_guard","Back and relaunch do not reopen protected screens after sign-out")
    google_sign_in(s,original,cancel_first=True)
    s.record("google_sign_in","Original Google account returns home after cancellation/retry")
    sign_out(s);email_login(s,fixture,fixture["password"]+"invalid")
    deadline=time.monotonic()+15
    while time.monotonic()<deadline:
        s.dump()
        if not s.nodes(**{"class":"android.widget.ProgressBar"}):break
        time.sleep(.3)
    assert s.has("Sign up with Google") and not s.has("Start New Workout")
    s.record("invalid_password","Incorrect QA credentials fail without signing in or trapping loading")
    email_login(s,fixture);s.wait("Start New Workout",timeout=20)
    s.record("email_sign_in","QA fixture signs in with correct credentials")
    base=sqlite3.connect(s.output/"baseline/databases/fitness_db")
    name=base.execute("select name from custom_exercises where ownerId=? and name like 'QA Auto Row %' limit 1",(original["uid"],)).fetchone()[0]
    s.tap("Start New Workout");s.wait("Create Workout");s.dump()
    s.field(editors(s)[-1],name);s.hide_keyboard();time.sleep(.5);s.dump()
    assert not s.nodes(text=name,**{"class":"android.widget.TextView"}),"Original account custom exercise leaked into QA account"
    s.record("account_custom_isolation","QA account cannot find original account custom exercises")
    s.back();s.wait("Start New Workout")
    qa="QA Account "+datetime.now().strftime("%m%d-%H%M%S")
    make_workout(s,qa);s.click(s.find("Finish Workout"));s.wait("Start New Workout",timeout=15)
    s.click(s.find(qa));s.wait("Sets Completed");s.back();s.wait("Start New Workout")
    sign_out(s);google_sign_in(s,original)
    s.record("account_restore","Original Google account restored after QA account test")
    s.click(s.find("View All"));s.wait("Workouts");s.dump()
    s.field(editors(s)[0],qa);s.hide_keyboard();time.sleep(.5);s.dump()
    assert not s.nodes(text=qa,**{"class":"android.widget.TextView"}),"QA workout leaked into original history"
    s.record("account_history_isolation","Original account cannot find the QA account workout")
    s.back();s.wait("Start New Workout")


@contextmanager
def wifi_offline(s):
    assert s.shell("settings","get","global","mobile_data").strip()=="0","Offline test requires cellular data off"
    assert s.shell("settings","get","global","wifi_on").strip()=="1","Start connected over Wi-Fi"
    marker="/data/local/tmp/trenvo-wifi-"+uuid.uuid4().hex
    s.shell("touch",marker)
    restore="sleep 120; if [ -f "+shlex.quote(marker)+" ]; then cmd wifi set-wifi-enabled enabled; rm -f "+shlex.quote(marker)+"; fi"
    daemon="/system/bin/nohup sh -c "+shlex.quote(restore)+" >/dev/null 2>&1 </dev/null &"
    s.shell("sh","-c",daemon)
    try:
        s.shell("cmd","wifi","set-wifi-enabled","disabled");time.sleep(2)
        assert s.shell("settings","get","global","wifi_on").strip()=="0"
        yield
    finally:
        s.shell("cmd","wifi","set-wifi-enabled","enabled");time.sleep(2)
        assert s.shell("settings","get","global","wifi_on").strip()=="1","Wi-Fi restoration failed"
        s.shell("rm","-f",marker)


def offline_and_reinstall(s, apk):
    with wifi_offline(s):
        s.shell("am","force-stop",PACKAGE);s.launch();s.wait("Start New Workout",timeout=20)
        s.click(s.find("View All"));s.wait("Workouts")
        assert s.nodes(**{"class":"android.widget.EditText"})
        s.record("offline_cached_history","History opens after an offline cold start")
        s.back();s.wait("Start New Workout")
    name="QA Offline Fixed "+datetime.now().strftime("%m%d-%H%M%S")
    make_workout(s,name)
    with wifi_offline(s):
        s.click(s.find("Finish Workout"));s.wait("Start New Workout",timeout=8)
        s.record("offline_finish","Completed workout returns home while internet is disabled")
        s.shell("am","force-stop",PACKAGE);dbpath,before=s.snapshot("before-reinstall")
        assert pending_count(cache_file(s.output/"before-reinstall"))>=1
        db=sqlite3.connect(dbpath)
        rows=db.execute("select isComplete,hasStarted,duration from workouts where name=?",(name,)).fetchall()
        assert len(rows)==1 and rows[0][:2]==(1,0)
        duration=rows[0][2]
        s.record("offline_queue","Finalized workout is durable in Room and Firestore's write queue")
        installed=s.call("install","-r","-t",str(Path(apk).resolve()),timeout=45).decode(errors="replace")
        assert "Success" in installed,"In-place reinstall failed"
        _,after=s.snapshot("after-reinstall")
        assert before==after,"Database rows changed during reinstall"
        assert pending_count(cache_file(s.output/"after-reinstall"))>=1
        s.launch();s.wait("Start New Workout",timeout=20)
        s.click(s.find(name));s.wait("Sets Completed")
        s.record("offline_reinstall","Same APK reinstall preserves Room rows, pending write, login, and visible saved workout")
        s.back();s.wait("Start New Workout")
    (s.output/"cloud-test.json").write_text(json.dumps({"name":name,"duration":duration},indent=2)+"\n")
    return name,duration


def cloud_round_trip(s, name, duration, test_apk, expected_uid=None):
    result=s.call("install","-r","-t",str(Path(test_apk).resolve()),timeout=45).decode(errors="replace")
    assert "Success" in result
    time.sleep(3)
    command=["am","instrument","--user","0","-w","-e","class","com.example.fitness.CloudRoundTripTest#completedWorkoutRoundTripsFromServer",
               "-e","qaWorkoutName",name,"-e","expectedDuration",duration]
    if expected_uid:command.extend(["-e","expectedUserId",expected_uid])
    command.append("com.example.fitness.test/androidx.test.runner.AndroidJUnitRunner")
    log=s.call("shell",shlex.join(command),timeout=60).decode(errors="replace")
    (s.output/"cloud-instrumentation.txt").write_text(log)
    passed=bool(re.search(r"OK \(1 test\)",log))
    s.launch();s.wait("Start New Workout")
    if not passed:
        reason="Firestore server rejected the request: PERMISSION_DENIED" if "PERMISSION_DENIED" in log else "Server round trip failed; inspect private instrumentation results"
        s.record("cloud_round_trip",reason,status="FAIL")
        raise AssertionError(reason)
    s.record("cloud_round_trip","Real server returns one QA document with completed workout/set flags, final duration, exact values, and note")
    s.launch();s.wait("Start New Workout")


def verify_preserved(s):
    s.shell("am","force-stop",PACKAGE);path,_=s.snapshot("final")
    old=sqlite3.connect(s.output/"baseline/databases/fitness_db");new=sqlite3.connect(path)
    for table in DATA_TABLES:
        assert set(old.execute('select * from "'+table+'"'))<=set(new.execute('select * from "'+table+'"')),"Original rows changed in "+table
    s.record("original_data","All baseline user-data rows remain unchanged")
    s.launch();s.wait("Start New Workout")


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    for arg in ["adb","serial","output","apk","test-apk","original-account","fixture"]:parser.add_argument("--"+arg,required=True)
    args=parser.parse_args();out=Path(args.output).resolve()
    assert not out.is_relative_to(Path(__file__).resolve().parents[1]),"Keep private artifacts outside the checkout"
    assert not (out/"baseline").exists(),"Use a fresh output directory"
    s=Smoke(args.adb,args.serial,out)
    devices=s.call("devices","-l").decode(errors="replace")
    assert any(args.serial in line and "usb:" in line for line in devices.splitlines()),"Offline test requires USB transport"
    original=json.loads(Path(args.original_account).read_text());fixture=json.loads(Path(args.fixture).read_text())
    stop=threading.Event()
    def awake():
        while not stop.is_set():
            try:s.shell("input","keyevent","KEYCODE_WAKEUP")
            except Exception:return
            stop.wait(5)
    thread=threading.Thread(target=awake,daemon=True);thread.start()
    try:
        s.launch();s.wait("Start New Workout");s.shell("am","force-stop",PACKAGE);s.snapshot("baseline")
        s.launch();s.wait("Start New Workout")
        auth_and_isolation(s,original,fixture)
        name,duration=offline_and_reinstall(s,args.apk)
        try:
            cloud_round_trip(s,name,duration,args.test_apk,original["uid"])
        finally:
            verify_preserved(s)
    except Exception as error:
        if not any(step["status"]=="FAIL" for step in s.steps):
            s.record("extended_workflow",str(error),status="FAIL")
        raise
    finally:stop.set();thread.join(timeout=2)
    return 0


if __name__=="__main__":raise SystemExit(main())
