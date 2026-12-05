package ua.notatky.app;

import android.content.Context;
import android.util.Base64;
import org.json.JSONObject;
import java.io.*;
import java.util.HashSet;
import java.util.Set;

final class AppearancePrefs {
 private static final String KEY="appearance_history_v1";
 static final String BACKUP_KEY="appearanceHistory";
 static AppearanceHistory load(Context c){AppearanceHistory h=AppearanceHistory.decode(Prefs.get(c,KEY,""));if(h==null)h=new AppearanceHistory();if(c instanceof MainActivity a&&a.db!=null)return AppearanceTimeline.load(a.db.getWritableDatabase(),h);return h;}
 static void save(Context c,AppearanceHistory history){if(c instanceof MainActivity a&&a.db!=null){AppearanceTimeline.save(a.db.getWritableDatabase(),history);a.observeHistory();}else Prefs.set(c,KEY,history.encode());}
 private static void restoreHistory(Context c,AppearanceHistory history){if(c instanceof MainActivity a&&a.db!=null)AppearanceTimeline.replace(a.db.getWritableDatabase(),history);else Prefs.set(c,KEY,history.encode());}
 private static Set<String> fonts(AppearanceHistory h){Set<String> keys=new HashSet<>();for(String state:h.snapshots()){AppearanceStyle s=AppearanceStyle.parse(state);if(s!=null){if(s.font.startsWith("file-"))keys.add(s.font);keys.addAll(s.individual.fonts());}}return keys;}
 // Preserve all fonts referenced by undo/redo snapshots. No external storage permission required.
 static String backup(Context c){AppearanceHistory h=load(c);try{JSONObject files=new JSONObject();for(String key:fonts(h)){File f=AppearanceFonts.file(c,key);if(!f.isFile()||f.length()>AppearanceFonts.MAX_BYTES)continue;try(FileInputStream in=new FileInputStream(f)){files.put(key,Base64.encodeToString(MainActivity.readBytes(in),Base64.NO_WRAP));}}String favorites=IndividualStyles.sanitizeIconList(Prefs.get(c,"individual_favorites",""),100),recent=IndividualStyles.sanitizeIconList(Prefs.get(c,"individual_recent",""),16);return files.length()==0&&favorites.isEmpty()&&recent.isEmpty()?h.encode():new JSONObject().put("history",h.encode()).put("fonts",files).put("iconFavorites",favorites).put("iconRecent",recent).toString();}catch(Exception e){return h.encode();}}
 static void restore(Context c,String raw){if(raw==null)return;try{String encoded=raw;JSONObject files=null,packageData=null;if(raw.startsWith("{")){if(raw.length()>32*1024*1024)return;packageData=new JSONObject(raw);encoded=packageData.getString("history");files=packageData.optJSONObject("fonts");}AppearanceHistory h=AppearanceHistory.decode(encoded);if(h==null)return;for(String key:fonts(h)){if(AppearanceFonts.file(c,key).isFile())continue;if(files==null||!files.has(key))return;String data=files.getString(key);if(data.length()>((AppearanceFonts.MAX_BYTES+2L)/3)*4L)return;byte[] bytes=Base64.decode(data,Base64.NO_WRAP);String actual=AppearanceFonts.install(c,bytes);if(!key.equals(actual))return;}restoreHistory(c,h);if(packageData!=null){if(packageData.has("iconFavorites"))Prefs.set(c,"individual_favorites",IndividualStyles.sanitizeIconList(packageData.optString("iconFavorites",""),100));if(packageData.has("iconRecent"))Prefs.set(c,"individual_recent",IndividualStyles.sanitizeIconList(packageData.optString("iconRecent",""),16));}}catch(Exception ignored){/* Invalid optional style backup never prevents note restoration. */}}
 static String readBackup(JSONObject data){return data.optString(BACKUP_KEY,null);}
}
