package ua.notatky.app;
import java.util.Locale;
/** Shared locale policy: interface and tutorials follow the selected app language, defaulting to the device. */
final class GuideLocale {
 static boolean supported(String lang){return "uk".equals(lang)||"ru".equals(lang)||"en".equals(lang)||"de".equals(lang);}
 static String choose(Locale locale){String lang=locale==null?"":locale.getLanguage();return supported(lang)?lang:"uk";}
 static String preference(String stored){return supported(stored)?stored:"system";}
 static Locale device(Locale locale){return locale!=null&&supported(locale.getLanguage())?locale:Locale.forLanguageTag("uk-UA");}
 static Locale interfaceLocale(String stored,Locale phone){String mode=preference(stored);Locale device=device(phone);if(mode.equals("system")||mode.equals(device.getLanguage()))return device;return Locale.forLanguageTag(switch(mode){case "uk" -> "uk-UA";case "ru" -> "ru-RU";case "en" -> "en-GB";case "de" -> "de-DE";default -> "uk-UA";});}
}
