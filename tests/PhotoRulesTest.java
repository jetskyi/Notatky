package ua.notatky.app;
public class PhotoRulesTest {
 public static void main(String[] args){
  PhotoRules.Spec p=new PhotoRules.Spec("a".repeat(32),1600,900,'R',42,0,false);
  String body="Привіт 🌟 world\nnext";String inserted=PhotoRules.insert(body,7,p);
  check(PhotoRules.hits(inserted).size()==1);PhotoRules.Hit h=PhotoRules.hits(inserted).get(0);
  check(inserted.substring(0,h.start()).concat(inserted.substring(h.end())).equals(body));
  check(PhotoRules.safeOffset(inserted,h.start()+2)==h.end());check(PhotoRules.splits(inserted,h.start()+1,h.end()));
  check(!PhotoRules.splits(inserted,h.start(),h.end()));check(PhotoRules.mask(inserted).length()==inserted.length());
  check(PhotoRules.plain(inserted,"[photo]").contains("[photo]"));check(PhotoRules.width(p,1000)==420);
  check(PhotoRules.height(p,1000)==237);check(PhotoRules.x(p,1000)==580);
  PhotoRules.Spec r=p.geometry('L',90,-90,true);check(r.percent()==48&&r.angle()==270&&r.flip());check(r.ratio()<1);check(PhotoRules.height(r,1000)>PhotoRules.width(r,1000));
  check(PhotoRules.hits(r.marker()).get(0).spec().equals(r));check(PhotoRules.wrapEnd(inserted,h)==inserted.indexOf('\n',h.end()));
  String audio="⟦audio:"+"b".repeat(32)+"⟧";check(PhotoRules.safeOffset(audio,4)==audio.length());
  check(PhotoRules.hits(p.marker().replace(":42:",":99:")).isEmpty());check(PhotoRules.ids(p.marker()+p.marker()).size()==1);
  check(PhotoRules.x(p.geometry('C',65,0,false),1000)==175);
  System.out.println("PASS 19 inline photo geometry/reference assertions");
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
}
