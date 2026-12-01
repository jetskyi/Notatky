package ua.notatky.app;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckedTextView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.IntConsumer;

/** Anchored cyberpunk menu, using the same entries and callbacks as the standard PopupMenu. */
final class CyberPopup {
 private CyberPopup(){}
 static void show(MainActivity a,View anchor,Menu menu,boolean end,IntConsumer select){
  if(!anchor.isAttachedToWindow()||a.isFinishing())return;
  ArrayList<MenuItem> items=new ArrayList<>();
  for(int i=0;i<menu.size();i++){MenuItem item=menu.getItem(i);if(item.isVisible())items.add(item);}
  // Native menu categories can place the disabled folder heading after its own entries.
  // Keep each group's original item ordering and put the quick-section groups together.
  if(!end)items.sort(Comparator.comparingInt(MenuItem::getGroupId));
  if(items.isEmpty())return;
  int surface=a.TOP;
  LinearLayout shell=a.column();shell.setPadding(a.dp(5),a.dp(5),a.dp(5),a.dp(5));
  shell.setBackground(a.bg(surface,8));
  ListView list=new ListView(a);list.setBackgroundColor(Color.TRANSPARENT);list.setDivider(null);
  list.setSelector(new ColorDrawable(Color.TRANSPARENT));list.setVerticalScrollBarEnabled(true);
  list.setAdapter(new BaseAdapter(){
   public int getCount(){return items.size();} public Object getItem(int position){return items.get(position);}
   public long getItemId(int position){return items.get(position).getItemId();}
   public boolean areAllItemsEnabled(){return false;} public boolean isEnabled(int position){return items.get(position).isEnabled();}
   public View getView(int position,View convertView,ViewGroup parent){
    MenuItem item=items.get(position);boolean enabled=item.isEnabled(),checked=item.isCheckable()&&item.isChecked();
    LinearLayout group=a.column();
    if(position>0&&items.get(position-1).getGroupId()!=item.getGroupId()){
     View line=new View(a);line.setBackgroundColor(a.SECTION);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,a.dp(1));lp.setMargins(a.dp(7),a.dp(3),a.dp(7),a.dp(3));group.addView(line,lp);
    }
    int fill=checked?a.CARD:surface,ink=a.readableOn(checked?a.ACC:enabled?a.INK:a.MUT,fill);
    TextView row=item.isCheckable()?new CheckedTextView(a):new TextView(a);row.setText(item.getTitle());row.setTextSize(a.uiSize(enabled?15:13));a.face(row,!enabled||checked);row.setTextColor(ink);
    row.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);row.setMinHeight(a.dp(enabled?48:36));row.setPadding(a.dp(12),a.dp(8),a.dp(12),a.dp(8));
    if(row instanceof CheckedTextView check){int size=a.dp(Math.max(16,Math.min(28,a.iconSize(22))));if(a.appearance.pixel()){check.setCheckMarkDrawable(new PixelCheck(size,a.readableOn(a.ACC,fill),fill,checked));check.setCheckMarkTintList(null);}else{check.setCheckMarkDrawable(checked?android.R.drawable.checkbox_on_background:android.R.drawable.checkbox_off_background);check.setCheckMarkTintList(ThemeUi.states(a));}check.setChecked(checked);}
    row.setEnabled(enabled);
    if(checked)row.setBackground(new RippleDrawable(ColorStateList.valueOf(a.dark?0x22ffffff:0x16000000),a.bg(fill,5),null));
    else if(enabled)row.setBackground(new RippleDrawable(ColorStateList.valueOf(a.dark?0x22ffffff:0x16000000),new ColorDrawable(surface),null));
    group.addView(row,new LinearLayout.LayoutParams(-1,-2));return group;
   }
  });
  shell.addView(list,new LinearLayout.LayoutParams(-1,-1));
  Rect visible=new Rect();anchor.getWindowVisibleDisplayFrame(visible);
  int available=visible.width()>0?visible.width():a.getResources().getDisplayMetrics().widthPixels;
  int width=Math.max(1,Math.min(a.dp(end?330:300),available-a.dp(12)));
  PopupWindow popup=new PopupWindow(shell,width,-2,true);popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));popup.setOutsideTouchable(true);popup.setClippingEnabled(true);popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);popup.setElevation(a.dp(8));
  int maxHeight=Math.max(1,popup.getMaxAvailableHeight(anchor)-a.dp(8));
  int listMax=Math.max(1,maxHeight-a.dp(10));
  list.measure(View.MeasureSpec.makeMeasureSpec(Math.max(1,width-a.dp(10)),View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(listMax,View.MeasureSpec.AT_MOST));
  popup.setHeight(Math.min(maxHeight,list.getMeasuredHeight()+a.dp(10)));
  list.setOnItemClickListener((parent,view,position,id)->{MenuItem item=items.get(position);if(!item.isEnabled())return;popup.dismiss();select.accept(item.getItemId());});
  popup.showAsDropDown(anchor,0,0,end?Gravity.END:Gravity.START);
 }
 /** Square pixel checkbox, independent of the platform's default gray menu drawable. */
 private static final class PixelCheck extends Drawable {
  private final int size,ink,surface;private final boolean checked;private final Paint paint=new Paint();
  PixelCheck(int size,int ink,int surface,boolean checked){this.size=size;this.ink=ink;this.surface=surface;this.checked=checked;paint.setAntiAlias(false);}
  @Override public int getIntrinsicWidth(){return size;} @Override public int getIntrinsicHeight(){return size;}
  @Override public void draw(Canvas canvas){Rect b=getBounds();canvas.save();canvas.translate(b.left,b.top);canvas.scale(b.width()/16f,b.height()/16f);paint.setColor(ink);canvas.drawRect(2,1,14,15,paint);canvas.drawRect(1,2,15,14,paint);paint.setColor(surface);if(!checked)canvas.drawRect(3,3,13,13,paint);else{canvas.drawRect(4,7,6,9,paint);canvas.drawRect(6,9,8,11,paint);canvas.drawRect(8,7,10,9,paint);canvas.drawRect(10,5,12,7,paint);}canvas.restore();}
  @Override public void setAlpha(int alpha){paint.setAlpha(alpha);invalidateSelf();} @Override public void setColorFilter(ColorFilter filter){paint.setColorFilter(filter);invalidateSelf();} @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 }
}
