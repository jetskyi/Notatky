package ua.notatky.app;

import android.graphics.*;
import android.text.*;
import android.widget.EditText;
import java.util.*;

/** A visual projection of the existing Editable, not a second editable copy of the note. */
final class PhotoFlow {
 record Draft(int key,int anchorRaw,PhotoRules.Spec spec){}
 record Caret(float x,float y,float height){}
 record MeasureKey(int start,int limit,int width){}
 static final class Cache extends LinkedHashMap<MeasureKey,PhotoFlowEngine.Measured<StaticLayout>> {
  Cache(){super(64,.75f,true);}
  @Override protected boolean removeEldestEntry(Map.Entry<MeasureKey,PhotoFlowEngine.Measured<StaticLayout>> e){return size()>1024;}
 }
 final Cache cache;
 final EditText field;
 final PhotoGeometry.Offsets offsets;
 final SpannableStringBuilder visible;
 final PhotoFlowEngine<StaticLayout> engine;
 final int width,lineHeight;
 final TextPaint paint;
 final Paint selectionPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path selectionPath=new Path();
 PhotoFlow(EditText field,int width,int gap,int minWidth,List<PhotoRules.Hit> hits,int omit,Draft draft,Cache cache){
  this.cache=cache;this.field=field;this.width=Math.max(1,width);Editable raw=field.getText();offsets=new PhotoGeometry.Offsets(raw.toString(),hits);
  visible=new SpannableStringBuilder(raw);for(int i=hits.size()-1;i>=0;i--){PhotoRules.Hit h=hits.get(i);visible.delete(h.start(),h.end());}
  paint=new TextPaint(field.getPaint());paint.setColor(field.getCurrentTextColor());
  lineHeight=Math.max(1,(int)Math.ceil(paint.getFontSpacing()*field.getLineSpacingMultiplier()+field.getLineSpacingExtra()));
  ArrayList<PhotoFlowEngine.Anchor> anchors=new ArrayList<>();for(PhotoRules.Hit h:hits)if(h.start()!=omit)anchors.add(new PhotoFlowEngine.Anchor(offsets.visible(h.start()),h.start(),h.spec()));
  if(draft!=null)anchors.add(new PhotoFlowEngine.Anchor(offsets.visible(draft.anchorRaw),draft.key,draft.spec));
  ArrayList<PhotoFlowEngine.Media> media=new ArrayList<>();for(InlineAudio.Card c:raw.getSpans(0,raw.length(),InlineAudio.Card.class)){int s=raw.getSpanStart(c),e=raw.getSpanEnd(c);if(s>=0&&e>s)media.add(new PhotoFlowEngine.Media(offsets.visible(s),offsets.visible(e),c.height(),c));}
  engine=new PhotoFlowEngine<>(offsets.text,this.width,lineHeight,gap,minWidth,anchors,media,this::measure);
 }
 StaticLayout layout(CharSequence text,int w,boolean oneLine){StaticLayout.Builder b=StaticLayout.Builder.obtain(text,0,text.length(),paint,Math.max(1,w)).setIncludePad(false).setAlignment(Layout.Alignment.ALIGN_NORMAL).setBreakStrategy(Layout.BREAK_STRATEGY_SIMPLE).setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);if(oneLine)b.setMaxLines(1);return b.build();}
 PhotoFlowEngine.Measured<StaticLayout> measure(int start,int limit,int w){
  MeasureKey key=new MeasureKey(start,limit,w);PhotoFlowEngine.Measured<StaticLayout> existing=cache.get(key);if(existing!=null)return existing;
  int end=start;
  if(start<limit){int nl=offsets.text.indexOf('\n',start);int cap=Math.min(limit,Math.min(start+512,nl<0?limit:nl+1));if(cap<limit&&cap>start&&Character.isHighSurrogate(offsets.text.charAt(cap-1)))cap--;
   if(cap<=start)cap=Math.min(limit,start+Character.charCount(offsets.text.codePointAt(start)));
   StaticLayout probe=layout(visible.subSequence(start,cap),w,false);end=start+Math.min(cap-start,Math.max(1,probe.getLineEnd(0)));
   if(end<limit&&end>start&&Character.isHighSurrogate(offsets.text.charAt(end-1))&&Character.isLowSurrogate(offsets.text.charAt(end)))end++;
  }
  int visualEnd=end>start&&offsets.text.charAt(end-1)=='\n'?end-1:end;
  StaticLayout line=layout(visible.subSequence(start,visualEnd),w,true);
  int h=Math.max(lineHeight,(int)Math.ceil(line.getHeight()*field.getLineSpacingMultiplier()+field.getLineSpacingExtra()));
  PhotoFlowEngine.Measured<StaticLayout> result=new PhotoFlowEngine.Measured<>(end,visualEnd,h,line);cache.put(key,result);return result;
 }
 int height(){return engine.height;}
 PhotoFlowEngine.Row<StaticLayout> rowAt(float y){
  List<PhotoFlowEngine.Row<StaticLayout>> rows=engine.rows;if(rows.isEmpty())return null;int lo=0,hi=rows.size()-1;
  while(lo<=hi){int m=(lo+hi)>>>1;PhotoFlowEngine.Row<StaticLayout> r=rows.get(m);if(y<r.top())hi=m-1;else if(y>=r.bottom())lo=m+1;else return r;}
  if(lo>=rows.size())return rows.get(rows.size()-1);if(hi<0)return rows.get(0);return y-rows.get(hi).bottom()<rows.get(lo).top()-y?rows.get(hi):rows.get(lo);
 }
 PhotoFlowEngine.Row<StaticLayout> audioAt(float x,float y){PhotoFlowEngine.Row<StaticLayout> r=rowAt(y);return r!=null&&r.media()!=null&&y>=r.top()&&y<r.bottom()&&x>=0&&x<=width?r:null;}
 int offsetAt(float x,float y){PhotoFlowEngine.Row<StaticLayout> r=rowAt(y);if(r==null)return 0;if(y>=engine.height)return field.length();if(r.media()!=null)return y<r.top()+r.height()/2f?offsets.raw(r.start()):offsets.raw(r.end());
  PhotoFlowEngine.Fragment<StaticLayout> best=null;float distance=Float.MAX_VALUE;for(PhotoFlowEngine.Fragment<StaticLayout> f:r.fragments()){float dx=x<f.left()?f.left()-x:x>f.left()+f.width()?x-f.left()-f.width():0;if(dx<distance){distance=dx;best=f;}}
  if(best==null)return offsets.raw(r.start());int local=best.layout().getOffsetForHorizontal(0,Math.max(0,Math.min(best.width(),x-best.left())));return PhotoRules.safeOffset(field.getText(),offsets.raw(Math.min(best.visualEnd(),best.start()+local)));
 }
 Caret caret(int raw){int p=offsets.visible(raw);PhotoFlowEngine.Fragment<StaticLayout> last=null;PhotoFlowEngine.Row<StaticLayout> lastRow=null;
  for(PhotoFlowEngine.Row<StaticLayout> r:engine.rows){if(r.media()!=null){if(p>=r.start()&&p<r.end())return new Caret(0,r.top(),lineHeight);continue;}for(PhotoFlowEngine.Fragment<StaticLayout> f:r.fragments()){if(p>=f.start()&&(p<f.end()||p==f.start()&&f.start()==f.end()))return position(r,f,p);if(p==f.end()){last=f;lastRow=r;}else if(p<f.start()&&last!=null)return position(lastRow,last,p);}}
  if(last!=null)return position(lastRow,last,p);return new Caret(0,0,lineHeight);
 }
 private Caret position(PhotoFlowEngine.Row<StaticLayout> r,PhotoFlowEngine.Fragment<StaticLayout> f,int p){int local=PhotoRules.clamp(p-f.start(),0,f.visualEnd()-f.start());return new Caret(f.left()+f.layout().getPrimaryHorizontal(local),r.top()+f.layout().getLineTop(0),Math.max(1,f.layout().getLineBottom(0)-f.layout().getLineTop(0)));}
 void draw(Canvas c,int rawStart,int rawEnd,boolean cursor,boolean handles,Paint ink){
  int start=offsets.visible(Math.min(rawStart,rawEnd)),end=offsets.visible(Math.max(rawStart,rawEnd));Rect clip=c.getClipBounds();selectionPaint.setColor(field.getHighlightColor());selectionPaint.setStyle(Paint.Style.FILL);
  for(PhotoFlowEngine.Row<StaticLayout> r:engine.rows){if(r.bottom()<clip.top)continue;if(r.top()>clip.bottom)break;
   if(r.media()!=null){InlineAudio.Card card=(InlineAudio.Card)r.media().value();card.paint(c,0,r.top());if(start<r.end()&&end>r.start())c.drawRect(0,r.top(),width,r.bottom(),selectionPaint);continue;}
   for(PhotoFlowEngine.Fragment<StaticLayout> f:r.fragments()){c.save();c.translate(f.left(),r.top());c.clipRect(0,0,f.width(),r.height());int lo=Math.max(start,f.start()),hi=Math.min(end,f.visualEnd());if(lo<hi){selectionPath.reset();f.layout().getSelectionPath(lo-f.start(),hi-f.start(),selectionPath);c.drawPath(selectionPath,selectionPaint);}f.layout().draw(c);c.restore();}
  }
  if(cursor&&start==end){Caret p=caret(rawEnd);ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(Math.max(1,field.getResources().getDisplayMetrics().density*2));c.drawLine(p.x,p.y,p.x,p.y+p.height,ink);ink.setStyle(Paint.Style.FILL);}
  if(handles&&start!=end){for(Caret p:new Caret[]{caret(Math.min(rawStart,rawEnd)),caret(Math.max(rawStart,rawEnd))})c.drawCircle(p.x,p.y+p.height,field.getResources().getDisplayMetrics().density*5,ink);}
 }
}
