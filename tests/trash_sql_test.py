"""SQLite checks of the exact Java DDL, migration and permanent-deletion rules."""
from pathlib import Path
import re, sqlite3
p=Path(__file__).resolve().parents[1]/'app/src/main/java/ua/notatky/app'
store=(p/'Store.java').read_text(); undo=(p/'UndoJournal.java').read_text(); audio=(p/'AudioStore.java').read_text()
D=86400000; now=1800000000000
schema=lambda s:re.findall(r'd\.execSQL\("(CREATE [^"]+)"\)',s)
# Build a v10 fixture by removing precisely the additive v11 fields and objects.
db=sqlite3.connect(':memory:')
for sql in schema(store)+schema(audio)+schema(undo):
 if any(x in sql for x in ('notes_trash_expiry','trash_cleanup','note_id_sequence','note_id_highwater')):continue
 db.execute(sql.replace('deletedAt INTEGER NOT NULL DEFAULT 0, ', '').replace('deletedAt INTEGER NOT NULL DEFAULT 0,',''))
db.executemany('INSERT INTO notes(id,body,created,edited,deleted,folder) VALUES(?,?,?,?,?,?)',[(1,'active',1,1,0,'A'),(2,'old trash',1,1,1,'A'),(3,'restorable',1,1,0,'B'),(4,'⟦audio:unique⟧',1,1,0,'B'),(5,'⟦audio:shared⟧',1,1,0,'B'),(6,'⟦audio:shared⟧',1,1,0,'B')])
db.execute("INSERT INTO undo_actions(id,kind) VALUES(1,'deleted')");db.execute('INSERT INTO undo_notes(action,note,deleted) VALUES(1,2,1)')
for sql in re.findall(r'd\.execSQL\("(ALTER TABLE (?:notes|undo_notes) ADD COLUMN deletedAt[^"]+)"\)',store):db.execute(sql)
for sql in re.findall(r'd\.execSQL\("(UPDATE (?:notes|undo_notes) SET deletedAt=\? WHERE deleted<>0)"',store):db.execute(sql,(now,))
for sql in schema(store):
 if any(x in sql for x in ('notes_trash_expiry','trash_cleanup','note_id_sequence','note_id_highwater')):db.execute(sql)
db.execute('INSERT INTO note_id_sequence(slot,lastId) SELECT 1,COALESCE(MAX(id),0) FROM notes')
assert db.execute('SELECT deletedAt FROM notes WHERE id=2').fetchone()==(now,)
assert db.execute('SELECT deletedAt FROM notes WHERE id=1').fetchone()==(0,)
assert db.execute('SELECT deletedAt FROM undo_notes WHERE action=1').fetchone()==(now,)
for id in (4,5):
 db.execute('INSERT INTO cover_media VALUES(?,?,?)',(id,0,'media'))
 db.execute('INSERT INTO reminders VALUES(?,?,?,?,?,?)',(id,id,'alarm',now,0,0))
 db.execute('INSERT INTO reminder_history VALUES(?,?,?,?)',(id,now,id,'alarm'))
for name in ('unique','shared'):
 db.execute('INSERT INTO audio_files VALUES(?,?,?)',(name,'audio',10));db.execute('INSERT INTO audio_data VALUES(?,?,?)',(name,0,b'blob'))
# Soft delete and restore leave assets untouched.
db.execute('UPDATE notes SET deleted=1,deletedAt=? WHERE id=3',(now,));db.execute('UPDATE notes SET deleted=0,deletedAt=0 WHERE id=3')
assert db.execute('SELECT deleted,deletedAt FROM notes WHERE id=3').fetchone()==(0,0)
db.execute('UPDATE notes SET deleted=1,deletedAt=? WHERE id IN (4,5)',(now-14*D,));db.execute('UPDATE notes SET deletedAt=? WHERE id=5',(now-14*D+1,))
# Exact boundary, active note safety, media, alarms and history.
db.execute('DELETE FROM notes WHERE deleted<>0 AND deletedAt>0 AND deletedAt<=?',(now-14*D,))
assert [r[0] for r in db.execute('SELECT id FROM notes ORDER BY id')]==[1,2,3,5,6]
for t in ('cover_media','reminders','reminder_history'):assert db.execute(f'SELECT note FROM {t} ORDER BY note').fetchall()==[(5,)]
for sql in re.findall(r'd\.execSQL\("(DELETE FROM audio_(?:files|data) WHERE NOT EXISTS[^"]+)"\)',audio):db.execute(sql)
assert db.execute('SELECT id FROM audio_files').fetchall()==[('shared',)]
assert db.execute('SELECT id FROM audio_data').fetchall()==[('shared',)]
# Empty trash cannot delete live notes, including shared audio references.
db.execute('DELETE FROM notes WHERE deleted<>0');assert db.execute('SELECT id FROM notes ORDER BY id').fetchall()==[(1,),(3,),(6,)]
assert db.execute('SELECT id FROM audio_files').fetchall()==[('shared',)]
assert db.execute('SELECT count(*) FROM undo_actions').fetchone()==(0,)
print('PASS additive migration, retention cutoff, restoration, permanent cleanup, live notes and shared audio preserved')

# Deleting the highest ID must not assign its appearance overrides to a new note.
query=re.search(r'd.rawQuery\("(SELECT max\(COALESCE\(\(SELECT lastId FROM note_id_sequence[^"]+)"',store).group(1)
assert db.execute(query).fetchone()==(6,)
db.execute('DELETE FROM notes WHERE id=6')
assert db.execute(query).fetchone()==(6,)
new_id=db.execute(query).fetchone()[0]+1
db.execute('INSERT INTO notes(id,created,edited) VALUES(?,?,?)',(new_id,now,now))
assert db.execute(query).fetchone()==(7,)
db.execute('DELETE FROM notes')
assert db.execute(query).fetchone()==(7,)
# Restore may retain a larger saved allocation floor.
db.execute('INSERT OR REPLACE INTO note_id_sequence(slot,lastId) VALUES(1,?)',(20,))
db.execute('INSERT INTO notes(id,created,edited) VALUES(?,?,?)',(3,now,now))
assert db.execute(query).fetchone()==(20,)
print('PASS deleted note IDs are not reused; explicit restored IDs preserve the high-water mark')
