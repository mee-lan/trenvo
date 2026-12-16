#!/usr/bin/env python3
"""ADB UI smoke helpers. Operates on a signed-in debug app without clearing data.

Only edit uniquely named QA records. UI dumps and database snapshots belong in a
private output directory, because the connected app may contain personal data.
"""
import argparse
import hashlib
import json
import re
import shlex
import sqlite3
import subprocess
import tarfile
import time
import xml.etree.ElementTree as ET
from pathlib import Path

PACKAGE = "com.example.fitness"
DATA_TABLES = ("users", "user_data", "exercises", "workout_sets", "workouts", "custom_exercises")


class Smoke:
    def __init__(self, adb, serial, output):
        self.adb = [str(adb), "-s", serial]
        self.output = Path(output).resolve()
        self.output.mkdir(parents=True, exist_ok=True, mode=0o700)
        self.output.chmod(0o700)
        self.root = None
        previous = self.output/"results.json"
        self.steps = json.loads(previous.read_text()) if previous.exists() else []
        try:
            import uiautomator2
            self.device = uiautomator2.connect(serial)
        except ImportError:
            self.device = None

    def call(self, *args, timeout=30):
        return subprocess.check_output(self.adb + list(args), timeout=timeout)

    def shell(self, *args):
        return self.call("shell", shlex.join(map(str, args))).decode(errors="replace")

    def dump(self):
        for _ in range(3):
            if self.device is not None:
                data = self.device.dump_hierarchy(compressed=True).encode()
            else:
                result = self.shell("uiautomator", "dump", "--compressed", "/data/local/tmp/trenvo-smoke.xml")
                data = self.call("exec-out", "cat", "/data/local/tmp/trenvo-smoke.xml") if "dumped to:" in result else b""
            if data:
                self.root = ET.fromstring(data)
                (self.output / "last-ui.xml").write_bytes(data)
                if any(n.get("package") == PACKAGE for n in self.root.iter("node")):
                    return self.root
            time.sleep(0.5)
        raise AssertionError("Trenvo is not visible; unlock the phone and open the app")

    def nodes(self, **attrs):
        if self.root is None:
            self.dump()
        return [n for n in self.root.iter("node") if n.get("package") == PACKAGE
                and all(n.get(k.replace("_", "-")) == str(v) for k, v in attrs.items())]

    def has(self, text):
        return bool(self.nodes(text=text))

    @staticmethod
    def bounds(node):
        return tuple(map(int, re.findall(r"\d+", node.get("bounds", ""))))

    def click(self, node):
        x1, y1, x2, y2 = self.bounds(node)
        assert x2 > x1 and y2 > y1, "Cannot click an invisible element"
        self.shell("input", "tap", (x1+x2)//2, (y1+y2)//2)
        self.root = None
        time.sleep(.3)

    def tap(self, text, occurrence=0):
        self.dump()
        found = self.nodes(text=text)
        assert len(found) > occurrence, f"Missing UI text: {text}"
        self.click(found[occurrence])

    def field(self, node, value):
        assert node.get("class") == "android.widget.EditText"
        value = str(value)
        assert re.fullmatch(r"[A-Za-z0-9 ._@+-]*", value), "Use simple QA input only"
        old = node.get("text", "")
        if self.device is not None:
            x1,y1,x2,y2 = self.bounds(node)
            matches = list(self.device(packageName=PACKAGE,className="android.widget.EditText",text=old))
            assert matches, "Editable QA field is unavailable"
            def distance(target):
                b = target.info["bounds"]
                return abs(b["left"]+b["right"]-x1-x2)+abs(b["top"]+b["bottom"]-y1-y2)
            target = min(matches,key=distance)
            previous = None
            stable = 0
            for _ in range(16):
                bounds = target.info["bounds"]
                stable = stable+1 if bounds == previous else 0
                if stable >= 3:
                    break
                previous = bounds
                time.sleep(.25)
            assert stable >= 3, "Editable QA field did not settle"
            target.click()
            focused = self.device(packageName=PACKAGE,className="android.widget.EditText",focused=True)
            assert focused.wait(timeout=3), "Editable QA field did not receive focus"
            focused.set_text(value)
            time.sleep(.4)
            self.root = None
            return
        self.click(node)
        self.shell("input", "keyevent", "KEYCODE_MOVE_END")
        self.shell("input", "keyevent", *(["KEYCODE_DEL"] * (len(old)+2)))
        if value:
            self.shell("input", "text", value.replace(" ", "%s"))
        self.root = None

    def back(self):
        self.shell("input", "keyevent", "KEYCODE_BACK")
        self.root = None

    def hide_keyboard(self):
        if "mInputShown=true" in self.shell("dumpsys", "input_method"):
            self.back()
            time.sleep(.8)
        self.root = None

    def wait(self,text,timeout=15):
        deadline=time.monotonic()+timeout
        while time.monotonic()<deadline:
            try:
                self.dump()
                if self.has(text):return self.nodes(text=text)[0]
            except AssertionError as error:
                if not str(error).startswith("Trenvo is not visible"):
                    raise
            time.sleep(.3)
        raise AssertionError("Timed out waiting for "+text)

    def describe(self):
        self.dump()
        return [{k:n.get(k,"") for k in ("class","text","content-desc","clickable","bounds")}
                for n in self.nodes() if n.get("text") or n.get("class")=="android.widget.EditText" or n.get("clickable")=="true"]

    def swipe(self, up=True):
        self.dump()
        bounds = [self.bounds(n) for n in self.nodes() if n.get("scrollable") == "true"]
        assert bounds, "No scrollable app container visible"
        x1, y1, x2, y2 = max(bounds, key=lambda b:(b[2]-b[0])*(b[3]-b[1]))
        x = (x1+x2)//2
        high, low = y1+int((y2-y1)*.25), y1+int((y2-y1)*.8)
        self.shell("input", "swipe", x, low if up else high, x, high if up else low, 350)
        self.root = None

    def find(self, text, scrolls=6, up=True):
        for i in range(scrolls+1):
            self.dump()
            if self.has(text):
                return self.nodes(text=text)[0]
            if i < scrolls:
                self.swipe(up)
        raise AssertionError(f"UI text not found after scrolling: {text}")

    def launch(self):
        self.shell("input", "keyevent", "KEYCODE_WAKEUP")
        self.shell("am", "start", "-W", "-n", PACKAGE+"/.MainActivity")
        self.root = None

    def record(self, name, detail, status="PASS"):
        result = {"case":name,"status":status,"detail":detail}
        self.steps.append(result)
        print(json.dumps(result), flush=True)
        (self.output/"results.json").write_text(json.dumps(self.steps,indent=2)+"\n")

    def snapshot(self, name):
        directory = self.output/name
        directory.mkdir(mode=0o700,exist_ok=True)
        archive = directory/"data.tar"
        with archive.open("wb") as f:
            subprocess.run(self.adb+["exec-out","run-as",PACKAGE,"tar","-cf","-",
                                    "databases","files","no_backup","shared_prefs"],
                           stdout=f,stderr=subprocess.PIPE,check=True,timeout=30)
        archive.chmod(0o600)
        with tarfile.open(archive) as bundle:
            bundle.extractall(directory,filter="data")
        database = directory/"databases/fitness_db"
        with sqlite3.connect(database) as db:
            assert db.execute("pragma integrity_check").fetchone()[0] == "ok"
            hashes = {}
            for table in DATA_TABLES:
                rows = db.execute('select * from "'+table+'"').fetchall()
                values = sorted(json.dumps(row,separators=(",",":"),default=lambda b:b.hex()) for row in rows)
                hashes[table] = {"rows":len(rows),"sha256":hashlib.sha256("\n".join(values).encode()).hexdigest()}
            (directory/"table-hashes.json").write_text(json.dumps(hashes,indent=2)+"\n")
        return database, hashes


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--adb", required=True)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--output", required=True)
    args = parser.parse_args()
    smoke = Smoke(args.adb,args.serial,args.output)
    smoke.launch()
    smoke.dump()
    assert smoke.has("Start New Workout"), "App must be signed in with no active workout"
    smoke.record("launch", "Authenticated home is visible; no active workout")
