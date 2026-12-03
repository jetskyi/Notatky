package ua.notatky.app;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

/** A single durable chronology. Appearance snapshots and the shared cursor flags
 * are changed in the same SQLite transaction; no note or media is rewritten. */
final class AppearanceTimeline {
 static final String KIND="appearance";
 private static final String TABLE="appearance_history_state";
 private AppearanceTimeline(){}
 static void create(SQLiteDatabase d){
  d.execSQL("CREATE TABLE IF NOT EXISTS appearance_history_state(slot INTEGER PRIMARY KEY CHECK(slot=1), value TEXT NOT NULL)");
  d.execSQL("DROP TRIGGER IF EXISTS undo_cleanup");
  d.execSQL("CREATE TRIGGER undo_cleanup AFTER DELETE ON notes BEGIN DELETE FROM undo_notes WHERE note=OLD.id; DELETE FROM undo_media WHERE note=OLD.id; DELETE FROM undo_actions WHERE kind<>'appearance' AND id NOT IN (SELECT action FROM undo_notes); END");
 }
 // Snapshot history can exceed one Android CursorWindow; read it in bounded slices.
 static AppearanceHistory read(SQLiteDatabase d){
  int length;try(Cursor c=d.rawQuery("SELECT length(value) FROM appearance_history_state WHERE slot=1",null)){if(!c.moveToFirst())return null;length=c.getInt(0);}
  if(length<1||length>4000000)throw new IllegalStateException("Invalid appearance history length");
  StringBuilder value=new StringBuilder(length);for(int offset=1;offset<=length;offset+=65536){try(Cursor c=d.rawQuery("SELECT substr(value,?,65536) FROM appearance_history_state WHERE slot=1",new String[]{""+offset})){if(!c.moveToFirst())throw new IllegalStateException("Missing appearance history");value.append(c.getString(0));}}
  AppearanceHistory history=AppearanceHistory.decode(value.toString());if(history==null)throw new IllegalStateException("Invalid appearance history");return history;
 }
 private static void write(SQLiteDatabase d,AppearanceHistory h){ContentValues v=new ContentValues();v.put("slot",1);v.put("value",h.encode());d.replaceOrThrow(TABLE,null,v);}
 private static long insert(SQLiteDatabase d,boolean undone){ContentValues v=new ContentValues();v.put("kind",KIND);v.put("undone",undone?1:0);return d.insertOrThrow("undo_actions",null,v);}
 private static void seed(SQLiteDatabase d,AppearanceHistory h){for(int i=1;i<h.snapshots().size();i++)insert(d,i>h.cursor());}
 static AppearanceHistory load(SQLiteDatabase d,AppearanceHistory legacy){d.beginTransaction();try{AppearanceHistory h=read(d);if(h==null){h=legacy;write(d,h);seed(d,h);}d.setTransactionSuccessful();return h;}finally{d.endTransaction();}}
 static void replace(SQLiteDatabase d,AppearanceHistory h){d.beginTransaction();try{d.delete("undo_actions","kind=?",new String[]{KIND});write(d,h);seed(d,h);d.setTransactionSuccessful();}finally{d.endTransaction();}}
 // Called within the journal's transaction, only when a real new action exists.
 static void discardRedo(SQLiteDatabase d){if(candidate(d,true)<0)return;AppearanceHistory h=read(d);if(h!=null&&h.discardRedo())write(d,h);}
 // After restoring notes, keep existing appearance history if there was no style backup.
 static void rebuild(SQLiteDatabase d){AppearanceHistory h=read(d);if(h!=null)seed(d,h);}
 private static long candidate(SQLiteDatabase d,boolean forward){try(Cursor c=d.rawQuery("SELECT id FROM undo_actions WHERE kind=? AND undone=? ORDER BY id "+(forward?"ASC":"DESC")+" LIMIT 1",new String[]{KIND,forward?"1":"0"})){return c.moveToFirst()?c.getLong(0):-1;}}
 /** Called inside UndoJournal.step's transaction, or the local appearance undo. */
 static void step(SQLiteDatabase d,long id,boolean forward){
  AppearanceHistory h=read(d);if(h==null||candidate(d,forward)!=id||!(forward?h.redo():h.undo()))throw new IllegalStateException("Appearance history is out of sync");
  ContentValues v=new ContentValues();v.put("undone",forward?0:1);if(d.update("undo_actions",v,"id=? AND kind=?",new String[]{""+id,KIND})!=1)throw new IllegalStateException("Missing appearance action");write(d,h);
 }
 /** Existing UI edits a detached history object. Accept only the next valid transition. */
 static boolean save(SQLiteDatabase d,AppearanceHistory requested){d.beginTransaction();try{
  AppearanceHistory current=read(d);if(current==null)throw new IllegalStateException("Appearance history not initialized");
  if(current.encode().equals(requested.encode())){d.setTransactionSuccessful();return false;}
  boolean moved=current.snapshots().equals(requested.snapshots())&&Math.abs(current.cursor()-requested.cursor())==1;
  if(moved){boolean forward=requested.cursor()>current.cursor();long id=candidate(d,forward);if(id<0)throw new IllegalStateException("Missing appearance action");step(d,id,forward);}
  else{if(!current.apply(requested.current())||!current.encode().equals(requested.encode()))throw new IllegalStateException("Stale appearance draft");d.execSQL("DELETE FROM undo_actions WHERE undone=1");d.execSQL("DELETE FROM undo_notes WHERE action NOT IN (SELECT id FROM undo_actions)");d.execSQL("DELETE FROM undo_media WHERE action NOT IN (SELECT id FROM undo_actions)");insert(d,false);d.execSQL("DELETE FROM undo_actions WHERE kind='appearance' AND id NOT IN (SELECT id FROM undo_actions WHERE kind='appearance' ORDER BY id DESC LIMIT "+AppearanceHistory.LIMIT+")");write(d,requested);}
  d.setTransactionSuccessful();return true;
 }finally{d.endTransaction();}}
}
