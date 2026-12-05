package ua.notatky.app;
import java.util.regex.*;
import java.util.*;
/** Stable inline references; payloads are not embedded into the editor text. */
final class AudioRules {
 static final String PREFIX="⟦audio:", SUFFIX="⟧";
 static final Pattern MARKER=Pattern.compile("⟦audio:([0-9a-f]{32})⟧");
 static boolean valid(String id){return id!=null&&id.matches("[0-9a-f]{32}");}
 static String marker(String id){if(!valid(id))throw new IllegalArgumentException();return PREFIX+id+SUFFIX;}
 static Set<String> ids(String text){Set<String> ids=new LinkedHashSet<>();Matcher m=MARKER.matcher(text);while(m.find())ids.add(m.group(1));return ids;}
 static int safeOffset(String text,int offset){int p=Math.max(0,Math.min(text.length(),offset));Matcher m=MARKER.matcher(text);while(m.find())if(p>m.start()&&p<m.end())return m.end();if(p>0&&p<text.length()&&Character.isHighSurrogate(text.charAt(p-1))&&Character.isLowSurrogate(text.charAt(p)))p++;return PhotoRules.safeOffset(text,p);}
 static String insert(String text,int offset,String id){int p=safeOffset(text,offset);return text.substring(0,p)+(p>0&&text.charAt(p-1)!='\n'?"\n":"")+marker(id)+(p<text.length()&&text.charAt(p)!='\n'?"\n":"")+text.substring(p);}
 static String move(String text,int start,int end,int offset,String id){if(start<0||end>text.length()||start>end||!text.substring(start,end).equals(marker(id)))return text;int p=safeOffset(text,offset);if(p>=start&&p<=end)return text;String rest=text.substring(0,start)+text.substring(end);return insert(rest,p>end?p-(end-start):p,id);}
 static String time(long ms){long s=Math.max(0,ms/1000);return s>=3600?String.format(Locale.ROOT,"%d:%02d:%02d",s/3600,(s/60)%60,s%60):String.format(Locale.ROOT,"%d:%02d",s/60,s%60);}
 static String searchable(String text){Matcher m=MARKER.matcher(text);StringBuilder b=null;while(m.find()){if(b==null)b=new StringBuilder(text);for(int i=m.start();i<m.end();i++)b.setCharAt(i,' ');}return PhotoRules.mask(b==null?text:b.toString());}
 static String preview(String text,String label){return plain(text,label).replaceAll("⟦audio:[0-9a-f]{0,32}$",Matcher.quoteReplacement(label)).replaceAll("⟦photo:[^⟧\\n]{0,100}$","▧").replaceAll("⟦list:[^⟧\\n]*$","☷");}
 static String plain(String text,String label){return PhotoRules.plain(MARKER.matcher(text).replaceAll(Matcher.quoteReplacement(label)),"▧");}
}
