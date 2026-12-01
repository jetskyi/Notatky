package ua.notatky.app;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.SeekBar;
import android.widget.EditText;
import android.text.TextWatcher;
import android.text.Editable;
import android.graphics.Color;

/** Draft previews are separate from the live style until the user applies them. */
final class AppearanceScreen {
 private final MainActivity a;
 private final LinearLayout body;
 private final AppearanceHistory history;
 private String draft;
 private LinearLayout preview, choices, custom;
 private Button apply,cancel,undo,redo,reset;
 private final int[] names={R.string.appearance_standard,R.string.appearance_blue,R.string.appearance_violet,R.string.appearance_green,R.string.appearance_rose,R.string.appearance_amber,R.string.appearance_pixel};
 AppearanceScreen(MainActivity activity,LinearLayout content){a=activity;body=content;history=AppearancePrefs.load(a);draft=history.current();}
 private String label(String value){AppearanceStyle s=AppearanceStyle.parse(value);int index=AppearanceHistory.PRESETS.indexOf(s.preset);return a.tr(names[Math.max(0,index)])+(value.contains(";")?" · "+a.tr(R.string.appearance_custom):"");}
 private AppearanceStyle state(){return AppearanceStyle.parse(draft);}
 private void change(AppearanceStyle style){draft=style.encode();refreshDraft();}
 private void append(LinearLayout parent,View child,int bottom){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=a.dp(bottom);parent.addView(child,lp);}
 private TextView heading(int id){TextView t=a.text(a.tr(id),16,a.INK);t.setTypeface(null,Typeface.BOLD);return t;}
 private Button action(int id,Runnable click){Button v=new Button(a);v.setAllCaps(false);v.setText(id);v.setTextSize(14);v.setGravity(Gravity.CENTER);v.setMinHeight(a.dp(48));v.setMinimumHeight(a.dp(48));v.setPadding(a.dp(6),a.dp(8),a.dp(6),a.dp(8));v.setOnClickListener(w->click.run());return v;}
 private void style(Button v,boolean primary){GradientDrawable bg=a.bg(primary?(a.dark?0xff28504c:0xffd5efea):a.CARD,8);bg.setStroke(a.dp(1),primary?a.ACC:(a.dark?0xff595959:0xffcccccc));v.setBackground(new RippleDrawable(ColorStateList.valueOf(a.dark?0x22ffffff:0x16000000),bg,null));v.setTextColor(primary?a.ACC:a.INK);}
 private void pair(Button first,Button second){LinearLayout row=a.row();for(Button v:new Button[]{first,second}){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(v==second)lp.leftMargin=a.dp(8);row.addView(v,lp);}append(body,row,10);}
 private void active(Button button,boolean enabled){button.setEnabled(enabled);button.setAlpha(enabled?1f:.45f);}
 void show(){
  append(body,a.text(a.tr(R.string.appearance_hint),14,a.MUT),8);
  append(body,heading(R.string.appearance_preview),4);
  preview=a.column();append(body,preview,14);
  append(body,heading(R.string.appearance_accent),4);
  choices=a.column();append(body,choices,10);custom=a.column();append(body,custom,10);
  apply=action(R.string.appearance_apply,()->{if(history.apply(draft))saveAndRefresh();});style(apply,true);
  cancel=action(R.string.s002,()->{draft=history.current();refreshDraft();});style(cancel,false);pair(cancel,apply);
  append(body,heading(R.string.appearance_history),4);
  undo=action(R.string.undo_last,()->{if(draft.equals(history.current())&&history.undo())saveAndRefresh();});style(undo,false);
  redo=action(R.string.redo_last,()->{if(draft.equals(history.current())&&history.redo())saveAndRefresh();});style(redo,false);pair(undo,redo);
  for(int i=history.snapshots().size()-1;i>=0;i--){String value=history.snapshots().get(i);LinearLayout row=a.row();row.setPadding(a.dp(8),a.dp(4),a.dp(8),a.dp(4));row.setBackground(a.bg(a.CARD,8));View swatch=new View(a);swatch.setBackground(a.bg(AppearanceHistory.accent(value,a.dark),6));row.addView(swatch,new LinearLayout.LayoutParams(a.dp(24),a.dp(24)));TextView title=a.text(label(value),14,a.INK);a.flex(row,title);if(i==history.cursor())row.addView(new MenuIcon(a,"check",a.ACC,22),new LinearLayout.LayoutParams(a.dp(32),a.dp(32)));else if(i>history.cursor())title.setAlpha(.60f);append(body,row,5);}
  reset=action(R.string.appearance_reset,this::confirmReset);style(reset,false);append(body,reset,8);refreshDraft();
 }
 private void refreshDraft(){
  preview.removeAllViews();preview.addView(sample(draft),new LinearLayout.LayoutParams(-1,-2));
  choices.removeAllViews();for(int i=0;i<AppearanceHistory.PRESETS.size();i+=2){LinearLayout row=a.row();for(int j=i;j<Math.min(i+2,AppearanceHistory.PRESETS.size());j++){String value=AppearanceHistory.PRESETS.get(j);Button v=action(names[j],()->{change(state().preset(value));});style(v,state().preset.equals(value));v.setSelected(state().preset.equals(value));GradientDrawable dot=a.bg(AppearanceHistory.accent(value,a.dark),5);dot.setBounds(0,0,a.dp(18),a.dp(18));v.setCompoundDrawablesRelative(dot,null,null,null);v.setCompoundDrawablePadding(a.dp(4));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(j>i)lp.leftMargin=a.dp(8);row.addView(v,lp);}append(choices,row,6);}
  refreshCustom();boolean clean=draft.equals(history.current());active(apply,!clean);active(cancel,!clean);active(undo,clean&&history.canUndo());active(redo,clean&&history.canRedo());active(reset,!history.current().equals(AppearanceHistory.DEFAULT)||!clean);
 }
 private void saveAndRefresh(){AppearancePrefs.save(a,history);a.applyAppearance();a.showSettingsPage("appearance");}
 private void confirmReset(){LinearLayout content=a.column();content.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(4));append(content,a.text(a.tr(R.string.appearance_reset_message),14,a.INK),8);append(content,sample(AppearanceHistory.DEFAULT),4);new AlertDialog.Builder(a).setTitle(R.string.appearance_reset_title).setView(content).setNegativeButton(R.string.s002,null).setPositiveButton(R.string.appearance_restore,(d,w)->{if(history.reset())saveAndRefresh();else{draft=history.current();refreshDraft();}}).show();}
 private static final int[] ROLES={R.string.appearance_bg,R.string.appearance_card,R.string.appearance_folder,R.string.appearance_top,R.string.appearance_bottom,R.string.appearance_text,R.string.appearance_heading,R.string.appearance_muted,R.string.appearance_icon,R.string.appearance_accent,R.string.appearance_divider,R.string.appearance_button};
 private final String[] fonts={"system","sans","serif","mono","rounded"};
 private final int[] fontNames={R.string.appearance_font_system,R.string.appearance_font_sans,R.string.appearance_font_serif,R.string.appearance_font_mono,R.string.appearance_font_rounded};
 private void refreshCustom(){custom.removeAllViews();AppearanceStyle s=state();append(custom,heading(R.string.appearance_sizes),4);
  sizeControl(R.string.appearance_ui_size,s.ui,85,125,n->change(state().sizes(n,state().note,state().icon)));
  sizeControl(R.string.appearance_note_size,s.note,75,175,n->change(state().sizes(state().ui,n,state().icon)));
  sizeControl(R.string.appearance_icon_size,s.icon,70,140,n->change(state().sizes(state().ui,state().note,n)));
  append(custom,heading(R.string.appearance_font),4);
  Button font=action(R.string.appearance_font,()->new AlertDialog.Builder(a).setTitle(R.string.appearance_font).setItems(java.util.Arrays.stream(fontNames).mapToObj(a::tr).toArray(String[]::new),(d,w)->change(state().type(fonts[w],state().weight))).show());style(font,false);int fi=java.util.Arrays.asList(fonts).indexOf(s.font);font.setText(a.tr(fi<0?R.string.appearance_font_imported:fontNames[fi]));font.setTypeface(AppearanceFonts.type(a,s.effectiveFont(),Typeface.NORMAL));append(custom,font,6);append(custom,sampleText(s,R.string.appearance_sample_text,17,a.INK,false,true),6);
  Button imp=action(R.string.appearance_font_import,()->a.selectAppearanceFont(key->change(state().type(key,state().weight))));style(imp,false);append(custom,imp,6);
  Button bold=action(R.string.appearance_font_bold,()->change(state().type(state().font,1-state().weight)));style(bold,s.weight==1);append(custom,bold,10);
  append(custom,heading(R.string.layout_section),4);for(boolean folder:new boolean[]{false,true}){Button b=action(folder?R.string.layout_folders:R.string.layout_notes,()->CardLayoutEditor.global(a,state(),folder,layout->change(state().layout(layout))));style(b,false);append(custom,b,6);}Button background=action(R.string.note_background_global,()->NoteBackgroundEditor.global(a,state(),value->change(state().background(value))));style(background,false);append(custom,background,6);append(custom,heading(R.string.appearance_colors),4);for(int i=0;i<ROLES.length;i++){final int role=i;Button b=action(ROLES[i],()->colorDialog(role));style(b,false);int color=s.color(role,a.dark);GradientDrawable swatch=a.bg(color,5);swatch.setStroke(a.dp(1),a.MUT);swatch.setBounds(0,0,a.dp(24),a.dp(24));b.setCompoundDrawablesRelative(swatch,null,null,null);b.setCompoundDrawablePadding(a.dp(8));b.setText(a.tr(ROLES[i])+"  #"+(s.colors[i].equals("-")?AppearanceStyle.hexOf(color):s.colors[i]));append(custom,b,6);}
 }
 private AppearanceStyle resized(int id,int n){AppearanceStyle s=state();return id==R.string.appearance_ui_size?s.sizes(n,s.note,s.icon):id==R.string.appearance_note_size?s.sizes(s.ui,n,s.icon):s.sizes(s.ui,s.note,n);}
 private void sizeControl(int id,int initial,int min,int max,java.util.function.IntConsumer done){Button control=action(id,()->{LinearLayout panel=a.column();panel.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));LinearLayout local=a.column();append(panel,local,8);TextView label=a.text("",14,a.INK);append(panel,label,0);SeekBar seek=new SeekBar(a);seek.setMax(max-min);seek.setProgress(initial-min);java.util.function.IntConsumer update=n->{label.setText(a.tr(id)+" · "+n+"%");local.removeAllViews();local.addView(sample(resized(id,n).encode()));};update.accept(initial);seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int progress,boolean user){update.accept(progress+min);}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});append(panel,seek,8);android.widget.ScrollView scroll=new android.widget.ScrollView(a);scroll.addView(panel);new AlertDialog.Builder(a).setTitle(id).setView(scroll).setNegativeButton(R.string.s002,null).setPositiveButton(R.string.appearance_apply,(d,w)->done.accept(seek.getProgress()+min)).show();});style(control,false);control.setText(a.tr(id)+" · "+initial+"%");append(custom,control,6);}
 private void colorDialog(int role){LinearLayout panel=a.column();panel.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));EditText hex=new EditText(a);hex.setSingleLine(true);hex.setHint("#RRGGBB");hex.setText("#"+(state().colors[role].equals("-")?AppearanceStyle.hexOf(state().color(role,a.dark)):state().colors[role]));LinearLayout live=a.column();View swatch=new View(a);panel.addView(swatch,new LinearLayout.LayoutParams(-1,a.dp(42)));append(panel,hex,6);float[] hsv=new float[3];Color.colorToHSV(state().color(role,a.dark),hsv);boolean[] sync={false};SeekBar[] sliders=new SeekBar[3];int[] labels={R.string.appearance_hue,R.string.appearance_saturation,R.string.appearance_brightness};for(int i=0;i<3;i++){final int index=i;append(panel,a.text(a.tr(labels[i]),14,a.INK),0);SeekBar bar=new SeekBar(a);sliders[i]=bar;bar.setMax(i==0?359:100);bar.setProgress(Math.round(i==0?hsv[i]:hsv[i]*100));bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int v,boolean user){if(user&&!sync[0]){hsv[index]=index==0?v:v/100f;sync[0]=true;hex.setText("#"+AppearanceStyle.hexOf(Color.HSVToColor(hsv)));sync[0]=false;}}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});append(panel,bar,4);}append(panel,live,8);Runnable update=()->{String value=AppearanceStyle.hex(hex.getText().toString());if(value==null){hex.setError(a.tr(R.string.appearance_hex_error));return;}hex.setError(null);int color=state().color(role,value).color(role,a.dark);swatch.setBackground(a.bg(color,6));if(!sync[0]){sync[0]=true;Color.colorToHSV(color,hsv);for(int i=0;i<3;i++)sliders[i].setProgress(Math.round(i==0?hsv[i]:hsv[i]*100));sync[0]=false;}live.removeAllViews();live.addView(sample(state().color(role,value).encode()));};hex.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){update.run();}public void afterTextChanged(Editable e){}});update.run();android.widget.ScrollView scroll=new android.widget.ScrollView(a);scroll.addView(panel);AlertDialog dialog=new AlertDialog.Builder(a).setTitle(ROLES[role]).setView(scroll).setNeutralButton(R.string.appearance_standard,(d,w)->change(state().color(role,"-"))).setNegativeButton(R.string.s002,null).setPositiveButton(R.string.appearance_apply,null).create();dialog.show();dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String value=AppearanceStyle.hex(hex.getText().toString());if(value==null){hex.setError(a.tr(R.string.appearance_hex_error));return;}dialog.dismiss();change(state().color(role,value));});}
 private TextView sampleText(AppearanceStyle s,int id,int size,int color,boolean bold,boolean note){TextView t=new TextView(a);t.setText(id);t.setTextColor(color);t.setTextSize(size*(note?s.note:s.ui)/100f);t.setTypeface(AppearanceFonts.type(a,note?s.noteFont():s.effectiveFont(),bold||s.weight==1?Typeface.BOLD:Typeface.NORMAL));t.setPadding(a.dp(8),a.dp(7),a.dp(8),a.dp(7));return t;}
 private View sample(String value){AppearanceStyle s=AppearanceStyle.parse(value);boolean dark=a.dark;int cardColor=s.color(AppearanceStyle.CARD,dark),topColor=s.color(AppearanceStyle.TOP,dark),bottomColor=s.color(AppearanceStyle.BOTTOM,dark);LinearLayout frame=a.column();frame.setBackground(a.bgFor(s,s.color(AppearanceStyle.BG,dark),10));frame.setPadding(a.dp(8),a.dp(8),a.dp(8),a.dp(8));
  LinearLayout top=a.row();top.setBackground(a.bgFor(s,topColor,6));a.flex(top,sampleText(s,R.string.s004,16,s.readableRole(AppearanceStyle.TITLE,AppearanceStyle.TOP,dark),true,false));for(String kind:new String[]{"calendar","search"})top.addView(new MenuIcon(a,kind,s.color(AppearanceStyle.ICON,dark),Math.round(22*s.icon/Math.max(1,a.appearance.icon)),s.pixel()),new LinearLayout.LayoutParams(a.dp(38),a.dp(44)));append(frame,top,6);
  LinearLayout card=a.column();card.setPadding(a.dp(8),a.dp(5),a.dp(8),a.dp(5));card.setBackground(s.pixel()?new CyberFrame(cardColor,s.color(AppearanceStyle.FOLDER,dark),s.color(AppearanceStyle.ACCENT,dark),a.dp(1),false):a.bgFor(s,cardColor,4));LinearLayout labels=a.row();a.flex(labels,sampleText(s,R.string.appearance_sample_folder,14,s.readableRole(AppearanceStyle.FOLDER,AppearanceStyle.CARD,dark),true,false));labels.addView(new MenuIcon(a,"folder",s.color(AppearanceStyle.FOLDER,dark),Math.round(22*s.icon/Math.max(1,a.appearance.icon)),s.pixel()),new LinearLayout.LayoutParams(a.dp(38),a.dp(38)));a.add(card,labels);a.add(card,sampleText(s,R.string.appearance_sample_text,17,s.readableRole(AppearanceStyle.TEXT,AppearanceStyle.CARD,dark),false,true));append(frame,card,6);
  View divider=new View(a);divider.setBackgroundColor(s.color(AppearanceStyle.DIVIDER,dark));frame.addView(divider,new LinearLayout.LayoutParams(-1,a.dp(1)));LinearLayout bottom=a.row();bottom.setBackground(a.bgFor(s,bottomColor,6));a.flex(bottom,sampleText(s,R.string.appearance_apply,14,s.readableRole(AppearanceStyle.ACCENT,AppearanceStyle.BOTTOM,dark),false,false));int fill=s.color(AppearanceStyle.BUTTON,dark);MenuIcon plus=new MenuIcon(a,"plus",AppearanceStyle.readable(fill),Math.round(24*s.icon/Math.max(1,a.appearance.icon)),s.pixel());plus.setBackground(a.bgFor(s,fill,22));bottom.addView(plus,new LinearLayout.LayoutParams(a.dp(44),a.dp(44)));a.add(frame,bottom);return frame;
 }
}
