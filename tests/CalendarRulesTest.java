package ua.notatky.app;
import java.time.*;
public class CalendarRulesTest {
 public static void main(String[] args){ZoneId z=ZoneId.of("Europe/Berlin");int n=0;for(int y=2000;y<=2100;y++)for(int m=1;m<=12;m++){YearMonth ym=YearMonth.of(y,m);int off=CalendarRules.offset(ym),rows=CalendarRules.rows(ym);if(off<0||off>6||rows<4||rows>6||off+ym.lengthOfMonth()>rows*7||off+ym.lengthOfMonth()<=(rows-1)*7)throw new AssertionError("grid");n++;}LocalDate spring=LocalDate.of(2026,3,29),fall=LocalDate.of(2026,10,25);if(CalendarRules.start(spring.plusDays(1),z)-CalendarRules.start(spring,z)!=23*3600000L||CalendarRules.start(fall.plusDays(1),z)-CalendarRules.start(fall,z)!=25*3600000L)throw new AssertionError("DST");System.out.println("PASS "+n+" month grids, leap years and 23/25-hour local days");}
}
