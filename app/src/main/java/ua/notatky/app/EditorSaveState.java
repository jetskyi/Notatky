package ua.notatky.app;

import android.database.Cursor;
import android.content.ContentValues;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/** Snapshot of actual note contents (not the last edit timestamp). */
final class EditorSaveState {
 private final byte[] fingerprint;private final long edited;
 private EditorSaveState(byte[] fingerprint,long edited){this.fingerprint=fingerprint;this.edited=edited;}
 static boolean customized(AppearanceStyle s,long id){String key=CardLayouts.note(id);return s.individual.has(key)||s.layouts.overrides.containsKey(key)||s.backgrounds.overrides.containsKey(id);}
 static EditorSaveState capture(MainActivity a,long id){if(id<=0)return null;try(Cursor c=a.db.one("notes",id)){if(!c.moveToFirst())return null;MessageDigest d=MessageDigest.getInstance("SHA-256");for(String name:new String[]{"body","title","folder","emoji","photo","mediaKind","created","deleted","deletedAt","pinned","starred","cropZoom","cropX","cropY","clipStart","clipEnd"})add(d,Store.s(c,name));long edited=Store.n(c,"edited");String key=CardLayouts.note(id);AppearanceStyle style=a.globalAppearance;add(d,style.individual.itemState(key));CardLayouts.Spec layout=style.layouts.overrides.get(key);add(d,layout==null?"":layout.encode());NoteBackgrounds.Spec background=style.backgrounds.overrides.get(id);add(d,background==null?"":background.encode());return new EditorSaveState(d.digest(),edited);}catch(Exception e){return null;}}
 private static void add(MessageDigest d,String text){byte[] b=(text==null?"":text).getBytes(StandardCharsets.UTF_8);int n=b.length;d.update((byte)(n>>>24));d.update((byte)(n>>>16));d.update((byte)(n>>>8));d.update((byte)n);d.update(b);}
 boolean changed(MainActivity a,long id,boolean fallback){EditorSaveState end=capture(a,id);if(end==null)return fallback;if(!Arrays.equals(fingerprint,end.fingerprint))return true;if(end.edited!=edited&&fallback){ContentValues v=new ContentValues();v.put("edited",edited);a.db.getWritableDatabase().update("notes",v,"id=? AND edited=?",new String[]{""+id,""+end.edited});}return false;}
}
