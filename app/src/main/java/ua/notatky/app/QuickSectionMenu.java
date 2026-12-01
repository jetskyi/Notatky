package ua.notatky.app;

import android.database.Cursor;
import android.view.*;
import android.widget.PopupMenu;
import java.util.*;

/** Anchored section selector: all real folders and independent cover/flag filters. */
final class QuickSectionMenu {
 static final String GIF="(mediaKind='gif' OR EXISTS (SELECT 1 FROM cover_media WHERE note=notes.id AND part=0 AND substr(data,1,6)='R0lGOD'))";
 static int label(QuickSections.Kind k){return switch(k){case ALL -> R.string.quick_all;case STAR -> R.string.starred;case PIN -> R.string.s015;case EMOJI -> R.string.quick_emoji;case PHOTO -> R.string.quick_photo;case ANIMATED -> R.string.quick_animated;case AUDIO -> R.string.quick_audio;};}
 static boolean visible(MainActivity a,QuickSections.Kind k){return k==QuickSections.Kind.ALL||!"off".equals(Prefs.get(a,"quick_"+k.name(),"on"));}
 static void show(MainActivity a,View anchor){
  if(!a.homeVisible||a.isFinishing())return;
  EnumMap<QuickSections.Kind,Integer> counts=new EnumMap<>(QuickSections.Kind.class);
  for(QuickSections.Kind k:QuickSections.Kind.values())counts.put(k,0);
  TreeMap<String,Integer> folders=new TreeMap<>();
  try(Cursor c=a.db.getReadableDatabase().rawQuery("SELECT starred,pinned,emoji<>'',photo<>'',"+GIF+",mediaKind='video',folder,"+AudioStore.HAS+" FROM notes WHERE deleted=0",null)){
   while(c.moveToNext()){
    for(QuickSections.Kind k:QuickSections.Kind.values())if(k.matches(c.getInt(0)!=0,c.getInt(1)!=0,c.getInt(2)!=0,c.getInt(3)!=0,c.getInt(4)!=0,c.getInt(5)!=0,c.getInt(7)!=0))counts.put(k,counts.get(k)+1);
    String folder=c.getString(6);if(folder!=null&&!folder.isEmpty())folders.merge(folder,1,Integer::sum);
   }
  }catch(Exception e){a.toast(a.tr(R.string.s112));return;}
  PopupMenu menu=new PopupMenu(a,anchor);ArrayList<Runnable> actions=new ArrayList<>();
  for(QuickSections.Kind k:QuickSections.Kind.values()){
   if(!visible(a,k))continue;
   boolean checked=!a.trash&&a.folderFilter==null&&a.quickSection==k;
   int id=actions.size();actions.add(()->a.setQuickSection(k));menu.getMenu().add(1,id,id,a.tr(label(k))+"  ·  "+counts.get(k)).setCheckable(true).setChecked(checked);
  }
  menu.getMenu().add(2,100000,100000,a.tr(R.string.folders)).setEnabled(false);
  for(var f:folders.entrySet()){
   String name=f.getKey();int id=actions.size();actions.add(()->a.setSection(false,false,name));menu.getMenu().add(3,id,100001+id,name+"  ·  "+f.getValue()).setCheckable(true).setChecked(!a.trash&&name.equals(a.folderFilter));
  }
  int create=actions.size();actions.add(()->new FolderEditor(a,null,0,0).open());menu.getMenu().add(4,create,200000,a.tr(R.string.new_folder));
  int settings=actions.size();actions.add(()->{a.rememberScroll();a.showSettingsPage("quick");});menu.getMenu().add(4,settings,200001,a.tr(R.string.quick_settings));
  if(a.appearance.styled()){CyberPopup.show(a,anchor,menu.getMenu(),false,n->{if(n>=0&&n<actions.size())actions.get(n).run();});return;}
  menu.setOnMenuItemClickListener(item->{int n=item.getItemId();if(n>=0&&n<actions.size()){actions.get(n).run();return true;}return false;});menu.show();
 }
}
