"""Run from any directory with Python 3.9+ and Node.js 20+."""
import json
from pathlib import Path
import re
import subprocess
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "android/app/src/main"
html = (ROOT / "web/index.html").read_text(encoding="utf-8")
deck, _ = json.JSONDecoder().raw_decode(html.split("const deck=", 1)[1])
assert len(deck) == 816
assert all(c["w"].strip() and c["m"].strip() and c["id"] == f"#{i}"
           for i, c in enumerate(deck, 1))
assert [c["w"] for c in deck[:4]] == ["reunite", "practical", "paint", "deserve"]
words = {c["w"].casefold() for c in deck}
for line in (ROOT / "examples/sample.txt").read_text(encoding="utf-8-sig").splitlines():
    if not line or line.startswith("#") or line.startswith("英文"):
        continue
    word, meaning = line.split("\t")
    assert word.casefold() not in words and meaning
    words.add(word.casefold())
for path in MAIN.rglob("*.xml"):
    ElementTree.parse(path)
scripts = re.findall(r"<script>(.*?)</script>", html, flags=re.DOTALL)
assert scripts
for source in [*scripts, (MAIN / "assets/android.js").read_text(encoding="utf-8")]:
    subprocess.run(["node", "--check"], input=source.encode("utf-8"), check=True)
print("OK: 816 cards, example vocabulary, XML and JavaScript syntax")
