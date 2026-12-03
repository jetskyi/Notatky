package ua.notatky.app;
public final class AppearanceHistoryTest {
 private static int checks;
 private static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
 public static void main(String[] args){
  AppearanceHistory h=new AppearanceHistory();check(h.current().equals("standard"));check(!h.canUndo()&&!h.canRedo());check(!h.apply("bad"));check(!h.apply(null));check(!h.apply("standard"));
  check(h.apply("blue"));check(h.apply("rose"));check(h.undo());check(h.current().equals("blue"));check(h.canRedo());check(h.redo());check(h.current().equals("rose"));
  check(h.reset());check(h.current().equals("standard"));check(h.undo());check(h.current().equals("rose"));check(h.redo());check(h.current().equals("standard"));check(h.undo());check(h.apply("green"));check(!h.canRedo());
  check(h.undo());AppearanceHistory restored=AppearanceHistory.decode(h.encode());check(restored!=null&&restored.encode().equals(h.encode()));check(restored.canRedo());check(restored.redo());check(restored.current().equals("green"));
  for(int i=0;i<60;i++)check(h.apply(i%2==0?"blue":"violet"));check(h.snapshots().size()==11);check(h.cursor()==10);for(int i=0;i<10;i++)check(h.undo());check(!h.undo());for(int i=0;i<10;i++)check(h.redo());check(!h.redo());
  for(String raw:new String[]{null,"","2|0|standard","1|-1|standard","1|2|standard","1|0|bogus","1|0|standard,standard","1|0|standard,","1|0|","1|not-a-number|standard","1|0|standard|blue","x".repeat(4097)})check(AppearanceHistory.decode(raw)==null);
  check(AppearanceHistory.accent("standard",true)==0xff61d8cc);check(AppearanceHistory.accent("standard",false)==0xff008579);check(AppearanceHistory.actionFill("standard")==0xff008579);
  for(String value:AppearanceHistory.PRESETS){check((AppearanceHistory.accent(value,true)>>>24)==255);check((AppearanceHistory.accent(value,false)>>>24)==255);check((AppearanceHistory.actionFill(value)>>>24)==255);}
  AppearanceHistory branch=new AppearanceHistory();check(branch.apply("blue"));check(branch.apply("pixel"));check(branch.undo());check(branch.discardRedo());check(branch.current().equals("blue")&&!branch.canRedo()&&branch.canUndo());check(!branch.discardRedo());check(AppearanceHistory.decode(branch.encode()).encode().equals(branch.encode()));check(branch.undo());check(branch.current().equals("standard"));check(branch.redo());check(branch.current().equals("blue"));
  System.out.println("PASS "+checks+" appearance history checks (reset, undo/redo, persistence, branching, bounds and invalid backups)");
 }
}
