package ua.notatky.app;

import java.util.*;

/** Only actions created or explicitly undone/redone in this live session get quick arrows.
 * Persistent journal entries remain accessible from the menus, even after restart. */
final class QuickHistorySession {
 private Map<Long,Boolean> previous;
 private final Set<Long> touched=new HashSet<>();
 void observe(Map<Long,Boolean> entries){
  if(previous!=null){for(var e:entries.entrySet())if(!Objects.equals(previous.get(e.getKey()),e.getValue()))touched.add(e.getKey());}
  touched.retainAll(entries.keySet());previous=new LinkedHashMap<>(entries);
 }
 boolean available(boolean forward){
  if(previous==null)return false;
  Long candidate=null;
  for(var e:previous.entrySet())if(e.getValue()==forward&&(candidate==null||(forward?e.getKey()<candidate:e.getKey()>candidate)))candidate=e.getKey();
  return candidate!=null&&touched.contains(candidate);
 }
}
