package ua.notatky.app;
public class PinCalendarTest {
 public static void main(String[] args){int cases=0;for(int n=1;n<=1000;n++)for(boolean pin:new boolean[]{false,true})for(boolean collapsed:new boolean[]{false,true}){boolean header=PinRules.showHeader(pin,n);if(header!=(!pin||n>=2)||PinRules.showItems(header,collapsed)!=(!collapsed||pin&&n==1))throw new AssertionError("group");cases++;}for(long due:new long[]{999,1000,1001})for(long done:new long[]{0,1,2}){if(CalendarRules.isPast(due,done,1000)!=(done!=0||due<=1000))throw new AssertionError("calendar");cases++;}System.out.println("PASS "+cases+" pinned group visibility and reminder time/status combinations");}
}
