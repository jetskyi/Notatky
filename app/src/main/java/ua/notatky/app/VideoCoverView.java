package ua.notatky.app;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.view.*;
import java.util.concurrent.Future;
/** Muted looping video, with no decoder retained for offscreen cards. */
final class VideoCoverView extends TextureView implements TextureView.SurfaceTextureListener {
 final MainActivity a;final long noteId;int zoom,x,y;final boolean full;private final byte[] supplied;private android.net.Uri suppliedUri;private boolean draft;private int fullX=50,fullY=50;private boolean fullFit=true;
 private final Rect rect=new Rect(),listRect=new Rect();private final GifPolicy.Request requests=new GifPolicy.Request();
 private final ViewTreeObserver.OnPreDrawListener watcher=()->{syncPlayback();return true;};private ViewTreeObserver observer;
 private MediaPlayer player;private VideoMedia.Bytes source;private Surface surface;private Future<?> pending;private boolean invalid,failed;private int videoW,videoH;private int clipStart,clipEnd,rangeStart,rangeEnd;private boolean seeking;private final android.os.Handler loop=new android.os.Handler(android.os.Looper.getMainLooper());private final Runnable tick=new Runnable(){public void run(){MediaPlayer p=player;if(p==null||seeking)return;try{if(p.getCurrentPosition()>=rangeEnd){seekStart(p);return;}loop.postDelayed(this,Math.max(15,Math.min(50,rangeEnd-p.getCurrentPosition())));}catch(Exception e){stopPlayback();}}};
 void range(int start,int end){clipStart=start;clipEnd=end;stopPlayback();failed=false;syncPlayback();}
 private void seekStart(MediaPlayer p){if(p!=player||seeking)return;seeking=true;loop.removeCallbacks(tick);if(p.isPlaying())p.pause();p.seekTo(rangeStart,MediaPlayer.SEEK_CLOSEST);}

 VideoCoverView(MainActivity a,long id,int z,int x,int y){this(a,id,z,x,y,null,false);}
 VideoCoverView(MainActivity a,long id,int z,int x,int y,byte[] data,boolean full){super(a);this.a=a;noteId=id;zoom=z;this.x=x;this.y=y;this.full=full;supplied=data;setOpaque(false);setAlpha(0.01f);setSurfaceTextureListener(this);}
 VideoCoverView(MainActivity a,android.net.Uri uri){this(a,0,0,50,50,null,true);suppliedUri=uri;}
 void fullPosition(boolean fit,int x,int y){fullFit=fit;fullX=x;fullY=y;transform();}
 void draftCrop(int z,int x,int y){draft=true;zoom=z;this.x=x;this.y=y;transform();}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();register();}
 @Override protected void onDetachedFromWindow(){unregister();super.onDetachedFromWindow();}
 @Override public void onStartTemporaryDetach(){unregister();super.onStartTemporaryDetach();}
 @Override public void onFinishTemporaryDetach(){super.onFinishTemporaryDetach();if(isAttachedToWindow())register();}
 private void register(){if(observer!=null)return;a.videoViews.add(this);observer=getViewTreeObserver();observer.addOnPreDrawListener(watcher);syncPlayback();}
 private void unregister(){if(observer!=null&&observer.isAlive())observer.removeOnPreDrawListener(watcher);observer=null;a.videoViews.remove(this);stopPlayback();}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(a!=null)syncPlayback();}
 @Override public void onVisibilityAggregated(boolean v){super.onVisibilityAggregated(v);if(a!=null)syncPlayback();}
 private boolean visible(){if(invalid||observer==null||!isAvailable()||!a.resumed||a.isDestroyed()||!hasWindowFocus()||!isShown()||getWindowVisibility()!=VISIBLE||!getGlobalVisibleRect(rect))return false;if(full||draft)return true;if(!a.gifCanPlay()||a.homeScroll==null)return false;ViewParent p=getParent();while(p!=null&&p!=a.homeScroll)p=p.getParent();return p==a.homeScroll&&a.homeScroll.getGlobalVisibleRect(listRect)&&rect.intersect(listRect);}
 void invalidateMedia(){invalid=true;stopPlayback();}
 void syncPlayback(){if(!visible()){stopPlayback();failed=false;return;}if(player!=null||pending!=null||failed)return;long token=requests.begin();if(supplied!=null||suppliedUri!=null){prepare(token,supplied);return;}try{pending=a.gifWorker.submit(()->{byte[] data=null;int start=0,end=0;try{if(!Thread.currentThread().isInterrupted()){data=a.db.originalCover(noteId);try(android.database.Cursor c=a.db.one("notes",noteId)){if(c.moveToFirst()){start=(int)Store.n(c,"clipStart");end=(int)Store.n(c,"clipEnd");}}}}catch(Exception ignored){}final byte[] result=data;final int s=start,e=end;a.runOnUiThread(()->{if(requests.valid(token)){clipStart=s;clipEnd=e;prepare(token,result);}});});}catch(Exception ignored){failed=true;}}
 private void prepare(long token,byte[] data){if(!requests.valid(token))return;pending=null;if(!visible())return;if(data==null&&suppliedUri==null){failed=true;return;}try{if(data!=null)source=new VideoMedia.Bytes(data);surface=new Surface(getSurfaceTexture());MediaPlayer p=new MediaPlayer();player=p;if(suppliedUri!=null)p.setDataSource(a,suppliedUri);else p.setDataSource(source);p.setSurface(surface);p.setLooping(false);p.setVolume(0,0);p.setOnVideoSizeChangedListener((m,w,h)->{if(m==player){videoW=w;videoH=h;transform();}});p.setOnPreparedListener(m->{if(m!=player)return;if(!visible()){stopPlayback();return;}if(m.getDuration()<=0||m.getDuration()>VideoRules.MAX_SOURCE){failed=true;stopPlayback();return;}int[] r=VideoRules.clip(m.getDuration(),clipStart,clipEnd);rangeStart=r[0];rangeEnd=r[1];videoW=m.getVideoWidth();videoH=m.getVideoHeight();transform();if(rangeStart==0){m.start();loop.post(tick);}else seekStart(m);});p.setOnSeekCompleteListener(m->{if(m==player&&seeking){seeking=false;if(!visible()){stopPlayback();return;}m.start();loop.post(tick);}});p.setOnCompletionListener(m->{if(m==player)seekStart(m);});p.setOnInfoListener((m,what,extra)->{if(m==player&&what==MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START)setAlpha(1f);return false;});p.setOnErrorListener((m,what,extra)->{if(m==player){failed=true;stopPlayback();}return true;});p.prepareAsync();}catch(Exception e){failed=true;stopPlayback();}}
 private void transform(){int w=getWidth(),h=getHeight();if(w<1||h<1||videoW<1||videoH<1)return;Matrix m=new Matrix();if(full&&!draft){float scale=fullFit?Math.min((float)w/videoW,(float)h/videoH):Math.max((float)w/videoW,(float)h/videoH);float sw=videoW*scale,sh=videoH*scale;m.setScale(sw/w,sh/h);m.postTranslate((w-sw)*fullX/100f,(h-sh)*fullY/100f);}else{double[] r=VideoRules.region(videoW,videoH,w,h,zoom,x,y);m.setScale((float)(1/r[2]),(float)(1/r[3]));m.postTranslate((float)(-r[0]*w/r[2]),(float)(-r[1]*h/r[3]));}setTransform(m);}
 private void stopPlayback(){loop.removeCallbacks(tick);seeking=false;if(pending!=null){requests.cancel();pending.cancel(true);pending=null;a.gifWorker.purge();}if(player!=null){player.release();player=null;}if(surface!=null){surface.release();surface=null;}if(source!=null){source.close();source=null;}if(getAlpha()!=0.01f)setAlpha(0.01f);}
 public void onSurfaceTextureAvailable(SurfaceTexture t,int w,int h){syncPlayback();}
 public void onSurfaceTextureSizeChanged(SurfaceTexture t,int w,int h){transform();syncPlayback();}
 public boolean onSurfaceTextureDestroyed(SurfaceTexture t){stopPlayback();return true;}
 public void onSurfaceTextureUpdated(SurfaceTexture t){}
}
