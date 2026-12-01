package ua.notatky.app;
import java.util.Arrays;
public class EveryVideoClipTest {
 static void eq(int[] actual,int s,int e){if(!Arrays.equals(actual,new int[]{s,e}))throw new AssertionError(Arrays.toString(actual));}
 public static void main(String[] args){
  eq(VideoRules.clip(9000,0,0),0,9000);
  eq(VideoRules.clip(10000,0,0),0,10000);
  eq(VideoRules.clip(30000,0,0),0,10000);
  eq(VideoRules.clip(9000,VideoRules.parseSeconds("6.31"),VideoRules.parseSeconds("8,25")),6310,8250);
  eq(VideoRules.moveStart(9000,new int[]{0,9000},6310),6310,9000);
  eq(VideoRules.moveStart(30000,new int[]{0,10000},6310),6310,10000);
  eq(VideoRules.clip(30000,6310,16310),6310,16310);
  eq(VideoRules.clip(30000,6310,17000),6310,16310);
  eq(VideoRules.clip(100,0,0),0,100);
  eq(VideoRules.clip(9000,1500,6500),1500,6500); // existing selection restored
  int count=10;
  for(int d:new int[]{1,100,249,250,251,1000,9000,10000,10001,30000,180000,Integer.MAX_VALUE}){
   int[] initial=VideoRules.clip(d,0,0); int min=Math.min(250,d);
   for(int i=0;i<=100;i++){
    int start=(int)((long)(d-min)*i/100);int[] moved=VideoRules.moveStart(d,initial,start);
    if(moved[0]!=start||moved[1]>d||moved[1]-start<min||moved[1]-start>10000)throw new AssertionError("start range");
    int max=VideoRules.maximumEnd(d,start);
    if(max<start+min||max>d||max-start>10000)throw new AssertionError("end slider range");
    eq(VideoRules.clip(d,start,max),start,max);count++;
   }
  }
  System.out.println("PASS "+count+" all-duration, explicit start/end, existing selection and boundary checks");
 }
}
