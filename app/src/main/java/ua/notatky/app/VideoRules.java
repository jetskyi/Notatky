package ua.notatky.app;
final class VideoRules {
 static final int MAX_CLIP=10000, MAX_SOURCE=Integer.MAX_VALUE;
 static int[] clip(int duration,int start,int end){if(duration<=0||duration>MAX_SOURCE)throw new IllegalArgumentException("duration");int min=Math.min(250,duration);start=Math.max(0,Math.min(start,duration-min));end=end<=0?(int)Math.min(duration,(long)start+MAX_CLIP):Math.max(start+min,Math.min(end,(int)Math.min(duration,(long)start+MAX_CLIP)));return new int[]{start,end};}
 static int maximumEnd(int duration,int start){return (int)Math.min((long)duration,(long)start+MAX_CLIP);}
 // Keep the end unchanged when possible; otherwise move it just enough to stay valid.
 static int[] moveStart(int duration,int[] current,int start){return clip(duration,start,current[1]);}
 static int parseSeconds(String s){try{return new java.math.BigDecimal(s.trim().replace(',','.')).movePointRight(3).setScale(0,java.math.RoundingMode.HALF_UP).intValueExact();}catch(Exception e){throw new IllegalArgumentException("seconds",e);}}
 static boolean durationAllowed(long ms){return ms>0&&ms<=10000;}
 // Crop to the card's aspect ratio within the previously selected crop.
 static double[] region(int w,int h,int vw,int vh,int zoom,int x,int y){
  int[] r=CoverRules.crop(w,h,zoom,x,y);double rw=r[2],rh=r[3],left=r[0],top=r[1];double aspect=(double)vw/vh;
  if(rw/rh>aspect){double n=rh*aspect;left+=(rw-n)/2;rw=n;}else{double n=rw/aspect;top+=(rh-n)/2;rh=n;}
  return new double[]{left/w,top/h,rw/w,rh/h};
 }
}
