package ua.notatky.app;
import java.util.Locale;
public class GuideLocaleTest {
 public static void main(String[] args){String[][] cases={{"uk-UA","uk"},{"ru-RU","ru"},{"en-GB","en"},{"en-US","en"},{"de-DE","de"},{"de-AT","de"},{"fr-FR","uk"},{"pl-PL","uk"},{"ja-JP","uk"},{"und","uk"}};for(String[] c:cases)if(!GuideLocale.choose(Locale.forLanguageTag(c[0])).equals(c[1]))throw new AssertionError(c[0]);if(!GuideLocale.choose(null).equals("uk"))throw new AssertionError();System.out.println("PASS 11 guide locale cases (4 languages, regional variants and Ukrainian fallback)");}
}
