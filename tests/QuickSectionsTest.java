package ua.notatky.app;
public class QuickSectionsTest {
 public static void main(String[] args){int tests=0;
  for(int n=0;n<128;n++){
   boolean s=(n&1)!=0,p=(n&2)!=0,e=(n&4)!=0,f=(n&8)!=0,g=(n&16)!=0,v=(n&32)!=0,a=(n&64)!=0;
   boolean[] expected={true,s,p,e,f&&!g&&!v,g||v,a};
   for(QuickSections.Kind k:QuickSections.Kind.values()){
    if(k.matches(s,p,e,f,g,v,a)!=expected[k.ordinal()])throw new AssertionError(k+" "+n);
    if(QuickSections.Kind.read(k.name())!=k)throw new AssertionError(k);tests+=2;
   }
  }
  if(QuickSections.Kind.read(null)!=QuickSections.Kind.ALL||QuickSections.Kind.read("bad")!=QuickSections.Kind.ALL)throw new AssertionError();
  System.out.println("PASS "+(tests+2)+" filter and saved-state combinations");
 }
}
