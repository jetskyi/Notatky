package ua.notatky.app;

/** Vertical note scrolling without changing text selection or the IME. */
final class NoteScrollRules {
 static final int WAIT=0,DRAG=1,PASS=2;
 private NoteScrollRules(){}
 static int gesture(float dx,float dy,int slop,long elapsed,int longPress){
  if(!Float.isFinite(dx)||!Float.isFinite(dy)||elapsed>=longPress)return PASS;
  float x=Math.abs(dx),y=Math.abs(dy);int threshold=Math.max(1,slop);
  if(y>threshold&&y>x)return DRAG;
  if(x>threshold&&x>=y)return PASS;
  return WAIT;
 }
 static int maxScroll(int content,int top,int bottom,int viewport){long range=(long)Math.max(0,content)+Math.max(0,top)+Math.max(0,bottom)-Math.max(0,viewport);return (int)Math.max(0,Math.min(Integer.MAX_VALUE,range));}
 static int clamp(long y,int range){return (int)Math.max(0,Math.min(Math.max(0,range),y));}
 static int dragPosition(int start,float dy,int range){return Float.isFinite(dy)?clamp((long)start-Math.round(dy),range):clamp(start,range);}
 static int flingVelocity(float fingerY,int minimum,int maximum){if(!Float.isFinite(fingerY))return 0;int cap=Math.max(0,maximum);int speed=Math.round(-fingerY);if(Math.abs((long)speed)<Math.max(1,minimum))return 0;return Math.max(-cap,Math.min(cap,speed));}
}
