package ua.notatky.app;

import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.view.*;
import android.widget.*;
import java.nio.ByteBuffer;
import java.util.concurrent.Future;

/** A bounded cover layer behind the note content, independent of scrolling and editing. */
final class NoteBackdrop extends FrameLayout {
 final MainActivity a;final long id;final NoteBackgrounds.Spec spec;
 private final MediaImage image;private final View scrim;
 private Future<?> pending;private Drawable animated;private VideoCoverView video;private boolean disposed;
 NoteBackdrop(MainActivity a,long id,NoteBackgrounds.Spec spec,int base,int opacity){super(a);this.a=a;this.id=id;this.spec=spec;setBackgroundColor(base);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);setClickable(false);image=new MediaImage(a);image.configure(spec);addView(image,new LayoutParams(-1,-1));scrim=new View(a);scrim.setBackgroundColor((base&0xffffff)|((255-opacity*255/100)<<24));addView(scrim,new LayoutParams(-1,-1));if(opacity>0)load();}
 record Media(Bitmap still,Drawable animated,boolean video,int start,int end){}
 static Media read(MainActivity a,long id,boolean animation,int blur,int max)throws Exception{
  boolean video;int start,end;try(android.database.Cursor c=a.db.getReadableDatabase().rawQuery("SELECT mediaKind,clipStart,clipEnd,length(photo)>0 AS hasCover FROM notes WHERE id=? AND deleted=0",new String[]{""+id})){if(!c.moveToFirst()||c.getInt(3)==0)return null;video="video".equals(c.getString(0));start=c.getInt(1);end=c.getInt(2);}
  byte[] data=a.db.originalCover(id);if(data==null||Thread.currentThread().isInterrupted())return null;
  Bitmap still=video?VideoMedia.preview(data,max,start):Covers.bitmap(data,max);if(still==null)return null;
  Drawable animated=null;if(!video&&animation&&Covers.gif(data)&&Build.VERSION.SDK_INT>=28&&blur==0){try{animated=decodeGif(data,max);}catch(Exception ignored){}}
  return new Media(still,animated,video,start,end);
 }
 @android.annotation.TargetApi(28) private static Drawable decodeGif(byte[] bytes,int max)throws Exception{
  Drawable d=ImageDecoder.decodeDrawable(ImageDecoder.createSource(ByteBuffer.wrap(bytes)),(decoder,info,src)->{int w=info.getSize().getWidth(),h=info.getSize().getHeight();float f=Math.min(1f,(float)max/Math.max(w,h));decoder.setTargetSize(Math.max(1,Math.round(w*f)),Math.max(1,Math.round(h*f)));});if(d instanceof AnimatedImageDrawable animation){animation.setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);return animation;}return null;
 }
 // Static blur works on all supported Android versions without a full-resolution pixel buffer.
 static Bitmap blur(Bitmap input,int strength){if(input==null||strength<=0)return input;int w=input.getWidth(),h=input.getHeight(),div=Math.max(2,strength*2);Bitmap tiny=Bitmap.createScaledBitmap(input,Math.max(1,w/div),Math.max(1,h/div),true);Bitmap out=Bitmap.createScaledBitmap(tiny,w,h,true);if(tiny!=input&&tiny!=out)tiny.recycle();return out;}
 private void load(){try{pending=a.coverWorker.submit(()->{try{Media m=read(a,id,spec.animate(),spec.blur(),960);if(m==null||Thread.currentThread().isInterrupted())return;Bitmap still=blur(m.still(),spec.blur());a.runOnUiThread(()->{if(disposed||a.isDestroyed()||!isAttachedToWindow())return;pending=null;image.setImageBitmap(still);animated=m.animated();if(animated!=null){image.setImageDrawable(animated);sync();}if(m.video()&&spec.animate()&&spec.blur()==0){video=new VideoCoverView(a,id,0,spec.x(),spec.y(),null,true);video.fullPosition(spec.fit(),spec.x(),spec.y());video.range(m.start(),m.end());addView(video,1,new LayoutParams(-1,-1));}});}catch(Exception ignored){/* no cover / broken cover leaves the normal note background */}});}catch(java.util.concurrent.RejectedExecutionException ignored){}}
 void sync(){if(a==null)return;if(animated instanceof Animatable play){boolean visible=!disposed&&a.resumed&&isAttachedToWindow()&&hasWindowFocus()&&isShown()&&getWindowVisibility()==VISIBLE;if(visible&&!play.isRunning())play.start();else if(!visible&&play.isRunning())play.stop();}if(video!=null)video.syncPlayback();}
 @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);sync();}
 @Override public void onVisibilityAggregated(boolean visible){super.onVisibilityAggregated(visible);sync();}
 @Override protected void onDetachedFromWindow(){disposed=true;if(pending!=null)pending.cancel(true);if(animated instanceof Animatable play)play.stop();if(video!=null)video.invalidateMedia();super.onDetachedFromWindow();}
 static final class MediaImage extends ImageView {
  private NoteBackgrounds.Spec spec=NoteBackgrounds.DEFAULT;
  MediaImage(MainActivity a){super(a);setScaleType(ScaleType.MATRIX);setClickable(false);}
  void configure(NoteBackgrounds.Spec value){spec=value;matrix();}
  @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){super.onSizeChanged(w,h,oldW,oldH);matrix();}
  @Override public void setImageDrawable(Drawable d){super.setImageDrawable(d);matrix();}
  @Override public void setImageBitmap(Bitmap b){super.setImageBitmap(b);matrix();}
  private void matrix(){Drawable d=getDrawable();if(spec==null||d==null||getWidth()<=0||getHeight()<=0||d.getIntrinsicWidth()<=0||d.getIntrinsicHeight()<=0)return;float w=getWidth(),h=getHeight(),dw=d.getIntrinsicWidth(),dh=d.getIntrinsicHeight();float factor=spec.fit()?Math.min(w/dw,h/dh):Math.max(w/dw,h/dh);Matrix m=new Matrix();m.setScale(factor,factor);m.postTranslate((w-dw*factor)*spec.x()/100f,(h-dh*factor)*spec.y()/100f);setImageMatrix(m);}
 }
}
