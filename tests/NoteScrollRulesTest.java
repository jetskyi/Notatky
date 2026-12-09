package ua.notatky.app;
import java.util.Random;
public final class NoteScrollRulesTest {
 static int checks;
 static void ok(boolean b,String m){checks++;if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  ok(NoteScrollRules.gesture(0,3,8,20,500)==NoteScrollRules.WAIT,"tap");
  ok(NoteScrollRules.gesture(3,30,8,20,500)==NoteScrollRules.DRAG,"up/down drag");
  ok(NoteScrollRules.gesture(50,5,8,20,500)==NoteScrollRules.PASS,"horizontal selection");
  ok(NoteScrollRules.gesture(0,30,8,500,500)==NoteScrollRules.PASS,"long press remains native");
  ok(NoteScrollRules.maxScroll(2000,12,12,700)==1324,"long note range");
  ok(NoteScrollRules.maxScroll(10,12,12,700)==0,"short note range");
  ok(NoteScrollRules.maxScroll(Integer.MAX_VALUE,100,100,0)==Integer.MAX_VALUE,"overflow safe");
  ok(NoteScrollRules.dragPosition(100,-50,500)==150,"upward swipe");
  ok(NoteScrollRules.dragPosition(100,50,500)==50,"downward swipe");
  ok(NoteScrollRules.flingVelocity(-2000,50,1000)==1000,"upward fling clamped");
  ok(NoteScrollRules.flingVelocity(2000,50,1000)==-1000,"downward fling clamped");
  ok(NoteScrollRules.flingVelocity(10,50,1000)==0,"no fling below threshold");
  ok(NoteScrollRules.flingVelocity(Float.NaN,50,1000)==0,"invalid velocity");
  Random r=new Random(17);for(int i=0;i<1000;i++){int max=r.nextInt(50000),start=r.nextInt(max+1);float dy=r.nextFloat()*200000-100000;int pos=NoteScrollRules.dragPosition(start,dy,max);ok(pos>=0&&pos<=max,"bounded drag");ok(dy<0?pos>=start:pos<=start,"drag direction");int vel=NoteScrollRules.flingVelocity(dy,50,8000);ok(Math.abs(vel)<=8000,"bounded fling");ok(vel==0||Math.signum(vel)==-Math.signum(dy),"fling direction");}
  System.out.println("PASS "+checks+" scroll-rule assertions");
 }
}
