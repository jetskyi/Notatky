package ua.notatky.app;

import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/** A shared, staged HSV picker with direct touch, synchronized HEX and live preview. */
final class PaletteDialog {
 private final MainActivity a; private final boolean allowAlpha;
 private final Consumer<String> apply; private final Runnable reset;
 private final Function<String,View> preview;
 private final int title;
 private final float[] hsv=new float[3]; private int alpha=255;
 private boolean syncing; private EditText hex; private View swatch;
 private Wheel wheel; private HueStrip strip; private SeekBar saturation,value,opacity;
 private TextView satLabel,valueLabel,alphaLabel; private LinearLayout live;
 private String current;
 PaletteDialog(MainActivity a,int title,String initial,boolean allowAlpha,Function<String,View> preview,Consumer<String> apply,Runnable reset){
  this.a=a;this.title=title;this.allowAlpha=allowAlpha;this.preview=preview;this.apply=apply;this.reset=reset;
  if(!read(initial))read("000000");
 }
 private boolean read(String text){String s=AppearanceStyle.hex(text);if(s==null||(!allowAlpha&&s.length()!=6))return false;
  int rgb=Integer.parseInt(s.substring(0,6),16);float[] next=new float[3];Color.colorToHSV(0xff000000|rgb,next);
  if(next[1]>0&&next[2]>0)hsv[0]=next[0];hsv[1]=next[1];hsv[2]=next[2];alpha=s.length()==8?Integer.parseInt(s.substring(6),16):255;current=s;return true;
 }
 private String encoded(){String s=AppearanceStyle.hexOf(Color.HSVToColor(hsv));return allowAlpha&&alpha!=255?s+String.format(Locale.ROOT,"%02X",alpha):s;}
 private void fromControls(){current=encoded();syncing=true;hex.setText("#"+current);hex.setSelection(hex.length());syncing=false;refresh();}
 private void refresh(){hex.setError(null);int rgb=0xff000000|Integer.parseInt(current.substring(0,6),16);GradientDrawable fill=a.bg(rgb,6);fill.setStroke(a.dp(1),a.MUT);swatch.setBackground(fill);
  syncing=true;saturation.setProgress(Math.round(hsv[1]*100));value.setProgress(Math.round(hsv[2]*100));if(opacity!=null)opacity.setProgress(Math.round(alpha*100/255f));syncing=false;
  satLabel.setText(a.tr(R.string.appearance_saturation)+" · "+Math.round(hsv[1]*100)+"%");valueLabel.setText(a.tr(R.string.appearance_brightness)+" · "+Math.round(hsv[2]*100)+"%");if(alphaLabel!=null)alphaLabel.setText(a.tr(R.string.palette_opacity)+" · "+Math.round(alpha*100/255f)+"%");
  wheel.invalidate();strip.invalidate();if(preview!=null){live.removeAllViews();live.addView(preview.apply(current),new LinearLayout.LayoutParams(-1,-2));}
 }
 private void append(LinearLayout panel,View view,int height,int bottom){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,height);lp.bottomMargin=a.dp(bottom);panel.addView(view,lp);}
 private SeekBar bar(LinearLayout parent,TextView label,java.util.function.IntConsumer change){append(parent,label,-2,0);SeekBar b=new SeekBar(a);b.setMax(100);b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int n,boolean user){if(user&&!syncing){change.accept(n);fromControls();}}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});append(parent,b,-2,3);return b;}
 void show(){LinearLayout panel=a.column();panel.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(12));panel.setFocusableInTouchMode(true);
  swatch=new View(a);append(panel,swatch,a.dp(36),4);hex=new EditText(a);hex.setSingleLine(true);hex.setHint("#RRGGBB");hex.setText("#"+current);hex.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);append(panel,hex,-2,8);
  int[] basics={0xff000000,0xffffffff,0xffff0000,0xffffff00,0xff00ff00,0xff00ffff,0xff0000ff,0xffff00ff};LinearLayout row=a.row();for(int c:basics){View chip=new View(a);GradientDrawable d=a.bg(c,4);d.setStroke(a.dp(1),a.MUT);chip.setBackground(d);String code="#"+AppearanceStyle.hexOf(c);chip.setContentDescription(code);chip.setFocusable(true);chip.setOnClickListener(v->{read(code);fromControls();});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,a.dp(40),1);lp.setMargins(a.dp(2),0,a.dp(2),0);row.addView(chip,lp);}append(panel,row,-2,8);
  wheel=new Wheel();append(panel,wheel,a.dp(220),6);append(panel,a.text(a.tr(R.string.appearance_hue),14,a.INK),-2,0);strip=new HueStrip();append(panel,strip,a.dp(38),5);
  satLabel=a.text("",14,a.INK);saturation=bar(panel,satLabel,n->hsv[1]=n/100f);valueLabel=a.text("",14,a.INK);value=bar(panel,valueLabel,n->hsv[2]=n/100f);if(allowAlpha){alphaLabel=a.text("",14,a.INK);opacity=bar(panel,alphaLabel,n->alpha=Math.round(n*255/100f));}
  LinearLayout container=a.column();LinearLayout scrollContent=a.column();if(preview!=null){LinearLayout fixed=a.column();fixed.setPadding(a.dp(16),a.dp(4),a.dp(16),0);append(fixed,a.text(a.tr(R.string.appearance_preview),14,a.INK),-2,2);live=a.column();append(fixed,live,-2,0);append(scrollContent,fixed,-2,0);}append(scrollContent,panel,-2,0);
  hex.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){if(syncing)return;if(read(s.toString()))refresh();else hex.setError(a.tr(allowAlpha?R.string.appearance_hex_error:R.string.draw_color_invalid));}public void afterTextChanged(Editable e){}});
  refresh();ScrollView scroll=new ScrollView(a);scroll.setFillViewport(false);scroll.addView(scrollContent);container.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));AlertDialog dialog=new ThemeUi.Builder(a).setTitle(title).setView(container).create();
  if(reset!=null){Button standard=ThemeUi.action(a,R.string.appearance_standard,()->{dialog.dismiss();reset.run();});ThemeUi.button(a,standard,false);append(panel,standard,-2,8);}
  Button cancel=ThemeUi.action(a,R.string.s002,dialog::dismiss),confirm=ThemeUi.action(a,R.string.appearance_apply,()->{if(!read(hex.getText().toString())){hex.setError(a.tr(allowAlpha?R.string.appearance_hex_error:R.string.draw_color_invalid));return;}dialog.dismiss();apply.accept(current);});ThemeUi.footerTo(a,container,cancel,confirm);
  dialog.show();dialog.getWindow().setLayout(Math.min(a.dp(520),a.getResources().getDisplayMetrics().widthPixels),Math.min(a.dp(760),(int)(a.getResources().getDisplayMetrics().heightPixels*.91f)));dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);panel.requestFocus();
 }
 private static final int[] HUES={Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED};
 private abstract class TouchColor extends View {final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);TouchColor(){super(PaletteDialog.this.a);setFocusable(true);}abstract void choose(float x,float y);@Override public boolean onTouchEvent(MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:getParent().requestDisallowInterceptTouchEvent(true);case MotionEvent.ACTION_MOVE:choose(e.getX(),e.getY());return true;case MotionEvent.ACTION_UP:choose(e.getX(),e.getY());getParent().requestDisallowInterceptTouchEvent(false);performClick();return true;case MotionEvent.ACTION_CANCEL:getParent().requestDisallowInterceptTouchEvent(false);return true;default:return true;}}@Override public boolean performClick(){super.performClick();return true;}void mark(Canvas c,float x,float y){p.setShader(null);p.setColor(Color.BLACK);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(a.dp(4));c.drawCircle(x,y,a.dp(8),p);p.setColor(Color.WHITE);p.setStrokeWidth(a.dp(2));c.drawCircle(x,y,a.dp(8),p);p.setStyle(Paint.Style.FILL);}}
 private final class Wheel extends TouchColor {Wheel(){setContentDescription(a.tr(R.string.palette_wheel));}float radius(){return Math.max(1,Math.min(getWidth(),getHeight())*.5f-a.dp(12));} @Override protected void onDraw(Canvas c){float x=getWidth()/2f,y=getHeight()/2f,r=radius();p.setShader(new SweepGradient(x,y,HUES,null));c.drawCircle(x,y,r,p);p.setShader(new RadialGradient(x,y,r,new int[]{Color.WHITE,0x00ffffff},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);p.setShader(null);double angle=Math.toRadians(hsv[0]);mark(c,x+(float)Math.cos(angle)*hsv[1]*r,y+(float)Math.sin(angle)*hsv[1]*r);}
  void choose(float x,float y){float dx=x-getWidth()/2f,dy=y-getHeight()/2f;hsv[0]=(float)((Math.toDegrees(Math.atan2(dy,dx))+360)%360);hsv[1]=Math.min(1,(float)Math.hypot(dx,dy)/radius());if(hsv[2]==0)hsv[2]=1;fromControls();}}
 private final class HueStrip extends TouchColor {HueStrip(){setContentDescription(a.tr(R.string.appearance_hue));} @Override protected void onDraw(Canvas c){float left=a.dp(10),right=Math.max(left+1,getWidth()-a.dp(10));p.setShader(new LinearGradient(left,0,right,0,HUES,null,Shader.TileMode.CLAMP));c.drawRect(left,a.dp(5),right,getHeight()-a.dp(5),p);mark(c,left+(right-left)*hsv[0]/360f,getHeight()/2f);}void choose(float x,float y){float left=a.dp(10),width=Math.max(1,getWidth()-2*left);hsv[0]=Math.max(0,Math.min(359.99f,(x-left)*360/width));if(hsv[1]==0)hsv[1]=1;if(hsv[2]==0)hsv[2]=1;fromControls();}}
}
