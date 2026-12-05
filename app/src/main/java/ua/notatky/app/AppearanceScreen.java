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
 private Button apply,applyTop,cancel,undo,redo,reset;
 private final int[] names={R.string.appearance_standard,R.string.appearance_blue,R.string.appearance_violet,R.string.appearance_green,R.string.appearance_rose,R.string.appearance_amber,R.string.appearance_pixel};
 AppearanceScreen(MainActivity activity,LinearLayout content){a=activity;body=content;history=AppearancePrefs.load(a);draft=history.current();}
 private String label(String value){AppearanceStyle s=AppearanceStyle.parse(value);int index=AppearanceHistory.PRESETS.indexOf(s.preset);return a.tr(names[Math.max(0,index)])+(value.contains(";")?" · "+a.tr(R.string.appearance_custom):"");}
 private AppearanceStyle state(){return AppearanceStyle.parse(draft);}
 private void change(AppearanceStyle style){draft=style.encode();refreshDraft();}
 private void append(LinearLayout parent,View child,int bottom){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=a.dp(bottom);parent.addView(child,lp);}
 private TextView heading(int id){TextView t=a.text(a.tr(id),16,a.INK);t.setTypeface(null,Typeface.BOLD);return t;}
 private Button action(int id,Runnable click){Button v=new Button(a);v.setAllCaps(false);v.setText(id);v.setTextSize(14);v.setGravity(Gravity.CENTER);v.setMinHeight(a.dp(48));v.setMinimumHeight(a.dp(48));v.setPadding(a.dp(6),a.dp(8),a.dp(6),a.dp(8));v.setOnClickListener(w->click.run());return v;}
 private void style(Button v,boolean primary){GradientDrawable bg=a.bg(primary?ThemeUi.selection(a):a.CARD,8);bg.setStroke(a.dp(1),primary?a.ACC:ThemeUi.outline(a));v.setBackground(new RippleDrawable(ColorStateList.valueOf(a.dark?0x22ffffff:0x16000000),bg,null));v.setBackgroundTintList(null);v.setTextColor(a.readableOn(primary?a.ACC:a.INK,primary?ThemeUi.selection(a):a.CARD));}
 private void pair(Button first,Button second){LinearLayout row=a.row();for(Button v:new Button[]{first,second}){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(v==second)lp.leftMargin=a.dp(8);row.addView(v,lp);}append(body,row,10);}
 private void active(Button button,boolean enabled){button.setEnabled(enabled);button.setAlpha(enabled?1f:.45f);}
 void show(){
  append(body,a.text(a.tr(R.string.appearance_hint),14,a.MUT),8);
  // MainActivity.bar is outside the settings ScrollView, so Apply stays visible.
  applyTop=action(R.string.appearance_apply,this::applyDraft);
  applyTop.setSingleLine(true);applyTop.setMinWidth(0);applyTop.setMinimumWidth(0);
  applyTop.setPadding(a.dp(8),0,a.dp(8),0);
  applyTop.setTextSize(a.uiSize(14));applyTop.setTypeface(null,Typeface.BOLD);a.face(applyTop,true);
  applyTop.setTextColor(a.readableOn(a.ACC,a.TOP));
  applyTop.setBackgroundTintList(null);
  applyTop.setBackground(new RippleDrawable(ColorStateList.valueOf(a.dark?0x22ffffff:0x16000000),null,new android.graphics.drawable.ColorDrawable(Color.WHITE)));
  LinearLayout.LayoutParams headerAction=new LinearLayout.LayoutParams(-2,-1);
  headerAction.setMarginEnd(a.dp(4));a.bar.addView(applyTop,headerAction);
  preview=a.column();a.root.addView(PreviewPane.pinned(a,preview,225,30),1,new LinearLayout.LayoutParams(-1,-2));
  append(body,heading(R.string.palette_style),4);
  choices=a.column();append(body,choices,10);custom=a.column();append(body,custom,10);
  apply=action(R.string.appearance_apply,this::applyDraft);style(apply,true);
  cancel=action(R.string.s002,()->{draft=history.current();refreshDraft();});style(cancel,false);ThemeUi.footerTo(a,a.root,cancel,apply);
  append(body,heading(R.string.appearance_history),4);
  undo=action(R.string.undo_last,()->{if(draft.equals(history.current())&&history.undo())saveAndRefresh();});style(undo,false);
  redo=action(R.string.redo_last,()->{if(draft.equals(history.current())&&history.redo())saveAndRefresh();});style(redo,false);pair(undo,redo);
  for(int i=history.snapshots().size()-1;i>=0;i--){String value=history.snapshots().get(i);LinearLayout row=a.row();row.setPadding(a.dp(8),a.dp(4),a.dp(8),a.dp(4));row.setBackground(a.bg(a.CARD,8));View swatch=new View(a);swatch.setBackground(a.bg(AppearanceHistory.accent(value,a.dark),6));row.addView(swatch,new LinearLayout.LayoutParams(a.dp(24),a.dp(24)));TextView title=a.text(label(value),14,a.INK);a.flex(row,title);if(i==history.cursor())row.addView(new MenuIcon(a,"check",a.ACC,22),new LinearLayout.LayoutParams(a.dp(32),a.dp(32)));else if(i>history.cursor())title.setAlpha(.60f);append(body,row,5);}
  reset=action(R.string.appearance_reset,this::confirmReset);style(reset,false);append(body,reset,8);refreshDraft();
 }
 private void refreshDraft(){
  preview.removeAllViews();preview.addView(sample(draft),new LinearLayout.LayoutParams(-1,-2));
  choices.removeAllViews();LinearLayout modes=a.row();for(String value:new String[]{"standard","pixel"}){int j=AppearanceHistory.PRESETS.indexOf(value);Button v=action(names[j],()->change(state().preset(value)));style(v,state().preset.equals(value));v.setSelected(state().preset.equals(value));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);if(value.equals("pixel"))lp.leftMargin=a.dp(8);modes.addView(v,lp);}append(choices,modes,6);
  Button accent=action(R.string.appearance_accent,()->colorDialog(AppearanceStyle.ACCENT));style(accent,false);GradientDrawable dot=a.bg(state().mainSeed(a.dark),5);dot.setBounds(0,0,a.dp(22),a.dp(22));accent.setCompoundDrawablesRelative(dot,null,null,null);accent.setCompoundDrawablePadding(a.dp(6));append(choices,accent,4);
  refreshCustom();boolean clean=draft.equals(history.current());active(apply,!clean);active(applyTop,!clean);active(cancel,!clean);active(undo,clean&&history.canUndo());active(redo,clean&&history.canRedo());active(reset,!history.current().equals(AppearanceHistory.DEFAULT)||!clean);
 }
 private void applyDraft(){if(history.apply(draft))saveAndRefresh();}
 private void saveAndRefresh(){AppearancePrefs.save(a,history);a.applyAppearance();a.showSettingsPage("appearance");}
 private void confirmReset(){LinearLayout content=a.column();content.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(4));append(content,a.text(a.tr(R.string.appearance_reset_message),14,a.INK),8);append(content,sample(AppearanceHistory.DEFAULT),4);new ThemeUi.Builder(a).setTitle(R.string.appearance_reset_title).setView(content).setNegativeButton(R.string.s002,null).setPositiveButton(R.string.appearance_restore,(d,w)->{if(history.reset())saveAndRefresh();else{draft=history.current();refreshDraft();}}).show();}
 private static final int[] ROLES={R.string.appearance_bg,R.string.appearance_card,R.string.appearance_folder,R.string.appearance_top,R.string.appearance_bottom,R.string.appearance_text,R.string.appearance_heading,R.string.appearance_muted,R.string.appearance_icon,R.string.appearance_accent,R.string.appearance_divider,R.string.appearance_button};
 private final String[] fonts={"system","sans","serif","mono","rounded"};
 private final int[] fontNames={R.string.appearance_font_system,R.string.appearance_font_sans,R.string.appearance_font_serif,R.string.appearance_font_mono,R.string.appearance_font_rounded};
 private void refreshCustom(){custom.removeAllViews();AppearanceStyle s=state();append(custom,heading(R.string.appearance_sizes),4);
  sizeControl(R.string.appearance_ui_size,s.ui,85,125,n->change(state().sizes(n,state().note,state().icon)));
  sizeControl(R.string.appearance_note_size,s.note,75,175,n->change(state().sizes(state().ui,n,state().icon)));
  sizeControl(R.string.appearance_icon_size,s.icon,70,140,n->change(state().sizes(state().ui,state().note,n)));
  append(custom,heading(R.string.appearance_font),4);
  Button font=action(R.string.appearance_font,this::fontDialog);style(font,false);int fi=java.util.Arrays.asList(fonts).indexOf(s.font);font.setText(a.tr(fi<0?R.string.appearance_font_imported:fontNames[fi]));font.setTypeface(AppearanceFonts.type(a,s.effectiveFont(),Typeface.NORMAL));append(custom,font,6);append(custom,sampleText(s,R.string.appearance_sample_text,17,a.INK,false,true),6);
  Button imp=action(R.string.appearance_font_import,()->a.selectAppearanceFont(key->change(state().type(key,state().weight))));style(imp,false);append(custom,imp,6);
  Button bold=action(R.string.appearance_font_bold,()->change(state().type(state().font,1-state().weight)));style(bold,s.weight==1);append(custom,bold,10);
  append(custom,heading(R.string.layout_section),4);for(boolean folder:new boolean[]{false,true}){Button b=action(folder?R.string.layout_folders:R.string.layout_notes,()->CardLayoutEditor.global(a,state(),folder,layout->change(state().layout(layout))));style(b,false);append(custom,b,6);}Button background=action(R.string.note_background_global,()->NoteBackgroundEditor.global(a,state(),value->change(state().background(value))));style(background,false);append(custom,background,6);append(custom,heading(R.string.appearance_colors),4);for(int i=0;i<ROLES.length;i++){final int role=i;Button b=action(ROLES[i],()->colorDialog(role));style(b,false);int color=s.color(role,a.dark);GradientDrawable swatch=a.bg(color,5);swatch.setStroke(a.dp(1),a.MUT);swatch.setBounds(0,0,a.dp(24),a.dp(24));b.setCompoundDrawablesRelative(swatch,null,null,null);b.setCompoundDrawablePadding(a.dp(8));b.setText(a.tr(ROLES[i])+"  #"+(s.colors[i].equals("-")?AppearanceStyle.hexOf(color):s.colors[i]));append(custom,b,6);}
 }
 private AppearanceStyle resized(int id,int n){AppearanceStyle s=state();return id==R.string.appearance_ui_size?s.sizes(n,s.note,s.icon):id==R.string.appearance_note_size?s.sizes(s.ui,n,s.icon):s.sizes(s.ui,s.note,n);}
 private void sizeControl(int id,int initial,int min,int max,java.util.function.IntConsumer done){Button control=action(id,()->{
  LinearLayout panel=a.column(),local=a.column();panel.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));TextView label=a.text("",14,a.INK);append(panel,label,0);SeekBar seek=new SeekBar(a);seek.setMax(max-min);seek.setProgress(initial-min);java.util.function.IntConsumer update=n->{label.setText(a.tr(id)+" · "+n+"%");local.removeAllViews();AppearanceStyle resized=resized(id,n);local.addView(id==R.string.appearance_note_size?readerSample(resized):id==R.string.appearance_icon_size?colorSample(resized,AppearanceStyle.ICON):sample(resized.encode()));};update.accept(initial);seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar bar,int progress,boolean user){update.accept(progress+min);}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}});append(panel,seek,8);
  LinearLayout container=PreviewPane.editor(a,PreviewPane.pinned(a,local,300,42),panel);AlertDialog dialog=new ThemeUi.Builder(a).setTitle(id).setView(container).create();ThemeUi.footerTo(a,container,ThemeUi.action(a,R.string.s002,dialog::dismiss),ThemeUi.action(a,R.string.appearance_apply,()->{dialog.dismiss();done.accept(seek.getProgress()+min);}));PreviewPane.show(a,dialog);
 });style(control,false);control.setText(a.tr(id)+" · "+initial+"%");append(custom,control,6);}
 private void fontDialog(){AppearanceStyle original=state();String[] selected={original.font};LinearLayout local=a.column(),panel=a.column();panel.setPadding(a.dp(16),a.dp(8),a.dp(16),a.dp(8));Runnable update=()->{local.removeAllViews();local.addView(readerSample(original.type(selected[0],original.weight)));};update.run();String[] keys=original.font.startsWith("file-")?java.util.Arrays.copyOf(fonts,fonts.length+1):fonts.clone();if(keys.length>fonts.length)keys[fonts.length]=original.font;Button[] buttons=new Button[keys.length];for(int i=0;i<keys.length;i++){final int index=i;Button b=action(i<fonts.length?fontNames[i]:R.string.appearance_font_imported,()->{selected[0]=keys[index];update.run();for(int j=0;j<buttons.length;j++){style(buttons[j],keys[j].equals(selected[0]));buttons[j].setTypeface(AppearanceFonts.type(a,keys[j],Typeface.NORMAL));}});buttons[i]=b;style(b,keys[i].equals(selected[0]));b.setTypeface(AppearanceFonts.type(a,keys[i],Typeface.NORMAL));append(panel,b,5);}
  LinearLayout container=PreviewPane.editor(a,PreviewPane.pinned(a,local,300,42),panel);AlertDialog dialog=new ThemeUi.Builder(a).setTitle(R.string.appearance_font).setView(container).create();ThemeUi.footerTo(a,container,ThemeUi.action(a,R.string.s002,dialog::dismiss),ThemeUi.action(a,R.string.appearance_apply,()->{dialog.dismiss();change(state().type(selected[0],state().weight));}));PreviewPane.show(a,dialog);
 }

 private void colorDialog(int role){AppearanceStyle original=state();String initial=original.colors[role].equals("-")?AppearanceStyle.hexOf(original.color(role,a.dark)):original.colors[role];new PaletteDialog(a,ROLES[role],initial,true,value->colorSample(original.color(role,value),role),value->change(state().color(role,value)),()->change(state().color(role,"-"))).show();}
 private TextView sampleText(AppearanceStyle s,int id,int size,int color,boolean bold,boolean note){TextView t=new TextView(a);t.setText(id);t.setTextColor(color);t.setTextSize(size*(note?s.note:s.ui)/100f);t.setTypeface(AppearanceFonts.type(a,note?s.noteFont():s.effectiveFont(),bold||s.weight==1?Typeface.BOLD:Typeface.NORMAL));t.setPadding(a.dp(8),a.dp(7),a.dp(8),a.dp(7));return t;}
 private View colorSample(AppearanceStyle s,int role){
  // Preview the affected role directly, not just the first part of the home screen.
  if(role==AppearanceStyle.ACCENT||role==AppearanceStyle.BG)return sample(s.encode());
  boolean dark=a.dark;int top=s.color(AppearanceStyle.TOP,dark),bottom=s.color(AppearanceStyle.BOTTOM,dark),fill=s.color(AppearanceStyle.BUTTON,dark);
  LinearLayout frame=a.column();frame.setTag(ThemeUi.PREVIEW);frame.setPadding(a.dp(8),a.dp(8),a.dp(8),a.dp(8));frame.setBackground(a.bgFor(s,s.color(AppearanceStyle.BG,dark),8));
  if(role==AppearanceStyle.TOP||role==AppearanceStyle.ICON||role==AppearanceStyle.TITLE){LinearLayout header=a.row();header.setBackground(a.bgFor(s,top,6));a.flex(header,sampleText(s,R.string.s004,16,s.readableRole(AppearanceStyle.TITLE,AppearanceStyle.TOP,dark),true,false));for(String icon:new String[]{"calendar","search","plus"})header.addView(new MenuIcon(a,icon,s.readableRole(AppearanceStyle.ICON,AppearanceStyle.TOP,dark),Math.round(22*s.icon/Math.max(1,a.appearance.icon)),s.pixel()),new LinearLayout.LayoutParams(a.dp(38),a.dp(44)));append(frame,header,5);if(role!=AppearanceStyle.TITLE)return frame;}
  if(role==AppearanceStyle.BOTTOM||role==AppearanceStyle.BUTTON){LinearLayout bar=a.row();bar.setBackground(a.bgFor(s,bottom,6));a.flex(bar,sampleText(s,R.string.appearance_apply,14,s.readableRole(AppearanceStyle.ACCENT,AppearanceStyle.BOTTOM,dark),false,false));MenuIcon add=new MenuIcon(a,"plus",ThemePalette.accessible(Color.WHITE,fill),Math.round(24*s.icon/Math.max(1,a.appearance.icon)),s.pixel());add.setBackground(a.bgFor(s,fill,22));bar.addView(add,new LinearLayout.LayoutParams(a.dp(48),a.dp(48)));a.add(frame,bar);return frame;}
  if(role==AppearanceStyle.FOLDER){a.add(frame,CardLayoutEditor.sample(a,s,CardLayouts.FOLDER,true,a.tr(R.string.appearance_sample_folder),"",null,false));return frame;}
  a.add(frame,CardLayoutEditor.sample(a,s,CardLayouts.NOTE,false,a.tr(R.string.preview_note_title),a.tr(R.string.layout_sample_body),null,false));
  if(role==AppearanceStyle.DIVIDER){View divider=new View(a);divider.setBackgroundColor(s.color(AppearanceStyle.DIVIDER,dark));frame.addView(divider,new LinearLayout.LayoutParams(-1,a.dp(2)));a.add(frame,CardLayoutEditor.sample(a,s,CardLayouts.NOTE,false,"",a.tr(R.string.appearance_sample_text),null,false));}
  if(role==AppearanceStyle.TEXT)a.add(frame,readerSample(s));return frame;
 }
 private View readerSample(AppearanceStyle s){LinearLayout reader=a.column();reader.setTag(ThemeUi.PREVIEW);reader.setBackground(a.bgFor(s,s.color(AppearanceStyle.BG,a.dark),8));a.add(reader,sampleText(s,R.string.s004,18,s.readableRole(AppearanceStyle.TITLE,AppearanceStyle.BG,a.dark),true,false));a.add(reader,sampleText(s,R.string.layout_sample_body,17,s.readableRole(AppearanceStyle.TEXT,AppearanceStyle.BG,a.dark),false,true));return reader;}
 private View sample(String value){AppearanceStyle s=AppearanceStyle.parse(value);boolean dark=a.dark;int cardColor=s.color(AppearanceStyle.CARD,dark),topColor=s.color(AppearanceStyle.TOP,dark),bottomColor=s.color(AppearanceStyle.BOTTOM,dark);LinearLayout frame=a.column();frame.setTag(ThemeUi.PREVIEW);frame.setBackground(a.bgFor(s,s.color(AppearanceStyle.BG,dark),10));frame.setPadding(a.dp(8),a.dp(8),a.dp(8),a.dp(8));
  LinearLayout top=a.row();top.setBackground(a.bgFor(s,topColor,6));a.flex(top,sampleText(s,R.string.s004,16,s.readableRole(AppearanceStyle.TITLE,AppearanceStyle.TOP,dark),true,false));for(String kind:new String[]{"calendar","search"})top.addView(new MenuIcon(a,kind,s.color(AppearanceStyle.ICON,dark),Math.round(22*s.icon/Math.max(1,a.appearance.icon)),s.pixel()),new LinearLayout.LayoutParams(a.dp(38),a.dp(44)));append(frame,top,6);
  append(frame,CardLayoutEditor.sample(a,s,s.layouts.folders,true,a.tr(R.string.appearance_sample_folder),"",null,false),4);
  append(frame,CardLayoutEditor.sample(a,s,s.layouts.notes,false,a.tr(R.string.preview_note_title),a.tr(R.string.layout_sample_body),null,false),4);
  LinearLayout reader=a.column();reader.setBackground(a.bgFor(s,s.color(AppearanceStyle.BG,dark),4));a.add(reader,sampleText(s,R.string.appearance_sample_text,17,s.readableRole(AppearanceStyle.TEXT,AppearanceStyle.BG,dark),false,true));append(frame,reader,4);
  View divider=new View(a);divider.setBackgroundColor(s.color(AppearanceStyle.DIVIDER,dark));frame.addView(divider,new LinearLayout.LayoutParams(-1,a.dp(1)));LinearLayout bottom=a.row();bottom.setBackground(a.bgFor(s,bottomColor,6));a.flex(bottom,sampleText(s,R.string.appearance_apply,14,s.readableRole(AppearanceStyle.ACCENT,AppearanceStyle.BOTTOM,dark),false,false));int fill=s.color(AppearanceStyle.BUTTON,dark);MenuIcon plus=new MenuIcon(a,"plus",ThemePalette.accessible(Color.WHITE,fill),Math.round(24*s.icon/Math.max(1,a.appearance.icon)),s.pixel());plus.setBackground(a.bgFor(s,fill,22));bottom.addView(plus,new LinearLayout.LayoutParams(a.dp(44),a.dp(44)));a.add(frame,bottom);return frame;
 }
}
