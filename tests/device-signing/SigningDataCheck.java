package ua.notatky.app;
import android.app.Instrumentation;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.media.MediaPlayer;
import android.os.Bundle;
import java.io.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;

/** Local-only signing transition test. Never included in the user's APK. */
public class SigningDataCheck extends Instrumentation {
 private Bundle args;
 @Override public void onCreate(Bundle b){super.onCreate(b);args=b;start();}
 static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte v:b)s.append(String.format(Locale.ROOT,"%02x",v&255));return s.toString();}
 static String digest(byte[] b)throws Exception{return hex(MessageDigest.getInstance("SHA-256").digest(b));}
 static byte[] wav(){ByteBuffer b=ByteBuffer.allocate(1644).order(ByteOrder.LITTLE_ENDIAN);b.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(1636).put("WAVEfmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16).putShort((short)1).putShort((short)1).putInt(8000).putInt(16000).putShort((short)2).putShort((short)16).put("data".getBytes(StandardCharsets.US_ASCII)).putInt(1600);while(b.hasRemaining())b.put((byte)0);return b.array();}
 @Override public void onStart(){Bundle result=new Bundle();try{
  Context c=getTargetContext();if(!c.getPackageName().equals("ua.notatky.signingcheck"))throw new SecurityException("Test package only");
  try(Store store=new Store(c)){
   SQLiteDatabase db=store.getWritableDatabase();
   if("seed".equals(args.getString("mode"))){
    db.beginTransaction();try{
     String audio="11111111111111111111111111111111";
     long id=store.create("Signing transition test\n"+AudioRules.marker(audio));
     ContentValues note=new ContentValues();note.put("folder","Signing test folder");note.put("starred",1);note.put("pinned",1);note.put("emoji","✅");db.update("notes",note,"id=?",new String[]{""+id});
     AudioStore.put(db,new AudioStore.Track(audio,"signing-test.wav",100),new ByteArrayInputStream(wav()),()->false);
     ContentValues reminder=new ContentValues();reminder.put("note",id);reminder.put("title","Signing test reminder");reminder.put("due",System.currentTimeMillis()+86400000L);reminder.put("repeatMs",86400000L);reminder.put("done",0);db.insertOrThrow("reminders",null,reminder);
     db.setTransactionSuccessful();
    }finally{db.endTransaction();}
    c.getSharedPreferences("preferences",0).edit().putString("signing_test_setting","preserved").commit();
   }
   try(Cursor check=db.rawQuery("PRAGMA integrity_check",null)){if(!check.moveToFirst()||!"ok".equals(check.getString(0)))throw new IOException("SQLite integrity failure");}
   try(Cursor tables=db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' ORDER BY name",null)){
    while(tables.moveToNext()){
     String table=tables.getString(0);if(!table.matches("[a-z_]+"))throw new IOException("Invalid table");
     List<String> rows=new ArrayList<>();
     try(Cursor cur=db.rawQuery("SELECT * FROM "+table,null)){
      while(cur.moveToNext()){
       MessageDigest hash=MessageDigest.getInstance("SHA-256");
       for(int i=0;i<cur.getColumnCount();i++){
        int type=cur.getType(i);hash.update((byte)type);
        byte[] value=type==Cursor.FIELD_TYPE_NULL?new byte[0]:type==Cursor.FIELD_TYPE_BLOB?cur.getBlob(i):cur.getString(i).getBytes(StandardCharsets.UTF_8);
        hash.update(ByteBuffer.allocate(4).putInt(value.length).array());hash.update(value);
       }rows.add(hex(hash.digest()));
      }
     }Collections.sort(rows);result.putString(table,rows.size()+":"+digest(String.join("\n",rows).getBytes(StandardCharsets.UTF_8)));
    }
   }
   Map<String,?> prefs=c.getSharedPreferences("preferences",0).getAll();List<String> values=new ArrayList<>();
   for(String k:new TreeSet<>(prefs.keySet())){Object v=prefs.get(k);values.add(k+"="+v.getClass().getName()+":"+String.valueOf(v));}
   result.putString("user_preferences",prefs.size()+":"+digest(String.join("\n",values).getBytes(StandardCharsets.UTF_8)));
   if(AudioStore.find(db,"11111111111111111111111111111111")!=null){
    File audio=new File(c.getCacheDir(),"signing-test.wav");try(FileOutputStream out=new FileOutputStream(audio)){AudioStore.write(db,"11111111111111111111111111111111",out,()->false);}
    MediaPlayer player=new MediaPlayer();try{player.setDataSource(audio.getAbsolutePath());player.prepare();if(player.getDuration()<=0)throw new IOException("Audio duration invalid");player.start();Thread.sleep(150);result.putString("audio_decoder","PASS");}finally{player.release();audio.delete();}
   }
  }
  result.putString("status","PASS");finish(-1,result);
 }catch(Throwable e){result.putString("status","FAIL "+e.getClass().getName()+": "+e.getMessage());finish(1,result);}}
}
