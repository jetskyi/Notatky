package ua.notatky.app;

import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;

/** A guided tour of the real views, never a simulated screen or WebView. */
final class LiveTour {
 final MainActivity a; final Guide language;
 static final String PREF="live_tour_v1";
 final TourFlow flow=new TourFlow();
 FrameLayout host; Spotlight shade; LinearLayout tip; View target; View second;
 View plus,more,star,pin,alarm,save,search,calendar;
 boolean focused=true; int generation;
 LiveTour(MainActivity a){this.a=a;language=new Guide(a);}
 String tr(int id){return language.tr(id);}
 boolean active(){return flow.stage!=TourFlow.OFF;}
 boolean at(int stage,long id){return flow.stage==stage&&flow.note==id;}
 void dialogHint(LinearLayout panel,int string){TextView hint=a.text(tr(string),13,a.MUT);hint.setPadding(a.dp(6),a.dp(4),a.dp(6),a.dp(6));a.add(panel,hint);}
 boolean shouldStart(){return !"done".equals(Prefs.get(a,PREF,""));}
 void start(){if(active())return;flow.start();refresh();}
 void restore(Bundle b){if(b==null)return;flow.restore(b.getInt("tour_stage",0),b.getLong("tour_note",0));if(flow.stage==TourFlow.SEARCH_TEXT)flow.stage=TourFlow.SEARCH;refresh();}
 void saveState(Bundle b){b.putInt("tour_stage",flow.stage);b.putLong("tour_note",flow.note);}
 void finish(){if(!active())return;flow.stop();detach();Prefs.set(a,PREF,"done");a.askNotificationPermission();}
 void interrupt(){flow.stop();detach();}
 void detach(){generation++;if(host!=null){if(shade!=null)host.removeView(shade);if(tip!=null)host.removeView(tip);}host=null;shade=null;tip=null;target=null;second=null;}
 void screenChanged(){detach();plus=more=star=pin=alarm=save=search=calendar=null;}
 void created(long id){if(flow.created(id))refresh();}
 void wrote(){if(flow.stage!=TourFlow.WRITE)return;if(a.editor==null||a.titleEditor==null)return;if(a.editor.getText().toString().trim().isEmpty()&&a.titleEditor.getText().toString().trim().isEmpty()){a.toast(tr(R.string.tour_enter_text));return;}a.flush();a.hideKeyboardIfPresent();flow.next();refresh();}
 void mediaSaved(long id,boolean emoji){if(flow.mediaSaved(id,emoji))refresh();}
 boolean reminderSaved(long id){if(!flow.reminderSaved(id))return false;refresh();return true;}
 void flag(long id,String key){if(flow.flag(id,key))refresh();}
 void saved(long id){if(flow.saved(id))refresh();else if(active()&&flow.isEditorStage())finish();}
 void searchOpened(){if(flow.stage==TourFlow.SEARCH){flow.next();refresh();}}
 void calendarOpened(){if(flow.stage==TourFlow.CALENDAR){flow.next();refresh();}}
 void focus(boolean value){focused=value;if(!value){detach();}else refresh();}
 void refresh(){detach();if(!active()||!focused||a.isFinishing()||a.isDestroyed()||a.screen==null)return;final FrameLayout current=a.screen;final int g=generation;current.post(()->{if(g!=generation||current!=a.screen||!active()||!focused||a.isDestroyed())return;show(current);});}
 void skipStep(){if(flow.stage==TourFlow.WRITE){wrote();return;}if(flow.stage==TourFlow.SEARCH_TEXT){a.hideKeyboardIfPresent();flow.next();a.query="";a.home();return;}if(flow.stage==TourFlow.EMOJI||flow.stage==TourFlow.MEDIA||flow.stage==TourFlow.STAR||flow.stage==TourFlow.PIN||flow.stage==TourFlow.REMINDER){flow.next();refresh();}}
 void show(FrameLayout current){
  int stage=flow.stage;int title=R.string.guide_notes,description=R.string.guide_anim_0_0;View anchor=null,extra=null;boolean next=false;
  if(flow.isEditorStage()&&(a.active!=flow.note||!a.editing)){interrupt();return;}
  switch(stage){
   case TourFlow.CREATE: anchor=plus;description=R.string.tour_create;break;
   case TourFlow.WRITE: anchor=a.editor;extra=a.titleEditor;description=R.string.tour_write;next=true;break;
   case TourFlow.EMOJI: anchor=more;title=R.string.guide_media;description=R.string.tour_emoji;next=true;break;
   case TourFlow.MEDIA: anchor=more;title=R.string.guide_media;description=R.string.tour_media;next=true;break;
   case TourFlow.STAR: anchor=star;title=R.string.guide_flags;description=R.string.tour_star;next=true;break;
   case TourFlow.PIN: anchor=pin;title=R.string.guide_flags;description=R.string.tour_pin;next=true;break;
   case TourFlow.REMINDER: anchor=alarm;title=R.string.guide_reminders;description=R.string.tour_reminder;next=true;break;
   case TourFlow.SAVE: anchor=save;description=R.string.tour_save;break;
   case TourFlow.SEARCH: anchor=search;title=R.string.guide_search;description=R.string.tour_search;break;
   case TourFlow.SEARCH_TEXT: anchor=a.bar.getChildAt(1);title=R.string.guide_search;description=R.string.tour_search_text;next=true;break;
   case TourFlow.CALENDAR: anchor=calendar;title=R.string.guide_calendar;description=R.string.tour_calendar;break;
   case TourFlow.DONE: title=R.string.tour_complete;description=R.string.tour_complete_desc;break;
   default:return;
  }
  if(stage!=TourFlow.DONE&&(anchor==null||!anchor.isAttachedToWindow()))return;
  host=current;target=anchor;second=extra;
  shade=new Spotlight();shade.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);shade.setElevation(a.dp(20));host.addView(shade,new FrameLayout.LayoutParams(-1,-1));
  tip=a.column();tip.setPadding(a.dp(14),a.dp(10),a.dp(14),a.dp(8));android.graphics.drawable.GradientDrawable bg=a.bg(a.CARD,12);bg.setStroke(a.dp(1),a.ACC);tip.setBackground(bg);tip.setElevation(a.dp(24));tip.setClickable(true);
  TextView progress=a.text(tr(R.string.guide_anim_step)+" "+Math.min(stage,11)+" / 11",12,a.ACC);progress.setPadding(0,0,0,0);if(stage!=TourFlow.DONE)a.add(tip,progress);
  TextView heading=a.text(tr(title),16,a.INK);heading.setTypeface(null,Typeface.BOLD);heading.setPadding(0,a.dp(2),0,0);a.add(tip,heading);
  String msg=tr(description);if(stage==TourFlow.EMOJI||stage==TourFlow.MEDIA)msg=msg+"\n"+a.tr(stage==TourFlow.EMOJI?R.string.s038:R.string.s039);
  TextView detail=a.text(msg,14,a.INK);detail.setPadding(0,a.dp(5),0,a.dp(5));a.add(tip,detail);
  LinearLayout controls=a.row();Button skip=a.button(tr(stage==TourFlow.DONE?R.string.s058:R.string.tour_skip),this::finish);skip.setTextColor(a.MUT);a.flex(controls,skip);
  if(next){Button forward=a.button(tr(R.string.guide_next),this::skipStep);forward.setBackground(a.bg(0xff008579,7));forward.setTextColor(Color.WHITE);a.flex(controls,forward);}a.add(tip,controls);
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-2,Gravity.TOP);lp.setMargins(a.dp(12),0,a.dp(12),0);host.addView(tip,lp);tip.setAlpha(0f);tip.setScaleX(.98f);tip.setScaleY(.98f);tip.animate().alpha(1).scaleX(1).scaleY(1).setDuration(180).start();
  tip.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->position());shade.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->position());position();tip.announceForAccessibility(tr(title)+". "+msg);
 }
 RectF bounds(View v){Rect r=new Rect();if(v==null||!v.getLocalVisibleRect(r))return new RectF();int[] loc=new int[2],base=new int[2];v.getLocationOnScreen(loc);host.getLocationOnScreen(base);r.offset(loc[0]-base[0],loc[1]-base[1]);return new RectF(r);}
 RectF hole(){RectF result=new RectF();if(host==null||target==null)return result;result=bounds(target);if(second!=null)result.union(bounds(second));if(result.isEmpty())return result;result.inset(-a.dp(3),-a.dp(3));if(!result.intersect(0,0,host.getWidth(),host.getHeight()))result.setEmpty();return result;}
 void position(){if(host==null||tip==null)return;int height=host.getHeight(),h=tip.getHeight();if(height<=0||h<=0)return;RectF r=hole();int gap=a.dp(10);int y;if(r.isEmpty())y=(height-h)/2;else if(r.bottom+gap+h<=height)y=(int)r.bottom+gap;else if(r.top-gap-h>=0)y=(int)r.top-gap-h;else if(flow.stage==TourFlow.WRITE)y=Math.max(0,height-h-gap);else y=Math.max(0,(height-h)/2);tip.setY(Math.max(0,Math.min(height-h,y)));if(shade!=null)shade.invalidate();}
 final class Spotlight extends View {
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); boolean pass; final long started=SystemClock.uptimeMillis();
  Spotlight(){super(a);setFocusable(false);setClickable(false);}
  @Override protected void onDraw(Canvas c){super.onDraw(c);RectF r=hole();c.save();if(!r.isEmpty()){Path path=new Path();path.addRoundRect(r,a.dp(9),a.dp(9),Path.Direction.CW);c.clipOutPath(path);}c.drawColor(a.dark?0x78000000:0x66000000);c.restore();if(!r.isEmpty()){p.setStyle(Paint.Style.STROKE);p.setColor(a.ACC);p.setStrokeWidth(a.dp(2));c.drawRoundRect(r,a.dp(9),a.dp(9),p);if(flow.stage!=TourFlow.WRITE&&flow.stage!=TourFlow.SEARCH_TEXT){float phase=((SystemClock.uptimeMillis()-started)%1500)/1500f;RectF outer=new RectF(r);outer.inset(-a.dp(7)*phase,-a.dp(7)*phase);p.setAlpha((int)(135*(1-phase)));c.drawRoundRect(outer,a.dp(9),a.dp(9),p);p.setAlpha(255);if(isShown()&&focused)postInvalidateDelayed(33);}}}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){pass=hole().contains(e.getX(),e.getY());return !pass;}return !pass;}
 }
}
