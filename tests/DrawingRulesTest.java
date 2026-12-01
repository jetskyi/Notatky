package ua.notatky.app;
import java.util.Arrays;
public final class DrawingRulesTest {
 static int count;static void check(boolean ok){count++;if(!ok)throw new AssertionError("check "+count);}
 public static void main(String[] args){
  int white=DrawingRules.WHITE,black=0xff000000,red=0xffff0000,blue=0xff0000ff;
  check(DrawingRules.blend(white,black,0)==white);check(DrawingRules.blend(white,black,255)==black);check(DrawingRules.blend(white,black,128)==0xff7f7f7f);check(DrawingRules.blend(red,blue,128)==0xff7f0080);
  int[] box={white,white,black,white,white,white,black,white,black,black,black,white};
  check(DrawingRules.fill(box,4,3,0,0,red,255));check(Arrays.equals(box,new int[]{red,red,black,white,red,red,black,white,black,black,black,white}));
  check(DrawingRules.fill(box,4,3,3,2,blue,128));check(box[3]==0xff7f7fff&&box[7]==box[3]&&box[11]==box[3]);check(box[1]==red);
  check(!DrawingRules.fill(box,4,3,-1,0,red,255));check(!DrawingRules.fill(box,4,3,4,0,red,255));check(!DrawingRules.fill(box,3,3,0,0,red,255));check(!DrawingRules.fill(box,4,3,0,0,red,255));check(!DrawingRules.fill(box,4,3,0,0,blue,0));
  int[] diagonal={white,black,black,white};check(DrawingRules.fill(diagonal,2,2,0,0,red,255));check(diagonal[3]==white);
  int[] full=new int[DrawingRules.WIDTH*DrawingRules.HEIGHT];Arrays.fill(full,white);check(DrawingRules.fill(full,DrawingRules.WIDTH,DrawingRules.HEIGHT,899,599,black,255));check(Arrays.stream(full).allMatch(p->p==black));
  DrawingRules.History h=new DrawingRules.History();check(!h.canUndo()&&!h.canRedo());check(h.undo(new int[]{0})==null);check(h.redo(new int[]{0})==null);check(!h.record(new int[]{1},new int[]{1}));
  int[] p={1},q={2};check(h.record(p,q));p[0]=42;int[] prev=h.undo(q);check(prev[0]==1);check(h.canRedo());check(!h.record(prev,prev));check(h.canRedo());check(h.redo(prev)[0]==2);check(!h.canRedo());
  h.undo(q);check(h.record(new int[]{1},new int[]{3}));check(!h.canRedo());h.clear();check(!h.canUndo());
  for(int i=0;i<15;i++)check(h.record(new int[]{i},new int[]{i+1}));int[] current={15};for(int i=14;i>=5;i--){current=h.undo(current);check(current[0]==i);}check(h.undo(current)==null);for(int i=6;i<=15;i++){current=h.redo(current);check(current[0]==i);}check(h.redo(current)==null);
  java.util.Random random=new java.util.Random(169);for(int n=0;n<100;n++){int w=1+random.nextInt(20),height=1+random.nextInt(20);int[] a=new int[w*height];for(int i=0;i<a.length;i++)a[i]=random.nextBoolean()?white:black;int x=random.nextInt(w),y=random.nextInt(height),original=a[y*w+x];int[] expected=a.clone();boolean[] visited=new boolean[a.length];expectedFill(expected,visited,w,height,x,y,original,red);check(DrawingRules.fill(a,w,height,x,y,red,255));check(Arrays.equals(expected,a));}
  System.out.println("PASS "+count+" drawing rules checks");
 }
 static void expectedFill(int[] a,boolean[] visited,int w,int h,int x,int y,int original,int replacement){if(x<0||x>=w||y<0||y>=h)return;int i=y*w+x;if(visited[i]||a[i]!=original)return;visited[i]=true;a[i]=replacement;expectedFill(a,visited,w,h,x-1,y,original,replacement);expectedFill(a,visited,w,h,x+1,y,original,replacement);expectedFill(a,visited,w,h,x,y-1,original,replacement);expectedFill(a,visited,w,h,x,y+1,original,replacement);}
}
