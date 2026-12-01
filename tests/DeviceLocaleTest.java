package ua.notatky.app;
import java.util.Locale;
public class DeviceLocaleTest {
 public static void main(String[] args){
  String[] phone={"uk-UA","ru-RU","en-GB","en-US","de-DE","de-AT","de-CH","fr-FR","pl-PL","ja-JP","und"};
  String[] expected={"uk","ru","en","en","de","de","de","uk","uk","uk","uk"};
  String[] modes={null,"","system","unknown","uk","ru","en","de"};int count=0;
  for(int i=0;i<phone.length;i++)for(String mode:modes){Locale p=Locale.forLanguageTag(phone[i]);Locale chosen=GuideLocale.interfaceLocale(mode,p);String want=GuideLocale.supported(mode)?mode:expected[i];if(!chosen.getLanguage().equals(want))throw new AssertionError(phone[i]+"/"+mode);if(!GuideLocale.device(p).getLanguage().equals(expected[i]))throw new AssertionError("tutorial");if(GuideLocale.supported(p.getLanguage())&&want.equals(p.getLanguage())&&!chosen.equals(p))throw new AssertionError("region");count++;}
  if(!GuideLocale.interfaceLocale(null,null).equals(Locale.forLanguageTag("uk-UA")))throw new AssertionError("fallback");
  System.out.println("PASS "+(count+1)+" device locale, manual preference, region and tutorial fallback checks");
 }
}
