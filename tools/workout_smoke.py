#!/usr/bin/env python3
"""Exercise the signed-in debug app on an unlocked phone using unique QA data.

Requires uiautomator2 (see smoke-requirements.txt). Does not clear app data or
sign out. Creates one QA workout and one QA custom exercise, retained for review.
Private snapshots are written outside the checkout, never to source control.
"""
import argparse
import json
import re
import sqlite3
import threading
import time
from datetime import datetime
from pathlib import Path
from debug_smoke import Smoke, PACKAGE, DATA_TABLES


def editors(s):
    return s.nodes(**{"class":"android.widget.EditText"})


def add_catalog_exercise(s, name):
    s.hide_keyboard();s.dump()
    label=s.nodes(text=name,**{"class":"android.widget.TextView"})[-1]
    _,y1,x2,y2=s.bounds(label);y=(y1+y2)//2
    buttons=[n for n in s.nodes(clickable="true") if s.bounds(n)[0]>=x2 and s.bounds(n)[1]<=y<=s.bounds(n)[3]]
    assert buttons,"Exercise add control missing"
    s.click(min(buttons,key=lambda n:(s.bounds(n)[2]-s.bounds(n)[0])*(s.bounds(n)[3]-s.bounds(n)[1])))


def fill_sets(s, count=6):
    for i in range(count):
        for attempt in range(8):
            s.hide_keyboard();s.dump()
            zero=[n for n in editors(s) if n.get("text")=="0"
                  and 100<s.bounds(n)[2]-s.bounds(n)[0]<300
                  and s.bounds(n)[3]-s.bounds(n)[1]>100
                  and s.bounds(n)[3]<int(s.device.info["displayHeight"])-50]
            if zero:break
            s.swipe()
        assert zero,"Unfilled set not found"
        reps,weight=str(8+i),str(20+i*2.5)
        s.field(zero[0],reps);s.hide_keyboard();s.dump()
        rep=s.nodes(text=reps,**{"class":"android.widget.EditText"})[0]
        _,y1,x2,y2=s.bounds(rep);y=(y1+y2)//2
        weight_field=[n for n in editors(s) if s.bounds(n)[0]>x2 and abs((s.bounds(n)[1]+s.bounds(n)[3])//2-y)<15][0]
        s.field(weight_field,weight);s.hide_keyboard();s.dump()
        rep=s.nodes(text=reps,**{"class":"android.widget.EditText"})[0]
        y=(s.bounds(rep)[1]+s.bounds(rep)[3])//2
        button=[n for n in s.nodes(**{"class":"android.widget.Button"}) if abs((s.bounds(n)[1]+s.bounds(n)[3])//2-y)<15][0]
        s.click(button);s.wait(f"{i+1}/{count} Sets Completed")
        if i in (2,5):
            for attempt in range(5):
                s.dump()
                note=[n for n in editors(s) if s.bounds(n)[2]-s.bounds(n)[0]>500
                      and s.bounds(n)[3]-s.bounds(n)[1]>130 and n.get("text")==""]
                if note:break
                s.swipe()
            assert note,"Notes field not found"
            s.field(note[0],"QA auto note");s.hide_keyboard()
    s.record("set_entry",f"{count} rep/weight values entered; decimal weights and UI completion counters checked")


def verify_database(s, run, path):
    old=sqlite3.connect(s.output/"baseline/databases/fitness_db")
    new=sqlite3.connect(path)
    for table in DATA_TABLES:
        before=set(old.execute('select * from "'+table+'"').fetchall())
        after=set(new.execute('select * from "'+table+'"').fetchall())
        assert before<=after,"Existing user records changed: "+table
    s.record("original_data","All original rows in all six user-data tables preserved")
    qa=new.execute("select workoutId,isComplete,hasStarted from workouts where name=?",(run["workout"],)).fetchall()
    assert len(qa)==1 and qa[0][1:]==(1,0),"Workout missing, duplicated, or not finalized"
    rows=new.execute("select e.name,e.type,e.note,s.reps,s.weight,s.isCompleted from exercises e join workout_sets s on s.exerciseOwnerId=e.exerciseId where e.workoutOwnerId=? order by e.exerciseId,s.setNumber",(qa[0][0],)).fetchall()
    assert len(rows)==6
    assert [(r[3],r[4],r[5]) for r in rows]==[(8+i,20+i*2.5,1) for i in range(6)]
    assert {r[0] for r in rows}=={"Bench Press",run["custom"]}
    assert all(r[1]=="Back" for r in rows if r[0]==run["custom"])
    assert all(r[2]=="QA auto note" for r in rows),"Both exercise notes must be saved"
    s.record("database_values","Exactly one completed QA workout with all six correct sets and both notes persisted")


def run_workflow(s):
    s.launch();s.wait("Start New Workout")
    s.shell("am","force-stop",PACKAGE);s.snapshot("baseline")
    s.launch();s.wait("Start New Workout");s.record("launch","Authenticated home, with no active workout")
    stamp=datetime.now().strftime("%m%d-%H%M%S")
    run={"workout":"QA Auto "+stamp,"custom":"QA Auto Row "+stamp}
    (s.output/"run.json").write_text(json.dumps(run,indent=2)+"\n")
    s.tap("Start New Workout");s.wait("Create Workout");s.dump()
    s.field(editors(s)[0],run["workout"]);s.hide_keyboard();s.dump()
    s.field(editors(s)[-1],"Bench Press");s.hide_keyboard();s.wait("Bench Press")
    assert not s.has("Lat Pull Down")
    s.field(editors(s)[-1],"");s.hide_keyboard();s.find("Lat Pull Down",scrolls=14)
    s.find("Workout Name",scrolls=14,up=False);s.dump()
    s.record("exercise_search","Filtering and clearing the catalog search work")
    s.field(editors(s)[-1],"Bench Press");s.hide_keyboard();s.wait("Bench Press")
    add_catalog_exercise(s,"Bench Press");s.wait("Selected Workout");s.dump()
    fab=[n for n in s.nodes(clickable="true") if s.bounds(n)[0]>s.device.info["displayWidth"]*.65
         and s.bounds(n)[1]>s.device.info["displayHeight"]*.4
         and abs((s.bounds(n)[2]-s.bounds(n)[0])-(s.bounds(n)[3]-s.bounds(n)[1]))<5]
    s.click(max(fab,key=lambda n:s.bounds(n)[2]));s.wait("Create Custom Exercise");s.dump()
    s.field(editors(s)[0],run["custom"]);s.hide_keyboard();s.dump()
    s.field(editors(s)[1],"Back");s.hide_keyboard();s.tap("Create Custom Exercise",1)
    time.sleep(.7);s.wait("Create Workout");s.dump()
    s.field(editors(s)[-1],run["custom"]);s.hide_keyboard();s.wait(run["custom"])
    assert len(s.nodes(text=run["custom"],**{"class":"android.widget.TextView"}))==1
    assert s.has("Back")
    s.record("custom_exercise","Custom exercise created once with Back muscle group and found by search")
    add_catalog_exercise(s,run["custom"]);s.dump()
    forward=[n for n in s.nodes(clickable="true") if s.bounds(n)[0]>s.device.info["displayWidth"]*.7 and s.bounds(n)[1]<300]
    s.click(max(forward,key=lambda n:s.bounds(n)[2]));s.wait("0/6 Sets Completed")
    s.dump();s.record("active_muscle_badge","Custom exercise displays Back",status="PASS" if s.has("Back") else "FAIL")
    fill_sets(s)
    s.click(s.find("Finish Workout"));s.wait("Start New Workout",timeout=35)
    s.record("finish_workout","Finish returns home without indefinite loading")
    s.click(s.find(run["workout"]));s.wait("Sets Completed")
    s.find(run["custom"]);s.find("Back")
    s.record("history_detail","Saved workout details show both selected exercises and the correct custom muscle group")
    s.back();s.wait("Start New Workout")
    s.shell("am","force-stop",PACKAGE);path,_=s.snapshot("after-save")
    verify_database(s,run,path)
    s.launch();s.wait("Start New Workout");s.click(s.find(run["workout"]));s.wait("Sets Completed")
    s.record("restart_persistence","QA workout survives force-stop and relaunch")
    s.back();s.wait("Start New Workout")
    s.record("authentication_offline","Explicit Google sign-in/cancellation, account switching, offline sync, and release signing are outside this signed-in debug smoke run",status="NOT RUN")


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--adb",required=True);parser.add_argument("--serial",required=True);parser.add_argument("--output",required=True)
    args=parser.parse_args()
    output=Path(args.output).resolve()
    assert not output.is_relative_to(Path(__file__).resolve().parents[1]),"Private output must be outside the checkout"
    assert not (output/"baseline").exists(),"Use a fresh output directory for each run"
    s=Smoke(args.adb,args.serial,output)
    assert s.device is not None,"Install smoke-requirements.txt first"
    stop=threading.Event()
    def keep_awake():
        while not stop.is_set():
            try:s.shell("input","keyevent","KEYCODE_WAKEUP")
            except Exception:return
            stop.wait(5)
    thread=threading.Thread(target=keep_awake,daemon=True);thread.start()
    try:run_workflow(s)
    except Exception as error:
        s.record("workflow",str(error),status="FAIL")
        s.device.screenshot(str(s.output/"failure.png"))
        raise
    finally:stop.set();thread.join(timeout=2)
    return int(any(r["status"]=="FAIL" for r in s.steps))


if __name__=="__main__":
    raise SystemExit(main())
