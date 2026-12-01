"""Exercise the Java schema/SQL design in desktop SQLite; not an Android instrumentation test."""
from pathlib import Path
import sqlite3, re, tempfile, hashlib, zipfile, json, os
root=Path(__file__).resolve().parents[1]
code=root/'app/src/main/java/ua/notatky/app'
def ddl(file):
 return re.findall(r'd\.execSQL\("(CREATE [^"]+)"\)', (code/file).read_text())
with tempfile.TemporaryDirectory() as tmp:
 db=sqlite3.connect(Path(tmp)/'test.db')
 # Simulate fresh schema and apply the exact SQL DDL from the project.
 for sql in ddl('Store.java')+ddl('AudioStore.java')+ddl('UndoJournal.java'):
  db.execute(sql)
 a='a'*32; b='b'*32; marker=lambda x:'⟦audio:'+x+'⟧'
 db.executemany('INSERT INTO notes(id,body,created,edited,pinned,starred,emoji,photo,mediaKind,cropZoom,cropX,cropY,clipStart,clipEnd,folder,deleted) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)',[(1,'before\n'+marker(a)+'\nafter',10,10,1,1,'X','thumb','gif',32,12,70,0,0,'A',0),(2,'copy '+marker(a),20,20,0,1,'','thumb2','video',22,40,60,5,500,'B',0),(3,'deleted '+marker(b),30,30,1,0,'Y','','',0,50,50,0,0,'',1),(4,'no audio',40,40,0,0,'','','',0,50,50,0,0,'',0)])
 db.executemany('INSERT INTO cover_media VALUES(?,?,?)',[(1,0,'GIF'),(1,1,'GIF2'),(2,0,'VIDEO')])
 db.execute('INSERT INTO reminders VALUES(1,1,\'demo\',100,0,0)')
 db.executemany('INSERT INTO audio_files VALUES(?,?,?)',[(a,'test.mp3',65000),(b,'rec.wav',1234)])
 has=re.search(r'static final String HAS="([^"]+)"',(code/'AudioStore.java').read_text()).group(1)
 assert [r[0] for r in db.execute('SELECT id FROM notes WHERE deleted=0 AND '+has+' ORDER BY id')]==[1,2]
 cover=re.search(r'static final String COVER="([^"]+)"',(code/'UndoJournal.java').read_text()).group(1)
 def capture(kind,where='1',params=()):
  fields=cover if kind=='cover' else kind
  k=db.execute('INSERT INTO undo_actions(kind) VALUES(?)',(kind,)).lastrowid
  db.execute('INSERT INTO undo_notes(action,note,'+fields+') SELECT ?,id,'+fields+' FROM notes WHERE '+where,(k,*params))
  if kind=='cover':db.execute('INSERT INTO undo_media(action,note,part,data) SELECT ?,note,part,data FROM cover_media WHERE note IN (SELECT note FROM undo_notes WHERE action=?)',(k,k))
  db.execute('DELETE FROM undo_actions WHERE id NOT IN (SELECT id FROM undo_actions ORDER BY id DESC LIMIT 10)')
  db.execute('DELETE FROM undo_notes WHERE action NOT IN (SELECT id FROM undo_actions)');db.execute('DELETE FROM undo_media WHERE action NOT IN (SELECT id FROM undo_actions)')
 def undo():
  k,kind=db.execute('SELECT id,kind FROM undo_actions ORDER BY id DESC LIMIT 1').fetchone();f=(cover if kind=='cover' else kind).split(',')
  db.execute('UPDATE notes SET '+','.join(x+'=(SELECT '+x+' FROM undo_notes WHERE action='+str(k)+' AND note=notes.id)' for x in f)+' WHERE id IN (SELECT note FROM undo_notes WHERE action=?)',(k,))
  if kind=='cover':
   db.execute('DELETE FROM cover_media WHERE note IN (SELECT note FROM undo_notes WHERE action=?)',(k,));db.execute('INSERT INTO cover_media(note,part,data) SELECT note,part,data FROM undo_media WHERE action=? AND note IN (SELECT id FROM notes)',(k,))
  db.execute('DELETE FROM undo_notes WHERE action=?',(k,));db.execute('DELETE FROM undo_media WHERE action=?',(k,));db.execute('DELETE FROM undo_actions WHERE id=?',(k,))
  return kind
 orig=db.execute('SELECT id,'+cover+' FROM notes ORDER BY id').fetchall(); media=db.execute('SELECT * FROM cover_media ORDER BY note,part').fetchall()
 capture('cover',"photo<>'' OR emoji<>'' OR mediaKind<>'' OR EXISTS (SELECT 1 FROM cover_media WHERE note=notes.id)")
 db.execute("UPDATE notes SET photo='',emoji='',mediaKind='',clipStart=0,clipEnd=0,cropZoom=0,cropX=50,cropY=50");db.execute('DELETE FROM cover_media')
 capture('starred','deleted=0 AND starred<>0');db.execute('UPDATE notes SET starred=0 WHERE deleted=0')
 capture('pinned','deleted=0 AND pinned<>0');db.execute('UPDATE notes SET pinned=0 WHERE deleted=0')
 db.execute("UPDATE notes SET body=body||' newer text' WHERE id=1")
 assert undo()=='pinned' and db.execute('SELECT pinned,starred FROM notes WHERE id=1').fetchone()==(1,0)
 assert undo()=='starred' and db.execute('SELECT pinned,starred FROM notes WHERE id=1').fetchone()==(1,1)
 assert undo()=='cover' and db.execute('SELECT id,'+cover+' FROM notes ORDER BY id').fetchall()==orig and db.execute('SELECT * FROM cover_media ORDER BY note,part').fetchall()==media
 assert db.execute('SELECT body FROM notes WHERE id=1').fetchone()[0].endswith(' newer text') and db.execute('SELECT count(*) FROM reminders').fetchone()[0]==1
 capture('folder');db.execute("UPDATE notes SET folder='C' WHERE id=1");assert undo()=='folder' and db.execute('SELECT folder FROM notes WHERE id=1').fetchone()[0]=='A'
 for i in range(12):capture('starred','id=4');db.execute('UPDATE notes SET starred=? WHERE id=4',(i%2,))
 assert db.execute('SELECT count(*) FROM undo_actions').fetchone()[0]==10
 db.execute('DELETE FROM notes WHERE id=4');assert db.execute('SELECT count(*) FROM undo_actions').fetchone()[0]==0
 print('PASS SQLite cover/media undo, separate flag undo, unchanged text and reminders, folder undo, bounded journal and cleanup trigger')
 # Simulate v8 -> v9 additive migration with legacy data.
 legacy=sqlite3.connect(':memory:');legacy.execute(ddl('Store.java')[0]);legacy.execute("INSERT INTO notes(id,body,created,edited) VALUES(1,'old',1,1)")
 for sql in ddl('AudioStore.java')+ddl('UndoJournal.java'):legacy.execute(sql)
 assert legacy.execute('SELECT body FROM notes WHERE id=1').fetchone()[0]=='old'
 print('PASS additive v8 → v9 schema migration in desktop SQLite')
 # 200 MiB streaming test using chunk rows; no full audio in memory.
 chunk=hashlib.sha256(b'notatky audio test').digest()*2048; chunks=3200; digest=hashlib.sha256()
 for part in range(chunks):db.execute('INSERT INTO audio_data VALUES(?,?,?)',(a,part,chunk));digest.update(chunk)
 db.commit(); path=Path(tmp)/'backup.zip'
 with zipfile.ZipFile(path,'w',compression=zipfile.ZIP_DEFLATED) as z:
  z.writestr('notes.json',json.dumps({'version':9,'audio':[{'id':a,'name':'test.mp3','duration':65000}]}))
  with z.open('audio/'+a,'w',force_zip64=True) as f:
   for (data,) in db.execute('SELECT data FROM audio_data WHERE id=? ORDER BY part',(a,)):f.write(data)
 restored=hashlib.sha256();size=0
 with zipfile.ZipFile(path) as z, z.open('audio/'+a) as f:
  while True:
   data=f.read(65536)
   if not data:break
   restored.update(data);size+=len(data)
 assert size==200*1024*1024 and restored.digest()==digest.digest()
 print('PASS 200 MiB chunked SQLite and ZIP streaming simulation, byte-identical SHA-256')
 # Abort transactional restore after partial write and ensure original data retained.
 try:
  with db:
   db.execute('DELETE FROM audio_data');db.execute('DELETE FROM audio_files');db.execute('INSERT INTO audio_files VALUES(?,?,?)',(a,'broken',1));raise IOError('simulated invalid zip')
 except IOError:pass
 assert db.execute('SELECT count(*) FROM audio_data').fetchone()[0]==chunks and db.execute('SELECT name FROM audio_files WHERE id=?',(a,)).fetchone()[0]=='test.mp3'
 print('PASS transaction rollback on failed audio restore')
