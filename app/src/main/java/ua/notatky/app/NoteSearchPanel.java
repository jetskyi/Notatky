package ua.notatky.app;

import android.text.*;
import android.text.style.BackgroundColorSpan;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.*;

/** Search controls shared by ordinary notes and the standalone checklist screen. */
final class NoteSearchPanel extends LinearLayout {
    final MainActivity a;
    final EditText input;
    final TextView count, empty;
    final ListView list;
    final LinearLayout controls;
    final Results adapter = new Results();
    List<NoteSearch.Match> matches = Collections.emptyList();
    int selected = -1;
    NoteSearchPanel(MainActivity a, String query, Consumer<String> changed, IntConsumer navigate, IntConsumer select) {
        super(a); this.a=a;
        setOrientation(VERTICAL);setPadding(0,0,0,0);setBackgroundColor(android.graphics.Color.TRANSPARENT);
        controls=a.row();controls.setGravity(Gravity.CENTER_VERTICAL);controls.setPadding(a.dp(12),a.dp(4),a.dp(12),a.dp(4));controls.setMinimumHeight(a.dp(48));
        input=new EditText(a);input.setSingleLine(true);input.setTextSize(a.noteSize(16));
        input.setTextColor(a.INK);input.setHintTextColor(a.MUT);input.setHint(a.tr(R.string.s028));
        input.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        input.setPadding(a.dp(6),a.dp(4),a.dp(6),a.dp(4));input.setText(query);a.flex(controls,input);
        controls.addView(a.icon("close",a.tr(R.string.cover_clear),()->{input.setText("");input.requestFocus();}),
                new LayoutParams(a.dp(40),a.dp(44)));
        count=a.text("0",13,a.ACC);count.setGravity(Gravity.CENTER);count.setPadding(0,0,0,0);
        controls.addView(count,new LayoutParams(a.dp(56),-2));
        TextView prev=a.text("↑",20,android.graphics.Color.WHITE), next=a.text("↓",20,android.graphics.Color.WHITE);
        prev.setGravity(Gravity.CENTER);next.setGravity(Gravity.CENTER);prev.setPadding(0,0,0,0);next.setPadding(0,0,0,0);prev.setIncludeFontPadding(false);next.setIncludeFontPadding(false);prev.setMinHeight(a.dp(44));next.setMinHeight(a.dp(44));count.setIncludeFontPadding(false);
        prev.setContentDescription(a.tr(R.string.note_search_previous));
        next.setContentDescription(a.tr(R.string.note_search_next));
        prev.setOnClickListener(v->navigate.accept(-1));next.setOnClickListener(v->navigate.accept(1));
        controls.addView(prev,new LayoutParams(a.dp(40),a.dp(44)));
        controls.addView(next,new LayoutParams(a.dp(40),a.dp(44)));addView(controls,new LayoutParams(-1,-2));
        View divider=new View(a);divider.setBackgroundColor(a.SECTION);addView(divider,new LayoutParams(-1,a.dp(1)));
        empty=a.text(a.tr(R.string.note_search_empty),14,a.MUT);empty.setPadding(a.dp(16),a.dp(12),a.dp(16),a.dp(12));addView(empty,new LayoutParams(-1,-2));
        list=new ListView(a);list.setDivider(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));list.setDividerHeight(a.dp(8));list.setPadding(a.dp(10),a.dp(8),a.dp(10),a.dp(8));list.setClipToPadding(false);list.setAdapter(adapter);
        list.setOnItemClickListener((parent,view,position,id)->select.accept(position));
        addView(list,new LayoutParams(-1,a.dp(184)));
        input.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(Editable e){changed.accept(e.toString());}
        });
        update(Collections.emptyList(),-1,false);
    }
    void showToolbarResultsOnly(){input.setVisibility(GONE);controls.getChildAt(1).setVisibility(GONE);controls.setGravity(Gravity.CENTER);}
    void showFullSearchControls(){input.setVisibility(VISIBLE);controls.getChildAt(1).setVisibility(VISIBLE);controls.setGravity(Gravity.CENTER_VERTICAL);}
    void update(List<NoteSearch.Match> found,int index,boolean hasQuery){
        matches=found;selected=index;
        count.setText(hasQuery?(index<0?"0":Integer.toString(index+1))+" / "+found.size():"0");
        empty.setVisibility(hasQuery&&found.isEmpty()?VISIBLE:GONE);
        list.setVisibility(found.isEmpty()?GONE:VISIBLE);adapter.notifyDataSetChanged();
    }
    final class Results extends BaseAdapter {
        public int getCount(){return matches.size();}
        public Object getItem(int i){return matches.get(i);}
        public long getItemId(int i){return i;}
        public View getView(int i,View old,ViewGroup parent){
            TextView item=old instanceof TextView?(TextView)old:a.text("",14,a.INK);
            NoteSearch.Excerpt e=NoteSearch.excerpt(matches.get(i));
            SpannableString s=new SpannableString(e.text());
            s.setSpan(new BackgroundColorSpan(a.dark?0xff42685f:0xffb1e6dc),e.start(),e.end(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            item.setText(TextUtils.concat((i+1)+". ",s));item.setMaxLines(2);
            item.setEllipsize(TextUtils.TruncateAt.END);item.setPadding(a.dp(10),a.dp(8),a.dp(10),a.dp(8));
            item.setBackground(a.bg(i==selected?0xff505050:a.CARD,8));
            item.setLayoutParams(new AbsListView.LayoutParams(-1,-2));return item;
        }
    }
}
