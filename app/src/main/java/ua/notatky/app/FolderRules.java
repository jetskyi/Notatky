package ua.notatky.app;
import java.util.*;
/** Offline suggestions: emoji variants and curated families, not automatic classification. */
final class FolderRules {
 private static final String[] FAMILIES={
  "😀 😃 😄 😁 😆 😅 😂 🤣 😊 🙂 🙃 ☺ 😇 🤗 😸 😺 😹 😻",
  "😍 🥰 😘 😗 😙 😚 😻 💋 💌",
  "😢 😭 😿 🥲 😥 😞 😔 ☹ 🙁 😟 😓",
  "😠 😡 🤬 😤 👿 😾",
  "😮 😯 😲 😳 😱 🤯",
  "😴 😪 🥱 💤",
  "😛 😜 😝 🤪 😋",
  "❤ 🧡 💛 💚 💙 💜 🤎 🖤 🤍 🩷 🩵 🩶 💖 💗 💓 💕 💞 💝 💘 ♥ ❣ 💟 💔 ❤️‍🔥 ❤️‍🩹",
  "⭐ 🌟 ✨ 💫 🌠",
  "🐈 🐈‍⬛ 🐱 😺 😸 😹 😻 😼 😽 🙀 😿 😾",
  "🐕 🐶 🐩 🦮 🐕‍🦺",
  "🐻 🐻‍❄️ 🧸",
  "🚗 🚙 🚕 🏎 🚘 🚖",
  "⚽ 🏀 🏈 ⚾ 🥎 🏐 🏉 🎾 🏓",
  "🎵 🎶 🎼 🎧 🎤 🎸 🎹 🥁 🎷 🎺 🎻",
  "📖 📚 📕 📗 📘 📙 📓 📔 📒",
  "☕ 🍵 🫖 🧋",
  "🌞 ☀ 🌤 ⛅ 🌥",
  "🔥 ♨ 🧯",
  "👍 👎 👌 🤌 🤏 ✌ 🤞 🤟 🤘 🤙",
  "👋 🤚 🖐 ✋ 🖖",
  "💻 🖥 ⌨ 🖱 🖲",
  "🗓 📅 📆",
  "⏰ ⏱ ⏲ 🕰 ⌚",
  "💰 💵 💶 💷 💴 💸 🪙 💳",
  "🌷 🌹 🌺 🌸 🌻 🌼 💐 🪷",
  "🍎 🍏 🍐 🍊 🍋 🍌 🍉 🍇 🍓 🫐 🍒 🍑 🥭 🍍 🥝",
  "✈ 🛫 🛬 🛩",
  "🚌 🚍 🚎 🚐",
  "🎮 🕹 👾",
  "📷 📸 📹 🎥 🎬",
  "🔔 🔕 🛎",
  "✅ ✔ ☑",
  "❌ ✖ ❎"
 };
 static String canonical(String s){StringBuilder b=new StringBuilder();if(s!=null)s.codePoints().filter(c->c!=0xfe0f&&c!=0xfe0e&&(c<0x1f3fb||c>0x1f3ff)).forEach(b::appendCodePoint);return b.toString().trim();}
 private static final Map<String,Set<Integer>> GROUPS=new HashMap<>();
 static {for(int i=0;i<FAMILIES.length;i++)for(String e:FAMILIES[i].split(" "))GROUPS.computeIfAbsent(canonical(e),k->new HashSet<>()).add(i);}
 static int similarity(String a,String b){String x=canonical(a),y=canonical(b);if(x.isEmpty()||y.isEmpty())return 0;if(x.equals(y))return 100;Set<Integer> g=GROUPS.get(x),h=GROUPS.get(y);if(g!=null&&h!=null)for(int n:g)if(h.contains(n))return 70;return 0;}
 static int score(Collection<String> a,Collection<String> b){int score=0;for(String x:a)for(String y:b)score=Math.max(score,similarity(x,y));return score;}
 static <T> LinkedHashSet<T> removed(Collection<T> original,Collection<T> chosen){LinkedHashSet<T> removed=new LinkedHashSet<>(original);removed.removeAll(chosen);return removed;}
}
