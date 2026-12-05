package ua.notatky.app;

import java.util.Arrays;
import java.util.Locale;

/** Complete, validated appearance snapshot; legacy named presets remain readable. */
final class AppearanceStyle {
 static final int BG=0,CARD=1,FOLDER=2,TOP=3,BOTTOM=4,TEXT=5,TITLE=6,MUTED=7,ICON=8,ACCENT=9,DIVIDER=10,BUTTON=11;
 static final int ROLES=12;
 final int[] derivedDark,derivedLight;
 final String preset,font; final int ui,note,icon,weight; final String[] colors; final CardLayouts layouts; final NoteBackgrounds backgrounds; final IndividualStyles individual;
 AppearanceStyle(String preset,int ui,int note,int icon,String font,int weight,String[] colors){this(preset,ui,note,icon,font,weight,colors,CardLayouts.standard());}
 AppearanceStyle(String preset,int ui,int note,int icon,String font,int weight,String[] colors,CardLayouts layouts){this(preset,ui,note,icon,font,weight,colors,layouts,NoteBackgrounds.standard());}
 AppearanceStyle(String preset,int ui,int note,int icon,String font,int weight,String[] colors,CardLayouts layouts,NoteBackgrounds backgrounds){this(preset,ui,note,icon,font,weight,colors,layouts,backgrounds,IndividualStyles.empty());}
 AppearanceStyle(String preset,int ui,int note,int icon,String font,int weight,String[] colors,CardLayouts layouts,NoteBackgrounds backgrounds,IndividualStyles individual){this.individual=individual;this.preset=preset;this.ui=ui;this.note=note;this.icon=icon;this.font=font;this.weight=weight;this.colors=colors.clone();this.layouts=layouts;this.backgrounds=backgrounds;derivedDark=derive(true);derivedLight=derive(false);}
 static AppearanceStyle standard(String preset){String[] colors=new String[ROLES];Arrays.fill(colors,"-");return new AppearanceStyle(preset,100,100,100,"system",0,colors);}
 static AppearanceStyle parse(String raw){
  if(raw==null)return null;if(AppearanceHistory.PRESETS.contains(raw))return standard(raw);
  String[] f=raw.split(";",-1);if((f.length!=6+ROLES&&f.length!=7+ROLES&&f.length!=8+ROLES&&f.length!=9+ROLES)||!AppearanceHistory.PRESETS.contains(f[0]))return null;
  try{int ui=Integer.parseInt(f[1]),note=Integer.parseInt(f[2]),icon=Integer.parseInt(f[3]),weight=Integer.parseInt(f[5]);if(ui<85||ui>125||note<75||note>175||icon<70||icon>140||weight<0||weight>1||!f[4].matches("system|sans|serif|mono|rounded|file-[a-f0-9]{64}"))return null;
   String[] colors=Arrays.copyOfRange(f,6,6+ROLES);for(String c:colors)if(!c.matches("-|[A-F0-9]{6}|[A-F0-9]{8}"))return null;CardLayouts layout=f.length==6+ROLES?CardLayouts.standard():CardLayouts.parse(f[6+ROLES]);if(layout==null)return null;NoteBackgrounds backgrounds=f.length>=8+ROLES?NoteBackgrounds.parse(f[7+ROLES]):NoteBackgrounds.standard();if(backgrounds==null)return null;IndividualStyles individual=f.length==9+ROLES?IndividualStyles.parse(f[8+ROLES]):IndividualStyles.empty();if(individual==null)return null;return new AppearanceStyle(f[0],ui,note,icon,f[4],weight,colors,layout,backgrounds,individual);
  }catch(NumberFormatException e){return null;}
 }
 String encode(){AppearanceStyle base=standard(preset);if(ui==100&&note==100&&icon==100&&weight==0&&font.equals("system")&&Arrays.equals(colors,base.colors)&&layouts.isStandard()&&backgrounds.isStandard()&&individual.isEmpty())return preset;return preset+";"+ui+";"+note+";"+icon+";"+font+";"+weight+";"+String.join(";",colors)+(layouts.isStandard()&&backgrounds.isStandard()&&individual.isEmpty()?"":";"+layouts.encode())+(backgrounds.isStandard()&&individual.isEmpty()?"":";"+backgrounds.encode())+(individual.isEmpty()?"":";"+individual.encode());}
 AppearanceStyle preset(String p){return new AppearanceStyle(p,ui,note,icon,font,weight,colors,layouts,backgrounds,individual);}
 AppearanceStyle sizes(int u,int n,int i){return new AppearanceStyle(preset,u,n,i,font,weight,colors,layouts,backgrounds,individual);}
 AppearanceStyle type(String f,int w){return new AppearanceStyle(preset,ui,note,icon,f,w,colors,layouts,backgrounds,individual);}
 AppearanceStyle color(int role,String value){String[] c=colors.clone();c[role]=value;return new AppearanceStyle(preset,ui,note,icon,font,weight,c,layouts,backgrounds,individual);}
 AppearanceStyle layout(CardLayouts value){return new AppearanceStyle(preset,ui,note,icon,font,weight,colors,value,backgrounds,individual);}
 AppearanceStyle background(NoteBackgrounds value){return new AppearanceStyle(preset,ui,note,icon,font,weight,colors,layouts,value,individual);}
 AppearanceStyle individual(IndividualStyles value){return new AppearanceStyle(preset,ui,note,icon,font,weight,colors,layouts,backgrounds,value);}
 AppearanceStyle forItem(String key){return individual.resolve(this,key);}
 boolean pixel(){return "pixel".equals(preset);}
 String effectiveFont(){return pixel()&&"system".equals(font)?"mono":font;}
 String noteFont(){return pixel()&&"system".equals(font)?"system":font;}
 private static final int[] PIXEL_DARK={0xff0a0b17,0xff171629,0xffff79dc,0xff101426,0xff101426,0xffe7e9ff,0xffa4fbff,0xffaaaecf,0xff71f3ff,0xff37ebf5,0xff434369,0xff37ebf5};
 private static final int[] PIXEL_LIGHT={0xffedeaf7,0xfff9f8ff,0xff94216d,0xffe0e6f4,0xffe0e6f4,0xff23213c,0xff174b66,0xff554b72,0xff126078,0xff006276,0xffaaa3cf,0xff006276};
 boolean styled(){if(!preset.equals("standard"))return true;for(String c:colors)if(!c.equals("-"))return true;return false;}
 int mainSeed(boolean dark){String v=colors[ACCENT];return v.equals("-")?baseColor(ACCENT,dark):ThemePalette.seed(v,baseColor(ACCENT,dark));}
 private int[] derive(boolean dark){if(colors[ACCENT].equals("-")&&(preset.equals("standard")||pixel()))return null;return ThemePalette.generate(mainSeed(dark),dark,pixel());}
 private int fallback(int role,boolean dark){int[] derived=dark?derivedDark:derivedLight;return derived==null?baseColor(role,dark):derived[role];}
 int color(int role,boolean dark){String value=colors[role];if(role==ACCENT||value.equals("-"))return fallback(role,dark);if(value.length()==6)return 0xff000000|Integer.parseInt(value,16);long rgba=Long.parseLong(value,16);int opacity=(int)rgba&255;int rgb=(int)(rgba>>>8);int bg=fallback(role,dark);int result=0xff000000;for(int shift:new int[]{0,8,16})result|=(((rgb>>shift&255)*opacity+(bg>>shift&255)*(255-opacity)+127)/255)<<shift;return result;}
 private int baseColor(int role,boolean dark){if(pixel())return (dark?PIXEL_DARK:PIXEL_LIGHT)[role];return switch(role){case BG,BOTTOM->dark?0xff303030:0xfff0f0f0;case CARD->dark?0xff414141:0xffffffff;case TOP->dark?0xff212121:0xfffafafa;case TEXT,TITLE,ICON->dark?0xffeeeeee:0xff242424;case MUTED->dark?0xffc4c4c4:0xff575757;case FOLDER,ACCENT->AppearanceHistory.presetAccent(preset,dark);case DIVIDER->dark?0xff373737:0xffe1e1e1;case BUTTON->AppearanceHistory.presetActionFill(preset);default->throw new IllegalArgumentException();};}
 // CSS RGB/RGBA. Translucent roles are composited onto their standard theme color.
 static String hex(String input){if(input==null)return null;String s=input.trim().replaceFirst("^#","").toUpperCase(Locale.ROOT);if(!s.matches("[0-9A-F]{3}|[0-9A-F]{4}|[0-9A-F]{6}|[0-9A-F]{8}"))return null;if(s.length()==3||s.length()==4){StringBuilder b=new StringBuilder();for(char c:s.toCharArray())b.append(c).append(c);s=b.toString();}if(s.length()==8&&s.endsWith("FF"))s=s.substring(0,6);return s;}
 static String hexOf(int color){return String.format(Locale.ROOT,"%06X",color&0xffffff);}
 static double luminance(int color){double[] v={(color>>16&255)/255d,(color>>8&255)/255d,(color&255)/255d};for(int i=0;i<3;i++)v[i]=v[i]<=.04045?v[i]/12.92:Math.pow((v[i]+.055)/1.055,2.4);return .2126*v[0]+.7152*v[1]+.0722*v[2];}
 static double contrast(int a,int b){double x=luminance(a),y=luminance(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
 static int readable(int bg){return contrast(bg,0xffffffff)>=contrast(bg,0xff111111)?0xffffffff:0xff111111;}
 int readableRole(int role,int surface,boolean dark){int fg=color(role,dark),bg=color(surface,dark);return contrast(fg,bg)>=4.5?fg:readable(bg);}
}
