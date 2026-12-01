package ua.notatky.app;
public final class NoteBackgroundsTest {
 static int checks;
 static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
 public static void main(String[] args){
  NoteBackgrounds b=NoteBackgrounds.standard();check(b.isStandard());check(!b.get(12).enabled());check(b.get(12).equals(NoteBackgrounds.DEFAULT));
  NoteBackgrounds.Spec media=new NoteBackgrounds.Spec(true,80,true,false,0,25,75),still=new NoteBackgrounds.Spec(true,40,false,true,8,50,0);
  b=b.change(0,media).change(12,still);check(b.get(13).equals(media));check(b.get(12).equals(still));check(b.change(12,null).get(12).equals(media));check(b.change(0,null).get(12).equals(still));check(!b.change(0,null).get(13).enabled());check(NoteBackgrounds.parse(b.encode()).encode().equals(b.encode()));
  for(String raw:new String[]{"","0:101:1:0:0:50:50","2:10:1:0:0:50:50","1:10:1:0:21:50:50","1:10:1:0:0:-1:50","1:10:1:0:0:50:101","1:10:1:0:0:50:50~0=0:10:1:0:0:50:50","1:10:1:0:0:50:50~4=bad","1:10:1:0:0:50:50~4=0:10:1:0:0:50:50~4=0:10:1:0:0:50:50"})check(NoteBackgrounds.parse(raw)==null);
  AppearanceStyle old=AppearanceStyle.standard("blue").sizes(115,130,110);check(AppearanceStyle.parse(old.encode()).backgrounds.isStandard());AppearanceStyle styled=old.background(b);check(AppearanceStyle.parse(styled.encode()).encode().equals(styled.encode()));check(styled.color(AppearanceStyle.BG,"002244").backgrounds.get(12).equals(still));check(styled.type("mono",1).backgrounds.get(13).equals(media));check(styled.layout(CardLayouts.standard().change("n12",false,new CardLayouts.Spec(80,90,8,3))).backgrounds.get(12).equals(still));check(styled.preset("rose").backgrounds.get(12).equals(still));check(styled.sizes(100,100,100).backgrounds.get(12).equals(still));
  AppearanceHistory h=new AppearanceHistory();check(h.apply(old.encode()));check(h.apply(styled.encode()));check(h.reset());check(AppearanceStyle.parse(h.current()).backgrounds.isStandard());check(h.undo());check(AppearanceStyle.parse(h.current()).backgrounds.get(12).equals(still));check(h.redo());check(h.undo());check(AppearanceHistory.decode(h.encode()).current().equals(styled.encode()));
  check(NoteBackgrounds.blend(0xff000000,0xffffffff,0)==0xff000000);check(NoteBackgrounds.blend(0xff000000,0xffffffff,100)==0xffffffff);check(NoteBackgrounds.blend(0xff000000,0xffffffff,50)==0xff808080);
  for(int base:new int[]{0xff303030,0xfff0f0f0,0xff004466,0xffffee88,0xff111111,0xffffffff}){int fg=AppearanceStyle.readable(base);for(int requested=0;requested<=100;requested+=5){int safe=NoteBackgrounds.safeOpacity(requested,base,fg);check(safe<=requested&&safe>=0);for(int mediaColor:new int[]{0xff000000,0xffffffff,0xff00ff00,0xffff00ff,0xffff0000,0xff00ffff,0xff0000ff})check(AppearanceStyle.contrast(fg,NoteBackgrounds.blend(base,mediaColor,safe))>=4.5-0.000001);}}
  check(NoteBackgrounds.safeOpacity(100,0xff303030,0xffeeeeee,0xffc4c4c4)<100);
  System.out.println("PASS "+checks+" note background checks");
 }
}
