package ua.notatky.app;
import android.app.ProgressDialog;
import android.net.Uri;
import android.media.MediaMetadataRetriever;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.effect.Presentation;
import androidx.media3.transformer.*;
import java.io.*;
import java.util.Collections;

/** Export from the document URI; never load the source video into a byte array. */
@UnstableApi final class ClipExport {
 static final class Info {
  final int duration,height;
  Info(int d,int h){duration=d;height=h;}
 }
 static Info inspect(MainActivity a,Uri uri)throws IOException {
  MediaMetadataRetriever r=new MediaMetadataRetriever();try{r.setDataSource(a,uri);if(!"yes".equalsIgnoreCase(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)))return null;long duration=Long.parseLong(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION));if(duration<=0||duration>Integer.MAX_VALUE)throw new IOException("duration");int w=Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)),h=Integer.parseInt(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));String rotation=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION);if("90".equals(rotation)||"270".equals(rotation)){int tmp=w;w=h;h=tmp;}if(w<=0||h<=0)throw new IOException("size");int target=Math.max(2,((int)Math.min(h,h*960d/Math.max(w,h)))/2*2);return new Info((int)duration,target);}catch(RuntimeException e){throw new IOException(e);}finally{try{r.release();}catch(Exception ignored){}}
 }
 static void export(MainActivity a,Uri uri,Info info,int start,int end,java.util.function.Consumer<byte[]> success){
  int[] range=VideoRules.clip(info.duration,start,end);File dest;try{dest=File.createTempFile("notatky-cover-",".mp4",a.getCacheDir());if(!dest.delete())throw new IOException();}catch(IOException e){a.toast(a.tr(R.string.cover_error));return;}
  ProgressDialog progress=new ThemeUi.Progress(a);progress.setMessage(a.tr(R.string.clip_exporting));progress.setProgressStyle(ProgressDialog.STYLE_SPINNER);progress.setCancelable(true);
  boolean[] canceled={false};Transformer[] active={null};progress.setOnCancelListener(d->{canceled[0]=true;if(active[0]!=null)active[0].cancel();dest.delete();});
  try{MediaItem.Builder input=new MediaItem.Builder().setUri(uri);if(range[0]>0||range[1]<info.duration)input.setClippingConfiguration(new MediaItem.ClippingConfiguration.Builder().setStartPositionMs(range[0]).setEndPositionMs(range[1]).build());
   EditedMediaItem item=new EditedMediaItem.Builder(input.build()).setRemoveAudio(true).setEffects(new Effects(Collections.emptyList(),Collections.singletonList(Presentation.createForHeight(info.height)))).build();
   Transformer.Listener listener=new Transformer.Listener(){
    public void onCompleted(Composition composition,ExportResult result){if(canceled[0]){dest.delete();return;}new Thread(()->{try{byte[] bytes;try(InputStream in=new FileInputStream(dest)){bytes=Covers.bounded(in);}int duration=VideoMedia.duration(bytes);if(duration<=0||duration>VideoRules.MAX_CLIP+250)throw new IOException("clip duration");a.runOnUiThread(()->{if(!a.isDestroyed()){progress.dismiss();if(!canceled[0])success.accept(bytes);}});}catch(Exception e){a.runOnUiThread(()->{if(!a.isDestroyed()){progress.dismiss();if(!canceled[0])a.toast(a.tr(R.string.cover_error));}});}finally{dest.delete();}}).start();}
    public void onError(Composition composition,ExportResult result,ExportException error){dest.delete();if(!a.isDestroyed()){progress.dismiss();if(!canceled[0])a.toast(a.tr(R.string.cover_error));}}
   };
   active[0]=new Transformer.Builder(a).setVideoMimeType(MimeTypes.VIDEO_H264).setEncoderFactory(new DefaultEncoderFactory.Builder(a).setRequestedVideoEncoderSettings(new VideoEncoderSettings.Builder().setBitrate(2_000_000).build()).build()).addListener(listener).build();progress.show();active[0].start(item,dest.getAbsolutePath());
  }catch(Exception e){dest.delete();if(progress.isShowing())progress.dismiss();a.toast(a.tr(R.string.cover_error));}
 }
}
