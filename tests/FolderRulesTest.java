package ua.notatky.app;
import java.util.*;
public class FolderRulesTest {
 static int checks=0;
 static void eq(int a,int b){checks++;if(a!=b)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
  eq(FolderRules.similarity("❤️","❤"),100);eq(FolderRules.similarity("👍🏻","👍🏿"),100);eq(FolderRules.similarity("👩‍💻","👨‍💻"),0);
  eq(FolderRules.similarity("😂","🤣"),70);eq(FolderRules.similarity("🐱","🐈"),70);eq(FolderRules.similarity("💙","💛"),70);eq(FolderRules.similarity("🚗","🚕"),70);eq(FolderRules.similarity("⚽","🏀"),70);eq(FolderRules.similarity("🚗","🐱"),0);eq(FolderRules.similarity("🇺🇦","🇩🇪"),0);eq(FolderRules.similarity("🇺🇦","🇺🇦"),100);eq(FolderRules.similarity("",""),0);eq(FolderRules.similarity("1️⃣","1"),0);
  eq(FolderRules.score(List.of("🐱","🚗"),List.of("🐈","🚗")),100);eq(FolderRules.score(List.of("🐱"),List.of("🐈","💛")),70);eq(FolderRules.score(List.of(),List.of("😀")),0);
  for(int n=1;n<100;n++){List<Long> all=new ArrayList<>(),keep=new ArrayList<>();for(long i=0;i<n;i++){all.add(i);if(i%2==0)keep.add(i);}Set<Long> removed=FolderRules.removed(all,keep);eq(removed.size(),n/2);for(long id:removed)eq((int)(id%2),1);}
  List<String> seeds=List.of("❤️","🚗","🐱","👍🏾","⚽","🇩🇪","😀");for(String x:seeds)for(String y:seeds)eq(FolderRules.similarity(x,y),FolderRules.similarity(y,x));
  System.out.println("PASS "+checks+" emoji scoring, normalization, symmetry and staged folder membership checks");
 }
}
