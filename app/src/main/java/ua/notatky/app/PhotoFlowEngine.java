package ua.notatky.app;

import java.util.*;

/** Native-independent row planner. Text measurement is supplied by Android StaticLayout. */
final class PhotoFlowEngine<T> {
 record Anchor(int offset,int key,PhotoRules.Spec spec){}
 record Media(int start,int end,int height,Object value){}
 record Fragment<T>(int start,int end,int visualEnd,int left,int width,int height,T layout){}
 record Row<T>(int start,int end,int top,int height,List<Fragment<T>> fragments,Media media){int bottom(){return top+height;}}
 record Placement(Anchor anchor,PhotoGeometry.Shape shape){}
 record Slot(int offset,int top){}
 record Measured<T>(int end,int visualEnd,int height,T layout){}
 interface Measurer<T>{Measured<T> measure(int start,int limit,int width);}
 final List<Row<T>> rows=new ArrayList<>();final List<Placement> photos=new ArrayList<>();final List<Slot> slots=new ArrayList<>();final List<PhotoGeometry.Shape> shapes=new ArrayList<>();
 final String text;final int width,lineHeight,gap,minWidth;final Measurer<T> measurer;int height;
 PhotoFlowEngine(String text,int width,int lineHeight,int gap,int minWidth,List<Anchor> anchors,List<Media> media,Measurer<T> measurer){
  this.text=text;this.width=Math.max(1,width);this.lineHeight=Math.max(1,lineHeight);this.gap=Math.max(0,gap);this.minWidth=Math.max(1,Math.min(width,minWidth));this.measurer=measurer;
  ArrayList<Anchor> pending=new ArrayList<>(anchors);pending.sort(Comparator.comparingInt(Anchor::offset));ArrayList<Media> blocks=new ArrayList<>(media);blocks.sort(Comparator.comparingInt(Media::start));
  for(Anchor a:pending)if(a.offset<0||a.offset>text.length())throw new IllegalArgumentException("Photo anchor");int previousEnd=0;for(Media m:blocks){if(m.start<previousEnd||m.end<=m.start||m.end>text.length()||m.height<=0)throw new IllegalArgumentException("Media range");previousEnd=m.end;}
  int p=0,y=0,ai=0,mi=0,n=text.length();boolean blank=true;int lastSlot=-1;
  while(p<n||ai<pending.size()||blank){
   if(p!=lastSlot){slots.add(new Slot(p,y));lastSlot=p;}
   while(ai<pending.size()&&pending.get(ai).offset<=p)add(pending.get(ai++),y);
   while(mi<blocks.size()&&blocks.get(mi).end<=p)mi++;
   Media block=mi<blocks.size()?blocks.get(mi):null;
   if(block!=null&&block.start==p){
    int h=Math.max(this.lineHeight,block.height);int clear=clearBelow(y,y+h);if(clear>y){y=clear;continue;}
    rows.add(new Row<>(p,block.end,y,h,Collections.emptyList(),block));p=block.end;y+=h;blank=p==n;mi++;continue;
   }
   int limit=block==null?n:Math.min(n,block.start);if(limit<p)throw new IllegalArgumentException("overlapping media");
   // An anchor found within a tentative row is attached before measuring that row again.
   // Therefore text before the marker also wraps, and a marker never occupies its own line.
   Row<T> row=plan(p,limit,y,this.lineHeight);
   while(ai<pending.size()&&pending.get(ai).offset<row.end){add(pending.get(ai++),y);row=plan(p,limit,y,this.lineHeight);}
   if(row.fragments.isEmpty()){y+=row.height;continue;}
   rows.add(row);int old=p;p=row.end;y+=row.height;
   if(p==n){blank=old<n&&text.charAt(n-1)=='\n';if(old==n)blank=false;}else blank=false;
   if(p==old&&p<n)throw new IllegalStateException("Text flow did not advance");
  }
  if(lastSlot!=n)slots.add(new Slot(n,y));height=y;for(Placement p0:photos)height=Math.max(height,(int)Math.ceil(p0.shape.bounds().bottom())+this.gap);
 }
 void add(Anchor a,int y){PhotoGeometry.Shape shape=PhotoGeometry.shape(a.spec,width,y);photos.add(new Placement(a,shape));shapes.add(shape);}
 int clearBelow(int top,int bottom){int result=top;for(PhotoGeometry.Shape s:shapes)if(PhotoGeometry.occupied(s,top,bottom,gap)!=null)result=Math.max(result,(int)Math.ceil(s.bounds().bottom()+gap));return result;}
 private Row<T> plan(int start,int limit,int y,int band){
  List<PhotoGeometry.Interval> free=PhotoGeometry.freeIntervals(width,y,y+band,gap,shapes);ArrayList<Fragment<T>> fragments=new ArrayList<>();int p=start,h=band;
  for(PhotoGeometry.Interval interval:free){int left=(int)Math.ceil(interval.left()),right=(int)Math.floor(interval.right()),w=right-left;if(w<minWidth)continue;
   Measured<T> m=measurer.measure(p,limit,w);if(m.end<p||m.end>limit||m.visualEnd<p||m.visualEnd>m.end||p<limit&&m.end==p)throw new IllegalStateException("Invalid line measurement");
   fragments.add(new Fragment<>(p,m.end,m.visualEnd,left,w,m.height,m.layout));h=Math.max(h,m.height);int old=p;p=m.end;
   if(p==limit||p>old&&text.charAt(p-1)=='\n')break;
  }
  if(h>band)return plan(start,limit,y,h); // fallback glyphs may be taller than the default font
  return new Row<>(start,p,y,h,Collections.unmodifiableList(new ArrayList<>(fragments)),null);
 }
 Slot anchorAt(double top){Slot chosen=slots.isEmpty()?new Slot(0,0):slots.get(0);for(Slot slot:slots){if(slot.top>top)break;chosen=slot;}return chosen;}
 Placement photo(int key){for(Placement p:photos)if(p.anchor.key==key)return p;return null;}
}
