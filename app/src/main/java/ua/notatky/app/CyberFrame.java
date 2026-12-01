package ua.notatky.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;

/** Pixel HUD trim. Drawn with integer rectangles, no per-frame bitmap or blur. */
final class CyberFrame extends GradientDrawable {
 private final int surface,accent,secondary,unit;
 private final Paint p=new Paint();
 private final boolean overlay;
 CyberFrame(int surface,int accent,int secondary,int unit,boolean overlay){
  this.surface=surface;this.accent=accent;this.secondary=secondary;this.unit=Math.max(1,unit);this.overlay=overlay;
  setColor(overlay?Color.TRANSPARENT:surface);setCornerRadius(0);p.setAntiAlias(false);
 }
 private void block(Canvas c,int color,int l,int t,int r,int b){if(r<=l||b<=t)return;p.setColor(color);p.setAlpha(getAlpha());c.drawRect(l,t,r,b,p);}
 private static int mix(int a,int b,int percent){int v=0xff000000;for(int s:new int[]{0,8,16})v|=(((a>>>s&255)*(100-percent)+(b>>>s&255)*percent+50)/100)<<s;return v;}
 @Override public void draw(Canvas c){
  super.draw(c);Rect b=getBounds();int x=b.left,y=b.top,r=b.right,z=b.bottom,u=unit;
  if(b.width()<34*u||b.height()<28*u||getAlpha()==0)return;
  // The accent and secondary trim follow the user's colour overrides.
  int a=AppearanceStyle.contrast(accent,surface)>=2?accent:AppearanceStyle.readable(surface);
  int m=AppearanceStyle.contrast(secondary,surface)>=2?secondary:AppearanceStyle.readable(surface);
  int low=mix(surface,a,33),low2=mix(surface,m,25);
  block(c,low,x+3*u,y,r-3*u,y+u);block(c,low,x,y+3*u,x+u,z-3*u);
  block(c,low2,x+3*u,z-u,r-3*u,z);block(c,low2,r-u,y+3*u,r,z-3*u);
  // Stepped corners and two-pixel terminals, all inside the original control bounds.
  block(c,a,x+2*u,y,x+12*u,y+2*u);block(c,a,x,y+2*u,x+2*u,y+10*u);block(c,a,x+2*u,y+2*u,x+4*u,y+4*u);
  block(c,m,r-12*u,z-2*u,r-2*u,z);block(c,m,r-2*u,z-10*u,r,z-2*u);block(c,m,r-4*u,z-4*u,r-2*u,z-2*u);
  block(c,m,r-8*u,y+2*u,r-3*u,y+3*u);block(c,a,x+3*u,z-3*u,x+8*u,z-2*u);
  if(b.width()>=100*u){block(c,low,x+15*u,y+2*u,x+26*u,y+3*u);block(c,a,x+28*u,y+2*u,x+30*u,y+3*u);block(c,low2,r-28*u,z-3*u,r-16*u,z-2*u);}
 }
}
