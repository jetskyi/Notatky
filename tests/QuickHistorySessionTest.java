package ua.notatky.app;
import java.util.*;
public class QuickHistorySessionTest {
 static int tests;
 static void expect(QuickHistorySession s,boolean back,boolean forward){tests++;if(s.available(false)!=back||s.available(true)!=forward)throw new AssertionError("case "+tests);}
 public static void main(String[] args){
  QuickHistorySession s=new QuickHistorySession();s.observe(Map.of(1L,false,2L,true));expect(s,false,false);
  s.observe(Map.of(1L,false,3L,false));expect(s,true,false);
  s.observe(Map.of(1L,false,3L,true));expect(s,false,true);
  s.observe(Map.of(1L,false,3L,false));expect(s,true,false);
  s.observe(Map.of(1L,false,3L,false));expect(s,true,false);
  QuickHistorySession restarted=new QuickHistorySession();restarted.observe(Map.of(1L,false,3L,false));expect(restarted,false,false);
  restarted.observe(Map.of(1L,false,3L,true));expect(restarted,false,true);
  restarted.observe(Map.of(1L,true,3L,true));expect(restarted,false,true);
  restarted.observe(Map.of(1L,false,3L,true));expect(restarted,true,true);
  restarted.observe(Map.of(1L,false,4L,false));expect(restarted,true,false);
  restarted.observe(Map.of());expect(restarted,false,false);
  restarted.observe(Map.of(5L,false));expect(restarted,true,false);
  QuickHistorySession first=new QuickHistorySession();first.observe(Map.of());expect(first,false,false);
  for(long i=1;i<=200;i++){first.observe(Map.of(i,false));expect(first,true,false);first.observe(Map.of(i,true));expect(first,false,true);first.observe(Map.of(i,false));expect(first,true,false);}
  System.out.println("PASS "+tests+" quick history session checks");
 }
}
