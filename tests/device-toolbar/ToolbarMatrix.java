package ua.notatky.app;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;

/** Instrumentation for a separate, synthetic-data-only ua.notatky.toolbarcheck build. */
public class ToolbarMatrix extends Instrumentation {
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
 byte[] asset(String name)throws Exception{try(InputStream in=getTargetContext().getAssets().open(name);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return out.toByteArray();}}
 void buttons(AccessibilityNodeInfo node,List<AccessibilityNodeInfo> result){if(node==null)return;if("android.widget.Button".contentEquals(node.getClassName()))result.add(node);for(int i=0;i<node.getChildCount();i++)buttons(node.getChild(i),result);}
 @Override public void onStart(){Bundle result=new Bundle();MainActivity a=null;int passed=0;try{
  Context c=getTargetContext();check(c.getPackageName().equals("ua.notatky.toolbarcheck"),"Test package only");
  File output=new File(c.getExternalFilesDir(null),"toolbar-matrix");output.mkdirs();
  android.accessibilityservice.AccessibilityServiceInfo info=getUiAutomation().getServiceInfo();info.flags|=android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS|android.accessibilityservice.AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS;getUiAutomation().setServiceInfo(info);
  Bitmap image=Bitmap.createBitmap(640,480,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(image);canvas.drawColor(0xff87a9b5);Paint p=new Paint();p.setColor(0xffe6ce9c);canvas.drawCircle(320,240,130,p);ByteArrayOutputStream bytes=new ByteArrayOutputStream();image.compress(Bitmap.CompressFormat.PNG,100,bytes);byte[] photo=bytes.toByteArray(),gif=asset("guide/cat.gif"),video=asset("guide/example.mp4");
  for(String language:new String[]{"uk","ru","en","de"})for(String theme:new String[]{"light","dark"}){
   c.getSharedPreferences("preferences",0).edit().putString("language",language).putString("theme",theme).putString("live_tour_v1","done").commit();
   a=(MainActivity)startActivitySync(new Intent(c,MainActivity.class).setAction(Intent.ACTION_MAIN).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));final MainActivity activity=a;
   waitForIdleSync();check(a.getResources().getConfiguration().getLocales().get(0).getLanguage().equals(language),"Wrong locale");check(a.dark==theme.equals("dark"),"Wrong theme");
   long id=a.db.create("Synthetic toolbar test");
   // Native measurement at a compact width, including line wrapping and callback wiring.
   runOnMainSync(()->{try{
    Method m=Covers.class.getDeclaredMethod("coverControls",Runnable.class,Runnable.class,Runnable.class);m.setAccessible(true);int[] calls={0,0,0};
    LinearLayout bar=(LinearLayout)m.invoke(new Covers(activity),(Runnable)()->calls[0]++,(Runnable)()->calls[1]++,(Runnable)()->calls[2]++);
    bar.measure(View.MeasureSpec.makeMeasureSpec(activity.dp(320),View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));bar.layout(0,0,bar.getMeasuredWidth(),bar.getMeasuredHeight());
    int width=bar.getChildAt(0).getWidth();for(int i=0;i<3;i++){Button b=(Button)bar.getChildAt(i);check(Math.abs(b.getWidth()-width)<=1,"Unequal compact widths");check(b.getHeight()>=activity.dp(48),"Small touch target");check(b.getLayout()!=null,"No text layout");check(b.getLayout().getHeight()<=b.getHeight()-b.getCompoundPaddingTop()-b.getCompoundPaddingBottom(),"Clipped compact text");for(int line=0;line<b.getLayout().getLineCount();line++)check(b.getLayout().getEllipsisCount(line)==0,"Ellipsized text");b.performClick();check(calls[i]==1,"Wrong callback");}
   }catch(Exception e){throw new RuntimeException(e);}});
   for(int kind=0;kind<3;kind++){
    final int media=kind;runOnMainSync(()->{Covers covers=new Covers(activity);if(media==2)covers.showVideo(id,video);else covers.show(id,media==0?photo:gif);});
    waitForIdleSync();Thread.sleep(700);
    List<AccessibilityNodeInfo> nodes=new ArrayList<>();buttons(getUiAutomation().getRootInActiveWindow(),nodes);
    if(nodes.size()!=3){Bitmap failure=getUiAutomation().takeScreenshot();if(failure!=null)try(FileOutputStream file=new FileOutputStream(new File(output,"failure.png"))){failure.compress(Bitmap.CompressFormat.PNG,100,file);}throw new AssertionError("Expected three viewer buttons, got "+nodes.size()+" root="+getUiAutomation().getRootInActiveWindow());}
    int[] strings={R.string.s018,R.string.cover_replace,R.string.cover_edit};Rect first=new Rect();nodes.get(0).getBoundsInScreen(first);int bottom=first.bottom;
    for(int i=0;i<3;i++){check(activity.tr(strings[i]).contentEquals(nodes.get(i).getText()),"Wrong translated label");Rect bounds=new Rect();nodes.get(i).getBoundsInScreen(bounds);check(Math.abs(bounds.width()-first.width())<=1,"Unequal viewer widths");check(bounds.top==first.top&&bounds.bottom==first.bottom,"Unequal viewer heights");check(nodes.get(i).isVisibleToUser()&&nodes.get(i).isClickable(),"Hidden/disabled control");bottom=Math.max(bottom,bounds.bottom);}
    Bitmap shot=getUiAutomation().takeScreenshot();check(shot!=null,"No screenshot");Bitmap toolbar=Bitmap.createBitmap(shot,0,Math.max(0,first.top-activity.dp(10)),shot.getWidth(),Math.min(shot.getHeight(),bottom+activity.dp(10))-Math.max(0,first.top-activity.dp(10)));
    try(FileOutputStream file=new FileOutputStream(new File(output,language+"-"+theme+"-"+kind+".png"))){toolbar.compress(Bitmap.CompressFormat.PNG,100,file);}toolbar.recycle();shot.recycle();
    check(nodes.get(0).performAction(AccessibilityNodeInfo.ACTION_CLICK),"Done click failed");waitForIdleSync();passed++;Bundle progress=new Bundle();progress.putString("case",language+" "+theme+" media="+kind+" PASS");sendStatus(0,progress);
   }
   runOnMainSync(activity::finish);waitForIdleSync();a=null;
  }
  result.putString("status","PASS "+passed+" native viewer cases + 8 compact-width/callback checks");finish(-1,result);
 }catch(Throwable e){if(a!=null){MainActivity activity=a;runOnMainSync(activity::finish);}result.putString("status","FAIL after "+passed+": "+e);finish(1,result);}}
}
