package ua.notatky.app;

import android.animation.ValueAnimator;
import android.view.*;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import java.time.YearMonth;
import java.util.function.Consumer;
import java.util.function.Function;

/** Three adjacent real calendar pages, translated together throughout the drag. */
final class MonthPager extends FrameLayout {
 private final Function<YearMonth,View> build;
 private final Consumer<YearMonth> selected;
 private final int slop,fling;
 private YearMonth month;
 private final View[] pages=new View[3];
 private float startX,startY,shift;
 private boolean dragging,vertical;
 private int pointer=-1;
 private VelocityTracker tracker;
 private ValueAnimator animation;
 MonthPager(MainActivity a,Function<YearMonth,View> build,Consumer<YearMonth> selected){super(a);this.build=build;this.selected=selected;ViewConfiguration config=ViewConfiguration.get(a);slop=config.getScaledTouchSlop();fling=Math.max(config.getScaledMinimumFlingVelocity(),a.dp(650));setClipChildren(true);setClipToPadding(true);}
 void setMonth(YearMonth value){cancelAnimation();release();month=value;rebuild();}
 private void rebuild(){removeAllViews();shift=0;for(int i=0;i<3;i++){pages[i]=build.apply(month.plusMonths(i-1));addView(pages[i],new LayoutParams(-1,-2));pages[i].setImportantForAccessibility(i==1?IMPORTANT_FOR_ACCESSIBILITY_AUTO:IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);}position();selected.accept(month);}
 private void position(){for(int i=0;i<3;i++)if(pages[i]!=null)pages[i].setTranslationX((i-1)*getWidth()+shift);}
 @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);if(w!=oldw){cancelAnimation();release();shift=0;position();}}
 private void begin(MotionEvent e){release();pointer=e.getPointerId(0);startX=e.getX();startY=e.getY();tracker=VelocityTracker.obtain();tracker.addMovement(e);}
 private void release(){dragging=false;vertical=false;pointer=-1;if(tracker!=null){tracker.recycle();tracker=null;}}
 private void cancelAnimation(){if(animation!=null){ValueAnimator old=animation;animation=null;old.removeAllListeners();old.removeAllUpdateListeners();old.cancel();}}
 @Override public boolean onInterceptTouchEvent(MotionEvent e){if(animation!=null)return true;switch(e.getActionMasked()){
 case MotionEvent.ACTION_DOWN:begin(e);return false;
 case MotionEvent.ACTION_MOVE:if(pointer<0||vertical)return false;int i=e.findPointerIndex(pointer);if(i<0)return false;float x=e.getX(i)-startX,y=e.getY(i)-startY;if(Math.abs(y)>slop&&Math.abs(y)>=Math.abs(x)){vertical=true;return false;}if(MonthSwipeRules.horizontal(x,y,slop)){dragging=true;getParent().requestDisallowInterceptTouchEvent(true);return true;}return false;
 case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:release();return false;
 default:return false;}}
 @Override public boolean onTouchEvent(MotionEvent e){if(animation!=null)return true;int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){begin(e);return true;}if(pointer<0)return true;int i=e.findPointerIndex(pointer);if(tracker!=null)tracker.addMovement(e);if(action==MotionEvent.ACTION_MOVE&&i>=0){float dx=e.getX(i)-startX,dy=e.getY(i)-startY;if(!dragging&&!vertical){if(Math.abs(dy)>slop&&Math.abs(dy)>=Math.abs(dx))vertical=true;else if(MonthSwipeRules.horizontal(dx,dy,slop)){dragging=true;getParent().requestDisallowInterceptTouchEvent(true);}}if(dragging){shift=MonthSwipeRules.offset(dx,getWidth());position();}return true;}if(action==MotionEvent.ACTION_POINTER_UP&&e.getPointerId(e.getActionIndex())==pointer){finish(0);return true;}if(action==MotionEvent.ACTION_UP){float velocity=0;if(tracker!=null){tracker.computeCurrentVelocity(1000);velocity=tracker.getXVelocity(pointer);}int dir=dragging?MonthSwipeRules.destination(shift,velocity,getWidth(),fling):0;finish(dir);return true;}if(action==MotionEvent.ACTION_CANCEL){finish(0);return true;}return true;}
 private void finish(int dir){release();getParent().requestDisallowInterceptTouchEvent(false);settle(dir);}
 void move(int direction){if(animation==null&&!dragging&&month!=null)settle(direction);}
 private void settle(int direction){float target=-direction*getWidth();if(shift==target){if(direction!=0){month=month.plusMonths(direction);rebuild();}return;}ValueAnimator run=ValueAnimator.ofFloat(shift,target);animation=run;run.setDuration(240);run.setInterpolator(new DecelerateInterpolator());run.addUpdateListener(v->{shift=(Float)v.getAnimatedValue();position();});run.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator a){if(animation!=run)return;animation=null;if(direction!=0){month=month.plusMonths(direction);rebuild();}else{shift=0;position();}}});run.start();}
 @Override protected void onDetachedFromWindow(){cancelAnimation();release();shift=0;position();super.onDetachedFromWindow();}
}
