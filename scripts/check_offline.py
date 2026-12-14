"""Check bundled HTML links, network references and required educational assets."""
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlsplit, unquote
import re
import zipfile
import sys

root = Path("app/src/main/assets")
required = ["index.html", "exams.html", "reference.html", "handout.html", "mindmap.js", "mindmap.css"]
required += [f"lesson-{i}.html" for i in range(27)]
required += [f"handout/page-{i}.jpg" for i in range(1,21)]
required += [f"reference/{i}.png" for i in range(1,8)]
for exam, count in [(147014,4),(147022,2),(147114,4),(147120,2),(94443,6)]:
    required += [f"exam-{exam}.html", f"exam-{exam}/original.pdf"]
    required += [f"exam-{exam}/{i}.png" for i in range(1,count+1)]
required += ["reference/original.pdf"]
errors = []
for name in required:
    if not (root / name).is_file():
        errors.append(f"Missing: {name}")

class Links(HTMLParser):
    def __init__(self, file):
        super().__init__()
        self.file = file
    def handle_starttag(self, tag, attrs):
        for key, val in attrs:
            if key not in ("src", "href", "poster", "action") or not val:
                continue
            if val.startswith(("data:", "#")):
                continue
            url = urlsplit(val)
            if url.scheme or url.netloc:
                errors.append(f"{self.file}: external reference {val}")
                continue
            path = (self.file.parent / unquote(url.path)).resolve()
            if not path.is_relative_to(root.resolve()) or not path.is_file():
                errors.append(f"{self.file}: invalid local link {val}")

for file in root.glob("*.html"):
    source = file.read_text(encoding="utf-8")
    Links(file).feed(source)
    if re.search(r"\b(fetch\s*\(|XMLHttpRequest|WebSocket)\b", source):
        errors.append(f"{file}: network API")
    if file.name.startswith("lesson-") and ('src="mindmap.js"' not in source or 'href="mindmap.css"' not in source):
        errors.append(f"{file}: missing mindmap assets")

manifest = Path("app/src/main/AndroidManifest.xml").read_text()
if "android.permission.INTERNET" in manifest:
    errors.append("INTERNET permission requested")
if len(sys.argv) > 1:
    with zipfile.ZipFile(sys.argv[1]) as apk:
        names = set(apk.namelist())
        for name in required:
            if f"assets/{name}" not in names:
                errors.append(f"Missing in APK: {name}")
if errors:
    raise SystemExit("\n".join(errors))
print(f"Offline assets verified: {len(required)} required files.")
