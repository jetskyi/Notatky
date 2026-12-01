package ua.notatky.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/** Inexact background cleanup; foreground resume and boot also perform catch-up. */
public final class TrashReceiver extends BroadcastReceiver {
 private static PendingIntent alarm(Context c){return PendingIntent.getBroadcast(c,0,new Intent(c,TrashReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static synchronized void schedule(Context c,Store store){
  AlarmManager am=c.getSystemService(AlarmManager.class);if(am==null)return;
  PendingIntent p=alarm(c);long next=store.nextTrashExpiry();
  if(next==0)am.cancel(p);else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,Math.max(next,System.currentTimeMillis()+1000),p);
 }
 @Override public void onReceive(Context c,Intent intent){run(c,goAsync());}
 static void run(Context context,PendingResult result){Context c=context.getApplicationContext();new Thread(()->{
  try(Store store=new Store(c)){store.purgeTrash(null,true,System.currentTimeMillis());schedule(c,store);}catch(Exception e){Log.w("NotatkyTrash","Trash cleanup failed",e);}finally{result.finish();}
 },"notatky-trash").start();}
}
