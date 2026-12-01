package ua.notatky.app;

import java.util.ArrayDeque;
import java.util.Arrays;

/** Pixel operations shared by the cover editor and host tests. The canvas is opaque. */
final class DrawingRules {
 static final int WIDTH=900, HEIGHT=600, WHITE=0xffffffff, LIMIT=10;
 private DrawingRules(){}
 static int blend(int base,int color,int opacity){
  int a=Math.max(0,Math.min(255,opacity));int result=0xff000000;
  for(int s=0;s<24;s+=8)result|=(((base>>>s&255)*(255-a)+(color>>>s&255)*a+127)/255)<<s;
  return result;
 }
 /** Exact four-connected bucket fill. A pixel is recolored when queued, at most once. */
 static boolean fill(int[] pixels,int w,int h,int x,int y,int color,int opacity){
  if(w<=0||h<=0||(long)w*h!=pixels.length||x<0||x>=w||y<0||y>=h)return false;
  int start=y*w+x,old=pixels[start],replacement=blend(old,color,opacity);
  if(old==replacement)return false;
  int[] queue=new int[pixels.length];int head=0,tail=0;pixels[start]=replacement;queue[tail++]=start;
  while(head<tail){int i=queue[head++];int col=i%w;
   if(col>0&&pixels[i-1]==old){pixels[i-1]=replacement;queue[tail++]=i-1;}
   if(col+1<w&&pixels[i+1]==old){pixels[i+1]=replacement;queue[tail++]=i+1;}
   if(i>=w&&pixels[i-w]==old){pixels[i-w]=replacement;queue[tail++]=i-w;}
   if(i<pixels.length-w&&pixels[i+w]==old){pixels[i+w]=replacement;queue[tail++]=i+w;}
  }return true;
 }
 static final class History {
  private final ArrayDeque<int[]> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
  private void push(ArrayDeque<int[]> stack,int[] pixels){if(stack.size()==LIMIT)stack.removeFirst();stack.addLast(pixels.clone());}
  boolean record(int[] before,int[] after){if(Arrays.equals(before,after))return false;push(undo,before);redo.clear();return true;}
  int[] undo(int[] current){if(undo.isEmpty())return null;push(redo,current);return undo.removeLast();}
  int[] redo(int[] current){if(redo.isEmpty())return null;push(undo,current);return redo.removeLast();}
  boolean canUndo(){return !undo.isEmpty();} boolean canRedo(){return !redo.isEmpty();}
  void clear(){undo.clear();redo.clear();}
 }
}
