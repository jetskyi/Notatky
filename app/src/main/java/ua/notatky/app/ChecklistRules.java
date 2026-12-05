package ua.notatky.app;

import java.io.*;
import java.util.*;
import java.util.regex.*;

/** A checklist is an ordinary, portable note-body object; no remote state or bitmap is required. */
final class ChecklistRules {
 static final String PREFIX="⟦list:";
 static final Pattern MARKER=Pattern.compile("⟦list:([a-f0-9]{32}):([0-9]{1,3}):([0-9]{1,4}):([0-9]{1,4}):([A-Za-z0-9_-]+)(?::([0-9]{1,3}):([0-9]{1,3}))?⟧");
 static final int PENDING=0,DONE=1,SKIPPED=2,MAX_ITEMS=200,INITIAL_MAX=5,MIN_HEIGHT=75,MAX_HEIGHT=200,MAX_NAME=120,MAX_ITEM=500,MIN_WIDTH=25;
 static final int LOGICAL_WIDTH=320,HEADER= -1,RENAME=-2,ADD=-3,FINISH=-4,NONE=-5;
 record Item(String text,int state){Item{if(text==null||text.length()>MAX_ITEM||state<0||state>2)throw new IllegalArgumentException("List item");}}
 record Data(String name,boolean standalone,List<Item> items){
  Data{if(name==null||name.length()>MAX_NAME||items==null||items.size()>MAX_ITEMS)throw new IllegalArgumentException("Checklist");items=List.copyOf(items);}
  Data rename(String s){return new Data(s,standalone,items);}
  Data add(String s){if(items.size()>=MAX_ITEMS)return this;ArrayList<Item> n=new ArrayList<>(items);n.add(new Item(s,PENDING));return new Data(name,standalone,n);}
  Data change(int index,String s){ArrayList<Item> n=new ArrayList<>(items);n.set(index,new Item(s,n.get(index).state));return new Data(name,standalone,n);}
  Data remove(int index){ArrayList<Item> n=new ArrayList<>(items);n.remove(index);return new Data(name,standalone,n);}
  Data tap(int index,boolean twice){ArrayList<Item> n=new ArrayList<>(items);Item item=n.get(index);n.set(index,new Item(item.text,twice?SKIPPED:item.state==DONE?PENDING:DONE));return new Data(name,standalone,n);}
  Progress progress(){int done=0,skip=0;for(Item i:items){if(i.state==DONE)done++;else if(i.state==SKIPPED)skip++;}return new Progress(done,skip,items.size());}
  String plain(){StringBuilder s=new StringBuilder("☷ ").append(name);for(Item i:items)s.append('\n').append(i.state==DONE?"✓ ":i.state==SKIPPED?"✕ ":"□ ").append(i.text);return s.toString();}
 }
 record Progress(int done,int skipped,int total){double green(){return total==0?0:done/(double)total;}double red(){return total==0?0:skipped/(double)total;}int pending(){return total-done-skipped;}}
 /** Compact, versioned binary string payload. Length checks are enforced before allocation. */
 static String encode(Data d){try{ByteArrayOutputStream bytes=new ByteArrayOutputStream();DataOutputStream out=new DataOutputStream(bytes);out.writeByte(1);out.writeBoolean(d.standalone);out.writeUTF(d.name);out.writeShort(d.items.size());for(Item i:d.items){out.writeByte(i.state);out.writeUTF(i.text);}out.close();return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes.toByteArray());}catch(IOException e){throw new IllegalArgumentException(e);}}
 static Data decode(String encoded){if(encoded.length()>MAX_ITEMS*MAX_ITEM*5+2048)throw new IllegalArgumentException("List too large");try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(Base64.getUrlDecoder().decode(encoded)))){if(in.readUnsignedByte()!=1)throw new IOException("Version");boolean standalone=in.readBoolean();String name=in.readUTF();int n=in.readUnsignedShort();if(n>MAX_ITEMS)throw new IOException("Count");ArrayList<Item> items=new ArrayList<>();for(int i=0;i<n;i++){int state=in.readUnsignedByte();items.add(new Item(in.readUTF(),state));}if(in.read()!=-1)throw new IOException("Trailing data");return new Data(name,standalone,items);}catch(IOException e){throw new IllegalArgumentException("Invalid list",e);}}
 /** Fixed logical units scale uniformly with widget width; long labels wrap instead of truncating. */
 static List<String> lines(String text,int columns){ArrayList<String> out=new ArrayList<>();for(String p:text.split("\n",-1)){int start=0;while(start<p.length()){int available=p.codePointCount(start,p.length());int end=p.offsetByCodePoints(start,Math.min(columns,available));if(end<p.length()){int space=p.lastIndexOf(' ',end);if(space>start&&space<=end)end=space+1;}out.add(p.substring(start,end));start=end;}if(p.isEmpty())out.add("");}return out;}
 record Row(int index,int top,int height,List<String> lines){}
 static final class Layout {
  final Data data;final List<String> title;final List<Row> rows=new ArrayList<>();final int header,progressTop,addTop,finishTop,height;
  Layout(Data d){data=d;title=lines(d.name,24);header=Math.max(50,20+title.size()*22);progressTop=header+4;int y=header+50;for(int i=0;i<d.items.size();i++){List<String> lines=lines(d.items.get(i).text,27);int h=Math.max(46,18+lines.size()*21);rows.add(new Row(i,y,h,lines));y+=h+8;}addTop=y+6;finishTop=addTop+56;height=finishTop+52;}
  int action(float x,float y){if(x<0||x>LOGICAL_WIDTH||y<0||y>=height)return NONE;if(y<header)return x>=LOGICAL_WIDTH-48&&y>=8&&y<=48?RENAME:HEADER;for(Row r:rows)if(y>=r.top&&y<r.top+r.height)return x>=12&&x<50&&Math.abs(y-(r.top+r.height/2f))<=20?r.index*2:NONE;if(x>=12&&x<=308&&y>=addTop&&y<addTop+50)return ADD;if(x>=12&&x<=308&&y>=finishTop&&y<finishTop+44)return FINISH;return NONE;}
 }
 static boolean canAddInitial(int count){return count>=0&&count<INITIAL_MAX;}
 static PhotoRules.Hit standalone(String body){List<PhotoRules.Hit> hits=PhotoRules.hits(body);return hits.size()==1&&onlyStandalone(body,hits.get(0))?hits.get(0):null;}
 static boolean onlyStandalone(String body,PhotoRules.Hit hit){return hit.spec().list()!=null&&hit.spec().list().standalone&&body.substring(0,hit.start()).trim().isEmpty()&&body.substring(hit.end()).trim().isEmpty();}
}
