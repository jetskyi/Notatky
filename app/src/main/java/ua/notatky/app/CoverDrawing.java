package ua.notatky.app;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.*;
import android.widget.*;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/** Offline paint editor. Only the existing crop/save flow can change the stored cover. */
final class CoverDrawing {
 private static final int PEN=0,PENCIL=1,BRUSH=2,ERASER=3,FILL=4;
 private final MainActivity a; private final Covers covers; private final long id;
 private final DrawingRules.History history=new DrawingRules.History();
 private Dialog dialog; private Board board; private Button undo,redo,colorButton; private final Button[] tools=new Button[5];
 private int tool=BRUSH,color=0xff222222,width=12,opacity=100; private boolean changed,saving;
 CoverDrawing(MainActivity a,Covers covers,long id){this.a=a;this.covers=covers;this.id=id;}
 private Button button(int label,Runnable action){Button b=a.button(a.tr(label),action);b.setGravity(Gravity.CENTER);b.setMinHeight(a.dp(48));b.setMinimumHeight(a.dp(48));b.setPadding(a.dp(4),a.dp(4),a.dp(4),a.dp(4));b.setTextSize(a.uiSize(13));style(b,false);return b;}
 private void style(Button b,boolean selected){int fill=selected?(a.dark?0xff28504c:0xffd5efea):a.CARD;GradientDrawable d=a.bg(fill,8);d.setStroke(a.dp(1),selected?a.ACC:(a.dark?0xff595959:0xffcccccc));b.setBackground(new RippleDrawable(ColorStateList.valueOf(a.dark?0x22ffffff:0x16000000),d,null));b.setTextColor(a.readableOn(selected?a.ACC:a.INK,fill));b.setSelected(selected);}
 private void row(LinearLayout parent,Button... buttons){LinearLayout r=a.row();for(int i=0;i<buttons.length;i++){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);if(i>0)lp.setMarginStart(a.dp(6));r.addView(buttons[i],lp);}LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.bottomMargin=a.dp(6);parent.addView(r,rp);}
 void show(){
  dialog=new Dialog(a);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);LinearLayout root=a.column();root.setBackgroundColor(a.BG);
  LinearLayout header=a.row();header.setBackgroundColor(a.TOP);header.addView(a.icon("back",a.tr(R.string.s002),this::cancel),new LinearLayout.LayoutParams(a.dp(48),a.dp(52)));a.flex(header,a.text(a.tr(R.string.draw_title),18,a.INK));Button save=button(R.string.draw_preview,this::preview);header.addView(save,new LinearLayout.LayoutParams(-2,-2));a.add(root,header);
  board=new Board();root.addView(board,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout controls=a.column();controls.setPadding(a.dp(10),a.dp(6),a.dp(10),a.dp(6));
  int[] names={R.string.draw_pen,R.string.draw_pencil,R.string.draw_brush,R.string.draw_eraser,R.string.draw_fill};
  for(int i=0;i<tools.length;i++){final int index=i;tools[i]=button(names[i],()->{tool=index;refresh();});}
  colorButton=button(R.string.draw_color,this::palette);
  row(controls,tools[PEN],tools[PENCIL],tools[BRUSH]);row(controls,tools[ERASER],tools[FILL],colorButton);
  slider(controls,R.string.draw_width,1,80,width,v->width=v);slider(controls,R.string.draw_opacity,1,100,opacity,v->opacity=v);
  undo=button(R.string.undo_last,()->{int[] p=history.undo(board.pixels());if(p!=null){board.set(p);changed=true;}refresh();});
  redo=button(R.string.redo_last,()->{int[] p=history.redo(board.pixels());if(p!=null){board.set(p);changed=true;}refresh();});
  row(controls,undo,redo,button(R.string.draw_clear,this::clear));
  ScrollView scroll=new ScrollView(a);scroll.setFillViewport(false);scroll.addView(controls);int max=a.getResources().getDisplayMetrics().heightPixels*43/100;root.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(max,a.dp(260))));
  dialog.setContentView(root);dialog.setOnCancelListener(d->{});dialog.setCancelable(false);root.setFocusableInTouchMode(true);root.requestFocus();root.setOnKeyListener((v,key,e)->{if(key==KeyEvent.KEYCODE_BACK&&e.getAction()==KeyEvent.ACTION_UP){cancel();return true;}return false;});
  dialog.setOnKeyListener((d,key,e)->{if(key==KeyEvent.KEYCODE_BACK){if(e.getAction()==KeyEvent.ACTION_UP)cancel();return true;}return false;});
  dialog.setOnDismissListener(d->{board.dispose();history.clear();});dialog.show();if(dialog.getWindow()!=null){Window window=dialog.getWindow();window.setBackgroundDrawableResource(android.R.color.transparent);window.setLayout(-1,-1);window.setStatusBarColor(a.TOP);window.setNavigationBarColor(a.TOP);}refresh();
 }
 private void slider(LinearLayout target,int title,int min,int max,int value,java.util.function.IntConsumer listener){LinearLayout r=a.row();TextView caption=a.text(a.tr(title)+": "+value,12,a.INK);caption.setPadding(0,0,0,0);r.addView(caption,new LinearLayout.LayoutParams(a.dp(116),-2));SeekBar bar=new SeekBar(a);bar.setMax(max-min);bar.setProgress(value-min);bar.setContentDescription(a.tr(title));a.flex(r,bar);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean fromUser){caption.setText(a.tr(title)+": "+(p+min));listener.accept(p+min);}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});a.add(target,r);}
 private void refresh(){for(int i=0;i<tools.length;i++)style(tools[i],i==tool);GradientDrawable swatch=a.bg(color,5);swatch.setSize(a.dp(15),a.dp(15));swatch.setBounds(0,0,a.dp(15),a.dp(15));swatch.setStroke(a.dp(1),a.INK);colorButton.setCompoundDrawablesRelative(swatch,null,null,null);undo.setEnabled(history.canUndo());undo.setAlpha(history.canUndo()?1f:.45f);redo.setEnabled(history.canRedo());redo.setAlpha(history.canRedo()?1f:.45f);}
 private void clear(){new AlertDialog.Builder(a).setMessage(a.tr(R.string.draw_clear_confirm)).setNegativeButton(a.tr(R.string.s002),null).setPositiveButton(a.tr(R.string.draw_clear),(d,w)->{int[] before=board.pixels(),after=before.clone();Arrays.fill(after,DrawingRules.WHITE);commit(before,after);}).show();}
 private void cancel(){if(saving)return;if(!changed){dialog.dismiss();return;}new AlertDialog.Builder(a).setMessage(a.tr(R.string.draw_discard)).setNegativeButton(a.tr(R.string.s002),null).setPositiveButton(a.tr(R.string.draw_discard_yes),(d,w)->dialog.dismiss()).show();}
 private void commit(int[] before,int[] after){if(history.record(before,after)){board.set(after);changed=true;refresh();}}
 private void preview(){if(saving)return;try{saving=true;Bitmap result=board.bitmap.copy(Bitmap.Config.ARGB_8888,false);try{ByteArrayOutputStream stream=new ByteArrayOutputStream();if(!result.compress(Bitmap.CompressFormat.PNG,100,stream)||stream.size()>Covers.MAX_BYTES)throw new IllegalStateException();byte[] bytes=stream.toByteArray();covers.crop(id,bytes,result,0,50,50,"",0,0,()->dialog.dismiss());}catch(Exception e){result.recycle();throw e;}}catch(Exception e){a.toast(a.tr(R.string.cover_error));}finally{saving=false;}}
 private void palette(){new PaletteDialog(a,R.string.draw_color,AppearanceStyle.hexOf(color),false,null,value->{color=0xff000000|Integer.parseInt(value,16);refresh();},null).show();}
 private final class Board extends View {
  final Bitmap bitmap=Bitmap.createBitmap(DrawingRules.WIDTH,DrawingRules.HEIGHT,Bitmap.Config.ARGB_8888);final RectF dst=new RectF();final Paint display=new Paint(Paint.FILTER_BITMAP_FLAG),paint=new Paint(Paint.ANTI_ALIAS_FLAG);Path path;float sx,sy,ex,ey;boolean moved;int activePointer=-1;
  Board(){super(a);bitmap.eraseColor(DrawingRules.WHITE);setContentDescription(a.tr(R.string.draw_canvas));setFocusable(true);setBackgroundColor(a.BG);}
  int[] pixels(){int[] p=new int[DrawingRules.WIDTH*DrawingRules.HEIGHT];bitmap.getPixels(p,0,DrawingRules.WIDTH,0,0,DrawingRules.WIDTH,DrawingRules.HEIGHT);return p;}
  void set(int[] p){bitmap.setPixels(p,0,DrawingRules.WIDTH,0,0,DrawingRules.WIDTH,DrawingRules.HEIGHT);invalidate();}
  void dispose(){path=null;bitmap.recycle();}
  @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){float availableW=Math.max(1,w-a.dp(16)),availableH=Math.max(1,h-a.dp(12));float scale=Math.min(availableW/DrawingRules.WIDTH,availableH/DrawingRules.HEIGHT);float bw=scale*DrawingRules.WIDTH,bh=scale*DrawingRules.HEIGHT;dst.set((w-bw)/2,(h-bh)/2,(w+bw)/2,(h+bh)/2);}
  private void brush(){paint.setColor(tool==ERASER?DrawingRules.WHITE:color);paint.setAlpha(Math.round(255*opacity/100f*(tool==PENCIL?.6f:1f)));paint.setStrokeWidth(Math.max(1,width*(tool==PEN?.65f:tool==PENCIL?.35f:tool==BRUSH?1.5f:1f)));paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);paint.setStyle(Paint.Style.STROKE);}
  private void stroke(Canvas canvas){if(path==null)return;brush();if(moved)canvas.drawPath(path,paint);else{paint.setStyle(Paint.Style.FILL);canvas.drawCircle(sx,sy,paint.getStrokeWidth()/2,paint);}}
  @Override protected void onDraw(Canvas c){super.onDraw(c);if(bitmap.isRecycled())return;c.drawBitmap(bitmap,null,dst,display);if(path!=null){c.save();c.clipRect(dst);c.translate(dst.left,dst.top);c.scale(dst.width()/DrawingRules.WIDTH,dst.height()/DrawingRules.HEIGHT);stroke(c);c.restore();}}
  float x(float v){return Math.max(0,Math.min(DrawingRules.WIDTH-1,(v-dst.left)*DrawingRules.WIDTH/dst.width()));}float y(float v){return Math.max(0,Math.min(DrawingRules.HEIGHT-1,(v-dst.top)*DrawingRules.HEIGHT/dst.height()));}
  void line(float nx,float ny){if(Math.abs(nx-ex)+Math.abs(ny-ey)>.1f){moved=true;path.lineTo(nx,ny);ex=nx;ey=ny;}}
  @Override public boolean onTouchEvent(android.view.MotionEvent e){int action=e.getActionMasked();if(action==MotionEvent.ACTION_DOWN){if(!dst.contains(e.getX(),e.getY()))return false;getParent().requestDisallowInterceptTouchEvent(true);activePointer=e.getPointerId(0);sx=ex=x(e.getX());sy=ey=y(e.getY());moved=false;if(tool==FILL){int[] before=pixels(),after=before.clone();if(DrawingRules.fill(after,DrawingRules.WIDTH,DrawingRules.HEIGHT,(int)sx,(int)sy,color,Math.round(opacity*255/100f)))commit(before,after);}else{path=new Path();path.moveTo(sx,sy);invalidate();}return true;}if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN){path=null;activePointer=-1;invalidate();return true;}if(activePointer<0)return true;int index=e.findPointerIndex(activePointer);if(index<0){path=null;activePointer=-1;invalidate();return true;}if(action==MotionEvent.ACTION_MOVE&&path!=null){for(int i=0;i<e.getHistorySize();i++)line(x(e.getHistoricalX(index,i)),y(e.getHistoricalY(index,i)));line(x(e.getX(index)),y(e.getY(index)));invalidate();}else if(action==MotionEvent.ACTION_UP){if(path!=null){line(x(e.getX(index)),y(e.getY(index)));int[] before=pixels();stroke(new Canvas(bitmap));path=null;int[] after=pixels();if(history.record(before,after)){changed=true;refresh();}invalidate();}activePointer=-1;getParent().requestDisallowInterceptTouchEvent(false);performClick();}return true;}
  @Override public boolean performClick(){super.performClick();return true;}
 }
}
