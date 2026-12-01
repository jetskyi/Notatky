package ua.notatky.app;
public class TourFlowTest {
 static int checks;
 static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
 public static void main(String[] args){
  TourFlow f=new TourFlow();check(f.stage==TourFlow.OFF);f.start();check(f.stage==TourFlow.CREATE);check(!f.created(0));check(f.created(42));check(f.stage==TourFlow.WRITE);check(f.note==42);check(!f.created(43));f.next();check(f.stage==TourFlow.EMOJI);check(!f.mediaSaved(41,true));check(!f.mediaSaved(42,false));check(f.mediaSaved(42,true));check(f.stage==TourFlow.MEDIA);check(!f.mediaSaved(42,true));check(f.mediaSaved(42,false));check(f.stage==TourFlow.STAR);check(!f.flag(41,"starred"));check(!f.flag(42,"pinned"));check(f.flag(42,"starred"));check(f.stage==TourFlow.PIN);check(f.flag(42,"pinned"));check(f.stage==TourFlow.REMINDER);check(!f.reminderSaved(99));check(f.reminderSaved(42));check(f.stage==TourFlow.SAVE);check(!f.saved(43));check(f.saved(42));check(f.stage==TourFlow.SEARCH);f.next();check(f.stage==TourFlow.SEARCH_TEXT);f.next();check(f.stage==TourFlow.CALENDAR);f.next();check(f.stage==TourFlow.DONE);f.next();check(f.stage==TourFlow.DONE);f.stop();check(f.stage==0&&f.note==0);
  for(int s=-2;s<16;s++)for(long id:new long[]{-1,0,42}){f.restore(s,id);boolean valid=s>=1&&s<=TourFlow.DONE&&(!(s>=TourFlow.WRITE&&s<=TourFlow.SAVE)||id>0);check(f.stage==(valid?s:0));}
  for(int s=TourFlow.EMOJI;s<=TourFlow.REMINDER;s++){f.restore(s,42);f.next();check(f.stage==s+1);}
  System.out.println("PASS "+checks+" live tour state, actual action and restore checks");
 }
}
