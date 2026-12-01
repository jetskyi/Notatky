package ua.notatky.app;

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** Appearance-only configuration, never copies or modifies the note's cover. */
final class NoteBackgrounds {
 static final int LIMIT=1500, MAX_ENCODED=65536;
 static final Spec DEFAULT=new Spec(false,25,true,false,0,50,50);
 record Spec(boolean enabled,int opacity,boolean animate,boolean fit,int blur,int x,int y){
  boolean valid(){return opacity>=0&&opacity<=100&&blur>=0&&blur<=20&&x>=0&&x<=100&&y>=0&&y<=100;}
  String encode(){return (enabled?1:0)+":"+opacity+":"+(animate?1:0)+":"+(fit?1:0)+":"+blur+":"+x+":"+y;}
  static Spec parse(String raw){try{String[] a=raw.split(":",-1);if(a.length!=7||!a[0].matches("[01]")||!a[2].matches("[01]")||!a[3].matches("[01]"))return null;Spec s=new Spec(a[0].equals("1"),Integer.parseInt(a[1]),a[2].equals("1"),a[3].equals("1"),Integer.parseInt(a[4]),Integer.parseInt(a[5]),Integer.parseInt(a[6]));return s.valid()?s:null;}catch(RuntimeException e){return null;}}
 }
 final Spec global;final Map<Long,Spec> overrides;
 private NoteBackgrounds(Spec global,Map<Long,Spec> overrides){this.global=global;this.overrides=Collections.unmodifiableMap(new TreeMap<>(overrides));}
 static NoteBackgrounds standard(){return new NoteBackgrounds(DEFAULT,Collections.emptyMap());}
 Spec get(long id){return overrides.getOrDefault(id,global);}
 NoteBackgrounds change(long id,Spec value){if(id<0||value!=null&&!value.valid())throw new IllegalArgumentException();if(id==0)return new NoteBackgrounds(value==null?DEFAULT:value,overrides);Map<Long,Spec> map=new TreeMap<>(overrides);if(value==null)map.remove(id);else{if(!map.containsKey(id)&&map.size()>=LIMIT)throw new IllegalStateException("background limit");map.put(id,value);}NoteBackgrounds out=new NoteBackgrounds(global,map);if(out.encode().length()>MAX_ENCODED)throw new IllegalStateException("background size limit");return out;}
 boolean isStandard(){return global.equals(DEFAULT)&&overrides.isEmpty();}
 String encode(){StringBuilder b=new StringBuilder(global.encode());for(var e:overrides.entrySet())b.append('~').append(e.getKey()).append('=').append(e.getValue().encode());return b.toString();}
 static NoteBackgrounds parse(String raw){if(raw==null||raw.length()>MAX_ENCODED)return null;String[] a=raw.split("~",-1);if(a.length>LIMIT+1)return null;Spec g=Spec.parse(a[0]);if(g==null)return null;Map<Long,Spec> m=new TreeMap<>();try{for(int i=1;i<a.length;i++){int eq=a[i].indexOf('=');if(eq<1)return null;String key=a[i].substring(0,eq);if(!key.matches("[1-9][0-9]{0,18}"))return null;long id=Long.parseLong(key);Spec s=Spec.parse(a[i].substring(eq+1));if(s==null||m.put(id,s)!=null)return null;}return new NoteBackgrounds(g,m);}catch(RuntimeException e){return null;}}
 static int blend(int base,int media,int percent){int result=0xff000000;for(int shift:new int[]{0,8,16})result|=(((base>>shift&255)*(100-percent)+(media>>shift&255)*percent+50)/100)<<shift;return result;}
 // The darkest/lightest possible composited pixels bound the contrast of every media pixel.
 static int safeOpacity(int requested,int base,int... foregrounds){for(int opacity=Math.min(100,Math.max(0,requested));opacity>0;opacity--){double lo=AppearanceStyle.luminance(blend(base,0xff000000,opacity)),hi=AppearanceStyle.luminance(blend(base,0xffffffff,opacity));boolean safe=true;for(int fg:foregrounds){double f=AppearanceStyle.luminance(fg);double nearest=Math.max(lo,Math.min(hi,f));if((Math.max(f,nearest)+.05)/(Math.min(f,nearest)+.05)<4.5){safe=false;break;}}if(safe)return opacity;}return 0;}
}
