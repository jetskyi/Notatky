package ua.notatky.app;

import android.app.AlertDialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** A fitted, non-scrolling sample independent of the scrolling controls. */
final class PreviewPane {
 private PreviewPane(){}
 static int limit(MainActivity a,int dp,int percent){android.graphics.Rect visible=new android.graphics.Rect();a.getWindow().getDecorView().getWindowVisibleDisplayFrame(visible);int height=a.getResources().getDisplayMetrics().heightPixels;if(visible.height()>0)height=Math.min(height,visible.height());return Math.max(1,Math.min(a.dp(dp),height*percent/100));}
 static final class Fit extends ViewGroup {
  final MainActivity a;final int maxDp,percent;float scale=1;
  Fit(MainActivity a,int maxDp,int percent){super(a);this.a=a;this.maxDp=maxDp;this.percent=percent;setClipChildren(true);}
  @Override protected void onMeasure(int w,int h){int width=MeasureSpec.getSize(w),cap=limit(a,maxDp,percent);if(MeasureSpec.getMode(h)!=MeasureSpec.UNSPECIFIED)cap=Math.min(cap,MeasureSpec.getSize(h));if(getChildCount()==0){setMeasuredDimension(width,0);return;}View child=getChildAt(0);child.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));scale=Math.min(1f,(float)cap/Math.max(1,child.getMeasuredHeight()));setMeasuredDimension(width,Math.min(cap,(int)Math.ceil(child.getMeasuredHeight()*scale)));}
  @Override protected void onLayout(boolean changed,int l,int t,int r,int b){if(getChildCount()==0)return;View child=getChildAt(0);child.layout(0,0,child.getMeasuredWidth(),child.getMeasuredHeight());child.setPivotX(0);child.setPivotY(0);child.setScaleX(scale);child.setScaleY(scale);child.setTranslationX((getWidth()-child.getMeasuredWidth()*scale)/2f);}
 }
 static LinearLayout pinned(MainActivity a,LinearLayout content,int maxDp,int percent){
  LinearLayout shell=a.column();shell.setPadding(a.dp(12),a.dp(3),a.dp(12),a.dp(5));
  Fit viewport=new Fit(a,maxDp,percent);viewport.addView(content,new ViewGroup.LayoutParams(-1,-2));
  LinearLayout row=a.row();TextView header=a.text(a.tr(R.string.appearance_preview)+"  ▾",14,a.INK);header.setGravity(Gravity.CENTER_VERTICAL);header.setMinHeight(a.dp(40));header.setFocusable(true);header.setOnClickListener(v->{boolean open=viewport.getVisibility()==View.VISIBLE;viewport.setVisibility(open?View.GONE:View.VISIBLE);header.setText(a.tr(R.string.appearance_preview)+(open?"  ▸":"  ▾"));});a.flex(row,header);
  TextView expand=a.text("⛶",24,a.ACC);expand.setGravity(Gravity.CENTER);expand.setContentDescription(a.tr(R.string.appearance_preview)+" · ⛶");expand.setFocusable(true);row.addView(expand,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));expand.setOnClickListener(v->{if(content.getParent()!=viewport)return;viewport.removeView(content);ScrollView full=new ScrollView(a);content.setScaleX(1);content.setScaleY(1);content.setTranslationX(0);full.setFillViewport(false);full.addView(content,new ScrollView.LayoutParams(-1,-2));AlertDialog dialog=new ThemeUi.Builder(a).setTitle(R.string.appearance_preview).setView(full).setPositiveButton(android.R.string.ok,null).create();dialog.setOnDismissListener(d->{full.removeView(content);viewport.addView(content,new ViewGroup.LayoutParams(-1,-2));viewport.requestLayout();});dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout(-1,-1);});
  shell.addView(row,new LinearLayout.LayoutParams(-1,-2));shell.addView(viewport,new LinearLayout.LayoutParams(-1,-2));return shell;
 }
 static LinearLayout editor(MainActivity a,View fixed,LinearLayout controls){LinearLayout container=new LinearLayout(a){@Override protected void onMeasure(int w,int h){int cap=limit(a,760,82);int mode=MeasureSpec.getMode(h),size=MeasureSpec.getSize(h);if(mode==MeasureSpec.EXACTLY)super.onMeasure(w,h);else super.onMeasure(w,MeasureSpec.makeMeasureSpec(mode==MeasureSpec.UNSPECIFIED?cap:Math.min(cap,size),MeasureSpec.AT_MOST));}};container.setOrientation(LinearLayout.VERTICAL);if(fixed!=null)container.addView(fixed,new LinearLayout.LayoutParams(-1,-2));ScrollView scroll=new ScrollView(a);scroll.setFillViewport(false);scroll.addView(controls,new ScrollView.LayoutParams(-1,-2));container.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));return container;}
 static void show(MainActivity a,AlertDialog d){d.show();if(d.getWindow()!=null)d.getWindow().setLayout(Math.min(a.dp(520),a.getResources().getDisplayMetrics().widthPixels),ViewGroup.LayoutParams.WRAP_CONTENT);}
}
