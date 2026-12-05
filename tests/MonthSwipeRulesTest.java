package ua.notatky.app;
public final class MonthSwipeRulesTest {
 public static void main(String[] args){int checks=0;for(int width:new int[]{240,360,720,1080}){for(int sign:new int[]{-1,1}){check(MonthSwipeRules.horizontal(sign*25,3,8));check(!MonthSwipeRules.horizontal(sign*25,30,8));check(!MonthSwipeRules.horizontal(sign*5,0,8));check(MonthSwipeRules.offset(sign*width*2,width)==sign*width);check(MonthSwipeRules.destination(sign*width*.5f,0,width,650)==-sign);check(MonthSwipeRules.destination(sign*width*.15f,0,width,650)==0);check(MonthSwipeRules.destination(sign*width*.15f,sign*900,width,650)==-sign);check(MonthSwipeRules.destination(sign*width*.15f,-sign*900,width,650)==0);check(MonthSwipeRules.destination(sign*width*.03f,sign*900,width,650)==0);checks+=9;}}check(MonthSwipeRules.destination(0,0,0,650)==0);System.out.println((checks+1)+" checks passed");}
 static void check(boolean yes){if(!yes)throw new AssertionError();}
}
