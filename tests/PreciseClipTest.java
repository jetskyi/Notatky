package ua.notatky.app;
public class PreciseClipTest {
 public static void main(String[] args){
  int count=0;
  for(String value:new String[]{"6.31","6,31"," 6.310 ","6.3099"}){if(VideoRules.parseSeconds(value)!=6310)throw new AssertionError("exact timestamp");count++;}
  for(int d:new int[]{1,249,250,9000,10000}){if(!VideoRules.durationAllowed(d))throw new AssertionError("short video within clip limit");count++;}
  for(int d:new int[]{10001,30000,180000,600000,Integer.MAX_VALUE}){if(VideoRules.durationAllowed(d))throw new AssertionError("long video");int[] r=VideoRules.clip(d,6310,15060);if(r[0]!=6310||r[1]-r[0]>10000||r[1]>d)throw new AssertionError("range");count++;}
  int[] r=VideoRules.clip(30000,VideoRules.parseSeconds("6.31"),VideoRules.parseSeconds("6.31")+VideoRules.parseSeconds("8.75"));if(r[0]!=6310||r[1]!=15060)throw new AssertionError("precise selection");count++;
  for(String value:new String[]{"",".","6..31","abc","99999999999"}){try{VideoRules.parseSeconds(value);throw new AssertionError("invalid");}catch(IllegalArgumentException expected){}count++;}
  for(int d:new int[]{30000,180000,600000,Integer.MAX_VALUE})for(int i=0;i<1000;i++){int start=(int)((long)(d-250)*i/999),end=(int)Math.min((long)d,(long)start+10000);int[] clip=VideoRules.clip(d,start,end);if(clip[0]!=start||clip[1]!=end||clip[1]-clip[0]>10000)throw new AssertionError("large input range");count++;}
  System.out.println("PASS "+count+" exact timestamp, long source and short-source range cases");
 }
}
