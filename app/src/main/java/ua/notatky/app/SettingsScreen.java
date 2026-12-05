package ua.notatky.app;
import android.view.*;
import android.widget.*;
import android.graphics.Typeface;
import android.content.res.ColorStateList;
import java.util.Arrays;

/** Full-screen settings. All preferences are stored independently of notes. */
final class SettingsScreen {
 final MainActivity a; LinearLayout body;
 SettingsScreen(MainActivity a){this.a=a;}
 void show(String page){
  int title=page.equals("about")?R.string.about_title:page.equals("quick")?R.string.quick_settings:page.equals("calendar")?R.string.notes_calendar:page.equals("guide")?R.string.guide_title:page.equals("connections")?R.string.connections:page.equals("appearance")?R.string.appearance_title:R.string.s080;
  a.base(a.tr(title),page.equals("main")?a::leaveSettings:()->a.showSettingsPage("main"));
  ScrollView sc=new ScrollView(a);sc.setFillViewport(true);body=a.column();body.setPadding(a.dp(16),a.dp(12),a.dp(16),a.dp(24));sc.addView(body);a.root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  if(page.equals("appearance")){new AppearanceScreen(a,body).show();return;}
  if(page.equals("about")){about();return;}
  if(page.equals("quick")){a.add(body,a.text(a.tr(R.string.quick_desc),14,a.MUT));for(QuickSections.Kind k:QuickSections.Kind.values()){if(k==QuickSections.Kind.ALL)continue;toggle(QuickSectionMenu.label(k),R.string.quick_toggle_desc,QuickSectionMenu.visible(a,k),on->Prefs.set(a,"quick_"+k.name(),on?"on":"off"));}return;}
  if(page.equals("calendar")){toggle(R.string.calendar_show_marks,R.string.calendar_marks_desc,a.calendarOption("calendar_marks"),on->Prefs.set(a,"calendar_marks",on?"on":"off"));toggle(R.string.calendar_show_legend,R.string.calendar_legend_desc,a.calendarOption("calendar_legend"),on->Prefs.set(a,"calendar_legend",on?"on":"off"));return;}
  if(page.equals("guide")){Guide g=new Guide(a);entry("customize",a.tr(R.string.individual_note),a.tr(R.string.individual_folder),()->IndividualAppearanceEditor.guide(a));entry("play",g.tr(R.string.tour_replay),g.tr(R.string.tour_replay_desc),a::startLiveTour);a.add(body,a.text(g.tr(R.string.guide_anim_language),13,a.MUT));entry("play",g.tr(R.string.guide_basic),g.tr(R.string.guide_anim_example),()->g.lesson(0,true));TextView h=a.text(g.tr(R.string.guide_all),13,a.ACC);h.setTypeface(null,Typeface.BOLD);a.add(body,h);String[] icons={"plus","search","star","image","calendar","alarm","backup","theme","link","audio","folder","undo"};for(int i=0;i<g.titles.length;i++){final int topic=i;entry(icons[i],g.tr(g.titles[i]),g.tr(R.string.guide_anim_example),()->g.lesson(topic,false));}return;}
  if(page.equals("connections")){a.add(body,a.text(a.tr(R.string.guide_current_connect_desc),16,a.INK));return;}
  section(R.string.s082);String[] codes=Prefs.languageCodes(),names=Prefs.languageNames(a);int current=Math.max(0,Arrays.asList(codes).indexOf(Prefs.languageMode(a)));
  entry("language",a.tr(R.string.s081),names[current],a::languageSettings);
  String theme=Prefs.get(a,"theme","system");entry("theme",a.tr(R.string.s082),a.tr(theme.equals("dark")?R.string.s084:theme.equals("light")?R.string.s085:R.string.s083),()->a.choose(a.tr(R.string.s082),new String[]{a.tr(R.string.s083),a.tr(R.string.s084),a.tr(R.string.s085)},n->{Prefs.set(a,"theme",new String[]{"system","dark","light"}[n]);a.recreate();}));
  toggle(R.string.gif_setting,R.string.settings_animation_desc,a.gifEnabled(),on->{Prefs.set(a,"gif_covers",on?"on":"off");a.gifPreference=on;a.syncGifCovers();});
  section(R.string.appearance_title);entry("customize",a.tr(R.string.appearance_title),a.tr(R.string.appearance_hint),()->a.showSettingsPage("appearance"));
  section(R.string.quick_settings);entry("quick",a.tr(R.string.quick_settings),a.tr(R.string.quick_desc),()->a.showSettingsPage("quick"));
  section(R.string.notes_calendar);entry("calendar",a.tr(R.string.notes_calendar),a.tr(R.string.calendar_settings_desc),()->a.showSettingsPage("calendar"));
  section(R.string.guide_title);entry("play",a.tr(R.string.guide_title),a.tr(R.string.guide_all),()->a.showSettingsPage("guide"));entry("link",a.tr(R.string.connections),"",()->a.showSettingsPage("connections"));
  section(R.string.guide_history);entry("undo",a.tr(R.string.undo_last),"",a::undoLast);entry("redo",a.tr(R.string.redo_last),"",a::redoLast);
  section(R.string.about_title);entry("info",a.tr(R.string.about_title),version(),()->a.showSettingsPage("about"));
 }
 String version(){try{String v=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;return a.getString(R.string.about_version,v==null?"—":v);}catch(android.content.pm.PackageManager.NameNotFoundException e){return "—";}}
 void about(){
  LinearLayout intro=a.column();intro.setPadding(a.dp(12),a.dp(12),a.dp(12),a.dp(12));TextView name=a.text(a.tr(R.string.s004),24,a.INK);name.setTypeface(null,Typeface.BOLD);a.add(intro,name);a.add(intro,a.text(version(),14,a.ACC));a.add(intro,a.text(a.tr(R.string.about_intro),15,a.MUT));card(intro);
  section(R.string.about_features);int[] titles={R.string.guide_notes,R.string.guide_search,R.string.guide_media,R.string.guide_audio,R.string.guide_flags,R.string.guide_quick,R.string.guide_history,R.string.guide_calendar,R.string.guide_reminders,R.string.guide_backup,R.string.guide_personalize};int[] descriptions={R.string.guide_notes_desc,R.string.guide_search_desc,R.string.guide_current_media_desc,R.string.guide_audio_desc,R.string.guide_flags_desc,R.string.guide_quick_desc,R.string.guide_history_desc,R.string.guide_calendar_desc,R.string.guide_reminders_desc,R.string.guide_current_backup_desc,R.string.guide_personalize_desc};
  for(int i=0;i<titles.length;i++){LinearLayout group=a.column();group.setPadding(a.dp(8),a.dp(6),a.dp(8),a.dp(6));TextView title=a.text(a.tr(titles[i]),16,a.INK);title.setTypeface(null,Typeface.BOLD);a.add(group,title);a.add(group,a.text(a.tr(descriptions[i]),14,a.MUT));card(group);}
  section(R.string.about_privacy);a.add(body,a.text(a.tr(R.string.about_storage),14,a.MUT));entry("play",a.tr(R.string.guide_title),a.tr(R.string.guide_all),()->a.showSettingsPage("guide"));
 }
 void section(int id){TextView t=a.text(a.tr(id),13,a.ACC);t.setTypeface(null,Typeface.BOLD);t.setPadding(a.dp(4),a.dp(16),a.dp(4),a.dp(6));a.add(body,t);}
 void card(View view){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,a.dp(7));view.setBackground(a.bg(a.CARD,9));body.addView(view,lp);}
 void entry(String kind,String title,String desc,Runnable action){LinearLayout r=a.row();r.setMinimumHeight(a.dp(64));r.setPadding(a.dp(8),a.dp(7),a.dp(4),a.dp(7));FrameLayout slot=new FrameLayout(a);View bubble=new View(a);bubble.setBackground(a.bg((a.ACC & 0x00ffffff)|0x16000000,10));slot.addView(bubble,new FrameLayout.LayoutParams(a.dp(42),a.dp(42),Gravity.CENTER));slot.addView(new MenuIcon(a,kind,a.appearance.colors[AppearanceStyle.ICON].equals("-")?a.ACC:a.iconInk,29),new FrameLayout.LayoutParams(a.dp(42),a.dp(42),Gravity.CENTER));r.addView(slot,new LinearLayout.LayoutParams(a.dp(54),a.dp(50)));LinearLayout words=a.column();words.setGravity(Gravity.CENTER_VERTICAL);a.flex(r,words);TextView tt=a.text(title,16,a.INK);tt.setTypeface(null,Typeface.BOLD);a.face(tt,true);tt.setPadding(a.dp(4),a.dp(5),a.dp(4),a.dp(5));a.add(words,tt);if(!desc.isEmpty()){TextView dd=a.text(desc,13,a.MUT);dd.setPadding(a.dp(4),a.dp(2),a.dp(4),a.dp(5));a.add(words,dd);}r.addView(a.icon("right",title,action),new LinearLayout.LayoutParams(a.dp(44),a.dp(50)));r.setOnClickListener(v->action.run());r.setFocusable(true);card(r);}
 void toggle(int title,int desc,boolean checked,java.util.function.Consumer<Boolean> action){LinearLayout r=a.row();r.setPadding(a.dp(8),a.dp(6),a.dp(12),a.dp(6));r.addView(new MenuIcon(a,title==R.string.gif_setting?"image":title==R.string.calendar_show_marks||title==R.string.calendar_show_legend?"calendar":"quick",a.ACC,29),new LinearLayout.LayoutParams(a.dp(54),a.dp(50)));LinearLayout words=a.column();a.flex(r,words);TextView tt=a.text(a.tr(title),16,a.INK);tt.setPadding(a.dp(4),a.dp(5),a.dp(4),a.dp(5));a.add(words,tt);TextView dd=a.text(a.tr(desc),13,a.MUT);dd.setPadding(a.dp(4),a.dp(2),a.dp(4),a.dp(5));a.add(words,dd);Switch sw=new Switch(a);sw.setContentDescription(a.tr(title));sw.setChecked(checked);sw.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{a.ACC,a.MUT}));sw.setOnCheckedChangeListener((v,on)->action.accept(on));r.addView(sw,new LinearLayout.LayoutParams(-2,a.dp(48)));r.setOnClickListener(v->sw.setChecked(!sw.isChecked()));card(r);}
}
