package ua.notatky.app;
public class VideoRulesTest {
 public static void main(String[] args){
  for(long n:new long[]{-1,0,10001,Long.MAX_VALUE})if(VideoRules.durationAllowed(n))throw new AssertionError("duration invalid");
  for(long n:new long[]{1,9999,10000})if(!VideoRules.durationAllowed(n))throw new AssertionError("duration valid");
  int count=0;
  for(int w:new int[]{1,320,640,1080,1920})for(int h:new int[]{1,240,480,1080,1920})for(int vw:new int[]{100,320,1000})for(int vh:new int[]{40,100,300})for(int z:new int[]{0,50,100})for(int x:new int[]{0,50,100})for(int y:new int[]{0,50,100}){double[] r=VideoRules.region(w,h,vw,vh,z,x,y);if(r[0]<-1e-8||r[1]<-1e-8||r[2]<=0||r[3]<=0||r[0]+r[2]>1.0000001||r[1]+r[3]>1.0000001||Math.abs(r[2]*w/(r[3]*h)-(double)vw/vh)>1e-7)throw new AssertionError("crop");count++;}
  System.out.println("PASS video duration boundary and "+count+" video crop cases");
 }
}
