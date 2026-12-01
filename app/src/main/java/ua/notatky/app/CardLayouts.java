package ua.notatky.app;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** Card geometry is part of the appearance history, not the notes database. */
final class CardLayouts {
 static final int FULL=-2, COVER=-1, AUTO=0, LIMIT=1500;
 record Spec(int width,int height,int gap,int lines) {
  boolean valid(){return width>=60&&width<=100&&height>=48&&height<=320&&gap>=0&&gap<=24&&lines>=FULL&&lines<=30;}
  String encode(){return width+":"+height+":"+gap+":"+lines;}
  static Spec parse(String s){try{String[] a=s.split(":",-1);if(a.length!=4)return null;Spec v=new Spec(Integer.parseInt(a[0]),Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]));return v.valid()?v:null;}catch(RuntimeException e){return null;}}
  int pixelWidth(int available){return (int)((long)Math.max(0,available)*width/100);}
  int maxLines(boolean title){return lines==FULL?Integer.MAX_VALUE:lines==AUTO||lines==COVER?(title?2:3):lines;}
 }
 static final Spec NOTE=new Spec(100,68,7,AUTO), FOLDER=new Spec(100,54,7,AUTO);
 final Spec notes,folders;final Map<String,Spec> overrides;
 private CardLayouts(Spec n,Spec f,Map<String,Spec> o){notes=n;folders=f;overrides=Collections.unmodifiableMap(new TreeMap<>(o));}
 static CardLayouts standard(){return new CardLayouts(NOTE,FOLDER,Collections.emptyMap());}
 static String note(long id){return "n"+id;}
 static String folder(String name){return "f"+Base64.getUrlEncoder().withoutPadding().encodeToString(name.getBytes(StandardCharsets.UTF_8));}
 static boolean key(String k){return k.matches("n[1-9][0-9]{0,18}|f[A-Za-z0-9_-]{1,2048}");}
 Spec get(String key,boolean folder){return key==null?(folder?folders:notes):overrides.getOrDefault(key,folder?folders:notes);}
 CardLayouts change(String key,boolean folder,Spec spec){if(spec!=null&&!spec.valid())throw new IllegalArgumentException();if(key==null){if(spec==null)spec=folder?FOLDER:NOTE;return new CardLayouts(folder?notes:spec,folder?spec:folders,overrides);}if(!key(key)||folder!=key.startsWith("f"))throw new IllegalArgumentException();Map<String,Spec> map=new TreeMap<>(overrides);if(spec==null)map.remove(key);else{if(!map.containsKey(key)&&map.size()>=LIMIT)throw new IllegalStateException("layout limit");map.put(key,spec);}return new CardLayouts(notes,folders,map);}
 String encode(){StringBuilder b=new StringBuilder(notes.encode()).append('~').append(folders.encode());for(var e:overrides.entrySet())b.append('~').append(e.getKey()).append('=').append(e.getValue().encode());return b.toString();}
 boolean isStandard(){return notes.equals(NOTE)&&folders.equals(FOLDER)&&overrides.isEmpty();}
 static CardLayouts parse(String s){if(s==null||s.length()>262144)return null;String[] a=s.split("~",-1);if(a.length<2||a.length>LIMIT+2)return null;Spec n=Spec.parse(a[0]),f=Spec.parse(a[1]);if(n==null||f==null)return null;Map<String,Spec> m=new TreeMap<>();for(int i=2;i<a.length;i++){int eq=a[i].indexOf('=');if(eq<1)return null;String k=a[i].substring(0,eq);Spec v=Spec.parse(a[i].substring(eq+1));if(!key(k)||v==null||m.put(k,v)!=null)return null;}return new CardLayouts(n,f,m);}
 // Only request large text for cards that actually need it, retaining the existing short preview elsewhere.
 private static String body(Spec s){return s.lines==FULL?"body":s.lines>0?"substr(body,1,12000)":"substr(body,1,240)";}
 String previewSql(){StringBuilder b=new StringBuilder("CASE");int n=0;for(var e:overrides.entrySet())if(e.getKey().startsWith("n")&&!body(e.getValue()).equals(body(notes))){b.append(" WHEN id=").append(e.getKey().substring(1)).append(" THEN ").append(body(e.getValue()));n++;}return n==0?body(notes):b.append(" ELSE ").append(body(notes)).append(" END").toString();}
}
