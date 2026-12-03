"""Desktop SQLite regression of v11->v12 journal DDL and mixed ordering.
Uses the same SQL as the Android implementation; does not execute Android UI/Java database APIs.
"""
import re, sqlite3, tempfile
from pathlib import Path
base=Path(__file__).resolve().parents[1]/'app/src/main/java/ua/notatky/app'
undo=(base/'UndoJournal.java').read_text()
timeline=(base/'AppearanceTimeline.java').read_text()
store=(base/'Store.java').read_text()
assert 'if(a<12)AppearanceTimeline.create(d)' in store
assert 'AppearanceTimeline.discardRedo(d)' in undo
assert 'AppearanceTimeline.step(d,id,forward)' in undo
sqls=re.findall(r'd\.execSQL\("((?:CREATE|DROP) [^"]+)"\)',timeline)
assert len(sqls)==3
checks=0
def check(x):
 global checks
 checks+=1
 assert x, f'check {checks}'
with tempfile.TemporaryDirectory() as temp:
 path=Path(temp)/'notes.db'
 db=sqlite3.connect(path)
 # Actual v11 tables; trigger restored to original version before migration.
 for file in ('Store.java','AudioStore.java','UndoJournal.java'):
  for sql in re.findall(r'd\.execSQL\("(CREATE [^"]+)"\)',(base/file).read_text()):
   db.execute(sql.replace("kind<>'appearance' AND ",''))
 db.execute("INSERT INTO notes(id,body,created,edited) VALUES(1,'real test text',1,1)")
 db.execute("INSERT INTO notes(id,body,created,edited) VALUES(2,'other',2,2)")
 db.execute("INSERT INTO undo_actions(kind) VALUES('starred')")
 db.execute("INSERT INTO undo_notes(action,note,starred) VALUES(1,1,0)")
 db.execute('UPDATE notes SET starred=1 WHERE id=1')
 db.commit()
 for sql in sqls: db.execute(sql)
 check(db.execute('SELECT body,starred FROM notes WHERE id=1').fetchone()==('real test text',1))
 check(db.execute('SELECT kind FROM undo_actions').fetchall()==[('starred',)])
 def state():
  raw=db.execute('SELECT value FROM appearance_history_state WHERE slot=1').fetchone()[0]
  _,cursor,states=raw.split('|');return int(cursor),states.split(',')
 def save(cursor,values):
  db.execute('INSERT OR REPLACE INTO appearance_history_state VALUES(1,?)',('1|'+str(cursor)+'|'+','.join(values),))
 def put_style(value):
  cursor,values=state();values=values[:cursor+1]+[value];values=values[-11:]
  db.execute('DELETE FROM undo_actions WHERE undone=1')
  db.execute('DELETE FROM undo_notes WHERE action NOT IN (SELECT id FROM undo_actions)')
  db.execute('DELETE FROM undo_media WHERE action NOT IN (SELECT id FROM undo_actions)')
  db.execute("INSERT INTO undo_actions(kind) VALUES('appearance')")
  db.execute("DELETE FROM undo_actions WHERE kind='appearance' AND id NOT IN (SELECT id FROM undo_actions WHERE kind='appearance' ORDER BY id DESC LIMIT 10)")
  save(len(values)-1,values)
 def put_note():
  cursor,values=state();save(cursor,values[:cursor+1])
  db.execute('DELETE FROM undo_actions WHERE undone=1')
  k=db.execute("INSERT INTO undo_actions(kind) VALUES('starred')").lastrowid
  db.execute('INSERT INTO undo_notes(action,note,starred) SELECT ?,id,starred FROM notes WHERE id=1',(k,))
  db.execute('UPDATE notes SET starred=1-starred WHERE id=1')
  db.execute("DELETE FROM undo_actions WHERE kind<>'appearance' AND id NOT IN (SELECT id FROM undo_actions WHERE kind<>'appearance' ORDER BY id DESC LIMIT 10)")
  db.execute('DELETE FROM undo_notes WHERE action NOT IN (SELECT id FROM undo_actions)')
 def step(forward,local=False):
  row=db.execute('SELECT id,kind FROM undo_actions WHERE undone=?'+(" AND kind='appearance'" if local else '')+' ORDER BY id '+('ASC' if forward else 'DESC')+' LIMIT 1',(int(forward),)).fetchone()
  if row is None:return None
  k,kind=row
  if kind=='appearance':
   cursor,values=state();cursor+=1 if forward else -1;check(0<=cursor<len(values));save(cursor,values)
  else:
   old=db.execute('SELECT starred FROM undo_notes WHERE action=?',(k,)).fetchone()[0]
   current=db.execute('SELECT starred FROM notes WHERE id=1').fetchone()[0]
   db.execute('UPDATE notes SET starred=? WHERE id=1',(old,));db.execute('UPDATE undo_notes SET starred=? WHERE action=?',(current,k))
  db.execute('UPDATE undo_actions SET undone=? WHERE id=?',(0 if forward else 1,k));return kind
 def style():
  i,v=state();return v[i]
 save(0,['standard']);put_style('green');put_note();put_style('pixel')
 check(step(False)=='appearance' and style()=='green');check(step(False)=='starred');check(step(False)=='appearance' and style()=='standard');check(step(True)=='appearance' and style()=='green');check(step(True)=='starred');check(step(True)=='appearance' and style()=='pixel')
 check(step(False,True)=='appearance' and style()=='green');check(step(True)=='appearance' and style()=='pixel');check(step(False)=='appearance' and style()=='green');check(step(True,True)=='appearance' and style()=='pixel')
 check(step(False,True)=='appearance');put_note();check(step(True,True) is None and state()==(1,['standard','green']))
 for n in range(25):put_style('blue' if n%2==0 else 'rose');put_note()
 check(db.execute("SELECT count(*) FROM undo_actions WHERE kind='appearance'").fetchone()==(10,));check(db.execute("SELECT count(*) FROM undo_actions WHERE kind<>'appearance'").fetchone()==(10,));check(len(state()[1])==11)
 db.commit();db.close();db=sqlite3.connect(path)
 check(style()=='blue');check(step(False)=='starred');check(step(False)=='appearance' and style()=='rose')
 db.execute('DELETE FROM notes WHERE id=2');check(db.execute("SELECT count(*) FROM undo_actions WHERE kind='appearance'").fetchone()==(10,))
 db.execute('DELETE FROM notes WHERE id=1');check(db.execute("SELECT count(*) FROM undo_actions WHERE kind<>'appearance'").fetchone()==(0,));check(db.execute("SELECT count(*) FROM undo_actions WHERE kind='appearance'").fetchone()==(10,));check(step(True,True)=='appearance' and style()=='blue')
 # SQLite substr offsets are one-based; check long snapshots read in chunks.
 huge='1|0|'+'x'*700000;db.execute('UPDATE appearance_history_state SET value=?',(huge,))
 length=db.execute('SELECT length(value) FROM appearance_history_state WHERE slot=1').fetchone()[0]
 restored=''.join(db.execute('SELECT substr(value,?,65536) FROM appearance_history_state WHERE slot=1',(str(offset),)).fetchone()[0] for offset in range(1,length+1,65536));check(restored==huge)
 print(f'PASS {checks} desktop SQLite checks: additive schema, mixed history, both controls, branch, persistence, limits, permanent deletion and chunked reads')
