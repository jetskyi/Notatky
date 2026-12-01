package ua.notatky.app;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.Locale;

/** Range editor for a URI (large source) or an existing short local cover. */
final class ClipPicker {
 interface Result {void accept(int start,int end);}
 final MainActivity a;ClipPicker(MainActivity a){this.a=a;}
 void show(byte[] data,int duration,int start,int end,Result result){show(new VideoCoverView(a,0,0,50,50,data,true),null,data,duration,start,end,result);}
 void show(Uri uri,int duration,int start,int end,Result result){show(new VideoCoverView(a,uri),uri,null,duration,start,end,result);}
 private void show(VideoCoverView preview,Uri uri,byte[] data,int duration,int start,int end,Result result){
  int[] initial=VideoRules.clip(duration,start,end);int minimum=Math.min(250,duration);
  LinearLayout panel=a.column();panel.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));panel.setFocusableInTouchMode(true);
  if(a.tour!=null&&a.tour.at(TourFlow.MEDIA,a.active))a.tour.dialogHint(panel,R.string.guide_anim_3_2);
  preview.range(initial[0],initial[1]);panel.addView(preview,new LinearLayout.LayoutParams(-1,a.dp(160)));TextView mute=a.text(a.tr(R.string.clip_muted),12,a.MUT);mute.setGravity(Gravity.CENTER);a.add(panel,mute);
  Timeline timeline=new Timeline(a,duration);panel.addView(timeline,new LinearLayout.LayoutParams(-1,a.dp(48)));timeline.load(uri,data);
  TextView info=a.text("",14,a.INK);a.add(panel,info);
  EditText startField=field(),endField=field();SeekBar first=slider(),last=slider();
  first.setMax(duration-minimum);
  addField(panel,R.string.clip_start,startField,first);addField(panel,R.string.clip_end,endField,last);
  Handler handler=new Handler(Looper.getMainLooper());boolean[] syncing={false};int[][] selection={initial};
  Runnable play=()->{preview.range(selection[0][0],selection[0][1]);preview.setVisibility(View.VISIBLE);};
  Runnable schedule=()->{handler.removeCallbacks(play);handler.postDelayed(play,300);};
  Runnable update=()->{int s=selection[0][0],e=selection[0][1];syncing[0]=true;
   first.setProgress(s);last.setMax(VideoRules.maximumEnd(duration,s)-s-minimum);last.setProgress(e-s-minimum);
   startField.setText(fmt(s));endField.setText(fmt(e));startField.setError(null);endField.setError(null);
   syncing[0]=false;timeline.range(s,e);info.setText(fmt(s)+" – "+fmt(e)+" / "+fmt(duration)+" s  ·  "+a.tr(R.string.clip_length)+": "+fmt(e-s)+" s");};
  java.util.function.IntConsumer moveStart=pos->{selection[0]=VideoRules.moveStart(duration,selection[0],pos);update.run();schedule.run();};
  java.util.function.IntConsumer moveEnd=pos->{selection[0]=VideoRules.clip(duration,selection[0][0],pos);update.run();schedule.run();};
  java.util.function.BiFunction<EditText,Boolean,Boolean> apply=(f,isStart)->{if(syncing[0])return true;try{int n=VideoRules.parseSeconds(f.getText().toString());int s=selection[0][0];int min=isStart?0:s+minimum,max=isStart?duration-minimum:VideoRules.maximumEnd(duration,s);if(n<min||n>max)throw new IllegalArgumentException();if(isStart){if(n!=s)moveStart.accept(n);else f.setError(null);}else{if(n!=selection[0][1])moveEnd.accept(n);else f.setError(null);}return true;}catch(Exception e){f.setError(a.tr(R.string.clip_invalid));return false;}};
  for(EditText f:new EditText[]{startField,endField}){boolean isStart=f==startField;f.setOnFocusChangeListener((v,focus)->{if(!focus&&!syncing[0])apply.apply(f,isStart);});f.setOnEditorActionListener((v,action,event)->{if(apply.apply(f,isStart)){panel.requestFocus();hideKeyboard(panel);schedule.run();}return true;});}
  SeekBar.OnSeekBarChangeListener listener=new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int progress,boolean user){if(!user||syncing[0])return;if(bar==first)moveStart.accept(progress);else moveEnd.accept(selection[0][0]+minimum+progress);}public void onStartTrackingTouch(SeekBar bar){panel.requestFocus();hideKeyboard(panel);handler.removeCallbacks(play);}public void onStopTrackingTouch(SeekBar bar){handler.removeCallbacks(play);play.run();}};
  first.setOnSeekBarChangeListener(listener);last.setOnSeekBarChangeListener(listener);
  timeline.select=pos->{panel.requestFocus();moveStart.accept(pos);};
  update.run();a.add(panel,a.button(a.tr(R.string.clip_max),()->{panel.requestFocus();moveEnd.accept(VideoRules.maximumEnd(duration,selection[0][0]));}));a.add(panel,a.text(a.tr(R.string.clip_hint),12,a.MUT));
  ScrollView scroll=new ScrollView(a);scroll.addView(panel);AlertDialog dialog=new AlertDialog.Builder(a).setTitle(a.tr(R.string.clip_title)).setView(scroll).setNegativeButton(a.tr(R.string.s002),null).setPositiveButton(a.tr(R.string.guide_next),null).create();dialog.setOnDismissListener(d->{handler.removeCallbacks(play);preview.invalidateMedia();timeline.dispose();});dialog.show();dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);panel.requestFocus();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{if(!apply.apply(startField,true)||!apply.apply(endField,false))return;int s=selection[0][0],e=selection[0][1];dialog.dismiss();result.accept(s,e);});
 }
 private void hideKeyboard(View v){android.view.inputmethod.InputMethodManager keyboard=(android.view.inputmethod.InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);if(keyboard!=null)keyboard.hideSoftInputFromWindow(v.getWindowToken(),0);}
 private String fmt(int ms){return String.format(Locale.US,ms%10==0?"%.2f":"%.3f",ms/1000.);}
 private EditText field(){EditText f=new EditText(a);f.setSingleLine(true);f.setTextSize(15);f.setTextColor(a.INK);f.setGravity(Gravity.END);f.setSelectAllOnFocus(true);f.setInputType(android.text.InputType.TYPE_CLASS_NUMBER|android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);f.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));f.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);return f;}
 private SeekBar slider(){SeekBar s=new SeekBar(a);s.setProgressTintList(ColorStateList.valueOf(a.ACC));s.setThumbTintList(ColorStateList.valueOf(a.ACC));return s;}
 private void addField(LinearLayout panel,int label,EditText f,SeekBar bar){LinearLayout r=a.row();a.flex(r,a.text(a.tr(label),14,a.MUT));r.addView(f,new LinearLayout.LayoutParams(a.dp(100),-2));a.add(panel,r);a.add(panel,bar);}
 static final class Timeline extends View {
  final MainActivity a;final int duration;final Paint p=new Paint(3);int start,end;volatile boolean disposed;Bitmap[] frames=new Bitmap[12];java.util.function.IntConsumer select;
  Timeline(MainActivity a,int d){super(a);this.a=a;duration=d;setContentDescription(a.tr(R.string.clip_start));}
  void range(int s,int e){start=s;end=e;invalidate();}
  void load(Uri uri,byte[] data){new Thread(()->{android.media.MediaMetadataRetriever r=new android.media.MediaMetadataRetriever();try{if(uri!=null)r.setDataSource(a,uri);else r.setDataSource(new VideoMedia.Bytes(data));for(int i=0;i<frames.length&&!disposed;i++){long t=(long)duration*1000*i/frames.length;Bitmap b;if(Build.VERSION.SDK_INT>=27)b=r.getScaledFrameAtTime(t,android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC,96,72);else {b=r.getFrameAtTime(t,android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC);if(b!=null){Bitmap small=Bitmap.createScaledBitmap(b,96,72,true);if(small!=b)b.recycle();b=small;}}final int index=i;final Bitmap frame=b;a.runOnUiThread(()->{if(!disposed){frames[index]=frame;invalidate();}else if(frame!=null)frame.recycle();});}}catch(Exception ignored){}finally{try{r.release();}catch(Exception ignored){}}}).start();}
  void dispose(){disposed=true;for(int i=0;i<frames.length;i++){if(frames[i]!=null)frames[i].recycle();frames[i]=null;}}
  protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),bottom=h-a.dp(13);for(int i=0;i<frames.length;i++){float l=w*i/frames.length,r=w*(i+1)/frames.length-a.dp(1);RectF rect=new RectF(l,0,r,bottom);p.setColor(a.SECTION);c.drawRect(rect,p);Bitmap b=frames[i];if(b!=null)c.drawBitmap(b,null,rect,p);}float l=w*start/duration,r=w*end/duration;p.setColor(0x66000000);c.drawRect(0,0,l,bottom,p);c.drawRect(r,0,w,bottom,p);p.setColor(a.ACC);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(a.dp(2));c.drawRoundRect(l+1,1,Math.max(l+2,r-1),bottom-1,a.dp(3),a.dp(3),p);p.setStyle(Paint.Style.FILL);p.setColor(a.MUT);p.setTextSize(a.dp(10));c.drawText("0.00",0,h-2,p);String t=String.format(Locale.US,"%.2f s",duration/1000.);c.drawText(t,w-p.measureText(t),h-2,p);}
  public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){getParent().requestDisallowInterceptTouchEvent(true);return true;}if(e.getAction()==MotionEvent.ACTION_MOVE||e.getAction()==MotionEvent.ACTION_UP){if(select!=null)select.accept((int)Math.max(0,Math.min(duration,(double)e.getX()/Math.max(1,getWidth())*duration)));if(e.getAction()==MotionEvent.ACTION_UP){getParent().requestDisallowInterceptTouchEvent(false);performClick();}return true;}return e.getAction()==MotionEvent.ACTION_CANCEL;}
  public boolean performClick(){super.performClick();return true;}
 }
}
