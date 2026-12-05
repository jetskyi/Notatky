package ua.notatky.app;
/** Pure gesture decisions, independent of the Android view lifecycle. */
final class MonthSwipeRules {
 private MonthSwipeRules(){}
 static boolean horizontal(float x,float y,float slop){return Math.abs(x)>slop&&Math.abs(x)>Math.abs(y)*1.25f;}
 static float offset(float x,float width){return Math.max(-width,Math.min(width,x));}
 static int destination(float x,float velocity,float width,float fling){if(width<=0)return 0;boolean distance=Math.abs(x)>=width*.33f;boolean quick=Math.abs(x)>=width*.08f&&Math.abs(velocity)>=fling&&Math.signum(x)==Math.signum(velocity);return distance||quick?(x<0?1:-1):0;}
}
