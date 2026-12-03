package ua.notatky.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Independent, bounded appearance history. Entries are complete style snapshots. */
final class AppearanceHistory {
 static final int LIMIT=10;
 static final String DEFAULT="standard";
 static final List<String> PRESETS=Collections.unmodifiableList(Arrays.asList(DEFAULT,"blue","violet","green","rose","amber","pixel"));
 private final ArrayList<String> entries;
 private int cursor;
 AppearanceHistory(){entries=new ArrayList<>(Collections.singletonList(DEFAULT));}
 private AppearanceHistory(ArrayList<String> values,int index){entries=values;cursor=index;}
 String current(){return entries.get(cursor);}
 boolean canUndo(){return cursor>0;}
 boolean canRedo(){return cursor+1<entries.size();}
 int cursor(){return cursor;}
 List<String> snapshots(){return Collections.unmodifiableList(new ArrayList<>(entries));}
 boolean apply(String value){
  if(AppearanceStyle.parse(value)==null||current().equals(value))return false;
  while(entries.size()>cursor+1)entries.remove(entries.size()-1);
  entries.add(value);cursor++;
  if(entries.size()>LIMIT+1){entries.remove(0);cursor--;}
  return true;
 }
 boolean discardRedo(){if(!canRedo())return false;while(entries.size()>cursor+1)entries.remove(entries.size()-1);return true;}
 boolean reset(){return apply(DEFAULT);}
 boolean undo(){if(!canUndo())return false;cursor--;return true;}
 boolean redo(){if(!canRedo())return false;cursor++;return true;}
 String encode(){return "1|"+cursor+"|"+String.join(",",entries);}
 /** Invalid optional backup data is ignored; never overwrite a valid local style with it. */
 static AppearanceHistory decode(String raw){
  if(raw==null||raw.length()>4000000)return null;
  String[] fields=raw.split("\\|",-1);if(fields.length!=3||!fields[0].equals("1"))return null;
  String[] states=fields[2].split(",",-1);if(states.length<1||states.length>LIMIT+1)return null;
  int index;try{index=Integer.parseInt(fields[1]);}catch(NumberFormatException e){return null;}
  if(index<0||index>=states.length)return null;
  ArrayList<String> values=new ArrayList<>();for(String state:states){if(AppearanceStyle.parse(state)==null)return null;if(!values.isEmpty()&&values.get(values.size()-1).equals(state))return null;values.add(state);}
  return new AppearanceHistory(values,index);
 }
 static int presetAccent(String preset,boolean dark){return switch(preset){
  case "blue" -> dark?0xff91bfff:0xff2258a6;
  case "violet" -> dark?0xffd0b1ff:0xff7041a1;
  case "green" -> dark?0xffb3df85:0xff3d6c26;
  case "rose" -> dark?0xffffa7be:0xffa02e55;
  case "amber" -> dark?0xffffcc83:0xff80500d;
  case "pixel" -> dark?0xff37ebf5:0xff006276;
  default -> dark?0xff61d8cc:0xff008579;
 };}
 // Keep the original FAB colour for the original style. Other presets use a dark fill for white glyphs.
 static int presetActionFill(String preset){return DEFAULT.equals(preset)?0xff008579:presetAccent(preset,false);}
 static int accent(String value,boolean dark){AppearanceStyle s=AppearanceStyle.parse(value);return (s==null?AppearanceStyle.standard(DEFAULT):s).color(AppearanceStyle.ACCENT,dark);}
 static int actionFill(String value){AppearanceStyle s=AppearanceStyle.parse(value);return (s==null?AppearanceStyle.standard(DEFAULT):s).color(AppearanceStyle.BUTTON,false);}
}
