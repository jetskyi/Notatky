package ua.notatky.app;

/** Deterministic hue-derived scheme; no Android dependency, safe to use in previews. */
final class ThemePalette {
 private ThemePalette(){}
 static int mix(int a,int b,int percent){int p=Math.max(0,Math.min(100,percent)),r=0xff000000;for(int s:new int[]{0,8,16})r|=(((a>>>s&255)*(100-p)+(b>>>s&255)*p+50)/100)<<s;return r;}
 static int seed(String value,int base){long raw=Long.parseLong(value,16);return value.length()==6?0xff000000|(int)raw:mix(base,0xff000000|(int)(raw>>>8),(int)Math.round((raw&255)*100.0/255));}
 private static double[] hsl(int rgb){double r=(rgb>>>16&255)/255.,g=(rgb>>>8&255)/255.,b=(rgb&255)/255.;double max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b)),d=max-min,l=(max+min)/2;double h=0,s=0;if(d>0){s=d/(1-Math.abs(2*l-1));h=max==r?((g-b)/d)%6:max==g?(b-r)/d+2:(r-g)/d+4;h=(h*60+360)%360;}return new double[]{h,s,l};}
 private static int tone(double h,double s,double l){h=(h%360+360)%360;s=Math.max(0,Math.min(1,s));l=Math.max(0,Math.min(1,l));double c=(1-Math.abs(2*l-1))*s,x=c*(1-Math.abs((h/60)%2-1)),m=l-c/2;double r=0,g=0,b=0;if(h<60){r=c;g=x;}else if(h<120){r=x;g=c;}else if(h<180){g=c;b=x;}else if(h<240){g=x;b=c;}else if(h<300){r=x;b=c;}else{r=c;b=x;}return 0xff000000|((int)Math.round((r+m)*255)<<16)|((int)Math.round((g+m)*255)<<8)|(int)Math.round((b+m)*255);}
 static int accessible(int fg,int bg){if(AppearanceStyle.contrast(fg,bg)>=4.5)return fg;int white=0xffffffff,black=0xff000000;int end=AppearanceStyle.contrast(white,bg)>=AppearanceStyle.contrast(black,bg)?white:black;for(int i=1;i<=100;i++){int v=mix(fg,end,i);if(AppearanceStyle.contrast(v,bg)>=4.5)return v;}return end;}
 static int[] generate(int seed,boolean dark,boolean pixel){double[] v=hsl(seed);double h=v[0],s=v[1];double tint=s<.035?0:Math.min(pixel?.60:.48,.16+s*.35);double accentSat=s<.035?0:Math.max(.35,Math.min(1,s));int[] p=new int[AppearanceStyle.ROLES];
  p[AppearanceStyle.BG]=tone(h,tint,dark?(pixel?.075:.125):.93);
  p[AppearanceStyle.CARD]=tone(h,tint,dark?(pixel?.13:.19):.985);
  p[AppearanceStyle.TOP]=tone(h,tint,dark?(pixel?.10:.095):.89);
  p[AppearanceStyle.BOTTOM]=p[AppearanceStyle.TOP];
  p[AppearanceStyle.DIVIDER]=tone(h,tint,dark?.29:.75);
  int card=p[AppearanceStyle.CARD],top=p[AppearanceStyle.TOP],bg=p[AppearanceStyle.BG],worst=dark?card:top;
  p[AppearanceStyle.TEXT]=accessible(tone(h,tint*.28,dark?.94:.13),worst);
  p[AppearanceStyle.MUTED]=accessible(tone(h,tint*.35,dark?.73:.37),worst);
  int rawAccent=tone(h,accentSat,dark?Math.max(.60,v[2]):Math.min(.43,v[2]));
  p[AppearanceStyle.ACCENT]=accessible(rawAccent,worst);
  p[AppearanceStyle.TITLE]=accessible(tone(h,accentSat*.65,dark?.88:.26),worst);
  p[AppearanceStyle.ICON]=accessible(rawAccent,worst);
  // Complementary/split-complementary detail in the cyberpunk family; analogous in standard.
  double secondary=h+(pixel?150:30);p[AppearanceStyle.FOLDER]=accessible(tone(secondary,accentSat,dark?.70:.33),worst);
  p[AppearanceStyle.BUTTON]=seed;
  if(AppearanceStyle.contrast(p[AppearanceStyle.BUTTON],bg)<2)p[AppearanceStyle.BUTTON]=tone(h,accentSat,dark?.60:.35);
  return p;
 }
}
