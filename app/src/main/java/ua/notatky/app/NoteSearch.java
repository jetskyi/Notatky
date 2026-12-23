package ua.notatky.app;

import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;

/** Search locations in the original editor text, including labels stored inside list markers. */
final class NoteSearch {
    record Match(boolean title, int start, int end, int score, String text,
                 int from, int to, boolean widget, int itemIndex) {}
    record Excerpt(String text, int start, int end) {}
    private record ObjectRange(int start, int end, ChecklistRules.Data list) {}

    static List<Match> find(String title, String body, Search.Query query, BooleanSupplier cancelled) {
        ArrayList<Match> out = new ArrayList<>();
        addText(out, title, 0, true, query, cancelled);
        ArrayList<ObjectRange> objects = new ArrayList<>();
        for (PhotoRules.Hit h : PhotoRules.hits(body))
            objects.add(new ObjectRange(h.start(), h.end(), h.spec().list()));
        Matcher audio = AudioRules.MARKER.matcher(body);
        while (audio.find()) objects.add(new ObjectRange(audio.start(), audio.end(), null));
        objects.sort(Comparator.comparingInt(ObjectRange::start));
        int pos = 0;
        for (ObjectRange object : objects) {
            if (cancelled.getAsBoolean()) return Collections.emptyList();
            if (object.start < pos) continue;
            addText(out, body.substring(pos, object.start), pos, false, query, cancelled);
            if (object.list != null) {
                addLabel(out, object.list.name(), object, -1, query, cancelled);
                for (int i=0;i<object.list.items().size();i++)
                    addLabel(out, object.list.items().get(i).text(), object, i, query, cancelled);
            }
            pos = object.end;
        }
        addText(out, body.substring(pos), pos, false, query, cancelled);
        return cancelled.getAsBoolean() ? Collections.emptyList() : out;
    }

    private static void addText(List<Match> out, String text, int offset, boolean title,
                                Search.Query query, BooleanSupplier cancelled) {
        ArrayList<Search.Hit> hits = new ArrayList<>(query.find(text, cancelled));
        hits.sort(Comparator.comparingInt(Search.Hit::start).thenComparingInt(Search.Hit::end));
        for (Search.Hit h : hits)
            out.add(new Match(title, offset + h.start(), offset + h.end(), h.score(), text,
                    h.start(), h.end(), false, -2));
    }

    private static void addLabel(List<Match> out, String text, ObjectRange object, int itemIndex,
                                 Search.Query query, BooleanSupplier cancelled) {
        ArrayList<Search.Hit> hits = new ArrayList<>(query.find(text, cancelled));
        hits.sort(Comparator.comparingInt(Search.Hit::start));
        for (Search.Hit h : hits)
            out.add(new Match(false, object.start, object.end, h.score(), text, h.start(), h.end(), true, itemIndex));
    }

    static Excerpt excerpt(Match hit) {
        String s = hit.text;
        int a = Math.max(0, hit.from - 38), b = Math.min(s.length(), hit.to + 58);
        if (a > 0 && Character.isLowSurrogate(s.charAt(a))) a--;
        if (b < s.length() && b > 0 && Character.isHighSurrogate(s.charAt(b - 1))) b++;
        StringBuilder text = new StringBuilder();
        if (a > 0) text.append('…');
        int start = text.length() + hit.from - a, end = text.length() + hit.to - a;
        for (int i = a; i < b; i++) {
            char c = s.charAt(i);
            text.append(Character.isWhitespace(c) ? ' ' : c);
        }
        if (b < s.length()) text.append('…');
        return new Excerpt(text.toString(), start, end);
    }
}
