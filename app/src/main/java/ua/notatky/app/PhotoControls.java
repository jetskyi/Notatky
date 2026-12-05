package ua.notatky.app;

import android.graphics.*;

/** Handles follow the rotated rectangle; a non-rotating compact tool strip follows its bottom edge. */
final class PhotoControls {
 static final int SHRINK=0,EXPAND=1,ROTATE_LEFT=2,ROTATE_RIGHT=3,MIRROR=4,DELETE=5,DONE=6;
 static final int[] LABELS={R.string.photo_shrink,R.string.photo_expand,R.string.photo_rotate_left,R.string.photo_rotate_right,R.string.photo_flip,R.string.photo_remove,R.string.photo_done};
 static final int NONE=-1,MOVE=-2,ROTATE=-3,RESIZE=-4,RESIZE_X=-5,RESIZE_Y=-6;
 static final Path[] ICONS=new Path[PhotoIcons.PATHS.length];
 static {for(int i=0;i<ICONS.length;i++)ICONS[i]=path(PhotoIcons.PATHS[i]);}
 static Path path(String data){String[] t=data.split(" ");Path p=new Path();for(int i=0;i<t.length;){switch(t[i++]){case "M":p.moveTo(Float.parseFloat(t[i++]),Float.parseFloat(t[i++]));break;case "L":p.lineTo(Float.parseFloat(t[i++]),Float.parseFloat(t[i++]));break;case "C":p.cubicTo(Float.parseFloat(t[i++]),Float.parseFloat(t[i++]),Float.parseFloat(t[i++]),Float.parseFloat(t[i++]),Float.parseFloat(t[i++]),Float.parseFloat(t[i++]));break;case "Z":p.close();break;default:throw new IllegalArgumentException("Icon path");}}return p;}
 final boolean list;final MainActivity a;final PhotoGeometry.Shape shape;final PhotoGeometry.Point[] corners;final PhotoGeometry.Point rotation;
 final RectF toolbar;final RectF[] buttons=new RectF[PhotoIcons.PATHS.length];final Paint p=new Paint(3);
 PhotoControls(MainActivity a,PhotoGeometry.Shape shape,int width){this(a,shape,width,false);}
 PhotoControls(MainActivity a,PhotoGeometry.Shape shape,int width,boolean list){this.list=list;this.a=a;this.shape=shape;corners=shape.corners();PhotoGeometry.Point ideal=shape.at(0,-shape.height()/2-a.dp(23));if(list&&ideal.y()<a.dp(8))ideal=shape.at(0,Math.min(shape.height()/2,-shape.height()/2+a.dp(34)));rotation=new PhotoGeometry.Point(PhotoGeometry.clamp(ideal.x(),a.dp(8),Math.max(a.dp(8),width-a.dp(8))),Math.max(a.dp(8),ideal.y()));
  int[] actions=list?new int[]{SHRINK,EXPAND,ROTATE_LEFT,ROTATE_RIGHT,DELETE,DONE}:new int[]{SHRINK,EXPAND,ROTATE_LEFT,ROTATE_RIGHT,MIRROR,DELETE,DONE};int count=actions.length,cols=Math.min(count,Math.max(1,width/Math.max(1,a.dp(40))));int rows=(count+cols-1)/cols;float cell=Math.min(a.dp(44),width/(float)cols),w=cell*cols,h=cell*rows;
  PhotoGeometry.Rect b=shape.bounds();float x=(float)PhotoGeometry.clamp(b.cx()-w/2,0,Math.max(0,width-w)),y=(float)b.bottom()+a.dp(7);toolbar=new RectF(x,y,x+w,y+h);
  for(int i=0;i<count;i++){int row=i/cols,col=i%cols,last=Math.min(cols,count-row*cols);float left=x+(cols-last)*cell/2+col*cell,top=y+row*cell;buttons[actions[i]]=new RectF(left,top,left+cell,top+cell);}
 }
 int hit(float x,float y){for(int i=0;i<buttons.length;i++)if(buttons[i]!=null&&buttons[i].contains(x,y))return i;if(PhotoGeometry.distance(rotation,x,y)<=a.dp(18))return ROTATE;for(PhotoGeometry.Point q:corners)if(PhotoGeometry.distance(q,x,y)<=a.dp(15))return RESIZE;if(list){for(int sign:new int[]{-1,1}){if(PhotoGeometry.distance(shape.at(sign*shape.width()/2,0),x,y)<=a.dp(15))return RESIZE_X;if(PhotoGeometry.distance(shape.at(0,sign*shape.height()/2),x,y)<=a.dp(15))return RESIZE_Y;}}if(shape.contains(x,y))return MOVE;return NONE;}
 void draw(Canvas c,int pressed){
  p.setStyle(Paint.Style.STROKE);p.setColor(a.ACC);p.setStrokeWidth(a.dp(1.7f));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);Path outline=new Path();outline.moveTo((float)corners[0].x(),(float)corners[0].y());for(int i=1;i<4;i++)outline.lineTo((float)corners[i].x(),(float)corners[i].y());outline.close();c.drawPath(outline,p);
  {PhotoGeometry.Point top=shape.at(0,-shape.height()/2);c.drawLine((float)top.x(),(float)top.y(),(float)rotation.x(),(float)rotation.y(),p);p.setStyle(Paint.Style.FILL);c.drawCircle((float)rotation.x(),(float)rotation.y(),a.dp(6),p);}
  for(PhotoGeometry.Point q:corners){float x=(float)q.x(),y=(float)q.y(),r=a.dp(4.5f);p.setColor(Color.WHITE);p.setStyle(Paint.Style.FILL);c.drawRect(x-r,y-r,x+r,y+r,p);p.setStyle(Paint.Style.STROKE);p.setColor(a.ACC);c.drawRect(x-r,y-r,x+r,y+r,p);}
  if(list){for(int sign:new int[]{-1,1})for(PhotoGeometry.Point q:new PhotoGeometry.Point[]{shape.at(sign*shape.width()/2,0),shape.at(0,sign*shape.height()/2)}){p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);c.drawCircle((float)q.x(),(float)q.y(),a.dp(4.5f),p);p.setStyle(Paint.Style.STROKE);p.setColor(a.ACC);c.drawCircle((float)q.x(),(float)q.y(),a.dp(4.5f),p);}}
  float radius=a.appearance.pixel()?0:a.dp(8);p.setStyle(Paint.Style.FILL);p.setColor(a.CARD);c.drawRoundRect(toolbar,radius,radius,p);p.setStyle(Paint.Style.STROKE);p.setColor(a.ACC);p.setStrokeWidth(a.dp(1));c.drawRoundRect(toolbar,radius,radius,p);
  for(int i=0;i<buttons.length;i++){RectF b=buttons[i];if(b==null)continue;if(i==pressed){p.setStyle(Paint.Style.FILL);p.setColor(ThemeUi.selection(a));c.drawRoundRect(b,radius,radius,p);}float size=Math.min(a.dp(24),b.width()*.6f);c.save();c.translate(b.centerX()-size/2,b.centerY()-size/2);c.scale(size/24,size/24);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.9f);p.setColor(a.readableOn(a.INK,a.CARD));p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);c.drawPath(ICONS[i],p);c.restore();}
 }
}
