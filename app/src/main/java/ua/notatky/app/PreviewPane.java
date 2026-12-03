package ua.notatky.app;

import android.app.AlertDialog;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Keeps the sample independent of the scrolling controls. Long samples can be
 * scrolled themselves, or collapsed to make room on a short screen. */
final class PreviewPane {
 private PreviewPane(){}
 static int limit(MainActivity a,int dp,int percent){android.graphics.Rect visible=new android.graphics.Rect();a.getWindow().getDecorView().getWindowVisibleDisplayFrame(visible);int height=a.getResources().getDisplayMetrics().heightPixels;if(visible.height()>0)height=Math.min(height,visible.height());return Math.max(1,Math.min(a.dp(dp),height*percent/100));}
 static LinearLayout pinned(MainActivity a,LinearLayout content,int maxDp,int percent){
  LinearLayout shell=a.column();shell.setPadding(a.dp(12),a.dp(3),a.dp(12),a.dp(5));
  ScrollView viewport=new ScrollView(a){@Override protected void onMeasure(int w,int h){int cap=limit(a,maxDp,percent);int size=MeasureSpec.getMode(h)==MeasureSpec.UNSPECIFIED?cap:Math.min(cap,MeasureSpec.getSize(h));super.onMeasure(w,MeasureSpec.makeMeasureSpec(size,MeasureSpec.AT_MOST));}};
  viewport.setFillViewport(false);viewport.setVerticalScrollBarEnabled(true);viewport.addView(content,new ScrollView.LayoutParams(-1,-2));
  TextView header=a.text(a.tr(R.string.appearance_preview)+"  ▾",14,a.INK);header.setGravity(Gravity.CENTER_VERTICAL);header.setMinHeight(a.dp(40));header.setFocusable(true);header.setOnClickListener(v->{boolean open=viewport.getVisibility()==View.VISIBLE;viewport.setVisibility(open?View.GONE:View.VISIBLE);header.setText(a.tr(R.string.appearance_preview)+(open?"  ▸":"  ▾"));});
  shell.addView(header,new LinearLayout.LayoutParams(-1,-2));shell.addView(viewport,new LinearLayout.LayoutParams(-1,-2));return shell;
 }
 static LinearLayout editor(MainActivity a,View fixed,LinearLayout controls){LinearLayout container=a.column();if(fixed!=null)container.addView(fixed,new LinearLayout.LayoutParams(-1,-2));ScrollView scroll=new ScrollView(a);scroll.setFillViewport(false);scroll.addView(controls,new ScrollView.LayoutParams(-1,-2));container.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));return container;}
 static void show(MainActivity a,AlertDialog d){d.show();if(d.getWindow()!=null)d.getWindow().setLayout(Math.min(a.dp(520),a.getResources().getDisplayMetrics().widthPixels),Math.min(a.dp(760),(int)(a.getResources().getDisplayMetrics().heightPixels*.91f)));}
}
