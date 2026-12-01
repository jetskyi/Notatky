package ua.notatky.app;
public final class CardLayoutsTest {
 static int checks;static void check(boolean b){if(!b)throw new AssertionError("check "+(checks+1));checks++;}
 public static void main(String[] args){
  CardLayouts base=CardLayouts.standard();check(base.isStandard());check(base.previewSql().equals("substr(body,1,240)"));check(base.get(CardLayouts.note(42),false).equals(CardLayouts.NOTE));check(base.get(CardLayouts.folder("Папка 🐱,;|"),true).equals(CardLayouts.FOLDER));
  CardLayouts.Spec global=new CardLayouts.Spec(85,170,10,6), individual=new CardLayouts.Spec(60,200,12,CardLayouts.FULL), folder=new CardLayouts.Spec(80,90,4,0);
  String f=CardLayouts.folder("Папка 🐱,;|");CardLayouts a=base.change(null,false,global).change(CardLayouts.note(42),false,individual).change(f,true,folder);
  check(a.get(CardLayouts.note(43),false).equals(global));check(a.get(CardLayouts.note(42),false).equals(individual));check(a.get(f,true).equals(folder));check(a.get(null,true).equals(CardLayouts.FOLDER));check(a.get(CardLayouts.note(42),false).maxLines(true)==Integer.MAX_VALUE);check(global.maxLines(false)==6);check(CardLayouts.NOTE.maxLines(true)==2&&CardLayouts.NOTE.maxLines(false)==3);check(individual.pixelWidth(500)==300);
  check(a.previewSql().equals("CASE WHEN id=42 THEN body ELSE substr(body,1,12000) END"));check(a.change(CardLayouts.note(42),false,null).get(CardLayouts.note(42),false).equals(global));check(a.change(null,false,null).get(null,false).equals(CardLayouts.NOTE));check(CardLayouts.parse(a.encode()).encode().equals(a.encode()));check(CardLayouts.parse("100:68:7:0~100:54:7:0~n1=1:1:0:0")==null);check(CardLayouts.parse("100:68:7:0~100:54:7:0~n1=60:48:0:0~n1=60:48:0:0")==null);
  for(String bad:new String[]{"100:0:0:0","101:100:7:0","59:80:0:0","80:80:25:0","80:80:0:31","80:80:0:-3","x:80:0:0"})check(CardLayouts.Spec.parse(bad)==null);
  AppearanceStyle old=AppearanceStyle.standard("blue").sizes(100,110,100);String oldCode=old.encode();check(AppearanceStyle.parse(oldCode).layouts.isStandard());AppearanceStyle styled=old.layout(a);check(AppearanceStyle.parse(styled.encode()).layouts.encode().equals(a.encode()));check(styled.color(AppearanceStyle.CARD,"123456").layouts.encode().equals(a.encode()));check(styled.preset("rose").layouts.encode().equals(a.encode()));check(styled.sizes(90,100,100).layouts.encode().equals(a.encode()));check(styled.type("serif",1).layouts.encode().equals(a.encode()));
  AppearanceHistory history=new AppearanceHistory();check(history.apply(styled.encode()));check(history.reset());check(history.current().equals("standard"));check(history.undo());check(AppearanceStyle.parse(history.current()).layouts.encode().equals(a.encode()));check(AppearanceHistory.decode(history.encode()).encode().equals(history.encode()));check(history.redo());
  CardLayouts many=base;for(int i=1;i<=668;i++)many=many.change(CardLayouts.note(i),false,individual);check(CardLayouts.parse(many.encode()).overrides.size()==668);check(AppearanceHistory.decode("1|0|"+old.layout(many).encode())!=null);
  System.out.println("PASS "+checks+" card layout checks");
 }
}
