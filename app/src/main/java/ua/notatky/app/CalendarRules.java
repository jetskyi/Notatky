package ua.notatky.app;
import java.time.*;
final class CalendarRules {
 static long start(LocalDate day,ZoneId zone){return day.atStartOfDay(zone).toInstant().toEpochMilli();}
 static boolean isPast(long due,long done,long now){return done!=0||due<=now;}
 static int offset(YearMonth month){return month.atDay(1).getDayOfWeek().getValue()-1;}
 static int displayRows(){return 6;}
 static int rows(YearMonth month){return (offset(month)+month.lengthOfMonth()+6)/7;}
}
