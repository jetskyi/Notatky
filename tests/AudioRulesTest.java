package ua.notatky.app;
import java.util.*;
public class AudioRulesTest {
 public static void main(String[] args){String id="a".repeat(32),other="b".repeat(32),mark=AudioRules.marker(id);int n=0;
  for(String body:new String[]{"","ABC","Аудіо\nтекст","😀\nПривіт","abc\n"+mark+"\nxyz"})for(int pos=-1;pos<=body.length()+1;pos++){String result=AudioRules.insert(body,pos,other);if(!AudioRules.ids(result).contains(other)||!AudioRules.plain(result,"").replace("\n","").equals(AudioRules.plain(body,"").replace("\n","")))throw new AssertionError("insert");if(AudioRules.searchable(result).length()!=result.length()||AudioRules.searchable(result).contains(other))throw new AssertionError("search");n++;}
  String sample="abc\n"+mark+"\nxyz";int s=sample.indexOf(mark),e=s+mark.length();for(int pos=0;pos<=sample.length();pos++){String moved=AudioRules.move(sample,s,e,pos,id);if(!AudioRules.ids(moved).equals(Set.of(id))||!AudioRules.plain(moved,"").replace("\n","").equals("abcxyz"))throw new AssertionError("move");n++;}
  for(int i=1;i<mark.length();i++){if(AudioRules.safeOffset(sample,s+i)!=e)throw new AssertionError("split marker");n++;}
  if(AudioRules.safeOffset("😀",1)!=2||!AudioRules.time(3661999).equals("1:01:01")||!AudioRules.time(65999).equals("1:05")||!AudioRules.time(0).equals("0:00")||AudioRules.valid("../x"))throw new AssertionError("boundary");n+=5;
  System.out.println("PASS "+n+" inline audio insertion, movement, Unicode offsets, masking and timing checks");
 }
}
