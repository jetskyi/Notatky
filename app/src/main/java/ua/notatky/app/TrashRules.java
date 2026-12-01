package ua.notatky.app;

/** Retention is 14 complete days, measured from the time of moving to trash. */
final class TrashRules {
 static final long DAY=86_400_000L, RETENTION=14*DAY;
 private TrashRules(){}
 static long cutoff(long now){return now-RETENTION;}
 static long expiry(long deletedAt){return deletedAt>Long.MAX_VALUE-RETENTION?Long.MAX_VALUE:deletedAt+RETENTION;}
 static int daysLeft(long deletedAt,long now){if(deletedAt<=0)return 14;long left=expiry(deletedAt)-now;if(left<=0)return 0;return (int)Math.min(14,(left-1)/DAY+1);}
 static long restoredTimestamp(boolean deleted,long timestamp,long now){return !deleted?0:timestamp<=0?now:Math.min(timestamp,now);}
}
