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
 /** A stepped, two-layer folder silhouette. The outline follows the chosen folder colour. */
 static void folder(Canvas c,int color){
  Paint p=new Paint();p.setAntiAlias(false);p.setStyle(Paint.Style.FILL);p.setColor(color);
  // Recessed back plate, visible above the front flap.
  p.setAlpha(70);c.drawRect(3,5,9,10,p);c.drawRect(9,7,20,10,p);
  p.setAlpha(185);c.drawRect(3,4,9,5,p);c.drawRect(9,5,11,6,p);c.drawRect(11,6,20,7,p);c.drawRect(20,7,21,10,p);c.drawRect(2,5,3,12,p);
  // Front: open negative space with crisp one- and two-pixel edges.
  p.setAlpha(32);c.drawRect(4,10,20,19,p);
  p.setAlpha(255);c.drawRect(4,9,20,10,p);c.drawRect(3,10,4,19,p);c.drawRect(20,10,21,19,p);c.drawRect(4,19,20,20,p);
  c.drawRect(4,10,5,11,p);c.drawRect(19,18,20,19,p);
  // Small HUD markings without a solid, bulky fill.
  p.setAlpha(160);c.drawRect(6,12,12,13,p);c.drawRect(6,15,8,16,p);c.drawRect(9,15,11,16,p);c.drawRect(16,16,19,17,p);
  p.setAlpha(255);c.drawRect(16,14,19,15,p);
 }
 void end(Canvas output,int w,int h,float size){
  canvas.restore();if(size<=0)return;float left=(w-size)/2f,top=(h-size)/2f;target.set(left,top,left+size,top+size);output.drawBitmap(bitmap,null,target,outputPaint);
 }
}
