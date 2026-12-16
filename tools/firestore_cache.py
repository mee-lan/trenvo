"""Inspect pending Firestore writes in a private Android snapshot."""
import sqlite3
from pathlib import Path

def cache_file(snapshot):
    return next(p for p in (Path(snapshot)/"databases").iterdir()
                if p.name.startswith("firestore.") and not p.name.endswith(("-wal","-shm","-journal")))

def pending_count(database):
    with sqlite3.connect(database) as db:
        return db.execute("select count(*) from mutations").fetchone()[0]
