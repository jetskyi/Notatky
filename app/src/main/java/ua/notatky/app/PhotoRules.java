package ua.notatky.app;
import java.util.*;
import java.util.regex.*;

/** Each occurrence carries its own geometry; image data is shared by immutable ID. */
final class PhotoRules {
 static final String PREFIX="⟦photo:";
 static final Pattern MARKER=Pattern.compile("⟦photo:([a-f0-9]{32}):([0-9]{1,4}):([0-9]{1,4}):([LCR]):([0-9]{1,3}):([0-9]{1,3}):([01])⟧");
 private static final Pattern MEDIA=Pattern.compile("⟦(?:photo:[^⟧\\n]{1,100}|audio:[a-f0-9]{32})⟧");
 record Spec(String id,int w,int h,char side,int percent,int angle,boolean flip){
  Spec {if(id==null||!id.matches("[a-f0-9]{32}")||w<1||h<1||w>2048||h>2048||"LCR".indexOf(side)<0||percent<20||percent>(side=='C'?100:48)||angle<0||angle>=360)throw new IllegalArgumentException("Invalid photo");}
  String marker(){return PREFIX+id+":"+w+":"+h+":"+side+":"+percent+":"+angle+":"+(flip?1:0)+"⟧";}
  Spec geometry(char s,int p,int a,boolean f){return new Spec(id,w,h,s,Math.max(20,Math.min(s=='C'?100:48,p)),Math.floorMod(a,360),f);}
  double ratio(){double r=Math.toRadians(angle),c=Math.abs(Math.cos(r)),s=Math.abs(Math.sin(r));return (w*c+h*s)/(w*s+h*c);}
 }
 record Hit(int start,int end,Spec spec){}
 static ArrayList<Hit> hits(CharSequence body){ArrayList<Hit> out=new ArrayList<>();Matcher m=MARKER.matcher(body);while(m.find())try{out.add(new Hit(m.start(),m.end(),new Spec(m.group(1),Integer.parseInt(m.group(2)),Integer.parseInt(m.group(3)),m.group(4).charAt(0),Integer.parseInt(m.group(5)),Integer.parseInt(m.group(6)),m.group(7).equals("1"))));}catch(IllegalArgumentException ignored){}return out;}
 static Set<String> ids(CharSequence body){Set<String> out=new LinkedHashSet<>();for(Hit h:hits(body))out.add(h.spec.id);return out;}
 static int safeOffset(CharSequence body,int offset){int p=Math.max(0,Math.min(body.length(),offset));Matcher m=MEDIA.matcher(body);while(m.find())if(p>m.start()&&p<m.end()){p=m.end();break;}if(p>0&&p<body.length()&&Character.isHighSurrogate(body.charAt(p-1))&&Character.isLowSurrogate(body.charAt(p)))p++;return p;}
 static String insert(String body,int offset,Spec spec){int p=safeOffset(body,offset);return body.substring(0,p)+spec.marker()+body.substring(p);}
 static int wrapEnd(String body,Hit hit){int end=body.indexOf('\n',hit.end);if(end<0)end=body.length();Matcher m=MEDIA.matcher(body);if(m.find(hit.end))end=Math.min(end,m.start());return end;}
 static String plain(String body,String label){return MARKER.matcher(body).replaceAll(Matcher.quoteReplacement(label));}
 static String mask(String body){if(!body.contains(PREFIX))return body;StringBuilder b=new StringBuilder(body);for(Hit h:hits(body))for(int i=h.start;i<h.end;i++)b.setCharAt(i,' ');return b.toString();}
 static boolean splits(CharSequence body,int start,int end){for(Hit h:hits(body)){if(start==end&&start>h.start&&start<h.end)return true;if(start<h.end&&end>h.start&&(start>h.start||end<h.end))return true;}return false;}
 static int width(Spec s,int available){return Math.max(1,Math.min(Math.round(available*s.percent/100f),(int)Math.max(1,Math.floor(available*2.0*s.ratio()))));}
 static int height(Spec s,int available){return Math.max(1,(int)Math.ceil(width(s,available)/s.ratio()));}
 static int x(Spec s,int available){int w=width(s,available);return s.side=='L'?0:s.side=='R'?available-w:(available-w)/2;}
}
