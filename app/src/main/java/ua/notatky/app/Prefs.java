package ua.notatky.app;
import android.app.LocaleManager;
import android.content.*;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import java.util.Locale;
final class Prefs {
 static String get(Context c,String k,String def){return c.getSharedPreferences("preferences",0).getString(k,def);}
 static void set(Context c,String k,String v){c.getSharedPreferences("preferences",0).edit().putString(k,v).commit();}
 // Read the actual device locales, not the potentially overridden Activity resources.
 static Locale phoneLocale(Context c){LocaleList list=Resources.getSystem().getConfiguration().getLocales();if(Build.VERSION.SDK_INT>=33){LocaleManager manager=c.getSystemService(LocaleManager.class);if(manager!=null)list=manager.getSystemLocales();}return list.isEmpty()?null:list.get(0);}
 static Locale deviceLocale(Context c){return GuideLocale.device(phoneLocale(c));}
 static String languageMode(Context c){return GuideLocale.preference(get(c,"language","system"));}
 static Locale languageLocale(Context c){return GuideLocale.interfaceLocale(languageMode(c),phoneLocale(c));}
 static String[] languageCodes(){return new String[]{"system","uk","ru","en","de"};}
 static String[] languageNames(Context c){return new String[]{c.getString(R.string.language_device)+" · "+languageName(deviceLocale(c).getLanguage()),"🇺🇦 Українська","🇷🇺 Русский","🇬🇧 English","🇩🇪 Deutsch"};}
 static String languageName(String lang){return switch(lang){case "ru" -> "🇷🇺 Русский";case "en" -> "🇬🇧 English";case "de" -> "🇩🇪 Deutsch";default -> "🇺🇦 Українська";};}
 static Context localized(Context c){Locale selected=languageLocale(c);LocaleList actual=c.getResources().getConfiguration().getLocales();if(!actual.isEmpty()&&selected.equals(actual.get(0)))return c;Configuration cfg=new Configuration();cfg.setLocale(selected);return c.createConfigurationContext(cfg);}
 static boolean dark(Context c){String v=get(c,"theme","system");return v.equals("dark")||v.equals("system")&&(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;}
}
