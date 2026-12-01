package ua.notatky.app;

import java.text.Normalizer;
import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.regex.*;

/** Offline, Unicode-aware search. Offsets always refer to the unmodified original text. */
public final class Search {
    private Search() {}
    public record Hit(int start, int end, int score) {}
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}][\\p{L}\\p{M}\\p{N}]*");
    private static final Pattern MARK = Pattern.compile("\\p{M}+");
        private static final Pattern SUFFIX = Pattern.compile("(иями|ями|ами|ого|его|ому|ему|ыми|ими|ая|яя|ый|ий|ой|ые|ие|ую|юю|аря|ів|ові|еві|ення|ання|ість|en|er|es|ing|ed|s)$");
    private static final Map<Integer,String> TRANSLIT = new HashMap<>();
    static {
        String letters="абвгдеёжзийклмнопрстуфхцчшщъыьэюяєіїґ";
        String[] forms={"a","b","v","g","d","e","e","zh","z","i","y","k","l","m","n","o","p","r","s","t","u","f","kh","ts","ch","sh","shch","","y","","e","yu","ya","ye","i","yi","g"};
        for(int i=0;i<letters.length();i++)TRANSLIT.put((int)letters.charAt(i),forms[i]);
    }
    static String norm(String s){return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('ё','е'),Normalizer.Form.NFC);}
    static String latin(String s){
        StringBuilder b=new StringBuilder();
        s=norm(s).replace("ß","ss").replace("ä","ae").replace("ö","oe").replace("ü","ue");
        // Transliterate Cyrillic before stripping Latin combining accents.
        s.codePoints().forEach(cp->{String v=TRANSLIT.get(cp);if(v==null)b.appendCodePoint(cp);else b.append(v);});
        return MARK.matcher(Normalizer.normalize(b.toString(),Normalizer.Form.NFD)).replaceAll("");
    }
    static String phonetic(String s){return s.replace("shch","sh").replace("sch","sh").replace("tch","ch").replace("tsch","ch").replace("kh","h").replace("ch","h").replace("ph","f").replace("th","t").replace("ck","k").replace("qu","kv").replace("w","v").replace("c","k").replace("y","i").replace("ae","e").replace("oe","o").replace("ue","u").replaceAll("(.)\\1+","$1");}
    static String skeleton(String s){return s.replaceAll("[aeiouy]", "");}
    static String stem(String s){String t=SUFFIX.matcher(s).replaceFirst("");return t.length()>=3?t:s;}
    // Optimal string alignment distance; adjacent transpositions cost one edit.
    static int dist(String a,String b){
        if(a.equals(b))return 0;
        int n=a.length(),m=b.length();int[] prev2=new int[m+1],prev=new int[m+1],cur=new int[m+1];
        for(int j=0;j<=m;j++)prev[j]=j;
        for(int i=1;i<=n;i++){
            cur[0]=i;for(int j=1;j<=m;j++){
                cur[j]=Math.min(Math.min(cur[j-1]+1,prev[j]+1),prev[j-1]+(a.charAt(i-1)==b.charAt(j-1)?0:1));
                if(i>1&&j>1&&a.charAt(i-1)==b.charAt(j-2)&&a.charAt(i-2)==b.charAt(j-1))cur[j]=Math.min(cur[j],prev2[j-2]+1);
            }int[] t=prev2;prev2=prev;prev=cur;cur=t;
        }return prev[m];
    }
    private static boolean numeric(String s){return s.codePoints().anyMatch(Character::isDigit);}
    private static class Form {
        final String nativeWord,latin,phon,root,latinRoot,skel;
        final boolean digits;
        Form(String word){nativeWord=norm(word);digits=numeric(nativeWord);latin=digits?nativeWord:Search.latin(nativeWord);phon=digits?latin:phonetic(latin);root=digits?nativeWord:stem(nativeWord);latinRoot=digits?root:phonetic(Search.latin(root));skel=digits?phon:skeleton(phon);}
    }
    private static int editScore(String a,String b,int ceiling){
        int len=Math.max(a.length(),b.length()), min=Math.min(a.length(),b.length());
        if(min<4||len>96)return 0;
        int limit=min<=5?1:min<=8?2:3;
        if(Math.abs(a.length()-b.length())>limit)return 0;
        int d=dist(a,b);return d<=limit?ceiling-7*d:0;
    }
    private static int similarity(Form q,Form w){
        String a=q.nativeWord,b=w.nativeWord;
        if(a.equals(b))return 100;
        // Numbers and identifiers should not fuzzily match other numbers.
        if(q.digits||w.digits)return 0;
        if(a.length()>=3&&b.startsWith(a))return 92;
        if(a.length()>96||b.length()>96)return 0;
        int best=0;
        if(q.latin.equals(w.latin)&&q.latin.length()>=3)best=94;
        if(q.root.equals(w.root)&&q.root.length()>=3)best=Math.max(best,89);
        if(q.latin.length()>=4&&w.latin.startsWith(q.latin))best=Math.max(best,86);
        if(q.latinRoot.length()>=4&&q.latinRoot.equals(w.latinRoot))best=Math.max(best,85);
        if(q.phon.equals(w.phon)&&q.phon.length()>=4)best=Math.max(best,88);
        best=Math.max(best,editScore(a,b,85));
        best=Math.max(best,editScore(q.latin,w.latin,83));
        best=Math.max(best,editScore(q.phon,w.phon,80));
        best=Math.max(best,editScore(q.latinRoot,w.latinRoot,77));
        // Sound-alike fallback: require long, close consonant structures AND bounded edit distance.
        int n=Math.min(q.phon.length(),w.phon.length()), k=Math.min(q.skel.length(),w.skel.length());
        if(n>=8&&k>=5&&Math.abs(q.phon.length()-w.phon.length())<=4&&Math.abs(q.skel.length()-w.skel.length())<=1){
            int d=dist(q.skel,w.skel);
            if(d<=1&&dist(q.phon,w.phon)<=Math.max(3,Math.max(q.phon.length(),w.phon.length())/2))best=Math.max(best,66-6*d);
        }
        return best;
    }
    static int similarity(String a,String b){return similarity(new Form(a),new Form(b));}
    private record Token(int start,int end,int[] scores){}
    private static final Comparator<Hit> ORDER=Comparator.comparingInt(Hit::score).reversed().thenComparingInt(Hit::start).thenComparingInt(Hit::end);
    /** A prepared query owns a bounded cache; use from one worker only. */
    public static final class Query {
        final Pattern exact;
        final boolean fuzzy,empty;
        final List<Form> terms=new ArrayList<>();
        final Map<String,int[]> cache=new LinkedHashMap<String,int[]>(256,.75f,true){protected boolean removeEldestEntry(Map.Entry<String,int[]> e){return size()>8192;}};
        public Query(String query,boolean fuzzy){
            String q=query.trim();empty=q.isEmpty();this.fuzzy=fuzzy;
            exact=Pattern.compile(Pattern.quote(q.replace('ё','е').replace('Ё','Е')),Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE);
            Matcher m=WORD.matcher(q);while(m.find()){if(m.end()-m.start()>96||terms.size()>=16){terms.clear();break;}terms.add(new Form(m.group()));}
        }
        private int[] scores(String word){if(word.length()>96)return new int[terms.size()];String key=norm(word);int[] cached=cache.get(key);if(cached!=null)return cached;Form f=new Form(key);int[] s=new int[terms.size()];for(int i=0;i<s.length;i++)s[i]=similarity(terms.get(i),f);cache.put(key,s);return s;}
        public List<Hit> find(String text){return find(text,()->false);}
        public List<Hit> find(String text,BooleanSupplier cancelled){
            ArrayList<Hit> all=new ArrayList<>();if(empty||cancelled.getAsBoolean())return all;
            Matcher em=exact.matcher(text.replace('ё','е').replace('Ё','Е'));while(em.find()){all.add(new Hit(em.start(),em.end(),100));if(cancelled.getAsBoolean())return Collections.emptyList();}
            if(!fuzzy||terms.isEmpty()||terms.size()>16)return all;
            Matcher wm=WORD.matcher(text);ArrayList<Token> line=new ArrayList<>();int last=0;
            while(wm.find()){
                if(cancelled.getAsBoolean())return Collections.emptyList();
                if(terms.size()>1&&hasNewline(text,last,wm.start())){addPhrases(line,all);line.clear();}
                int[] s=scores(wm.group());
                if(terms.size()==1){if(s[0]>0)all.add(new Hit(wm.start(),wm.end(),Math.min(99,s[0])));}
                else line.add(new Token(wm.start(),wm.end(),s));
                last=wm.end();
            }
            if(terms.size()>1)addPhrases(line,all);
            // Exact matches win any overlap. Keep independent matches, including on the same line.
            all.sort(ORDER);TreeMap<Integer,Hit> accepted=new TreeMap<>();ArrayList<Hit> out=new ArrayList<>();
            for(Hit h:all){if(cancelled.getAsBoolean())return Collections.emptyList();var left=accepted.floorEntry(h.start());var right=accepted.ceilingEntry(h.start());if(left!=null&&left.getValue().end()>h.start()||right!=null&&right.getKey()<h.end())continue;accepted.put(h.start(),h);out.add(h);}
            return out;
        }
        private void addPhrases(List<Token> ts,List<Hit> out){
            int n=terms.size(),window=Math.min(48,Math.max(8,n*3));if(ts.size()<n)return;
            // Anchor on first query word. Other terms may appear in any order, but must be distinct nearby words.
            for(int i=0;i<ts.size();i++){
                Token anchor=ts.get(i);if(anchor.scores[0]==0)continue;
                int low=Math.max(0,i-window+1),high=Math.min(ts.size(),i+window);boolean[] used=new boolean[high-low];used[i-low]=true;
                int first=i,last=i,sum=anchor.scores[0];boolean ok=true;
                for(int q=1;q<n;q++){
                    int best=-1,bestScore=0,bestDist=Integer.MAX_VALUE;
                    for(int j=low;j<high;j++)if(!used[j-low]){int s=ts.get(j).scores[q],d=Math.abs(j-i);if(s>bestScore||(s>0&&s==bestScore&&d<bestDist)){best=j;bestScore=s;bestDist=d;}}
                    if(best<0){ok=false;break;}used[best-low]=true;first=Math.min(first,best);last=Math.max(last,best);sum+=bestScore;
                }
                if(ok&&last-first<window)out.add(new Hit(ts.get(first).start,ts.get(last).end,Math.min(99,sum/n-Math.min(8,last-first+1-n))));
            }
        }
    }
    private static boolean hasNewline(String t,int a,int b){for(int i=a;i<b;i++)if(t.charAt(i)=='\n'||t.charAt(i)=='\r')return true;return false;}
    public static List<Hit> find(String text,String query,boolean fuzzy){return new Query(query,fuzzy).find(text);}
}
