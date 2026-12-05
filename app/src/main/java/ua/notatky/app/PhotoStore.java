package ua.notatky.app;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.*;
import android.net.Uri;
import android.os.Build;
import org.json.*;
import java.io.*;
import java.util.*;

/** Independently stored, bounded image payloads; covers and audio are untouched. */
final class PhotoStore {
 static final int MAX_BYTES=16*1024*1024;
 static final String HAS="EXISTS (SELECT 1 FROM inline_photos p WHERE instr(notes.body,'⟦photo:'||p.id||':')>0)";
 record Encoded(byte[] bytes,int w,int h){}
 static void create(SQLiteDatabase d){d.execSQL("CREATE TABLE IF NOT EXISTS inline_photos(id TEXT NOT NULL,part INTEGER NOT NULL,data TEXT NOT NULL,PRIMARY KEY(id,part))");}
 static Encoded read(Context c,Uri uri)throws IOException{
  Bitmap b;
  if(Build.VERSION.SDK_INT>=28){
   b=ImageDecoder.decodeBitmap(ImageDecoder.createSource(c.getContentResolver(),uri),(decoder,info,source)->{int w=info.getSize().getWidth(),h=info.getSize().getHeight();float scale=Math.min(1f,2048f/Math.max(w,h));decoder.setTargetSize(Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)));decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);});
  }else{
   BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
   try(InputStream in=c.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();BitmapFactory.decodeStream(in,null,o);}
   if(o.outWidth<=0||o.outHeight<=0)throw new IOException();o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>2048)o.inSampleSize*=2;o.inJustDecodeBounds=false;
   try(InputStream in=c.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();b=BitmapFactory.decodeStream(in,null,o);}
   if(b==null)throw new IOException();
   try(InputStream in=c.getContentResolver().openInputStream(uri)){if(in!=null){int v=new android.media.ExifInterface(in).getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);Matrix m=new Matrix();switch(v){case 2:m.setScale(-1,1);break;case 3:m.setRotate(180);break;case 4:m.setScale(1,-1);break;case 5:m.setRotate(90);m.postScale(-1,1);break;case 6:m.setRotate(90);break;case 7:m.setRotate(270);m.postScale(-1,1);break;case 8:m.setRotate(270);break;}if(!m.isIdentity()){Bitmap rotated=Bitmap.createBitmap(b,0,0,b.getWidth(),b.getHeight(),m,true);if(rotated!=b)b.recycle();b=rotated;}}}catch(IOException ignored){}
  }
  if(b==null)throw new IOException();
  try{int w=b.getWidth(),h=b.getHeight();if(w>2048||h>2048)throw new IOException("Image size");ByteArrayOutputStream out=new ByteArrayOutputStream();if(!b.compress(b.hasAlpha()?Bitmap.CompressFormat.PNG:Bitmap.CompressFormat.JPEG,90,out)||out.size()==0||out.size()>MAX_BYTES)throw new IOException("Image size");return new Encoded(out.toByteArray(),w,h);}finally{b.recycle();}
 }
 static void put(SQLiteDatabase d,String id,byte[] data){if(!AudioRules.valid(id)||data.length==0||data.length>MAX_BYTES)throw new IllegalArgumentException();for(int off=0,part=0;off<data.length;off+=65536,part++){ContentValues v=new ContentValues();v.put("id",id);v.put("part",part);v.put("data",android.util.Base64.encodeToString(data,off,Math.min(65536,data.length-off),android.util.Base64.NO_WRAP));d.insertOrThrow("inline_photos",null,v);}}
 static Bitmap load(SQLiteDatabase d,String id,boolean thumbnail){
  try(ByteArrayOutputStream out=new ByteArrayOutputStream();Cursor c=d.rawQuery("SELECT data FROM inline_photos WHERE id=? ORDER BY part",new String[]{id})){while(c.moveToNext()){byte[] b=android.util.Base64.decode(c.getString(0),android.util.Base64.DEFAULT);if(out.size()+b.length>MAX_BYTES)return null;out.write(b);}byte[] data=out.toByteArray();if(data.length==0)return null;BitmapFactory.Options o=new BitmapFactory.Options();if(thumbnail){o.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(data,0,data.length,o);o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>768)o.inSampleSize*=2;o.inJustDecodeBounds=false;}return BitmapFactory.decodeByteArray(data,0,data.length,o);}catch(Exception|OutOfMemoryError e){return null;}
 }
 static JSONArray backup(SQLiteDatabase d)throws JSONException{JSONArray a=new JSONArray();try(Cursor c=d.rawQuery("SELECT p.id,p.part,p.data FROM inline_photos p WHERE EXISTS (SELECT 1 FROM notes WHERE instr(body,'⟦photo:'||p.id||':')>0) ORDER BY p.id,p.part",null)){while(c.moveToNext())a.put(new JSONObject().put("id",c.getString(0)).put("part",c.getInt(1)).put("data",c.getString(2)));}return a;}
 static void restore(SQLiteDatabase d,JSONArray a)throws JSONException{
  d.delete("inline_photos",null,null);Map<String,Integer> next=new HashMap<>(),sizes=new HashMap<>();
  if(a!=null)for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);String id=o.getString("id"),data=o.getString("data");int part=o.getInt("part");if(!AudioRules.valid(id)||part!=next.getOrDefault(id,0)||data.length()>90000)throw new JSONException("Invalid photo part");byte[] decoded;try{decoded=android.util.Base64.decode(data,android.util.Base64.DEFAULT);}catch(IllegalArgumentException e){throw new JSONException("Invalid photo data");}int size=sizes.getOrDefault(id,0)+decoded.length;if(decoded.length==0||decoded.length>65536||size>MAX_BYTES)throw new JSONException("Invalid photo size");next.put(id,part+1);sizes.put(id,size);ContentValues v=new ContentValues();v.put("id",id);v.put("part",part);v.put("data",data);d.insertOrThrow("inline_photos",null,v);}
  try(Cursor c=d.rawQuery("SELECT body FROM notes",null)){while(c.moveToNext())if(!next.keySet().containsAll(PhotoRules.ids(c.getString(0))))throw new JSONException("Missing inline photo");}
 }
 static void prune(SQLiteDatabase d){d.execSQL("DELETE FROM inline_photos WHERE NOT EXISTS (SELECT 1 FROM notes WHERE instr(body,'⟦photo:'||inline_photos.id||':')>0)");}
}
