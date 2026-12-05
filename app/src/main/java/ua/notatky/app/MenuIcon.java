package ua.notatky.app;

import android.graphics.*;
import android.view.View;

/** Fixed-size, centered vector icons, independent of the installed text/emoji font. */
final class MenuIcon extends View {
 private final String kind; private final int color; private final float size; private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); private final boolean retro; private final PixelGlyph pixels=new PixelGlyph();
 MenuIcon(MainActivity a,String kind,int color,int dp){this(a,kind,color,dp,a.appearance.pixel());}
 MenuIcon(MainActivity a,String kind,int color,int dp,boolean pixel){super(a);this.kind=kind;this.color=color;retro=pixel;size=a.dp(a.iconSize(dp));setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }
 private void path(Canvas c,float... xy){Path t=new Path();t.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)t.lineTo(xy[i],xy[i+1]);c.drawPath(t,p);}
 private void line(Canvas c,float x,float y,float x2,float y2){c.drawLine(x,y,x2,y2,p);}
 private void box(Canvas c,float l,float t,float r,float b,float radius){c.drawRoundRect(l,t,r,b,radius,radius,p);}
 @Override protected void onDraw(Canvas output){super.onDraw(output);float s=Math.min(size,Math.min(getWidth(),getHeight()));if(retro){Canvas pc=pixels.begin();boolean drawn=PixelGlyph.draw(pc,kind,color,ThemePalette.generate(color,((MainActivity)getContext()).dark,true)[AppearanceStyle.FOLDER]);if(drawn){pixels.end(output,getWidth(),getHeight(),s);return;}pc.restore();}Canvas c=retro?pixels.begin():output;c.save();if(!retro){c.translate((getWidth()-s)/2f,(getHeight()-s)/2f);c.scale(s/24,s/24);}p.setAntiAlias(!retro);p.setColor(color);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
 switch(kind){
 case "home":path(c,3,11,12,3,21,11,21,21,3,21,3,11);path(c,9,21,9,15,15,15,15,21);break;
 case "folder":{if(retro){PixelGlyph.folder(c,color);break;}Path f=new Path();f.moveTo(3,5);f.lineTo(9,5);f.lineTo(12,8);f.lineTo(20,8);f.quadTo(22,8,22,10);f.lineTo(22,19);f.quadTo(22,21,20,21);f.lineTo(4,21);f.quadTo(2,21,2,19);f.lineTo(2,7);f.quadTo(2,5,3,5);f.close();c.drawPath(f,p);break;}
 case "calendar":box(c,3,5,21,21,2);line(c,3,10,21,10);line(c,8,3,8,7);line(c,16,3,16,7);for(int y=14;y<=18;y+=4)for(int x=8;x<=16;x+=4)c.drawPoint(x,y,p);break;
 case "star":{Path f=new Path();for(int i=0;i<10;i++){double angle=-Math.PI/2+i*Math.PI/5;float r=i%2==0?10:4.5f,x=12+(float)Math.cos(angle)*r,y=12+(float)Math.sin(angle)*r;if(i==0)f.moveTo(x,y);else f.lineTo(x,y);}f.close();p.setStyle(Paint.Style.FILL);c.drawPath(f,p);break;}
 case "audio":path(c,9,17,9,5,20,3,20,15);c.drawOval(3,14,9,20,p);c.drawOval(14,12,20,18,p);break;
 case "alarm":c.drawCircle(12,13,8,p);path(c,12,8,12,13,16,15);line(c,3,5,7,2);line(c,17,2,21,5);line(c,6,20,4,22);line(c,18,20,20,22);break;
 case "trash":path(c,4,6,20,6);path(c,9,6,9,3,15,3,15,6);path(c,6,6,7,21,17,21,18,6);line(c,10,10,10,17);line(c,14,10,14,17);break;
 case "settings":{Path t=new Path();for(int i=0;i<32;i++){double angle=i*Math.PI/16;float r=(i%4==0||i%4==3)?8:10.3f,x=12+(float)Math.cos(angle)*r,y=12+(float)Math.sin(angle)*r;if(i==0)t.moveTo(x,y);else t.lineTo(x,y);}t.close();c.drawPath(t,p);c.drawCircle(12,12,3.7f,p);break;}
 case "check":path(c,4,12,9,17,20,6);break;
 case "plus":line(c,5,12,19,12);line(c,12,5,12,19);break;
 case "search":c.drawCircle(10,10,6.8f,p);line(c,15,15,21,21);break;
 case "image":box(c,3,3,21,21,2);c.drawCircle(8,8,1.8f,p);path(c,3,18,9,12,13,16,17,10,21,14);break;
 case "backup":box(c,3,4,21,9,1);path(c,5,9,5,21,19,21,19,9);line(c,9,13,15,13);break;
 case "customize":{line(c,3,6,21,6);line(c,3,12,21,12);line(c,3,18,21,18);p.setStyle(Paint.Style.FILL);c.drawRect(7,3,10,9,p);c.drawRect(15,9,18,15,p);c.drawRect(9,15,12,21,p);break;}
 case "theme":c.drawCircle(12,12,9,p);p.setStyle(Paint.Style.FILL);c.drawArc(3,3,21,21,-90,180,true,p);break;
 case "link":{c.save();c.rotate(-42,12,12);box(c,2,8,13,16,4);box(c,11,8,22,16,4);c.restore();break;}
 case "undo":path(c,4,10,10,4);path(c,4,10,10,15);Path t=new Path();t.moveTo(4,10);t.cubicTo(16,7,21,12,20,20);c.drawPath(t,p);break;
 case "redo":c.translate(24,0);c.scale(-1,1);path(c,4,10,10,4);path(c,4,10,10,15);Path u=new Path();u.moveTo(4,10);u.cubicTo(16,7,21,12,20,20);c.drawPath(u,p);break;
 case "play":path(c,6,3,21,12,6,21,6,3);break;
 case "language":{line(c,3,5,15,5);line(c,9,2,9,5);Path a=new Path();a.moveTo(5,5);a.quadTo(7,12,15,15);c.drawPath(a,p);Path b=new Path();b.moveTo(13,5);b.quadTo(11,12,3,15);c.drawPath(b,p);path(c,12,21,17,11,22,21);line(c,14,17,20,17);break;}
 case "quick":path(c,13,2,4,14,11,14,10,22,20,10,13,10,13,2);break;
 case "info":c.drawCircle(12,12,9,p);line(c,12,11,12,17);c.drawPoint(12,7,p);break;
 default:box(c,4,4,20,20,3);break;
 }if(retro){p.setStyle(Paint.Style.FILL);p.setAlpha(150);if(kind.equals("calendar")){c.drawRect(7,12,9,13,p);c.drawRect(15,12,17,13,p);}else if(kind.equals("search")){c.drawRect(7,6,9,8,p);}p.setAlpha(255);}c.restore();if(retro)pixels.end(output,getWidth(),getHeight(),s);}
}
