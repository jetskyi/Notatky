package ua.notatky.app;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import java.nio.charset.StandardCharsets;

/** A symbol has its own style and colour, independent of the application's icon font. */
final class IndividualSymbol extends View {
 private final Paint p=new Paint(); private final Bitmap image; private final Drawable app;
 private final String emoji;private final CyberIconShape mask;private final int primary,secondary;private final boolean pixel;private final float size;
 static String symbol(AppearanceStyle s,String key,boolean folder){String v=s.individual.inherited(key,IndividualStyles.SYMBOL);return v==null?(folder?"folder":"none"):v;}
 static boolean right(AppearanceStyle s,String key){return "right".equals(s.individual.inherited(key,IndividualStyles.SYMBOL_POSITION));}
 static int slot(MainActivity a,AppearanceStyle s){return a.dp(Math.max(32,34*s.icon/100+8));}
 IndividualSymbol(MainActivity a,AppearanceStyle s,String key,String value,boolean folder){super(a);String mode=s.individual.inherited(key,IndividualStyles.SYMBOL_STYLE);pixel=mode==null?s.pixel():mode.equals("pixel");size=a.dp(28*s.icon/100f);primary=color(s,key,IndividualStyles.SYMBOL_PRIMARY,s.readableRole(AppearanceStyle.ICON,AppearanceStyle.CARD,a.dark));secondary=color(s,key,IndividualStyles.SYMBOL_SECONDARY,ThemePalette.generate(primary,a.dark,true)[AppearanceStyle.FOLDER]);Bitmap bitmap=null;Drawable drawable=null;String em=null;CyberIconShape shape=null;try{if(value.equals("app")){drawable=a.getApplicationInfo().loadIcon(a.getPackageManager());}else if(value.startsWith("emoji-")){em=new String(IndividualStyles.payloadBytes(value),StandardCharsets.UTF_8);}else if(value.startsWith("png-")){byte[] bytes=IndividualStyles.payloadBytes(value);bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length);}else if(!value.equals("none")){shape=CyberIconShape.create(value);}}catch(RuntimeException ignored){}image=bitmap;app=drawable;emoji=em;mask=shape;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 private static int color(AppearanceStyle s,String key,int prop,int fallback){String v=s.individual.inherited(key,prop);return v==null?fallback:0xff000000|Integer.parseInt(v,16);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);float n=Math.min(size,Math.min(getWidth(),getHeight()));if(n<=0)return;float x=(getWidth()-n)/2,y=(getHeight()-n)/2;RectF r=new RectF(x,y,x+n,y+n);p.setAlpha(255);p.setAntiAlias(!pixel);p.setFilterBitmap(!pixel);
  if(image!=null){float scale=n/Math.max(image.getWidth(),image.getHeight());float w=image.getWidth()*scale,h=image.getHeight()*scale;r.set((getWidth()-w)/2f,(getHeight()-h)/2f,(getWidth()+w)/2f,(getHeight()+h)/2f);c.drawBitmap(image,null,r,p);return;}if(app!=null){app.setBounds((int)x,(int)y,(int)(x+n),(int)(y+n));app.draw(c);return;}if(emoji!=null){p.setColor(primary);p.setTextSize(n*.82f);p.setTypeface(Typeface.DEFAULT);p.setTextAlign(Paint.Align.CENTER);float width=p.measureText(emoji);if(width>n)p.setTextSize(p.getTextSize()*n/width);c.drawText(emoji,getWidth()/2f,getHeight()/2f-(p.ascent()+p.descent())/2,p);return;}if(mask==null)return;
  if(!pixel){p.setAntiAlias(true);p.setStyle(Paint.Style.FILL);float unit=n/24f;for(int j=0;j<24;j++)for(int i=0;i<24;i++){int v=mask.pixels[j*24+i];if(v==0)continue;p.setColor(v==2?secondary:primary);p.setAlpha(v==3?36:255);c.drawRoundRect(x+i*unit,y+j*unit,x+(i+1)*unit,y+(j+1)*unit,unit*.12f,unit*.12f,p);}return;}
  c.save();c.translate(x,y);c.scale(n/24f,n/24f);p.setAntiAlias(false);for(int j=0;j<24;j++)for(int i=0;i<24;i++){int role=mask.pixels[j*24+i];if(role==0)continue;p.setColor(role==2?secondary:primary);p.setAlpha(role==3?36:255);c.drawRect(i,j,i+1,j+1,p);}c.restore();
 }
 static IndividualSymbol create(MainActivity a,AppearanceStyle s,String key,String value,boolean folder){return new IndividualSymbol(a,s,key,value,folder);}
}
