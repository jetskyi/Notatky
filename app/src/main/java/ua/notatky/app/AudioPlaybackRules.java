package ua.notatky.app;
/** Coordinates and paragraph selection shared by touch and rendering. */
final class AudioPlaybackRules {
 static float ratio(float x,float left,float right){return Math.max(0,Math.min(1,(x-left)/Math.max(1,right-left)));}
 static float thumb(float left,float right,long current,long duration){return left+(right-left)*Math.max(0,Math.min(1,current/(float)Math.max(1,duration)));}
 static int paragraphPosition(String text,int offset){int p=Math.max(0,Math.min(text.length(),offset));if(p==text.length())return p;int start=text.lastIndexOf('\n',p-1)+1;int end=text.indexOf('\n',p);if(end<0)end=text.length();else end++;return p-start<=end-p?start:end;}
}
