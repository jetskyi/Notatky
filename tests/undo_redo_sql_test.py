"""Desktop SQLite regression test of the Android journal's DDL and SQL swap design."""
from pathlib import Path
import sqlite3,re,tempfile
p=Path(__file__).resolve().parents[1]/'app/src/main/java/ua/notatky/app'
java=(p/'UndoJournal.java').read_text()
cover=re.search(r'static final String COVER="([^"]+)"',java).group(1)
with tempfile.TemporaryDirectory() as tmp:
 db=sqlite3.connect(Path(tmp)/'history.db')
 for name in ['Store.java','AudioStore.java','UndoJournal.java']:
  for sql in re.findall(r'd\.execSQL\("(CREATE [^"]+)"\)',(p/name).read_text()):db.execute(sql)
 def available():return tuple(bool(db.execute('SELECT 1 FROM undo_actions WHERE undone=? LIMIT 1',(x,)).fetchone()) for x in (0,1))
 def capture(kind,where='1',params=()):
  cols=cover if kind=='cover' else kind
  k=db.execute('INSERT INTO undo_actions(kind) VALUES(?)',(kind,)).lastrowid
  db.execute('INSERT INTO undo_notes(action,note,'+cols+') SELECT ?,id,'+cols+' FROM notes WHERE '+where,(k,*params))
  if kind=='cover':db.execute('INSERT INTO undo_media(action,note,part,data) SELECT ?,note,part,data FROM cover_media WHERE note IN (SELECT note FROM undo_notes WHERE action=?)',(k,k))
  if not db.execute('SELECT 1 FROM undo_notes WHERE action=? LIMIT 1',(k,)).fetchone():db.execute('DELETE FROM undo_actions WHERE id=?',(k,));return
  db.execute('DELETE FROM undo_actions WHERE undone=1')
  db.execute('DELETE FROM undo_actions WHERE id NOT IN (SELECT id FROM undo_actions ORDER BY id DESC LIMIT 10)')
  for table in ('undo_notes','undo_media'):db.execute('DELETE FROM '+table+' WHERE action NOT IN (SELECT id FROM undo_actions)')
 def step(forward):
  row=db.execute('SELECT id,kind FROM undo_actions WHERE undone=? ORDER BY id '+('ASC' if forward else 'DESC')+' LIMIT 1',(int(forward),)).fetchone()
  if row is None:return None
  k,kind=row;cols=cover if kind=='cover' else kind
  db.execute('INSERT INTO undo_notes(action,note,'+cols+') SELECT ?,id,'+cols+' FROM notes WHERE id IN (SELECT note FROM undo_notes WHERE action=?)',(-k,k))
  if kind=='cover':db.execute('INSERT INTO undo_media(action,note,part,data) SELECT ?,note,part,data FROM cover_media WHERE note IN (SELECT note FROM undo_notes WHERE action=?)',(-k,k))
  db.execute('UPDATE notes SET '+','.join(x+'=(SELECT '+x+' FROM undo_notes WHERE action='+str(k)+' AND note=notes.id)' for x in cols.split(','))+' WHERE id IN (SELECT note FROM undo_notes WHERE action=?)',(k,))
  if kind=='cover':
   db.execute('DELETE FROM cover_media WHERE note IN (SELECT note FROM undo_notes WHERE action=?)',(k,));db.execute('INSERT INTO cover_media(note,part,data) SELECT note,part,data FROM undo_media WHERE action=? AND note IN (SELECT id FROM notes)',(k,))
  for table in ('undo_notes','undo_media'):
   db.execute('DELETE FROM '+table+' WHERE action=?',(k,));db.execute('UPDATE '+table+' SET action=? WHERE action=?',(k,-k))
  db.execute('UPDATE undo_actions SET undone=? WHERE id=?',(0 if forward else 1,k));return kind
 db.executemany('INSERT INTO notes(id,body,created,edited,pinned,starred,emoji,photo,mediaKind,cropZoom,cropX,cropY,clipStart,clipEnd,folder,deleted) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)',[(1,'before',10,10,1,1,'X','thumb','gif',32,12,70,0,0,'A',0),(2,'other',20,20,0,1,'','thumb2','video',22,40,60,5,500,'B',0),(3,'deleted',30,30,1,0,'Y','','',0,50,50,0,0,'',1)])
 db.executemany('INSERT INTO cover_media VALUES(?,?,?)',[(1,0,'GIF'),(1,1,'GIF2'),(2,0,'VIDEO')]);db.execute("INSERT INTO reminders VALUES(1,1,'demo',100,0,0)")
 def snap():return (db.execute('SELECT id,'+cover+',pinned,starred,folder,deleted FROM notes ORDER BY id').fetchall(),db.execute('SELECT * FROM cover_media ORDER BY note,part').fetchall())
 orig=snap();assert available()==(False,False) and step(False) is None and step(True) is None
 capture('cover',"photo<>'' OR emoji<>''");db.execute("UPDATE notes SET photo='',emoji='',mediaKind='',clipStart=0,clipEnd=0,cropZoom=0,cropX=50,cropY=50");db.execute('DELETE FROM cover_media');cleared=snap()
 capture('starred','deleted=0 AND starred<>0');db.execute('UPDATE notes SET starred=0 WHERE deleted=0');stars=snap()
 capture('pinned','deleted=0 AND pinned<>0');db.execute('UPDATE notes SET pinned=0 WHERE deleted=0');pins=snap()
 db.execute("UPDATE notes SET body='new text' WHERE id=1");assert available()==(True,False)
 for expected,state in [('pinned',stars),('starred',cleared),('cover',orig)]:assert step(False)==expected and snap()==state
 assert available()==(False,True)
 db.commit();db.close();db=sqlite3.connect(Path(tmp)/'history.db');assert available()==(False,True)
 for expected,state in [('cover',cleared),('starred',stars),('pinned',pins)]:assert step(True)==expected and snap()==state
 assert available()==(True,False)
 for i in range(25):assert step(False)=='pinned' and snap()==stars and step(True)=='pinned' and snap()==pins
 assert step(False)=='pinned';capture('starred','id=999');assert available()==(True,True)
 capture('folder','id=1');db.execute("UPDATE notes SET folder='new' WHERE id=1");assert available()==(True,False) and step(True) is None
 assert step(False)=='folder' and db.execute('SELECT folder FROM notes WHERE id=1').fetchone()==('A',)
 assert step(True)=='folder' and db.execute('SELECT folder FROM notes WHERE id=1').fetchone()==('new',)
 assert db.execute('SELECT body FROM notes WHERE id=1').fetchone()==('new text',) and db.execute('SELECT count(*) FROM reminders').fetchone()==(1,)
 for i in range(15):capture('starred','id=1');db.execute('UPDATE notes SET starred=1-starred WHERE id=1')
 assert db.execute('SELECT count(*) FROM undo_actions').fetchone()==(10,)
 for i in range(10):assert step(False)=='starred'
 assert available()==(False,True)
 for i in range(10):assert step(True)=='starred'
 assert available()==(True,False)
 db.execute('DELETE FROM notes WHERE id=1');assert available()==(False,False)
 assert db.execute('SELECT count(*) FROM undo_notes WHERE action<0').fetchone()==(0,)
 print('PASS empty/undo/redo visibility, LIFO/FIFO order, 25 round trips, restart persistence, branching, no-op capture, 10-action cap, media/crop restoration, text and reminder preservation, cleanup')
 old=sqlite3.connect(':memory:');old.execute('CREATE TABLE undo_actions(id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT NOT NULL)');old.execute("INSERT INTO undo_actions(kind) VALUES('cover')")
 old.execute(re.search(r'd\.execSQL\("(ALTER TABLE undo_actions [^"]+)"\)',java).group(1));assert old.execute('SELECT kind,undone FROM undo_actions').fetchone()==('cover',0)
 print('PASS v9 → v10 additive journal migration; existing actions remain undoable')
