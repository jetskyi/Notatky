package ua.notatky.app;

import java.util.*;

public class NoteSearchTest {
    static int checks;
    static void check(boolean ok,String label) {
        if(!ok)throw new AssertionError(label);
        checks++;
    }
    static List<NoteSearch.Match> find(String title,String body,String q) {
        return NoteSearch.find(title,body,new Search.Query(q,true),()->false);
    }
    public static void main(String[] args) {
        var m=find("Hello title","hello\nworld HELLO","hello");
        check(m.size()==3,"all title and body occurrences");
        check(m.get(0).title()&&m.get(0).start()==0&&!m.get(1).title()&&m.get(2).start()==12,"document order and raw offsets");
        check(find("","nothing","unrelated").isEmpty(),"no results");
        check(find("hello","hello","  ").isEmpty(),"clear query");
        check(find("","Deutsche Sprache","Sprache Deutsche").size()==1,"reordered words");
        check(find("","Реинкарнация тяжёлого рыцаря","тяжёлый рицарь").size()==1,"fuzzy words");
        String s="😀  before\n\t  hello  after";
        var hit=find("",s,"hello").get(0);
        var excerpt=NoteSearch.excerpt(hit);
        check(excerpt.text().substring(excerpt.start(),excerpt.end()).equals("hello"),"excerpt offsets after whitespace and emoji");
        String id="0123456789abcdef0123456789abcdef";
        var data=new ChecklistRules.Data("Shopping",false,List.of(
            new ChecklistRules.Item("Milk milk",0),new ChecklistRules.Item("Bread",1)));
        String marker=PhotoRules.Spec.checklist(id,data,100,500,0).marker();
        String body="before milk "+marker+" after milk "+AudioRules.marker(id);
        m=find("Milk",body,"milk");
        check(m.size()==5,"ordinary text and individual checklist occurrences");
        check(m.get(0).title()&&!m.get(1).widget()&&m.get(2).widget()&&m.get(2).itemIndex()==0,"checklist location");
        check(m.get(2).start()==body.indexOf(marker)&&m.get(2).end()==body.indexOf(marker)+marker.length(),"widget uses marker bounds");
        check(m.get(4).start()==body.indexOf("milk",body.indexOf(marker)+marker.length()),"offset after marker");
        check(find("",body,id).isEmpty(),"hidden media identifiers excluded");
        check(find("",body,"Shopping").get(0).itemIndex()==-1,"list name");
        check(find("",body,"Bread").get(0).itemIndex()==1,"list item");
        check(NoteSearch.find("hello",body,new Search.Query("hello",true),()->true).isEmpty(),"cancellation");
        String longText="x".repeat(90)+" 😀 hello "+"y".repeat(100);
        excerpt=NoteSearch.excerpt(find("",longText,"hello").get(0));
        check(excerpt.text().startsWith("…")&&excerpt.text().endsWith("…")&&
            excerpt.text().substring(excerpt.start(),excerpt.end()).equals("hello"),"bounded context");
        System.out.println("NoteSearchTest: "+checks+" checks passed");
    }
}
