package ua.notatky.app;
import java.nio.file.*;
import java.util.*;
public class SmartSearchTest {
 static int checks;
 static void check(boolean b,String label){if(!b)throw new AssertionError(label);checks++;System.out.println("PASS "+label);}
 static void match(String text,String q,String expected){var hits=Search.find(text,q,true);check(hits.stream().anyMatch(h->text.substring(h.start(),h.end()).equals(expected)),q+" -> "+expected);}
 public static void main(String[] args)throws Exception{
  match("Мой список Аниме", "ониме", "Аниме");
  match("My Anime list", "ониме", "Anime");
  match("My Anime list", "аниме", "Anime");
  match("Мой список аниме", "Anime", "аниме");
  match("Документ: Бефундберихт", "бефендирихт", "Бефундберихт");
  match("Документ: Befundbericht", "бефендирихт", "Befundbericht");
  match("Befundbericht", "бефундберихт", "Befundbericht");
  match("Реинкарнация тяжёлого рыцаря", "тяжёлый рицарь", "тяжёлого рыцаря");
  match("Naruto Shippuden", "наруто", "Naruto");
  match("Rimuru Tempest", "римуру", "Rimuru");
  match("Українські нотатки", "нотаток", "нотатки");
  match("Українські нотатки", "нотаткы", "нотатки");
  match("Deutsche Sprache", "Sprache Deutsche", "Deutsche Sprache");
  match("Müller", "Mueller", "Müller");
  match("Straße", "Strasse", "Straße");
  match("Naruto", "Naurto", "Naruto");
  match("Reincarnation", "reincar", "Reincar");
  match("😀 Аниме 🎬", "ониме", "Аниме");
  match("cafe\u0301", "café", "cafe\u0301");
  var mixed=Search.find("ониме Anime Аниме Anime", "Anime",true);
  check(mixed.size()==4&&mixed.get(0).score()==100&&mixed.get(1).score()==100,"exact before approximate, all same-line results");
  check(Search.find("Anime аниме", "Anime",false).size()==1,"exact-only mode");
  check(Search.find("banana apple zebra", "аниме",true).isEmpty(),"reject unrelated Latin words");
  check(Search.find("магазин работа привет", "бефендирихт",true).isEmpty(),"reject unrelated Cyrillic words");
  check(Search.find("12345 12346", "12347",true).isEmpty(),"no fuzzy numeric identifiers");
  check(Search.find("Anime", "Anime Anime",true).isEmpty(),"distinct phrase tokens");
  check(Search.find("Anime\nNaruto", "Naruto Anime",true).isEmpty(),"no accidental cross-line fuzzy phrase");
  check(Search.find("Anime", "   ",true).isEmpty(),"empty query");
  check(new Search.Query("anime",true).find("Anime",()->true).isEmpty(),"cancellation");
  StringBuilder b=new StringBuilder();for(int i=0;i<10000;i++)b.append("Ordinary note entry ").append(i).append('\n');b.append("Реинкарнация тяжёлого рыцаря\nBefundbericht\nAnime");
  long start=System.nanoTime();check(Search.find(b.toString(),"бефендирихт",true).size()==1,"10003-line note");System.out.println("Synthetic search elapsed ms: "+(System.nanoTime()-start)/1000000);
  if(args.length>0){String body=Files.readString(Path.of(args[0]));start=System.nanoTime();var hits=new Search.Query("бефендирихт",true).find(body);check(hits.stream().anyMatch(h->body.substring(h.start(),h.end()).equalsIgnoreCase("Бефундберихт")),"actual export: target found (no personal content printed)");System.out.println("Actual export search elapsed ms: "+(System.nanoTime()-start)/1000000);
   var notes=ImportText.myNotesParts(body);check(notes.size()==668,"actual export: 668 separately parsed notes");
   var prepared=new Search.Query("бефендирихт",true);int matched=0;boolean target=false;start=System.nanoTime();for(var note:notes){var found=prepared.find(note.body());if(!found.isEmpty())matched++;for(var h:found)if(note.body().substring(h.start(),h.end()).equalsIgnoreCase("Бефундберихт"))target=true;}
   check(target,"prepared global search across 668 separate notes finds target");System.out.println("Actual 668-note scan elapsed ms: "+(System.nanoTime()-start)/1000000);System.out.println("Matching notes: "+matched+" (not a precision measurement)");}
  System.out.println("PASS total: "+checks);
 }
}
