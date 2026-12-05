package ua.notatky.app;

import java.util.*;

/** One geometry source for the insertion preview, drawn image, handles and text exclusion. */
final class PhotoGeometry {
 record Point(double x,double y){}
 record Rect(double left,double top,double right,double bottom){double width(){return right-left;}double height(){return bottom-top;}double cx(){return (left+right)/2;}double cy(){return (top+bottom)/2;}}
 record Interval(double left,double right){double width(){return right-left;}}
 record Shape(double cx,double cy,double width,double height,int angle){
  Point at(double x,double y){double r=Math.toRadians(angle),c=Math.cos(r),s=Math.sin(r);return new Point(cx+x*c-y*s,cy+x*s+y*c);}
  Point local(double x,double y){double r=Math.toRadians(angle),c=Math.cos(r),s=Math.sin(r),dx=x-cx,dy=y-cy;return new Point(dx*c+dy*s,-dx*s+dy*c);}
  Point[] corners(){return new Point[]{at(-width/2,-height/2),at(width/2,-height/2),at(width/2,height/2),at(-width/2,height/2)};}
  Rect bounds(){Point[] p=corners();double l=p[0].x,r=l,t=p[0].y,b=t;for(Point q:p){l=Math.min(l,q.x);r=Math.max(r,q.x);t=Math.min(t,q.y);b=Math.max(b,q.y);}return new Rect(l,t,r,b);}
  boolean contains(double x,double y){Point p=local(x,y);return Math.abs(p.x)<=width/2+.001&&Math.abs(p.y)<=height/2+.001;}
 }
 static double clamp(double value,double lo,double hi){return Math.max(lo,Math.min(hi,value));}
 static Shape shape(PhotoRules.Spec s,int available,double anchorY){
  if(s.list()!=null){double area=Math.max(1,available),w=area*s.percent()/100.0,h=w*new ChecklistRules.Layout(s.list()).height/ChecklistRules.LOGICAL_WIDTH*s.listHeight()/100.0;
   double r=Math.toRadians(s.angle()),c=Math.abs(Math.cos(r)),si=Math.abs(Math.sin(r)),bw=w*c+h*si,bh=w*si+h*c;double scale=Math.min(1,area/Math.max(.0001,bw));w*=scale;h*=scale;bw*=scale;bh*=scale;
   double cx=clamp(area*s.x1000()/1000.0,bw/2,area-bw/2),top=anchorY+s.dy1000()*area/1000.0;return new Shape(cx,top+bh/2,w,h,s.angle());}

  double area=Math.max(1,available),rad=Math.toRadians(s.angle()),c=Math.abs(Math.cos(rad)),si=Math.abs(Math.sin(rad));
  double base=s.floating()?area*s.percent()/100.0:PhotoRules.width(s,(int)area)/(c+(double)s.h()/s.w()*si);
  double h=base*s.h()/s.w();double bw=base*c+h*si,bh=base*si+h*c;
  double scale=Math.min(1,Math.min(area/Math.max(.0001,bw),2*area/Math.max(.0001,bh)));base*=scale;h*=scale;bw*=scale;bh*=scale;
  double cx=s.floating()?clamp(area*s.x1000()/1000.0,bw/2,area-bw/2):s.side()=='L'?bw/2:s.side()=='R'?area-bw/2:area/2;
  double top=anchorY+(s.floating()?s.dy1000()*area/1000.0:0);
  return new Shape(cx,top+bh/2,base,h,s.angle());
 }
 static PhotoRules.Spec toFree(PhotoRules.Spec s,Shape shape,int available){return s.free(s.floating()?s.percent():(int)Math.round(100*shape.width/Math.max(1,available)),s.angle(),s.flip(),(int)Math.round(1000*shape.cx/Math.max(1,available)),0);}
 static PhotoRules.Spec place(PhotoRules.Spec free,int available,double centerX,double top,double anchorY){int w=Math.max(1,available);return free.free(free.percent(),free.angle(),free.flip(),(int)Math.round(1000*clamp(centerX/w,0,1)),(int)Math.round(1000*clamp((top-anchorY)/w,0,PhotoRules.MAX_DY/1000.0)));}
 /** Resize in the object's unrotated coordinate system. Side handles preserve the other dimension
  * as far as the allowed size range and horizontal fit permit. */
 static PhotoRules.Spec resizeList(PhotoRules.Spec original,Shape origin,double startX,double startY,double x,double y,boolean width,boolean height){
  Point old=origin.local(startX,startY),now=origin.local(x,y);double sx=width?Math.max(.15,Math.abs(now.x())/Math.max(1,Math.abs(old.x()))):1,sy=height?Math.max(.15,Math.abs(now.y())/Math.max(1,Math.abs(old.y()))):1;
  int w=PhotoRules.clamp((int)Math.round(original.percent()*sx),ChecklistRules.MIN_WIDTH,100);double actual=w/(double)original.percent();int h=PhotoRules.clamp((int)Math.round(original.listHeight()*sy/actual),ChecklistRules.MIN_HEIGHT,ChecklistRules.MAX_HEIGHT);return original.listSize(w,h);
 }
 /** Insets are applied by one uniform scale, preserving the selected bitmap's aspect. */
 static Rect preview(PhotoRules.Spec s,double width,double height,double maxInset){double inset=Math.min(maxInset,Math.min(width,height)*.1),scale=Math.min((width-2*inset)/s.w(),(height-2*inset)/s.h());double w=s.w()*scale,h=s.h()*scale;return new Rect((width-w)/2,(height-h)/2,(width+w)/2,(height+h)/2);}
 static double distance(Point p,double x,double y){return Math.hypot(p.x-x,p.y-y);}
 static int angle(double cx,double cy,double x,double y){return Math.floorMod((int)Math.round(Math.toDegrees(Math.atan2(y-cy,x-cx))),360);}
 /** Exclude exactly the rotated quadrilateral across the whole line band, plus a small gap. */
 static Interval occupied(Shape shape,double top,double bottom,double gap){
  Rect b=shape.bounds();double lo=top-gap,hi=bottom+gap;if(b.bottom<=lo||b.top>=hi)return null;
  Point[] p=shape.corners();double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
  for(int i=0;i<4;i++){Point a=p[i],z=p[(i+1)%4];if(a.y>=lo&&a.y<=hi){min=Math.min(min,a.x);max=Math.max(max,a.x);}if(Math.abs(z.y-a.y)>1e-8)for(double y:new double[]{lo,hi})if(y>=Math.min(a.y,z.y)&&y<=Math.max(a.y,z.y)){double x=a.x+(z.x-a.x)*(y-a.y)/(z.y-a.y);min=Math.min(min,x);max=Math.max(max,x);}}
  return min<=max?new Interval(min-gap,max+gap):null;
 }
 static List<Interval> freeIntervals(int width,double top,double bottom,double gap,List<Shape> photos){
  ArrayList<Interval> blocks=new ArrayList<>();for(Shape s:photos){Interval v=occupied(s,top,bottom,gap);if(v!=null&&v.right>0&&v.left<width)blocks.add(new Interval(Math.max(0,v.left),Math.min(width,v.right)));}
  blocks.sort(Comparator.comparingDouble(Interval::left));ArrayList<Interval> free=new ArrayList<>();double x=0;for(Interval v:blocks){if(v.left>x)free.add(new Interval(x,v.left));x=Math.max(x,v.right);}if(x<width)free.add(new Interval(x,width));return free;
 }
 /** Plain/underlying UTF-16 offsets stay reversible at every visible character. */
 static final class Offsets {
  final String text;final int[] rawToVisible,visibleToRaw;
  Offsets(String raw,List<PhotoRules.Hit> photos){StringBuilder clean=new StringBuilder(raw.length());rawToVisible=new int[raw.length()+1];int[] reverse=new int[raw.length()+1];int at=0,visible=0,index=0;while(at<raw.length()){PhotoRules.Hit h=index<photos.size()?photos.get(index):null;if(h!=null&&h.start()==at){for(int i=at;i<h.end();i++)rawToVisible[i]=visible;at=h.end();reverse[visible]=at;index++;continue;}rawToVisible[at]=visible;clean.append(raw.charAt(at));at++;visible++;reverse[visible]=at;}rawToVisible[raw.length()]=visible;text=clean.toString();visibleToRaw=Arrays.copyOf(reverse,visible+1);}
  int visible(int raw){return rawToVisible[PhotoRules.clamp(raw,0,rawToVisible.length-1)];}
  int raw(int visible){return visibleToRaw[PhotoRules.clamp(visible,0,visibleToRaw.length-1)];}
 }
}
