package ua.notatky.app;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;
import android.util.Base64;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.JSONObject;
import org.json.JSONArray;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Offline animated lessons, isolated from the real notes database. */
final class Guide {
 final MainActivity a; final Context localized; final String language;
 final int[] titles={R.string.guide_notes,R.string.guide_search,R.string.guide_flags,R.string.guide_media,R.string.guide_calendar,R.string.guide_reminders,R.string.guide_backup,R.string.guide_personalize,R.string.connections,R.string.guide_audio,R.string.guide_quick,R.string.guide_history};
 final int[] descriptions={R.string.guide_notes_desc,R.string.guide_search_desc,R.string.guide_flags_desc,R.string.guide_current_media_desc,R.string.guide_calendar_desc,R.string.guide_reminders_desc,R.string.guide_current_backup_desc,R.string.guide_personalize_desc,R.string.guide_current_connect_desc,R.string.guide_audio_desc,R.string.guide_quick_desc,R.string.guide_history_desc};
 Guide(MainActivity a){this.a=a;Locale selected=Prefs.languageLocale(a);language=selected.getLanguage();Configuration cfg=new Configuration();cfg.setLocale(selected);localized=a.createConfigurationContext(cfg);}
 String tr(int id){return localized.getString(id);}
 byte[] asset(String name)throws IOException{try(InputStream in=a.getAssets().open("guide/"+name);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);return out.toByteArray();}}
 String document(int topic)throws Exception{
  JSONObject data=new JSONObject();data.put("lang",language);data.put("dark",a.dark);data.put("topic",topic);data.put("title",tr(titles[topic]));data.put("description",tr(descriptions[topic]));
  JSONObject labels=new JSONObject();String[] keys={"s004","s005","s027","s028","s044","s067","s011","s072","s075","s076","s049","s050","s052","s003","s031","s080","s081","s082","s084","s085","s045","s001","s015","star_note","pin_note","folders","s038","s039","clip_title","clip_start","clip_length","notes_calendar","calendar_label_notes","calendar_label_pending","calendar_label_past","guide_demo_note","guide_demo_reminder","guide_offline","guide_practice","guide_demo_saved","guide_demo_complete","guide_back","guide_next","guide_anim_play","guide_anim_pause","guide_anim_replay","guide_anim_step","guide_anim_example","guide_anim_note","guide_anim_shopping","guide_anim_query","guide_example_anime","guide_anim_day","guide_anim_muted","guide_anim_saved","guide_anim_language","guide_anim_cover","clip_end","media_cover_all","audio_title","audio_add","audio_move_direct_hint","quick_audio","quick_all","quick_emoji","quick_switch","starred","folder_build","folder_preview","undo_last","redo_last","folder_from_stars","folder_emoji_match","clear_all_stars","bulk_actions","s034","s042","trash_moved","appearance_title","appearance_preview","appearance_accent","appearance_apply","appearance_reset","appearance_history","appearance_blue","appearance_font","appearance_note_size","appearance_colors","appearance_font_import","appearance_icon_size","layout_notes","layout_folders","layout_height","layout_width","layout_this_note","layout_full","note_background_global","note_background_enable","note_background_opacity","note_background_animate","draw_gallery","draw_new","draw_title","draw_preview","draw_pen","draw_pencil","draw_brush","draw_eraser","draw_fill","draw_color"};
  for(String key:keys){int res=a.getResources().getIdentifier(key,"string",a.getPackageName());if(res==0)throw new IllegalStateException(key);labels.put(key,tr(res));}
  data.put("labels",labels);JSONArray tips=new JSONArray();int count=topic==0?5:topic==7?10:topic==3?5:3;for(int i=0;i<count;i++){int id=topic==3&&i==2?R.string.guide_current_clip_tip:topic==6&&i==1?R.string.guide_current_backup_tip:topic==6&&i==2?R.string.guide_current_restore_tip:a.getResources().getIdentifier("guide_anim_"+topic+"_"+i,"string",a.getPackageName());if(id==0)throw new IllegalStateException("missing lesson step");tips.put(tr(id));}data.put("tips",tips);
  if(topic==3){data.put("still","data:image/png;base64,"+Base64.encodeToString(asset("cat-still.png"),Base64.NO_WRAP));data.put("gif","data:image/gif;base64,"+Base64.encodeToString(asset("cat.gif"),Base64.NO_WRAP));data.put("video","data:video/mp4;base64,"+Base64.encodeToString(asset("example.mp4"),Base64.NO_WRAP));}
  // Only packaged translations and media; escape script delimiters even for trusted text.
  return new String(asset("animated.html"),StandardCharsets.UTF_8).replace("/*__GUIDE_DATA__*/",data.toString().replace("<","\\u003c").replace("\u2028","\\u2028").replace("\u2029","\\u2029"));
 }
 void lesson(int step,boolean basic){int[] pages=basic?new int[]{0,1,2,3,5}:new int[]{0,1,2,3,4,5,6,7,8,9,10,11};int topic=pages[step];
  Dialog dialog=new Dialog(a);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);LinearLayout outer=a.column();outer.setBackgroundColor(a.BG);
  LinearLayout header=a.row();header.setBackgroundColor(a.TOP);header.addView(a.icon("back",tr(R.string.guide_back),dialog::dismiss),new LinearLayout.LayoutParams(a.dp(52),a.dp(52)));a.flex(header,a.text(tr(titles[topic]),18,a.INK));a.add(outer,header);
  WebView web=new WebView(a){@Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus){onResume();evaluateJavascript("window.setHostVisible && window.setHostVisible(true)",null);}else{evaluateJavascript("window.setHostVisible && window.setHostVisible(false)",null);onPause();}}};
  web.setBackgroundColor(a.BG);WebSettings settings=web.getSettings();settings.setJavaScriptEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setBlockNetworkLoads(true);settings.setDomStorageEnabled(false);settings.setMediaPlaybackRequiresUserGesture(false);web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}@Override public boolean shouldOverrideUrlLoading(WebView v,String url){return true;}});
  outer.addView(web,new LinearLayout.LayoutParams(-1,0,1));LinearLayout controls=a.row();controls.setPadding(a.dp(8),a.dp(6),a.dp(8),a.dp(6));Button previous=a.button(tr(R.string.guide_back),()->{dialog.dismiss();lesson(step-1,basic);});previous.setEnabled(step>0);a.flex(controls,previous);a.flex(controls,a.button(tr(R.string.s018),dialog::dismiss));if(step+1<pages.length)a.flex(controls,a.button(tr(R.string.guide_next),()->{dialog.dismiss();lesson(step+1,basic);}));a.add(outer,controls);
  dialog.setContentView(outer);dialog.setOnDismissListener(d->{web.onPause();web.stopLoading();web.loadUrl("about:blank");outer.removeView(web);web.destroy();});dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);dialog.getWindow().setLayout(-1,-1);dialog.getWindow().setStatusBarColor(a.TOP);dialog.getWindow().setNavigationBarColor(a.TOP);}
  try{web.loadDataWithBaseURL(null,document(topic),"text/html","UTF-8",null);}catch(Exception e){web.loadDataWithBaseURL(null,"<html><body>"+android.text.TextUtils.htmlEncode(tr(R.string.cover_error))+"</body></html>","text/html","UTF-8",null);}
 }
}
