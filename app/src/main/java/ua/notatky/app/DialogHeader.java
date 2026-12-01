package ua.notatky.app;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
final class DialogHeader {
 static View create(MainActivity a,int title,Runnable close){LinearLayout row=a.row();row.setPadding(a.dp(16),a.dp(8),a.dp(8),0);TextView t=a.text(a.tr(title),20,a.INK);t.setTypeface(null,Typeface.BOLD);a.flex(row,t);row.addView(a.icon("close",a.tr(R.string.s002),close),new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));return row;}
}
