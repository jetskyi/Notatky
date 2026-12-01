package ua.notatky.app;
/** Pure state transitions for the live tour. No data writes or automatic actions. */
final class TourFlow {
 static final int OFF=0,CREATE=1,WRITE=2,EMOJI=3,MEDIA=4,STAR=5,PIN=6,REMINDER=7,SAVE=8,SEARCH=9,SEARCH_TEXT=10,CALENDAR=11,DONE=12;
 int stage=OFF;long note;
 void start(){stage=CREATE;note=0;}void stop(){stage=OFF;note=0;}
 void restore(int s,long id){if(s<CREATE||s>DONE||(s>=WRITE&&s<=SAVE&&id<=0)){stop();return;}stage=s;note=id;}
 boolean isEditorStage(){return stage>=WRITE&&stage<=SAVE;}
 void next(){if(stage>=CREATE&&stage<DONE)stage++;}
 boolean created(long id){if(stage!=CREATE||id<=0)return false;note=id;next();return true;}
 boolean mediaSaved(long id,boolean emoji){if(id!=note||stage!=(emoji?EMOJI:MEDIA))return false;next();return true;}
 boolean flag(long id,String key){if(id!=note||!(stage==STAR&&"starred".equals(key)||stage==PIN&&"pinned".equals(key)))return false;next();return true;}
 boolean reminderSaved(long id){if(id!=note||stage!=REMINDER)return false;next();return true;}
 boolean saved(long id){if(id!=note||stage!=SAVE)return false;next();return true;}
}
