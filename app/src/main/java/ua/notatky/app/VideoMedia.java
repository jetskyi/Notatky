package ua.notatky.app;
import android.graphics.Bitmap;
import android.media.MediaDataSource;
import android.media.MediaMetadataRetriever;
import java.io.IOException;
final class VideoMedia {
 static final class Bytes extends MediaDataSource {
  private byte[] data;
  Bytes(byte[] data){this.data=data;}
  public synchronized int readAt(long pos,byte[] buffer,int offset,int size)throws IOException{if(data==null)throw new IOException("closed");if(size==0)return 0;if(pos<0||pos>=data.length)return -1;int n=Math.min(size,data.length-(int)pos);System.arraycopy(data,(int)pos,buffer,offset,n);return n;}
  public synchronized long getSize(){return data==null?0:data.length;}
  public synchronized void close(){data=null;}
 }
 static final class TooLong extends IOException {}
 static int duration(byte[] data)throws IOException{MediaMetadataRetriever r=new MediaMetadataRetriever();Bytes source=new Bytes(data);try{r.setDataSource(source);if(!"yes".equalsIgnoreCase(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)))throw new IOException("not video");int ms=Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));if(ms<=0||ms>VideoRules.MAX_SOURCE)throw new TooLong();return ms;}catch(RuntimeException e){throw new IOException(e);}finally{try{r.release();}catch(Exception ignored){}source.close();}}
 static Bitmap preview(byte[] data,int max)throws IOException{return preview(data,max,0);}
 static Bitmap preview(byte[] data,int max,int start)throws IOException{
  MediaMetadataRetriever r=new MediaMetadataRetriever();Bytes source=new Bytes(data);
  try{r.setDataSource(source);String duration=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);long ms=duration==null?0:Long.parseLong(duration);if(ms<=0||ms>VideoRules.MAX_SOURCE)throw new TooLong();
   if(!"yes".equalsIgnoreCase(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)))throw new IOException("not video");
   int w=Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)),h=Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
   float scale=Math.min(1f,(float)max/Math.max(w,h));Bitmap b;
   if(android.os.Build.VERSION.SDK_INT>=27)b=r.getScaledFrameAtTime(start*1000L,MediaMetadataRetriever.OPTION_CLOSEST,Math.max(1,Math.round(w*scale)),Math.max(1,Math.round(h*scale)));
   else {b=r.getFrameAtTime(start*1000L,MediaMetadataRetriever.OPTION_CLOSEST);if(b!=null&&Math.max(b.getWidth(),b.getHeight())>max){float s=(float)max/Math.max(b.getWidth(),b.getHeight());b=Bitmap.createScaledBitmap(b,Math.max(1,Math.round(b.getWidth()*s)),Math.max(1,Math.round(b.getHeight()*s)),true);}}
   if(b==null)throw new IOException("no frame");return b;
  }catch(RuntimeException e){throw new IOException(e);}finally{try{r.release();}catch(Exception ignored){}source.close();}
 }
}
