package ua.notatky.app;
import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.Path;
/** Regression for the settings guide and replay language; host-side, not Android instrumentation. */
public class GuideSelectedLanguageTest {
 public static void main(String[] args) throws Exception {
  String[] phones={"uk-UA","ru-RU","en-US","de-DE","fr-FR"};
  String[] modes={"system","uk","ru","en","de"};
  int count=0;
  for(String phone:phones)for(String mode:modes){Locale p=Locale.forLanguageTag(phone);String expected=mode.equals("system")?GuideLocale.choose(p):mode; if(!GuideLocale.interfaceLocale(mode,p).getLanguage().equals(expected))throw new AssertionError(phone+" / "+mode);count++;}
  Path src=Path.of("app/src/main/java/ua/notatky/app");
  String guide=Files.readString(src.resolve("Guide.java"));
  if(!guide.contains("Locale selected=Prefs.languageLocale(a);language=selected.getLanguage();")||guide.contains("Prefs.deviceLocale(a)"))throw new AssertionError("Guide ignores app language");
  if(!Files.readString(src.resolve("LiveTour.java")).contains("language=new Guide(a)"))throw new AssertionError("Tour translation path");
  if(!Files.readString(src.resolve("Prefs.java")).contains("GuideLocale.interfaceLocale(languageMode(c),phoneLocale(c))"))throw new AssertionError("Preference routing");
  System.out.println("PASS "+count+" manual/system language combinations and 3 source wiring checks");
 }
}
