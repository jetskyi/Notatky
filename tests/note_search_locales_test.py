from pathlib import Path
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1] / "app/src/main/res"
expected = {"note_search_previous", "note_search_next", "note_search_empty"}
for locale in ("values", "values-uk", "values-ru", "values-en", "values-de"):
    entries = ET.parse(root / locale / "note_search.xml").getroot()
    strings = {e.attrib["name"]: (e.text or "").strip() for e in entries}
    assert set(strings) == expected and all(strings.values()), locale
    print(locale, len(strings), "strings")
