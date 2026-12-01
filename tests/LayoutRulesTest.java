package ua.notatky.app;
import java.time.*;
public class LayoutRulesTest {
 public static void main(String[] args){int months=0,pins=0;for(int y=1900;y<=2100;y++)for(int m=1;m<=12;m++){YearMonth ym=YearMonth.of(y,m);int count=0;for(int row=0;row<CalendarRules.displayRows();row++)for(int col=0;col<7;col++){int d=row*7+col-CalendarRules.offset(ym)+1;if(d>=1&&d<=ym.lengthOfMonth())count++;}if(CalendarRules.displayRows()!=6||count!=ym.lengthOfMonth())throw new AssertionError("month grid");months++;}for(int n=1;n<=1000;n++)for(boolean pinned:new boolean[]{false,true})for(boolean group:new boolean[]{false,true}){if(PinRules.showCardPin(pinned,group,n)!=(pinned&&(!group||n==1)))throw new AssertionError("pin visibility");pins++;}System.out.println("PASS "+months+" fixed six-row month grids and "+pins+" pin visibility cases");}
}
