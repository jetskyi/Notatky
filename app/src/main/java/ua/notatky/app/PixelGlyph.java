package ua.notatky.app;

import android.graphics.*;

/** Reuse a tiny transparent bitmap per icon; nearest-neighbour scaling preserves visible pixels. */
final class PixelGlyph {
 private Bitmap bitmap;
 private Canvas canvas;
 private final Paint outputPaint=new Paint();
 private final RectF target=new RectF();
 Canvas begin(){
  if(bitmap==null){bitmap=Bitmap.createBitmap(24,24,Bitmap.Config.ARGB_8888);canvas=new Canvas(bitmap);outputPaint.setFilterBitmap(false);outputPaint.setAntiAlias(false);}
  bitmap.eraseColor(Color.TRANSPARENT);canvas.save();return canvas;
 }
 /** Draw integer-grid masks with primary palette colour and a small secondary accent. */
 static boolean draw(Canvas c,String kind,int primary,int secondary){
  CyberIconShape shape=CyberIconShape.create(kind);if(shape==null)return false;
  Paint p=new Paint();p.setAntiAlias(false);p.setStyle(Paint.Style.FILL);
  for(int y=0;y<24;y++)for(int x=0;x<24;x++){
   int role=shape.pixels[y*24+x];if(role==0)continue;
   p.setColor(role==2?secondary:primary);p.setAlpha(role==3?36:255);c.drawRect(x,y,x+1,y+1,p);
  }return true;
 }
 static void folder(Canvas c,int color){draw(c,"folder",color,color);}
 void end(Canvas output,int w,int h,float size){
  canvas.restore();if(size<=0)return;float left=(w-size)/2f,top=(h-size)/2f;target.set(left,top,left+size,top+size);output.drawBitmap(bitmap,null,target,outputPaint);
 }
}
