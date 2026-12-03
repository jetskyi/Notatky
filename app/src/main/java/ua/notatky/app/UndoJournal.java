package ua.notatky.app;
import android.content.ContentValues;import android.database.Cursor;import android.database.sqlite.SQLiteDatabase;
/** Persistent, bounded inverse journal. Records only affected fields, never rewinds newer text. */
final class UndoJournal {
 static final int LIMIT=10;
 static final String COVER="emoji,photo,mediaKind,cropZoom,cropX,cropY,clipStart,clipEnd";
 static void create(SQLiteDatabase d){d.execSQL("CREATE TABLE undo_actions(id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT NOT NULL,undone INTEGER NOT NULL DEFAULT 0)");d.execSQL("CREATE TABLE undo_notes(action INTEGER,note INTEGER,emoji TEXT,photo TEXT,mediaKind TEXT,cropZoom INTEGER,cropX INTEGER,cropY INTEGER,clipStart INTEGER,clipEnd INTEGER,starred INTEGER,pinned INTEGER,folder TEXT,deleted INTEGER,deletedAt INTEGER NOT NULL DEFAULT 0,created INTEGER,title TEXT,PRIMARY KEY(action,note))");d.execSQL("CREATE TABLE undo_media(action INTEGER,note INTEGER,part INTEGER,data TEXT,PRIMARY KEY(action,note,part))");d.execSQL("CREATE TRIGGER undo_cleanup AFTER DELETE ON notes BEGIN DELETE FROM undo_notes WHERE note=OLD.id; DELETE FROM undo_media WHERE note=OLD.id; DELETE FROM undo_actions WHERE kind<>'appearance' AND id NOT IN (SELECT action FROM undo_notes); END");}
 static String fields(String kind){return switch(kind){case "cover"->COVER;case "deleted"->"deleted,deletedAt";case "emoji","starred","pinned","folder","created","title"->kind;default->throw new IllegalArgumentException();};}
 static void capture(SQLiteDatabase d,String kind,String where,String[] args){String fields=fields(kind);ContentValues v=new ContentValues();v.put("kind",kind);long id=d.insertOrThrow("undo_actions",null,v);Object[] bind=new Object[1+(args==null?0:args.length)];bind[0]=id;if(args!=null)System.arraycopy(args,0,bind,1,args.length);d.execSQL("INSERT INTO undo_notes(action,note,"+fields+") SELECT ?,id,"+fields+" FROM notes WHERE "+where,bind);if(kind.equals("cover"))d.execSQL("INSERT INTO undo_media(action,note,part,data) SELECT ?,note,part,data FROM cover_media WHERE note IN (SELECT note FROM undo_notes WHERE action=?)",new Object[]{id,id});try(Cursor c=d.rawQuery("SELECT 1 FROM undo_notes WHERE action=? LIMIT 1",new String[]{""+id})){if(!c.moveToFirst()){d.delete("undo_actions","id=?",new String[]{""+id});return;}}AppearanceTimeline.discardRedo(d);d.execSQL("DELETE FROM undo_actions WHERE undone=1");d.execSQL("DELETE FROM undo_actions WHERE kind<>'appearance' AND id NOT IN (SELECT id FROM undo_actions WHERE kind<>'appearance' ORDER BY id DESC LIMIT "+LIMIT+")");d.execSQL("DELETE FROM undo_notes WHERE action NOT IN (SELECT id FROM undo_actions)");d.execSQL("DELETE FROM undo_media WHERE action NOT IN (SELECT id FROM undo_actions)");}
 static void upgrade(SQLiteDatabase d){d.execSQL("ALTER TABLE undo_actions ADD COLUMN undone INTEGER NOT NULL DEFAULT 0");}
 static boolean available(SQLiteDatabase d,boolean forward){try(Cursor c=d.rawQuery("SELECT 1 FROM undo_actions WHERE undone=? LIMIT 1",new String[]{forward?"1":"0"})){return c.moveToFirst();}}
 static String undo(SQLiteDatabase d){return step(d,false);}
 static String redo(SQLiteDatabase d){return step(d,true);}
 /** Swap the saved and live field values, retaining the action's original order. */
 static String step(SQLiteDatabase d,boolean forward){d.beginTransaction();try{
  long id;String kind;try(Cursor c=d.rawQuery("SELECT id,kind FROM undo_actions WHERE undone=? ORDER BY id "+(forward?"ASC":"DESC")+" LIMIT 1",new String[]{forward?"1":"0"})){if(!c.moveToFirst()){d.setTransactionSuccessful();return null;}id=c.getLong(0);kind=c.getString(1);}
  if(AppearanceTimeline.KIND.equals(kind)){AppearanceTimeline.step(d,id,forward);d.setTransactionSuccessful();return kind;}
  String cols=fields(kind);String[] arg={""+id};
  d.execSQL("INSERT INTO undo_notes(action,note,"+cols+") SELECT ?,id,"+cols+" FROM notes WHERE id IN (SELECT note FROM undo_notes WHERE action=?)",new Object[]{-id,id});
  if(kind.equals("cover"))d.execSQL("INSERT INTO undo_media(action,note,part,data) SELECT ?,note,part,data FROM cover_media WHERE note IN (SELECT note FROM undo_notes WHERE action=?)",new Object[]{-id,id});
  StringBuilder set=new StringBuilder();for(String col:cols.split(",")){if(set.length()>0)set.append(',');set.append(col).append("=(SELECT ").append(col).append(" FROM undo_notes WHERE action=").append(id).append(" AND note=notes.id)");}
  d.execSQL("UPDATE notes SET "+set+" WHERE id IN (SELECT note FROM undo_notes WHERE action=?)",new Object[]{id});if(kind.equals("deleted"))d.execSQL("UPDATE notes SET deletedAt=CASE WHEN deleted<>0 THEN ? ELSE 0 END WHERE id IN (SELECT note FROM undo_notes WHERE action=?)",new Object[]{System.currentTimeMillis(),id});
  if(kind.equals("cover")){d.execSQL("DELETE FROM cover_media WHERE note IN (SELECT note FROM undo_notes WHERE action=?)",new Object[]{id});d.execSQL("INSERT INTO cover_media(note,part,data) SELECT note,part,data FROM undo_media WHERE action=? AND note IN (SELECT id FROM notes)",new Object[]{id});}
  d.delete("undo_notes","action=?",arg);d.delete("undo_media","action=?",arg);
  d.execSQL("UPDATE undo_notes SET action=? WHERE action=?",new Object[]{id,-id});d.execSQL("UPDATE undo_media SET action=? WHERE action=?",new Object[]{id,-id});
  ContentValues v=new ContentValues();v.put("undone",forward?0:1);d.update("undo_actions",v,"id=?",arg);d.setTransactionSuccessful();return kind;
 }finally{d.endTransaction();}}
 static void clear(SQLiteDatabase d){d.delete("undo_notes",null,null);d.delete("undo_media",null,null);d.delete("undo_actions",null,null);AppearanceTimeline.rebuild(d);}
}
