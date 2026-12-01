package ua.notatky.app;
public final class TrashRulesTest {
 public static void main(String[] args){long now=1_800_000_000_000L,day=TrashRules.DAY;
  assert TrashRules.cutoff(now)==now-14*day;
  assert TrashRules.expiry(now)==now+14*day;
  assert TrashRules.daysLeft(now,now)==14;
  assert TrashRules.daysLeft(0,now)==14;
  assert TrashRules.daysLeft(now,now+1)==14;
  assert TrashRules.daysLeft(now,now+day)==13;
  assert TrashRules.daysLeft(now,now+14*day-1)==1;
  assert TrashRules.daysLeft(now,now+14*day)==0;
  assert TrashRules.restoredTimestamp(false,now,now)==0;
  assert TrashRules.restoredTimestamp(true,0,now)==now;
  assert TrashRules.restoredTimestamp(true,now-day,now)==now-day;
  assert TrashRules.restoredTimestamp(true,now+day,now)==now;
  System.out.println("PASS 11 retention, expiry and legacy-backup assertions");
 }
}
