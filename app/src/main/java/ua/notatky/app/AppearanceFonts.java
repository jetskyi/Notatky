package ua.notatky.app;
import android.content.Context;
import android.graphics.Typeface;
import java.io.*;
import java.security.MessageDigest;
import java.util.Locale;

/** Imports only bounded font files, into app-private storage with content-derived names. */
final class AppearanceFonts {
 static final int MAX_BYTES=2*1024*1024;
 static File file(Context c,String key){if(!key.matches("file-[a-f0-9]{64}"))throw new IllegalArgumentException();return new File(new File(c.getFilesDir(),"appearance-fonts"),key);}
 static String importFont(Context c,InputStream in)throws Exception{ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(out.size()+n>MAX_BYTES)throw new IOException("Font too large");out.write(buf,0,n);}return install(c,out.toByteArray());}
 static String install(Context c,byte[] bytes)throws Exception{if(bytes.length<12||bytes.length>MAX_BYTES)throw new IOException("Invalid font size");boolean ttf=bytes[0]==0&&bytes[1]==1&&bytes[2]==0&&bytes[3]==0,otf=bytes[0]=='O'&&bytes[1]=='T'&&bytes[2]=='T'&&bytes[3]=='O';if(!ttf&&!otf)throw new IOException("Invalid font header");StringBuilder hash=new StringBuilder("file-");for(byte b:MessageDigest.getInstance("SHA-256").digest(bytes))hash.append(String.format(Locale.ROOT,"%02x",b&255));String key=hash.toString();File target=file(c,key);if(target.isFile())return key;File dir=target.getParentFile();if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("Cannot create font directory");File tmp=File.createTempFile("import-",".tmp",dir);try{try(FileOutputStream os=new FileOutputStream(tmp)){os.write(bytes);}Typeface tf=Typeface.createFromFile(tmp);if(tf==null)throw new IOException("Invalid font");if(!tmp.renameTo(target)&&!target.isFile())throw new IOException("Cannot save font");return key;}finally{tmp.delete();}}
 static Typeface type(Context c,String font,int style){try{if(font.startsWith("file-"))return Typeface.create(Typeface.createFromFile(file(c,font)),style);return Typeface.create(switch(font){case "sans"->"sans-serif";case "serif"->"serif";case "mono"->"monospace";case "rounded"->"sans-serif-medium";default->(String)null;},style);}catch(Exception e){return Typeface.defaultFromStyle(style);}}
}
