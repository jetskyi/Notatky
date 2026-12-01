package ua.notatky.app;
public final class ThemePaletteTest {
 static int count;static void check(boolean b){if(!b)throw new AssertionError("check "+(count+1));count++;}
 public static void main(String[] args){
  for(String mode:new String[]{"standard","pixel"})for(boolean dark:new boolean[]{false,true})for(int r=0;r<=255;r+=17)for(int g=0;g<=255;g+=51)for(int b=0;b<=255;b+=51){
   String hex=String.format(java.util.Locale.ROOT,"%02X%02X%02X",r,g,b);AppearanceStyle style=AppearanceStyle.standard(mode).color(AppearanceStyle.ACCENT,hex);int[] p=ThemePalette.generate(0xff000000|r<<16|g<<8|b,dark,mode.equals("pixel"));
   for(int role=0;role<AppearanceStyle.ROLES;role++){check((p[role]>>>24)==255);check(p[role]==style.color(role,dark));}
   for(int role:new int[]{AppearanceStyle.TEXT,AppearanceStyle.MUTED,AppearanceStyle.ACCENT,AppearanceStyle.FOLDER,AppearanceStyle.TITLE,AppearanceStyle.ICON})for(int surface:new int[]{AppearanceStyle.CARD,AppearanceStyle.TOP,AppearanceStyle.BOTTOM,AppearanceStyle.BG})check(AppearanceStyle.contrast(p[role],p[surface])>=4.5);
   for(int role:new int[]{AppearanceStyle.TITLE,AppearanceStyle.ICON})check(AppearanceStyle.contrast(p[role],p[AppearanceStyle.TOP])>=4.5);
   check(AppearanceStyle.contrast(ThemePalette.accessible(0xffffffff,p[AppearanceStyle.BUTTON]),p[AppearanceStyle.BUTTON])>=4.5);
   check(AppearanceStyle.parse(style.encode()).encode().equals(style.encode()));check(style.color(AppearanceStyle.CARD,"123456").color(AppearanceStyle.CARD,dark)==0xff123456);
  }
  AppearanceStyle red=AppearanceStyle.standard("standard").color(AppearanceStyle.ACCENT,"D83F52");check(red.color(AppearanceStyle.BG,true)!=0xff303030);check(red.color(AppearanceStyle.CARD,true)!=0xff414141);check(red.color(AppearanceStyle.BUTTON,true)==0xffd83f52);AppearanceHistory h=new AppearanceHistory();check(h.apply(red.encode()));check(h.reset());check(h.undo());check(h.current().equals(red.encode()));check(AppearanceHistory.decode(h.encode()).current().equals(red.encode()));System.out.println("PASS "+count+" theme checks");
 }
}
