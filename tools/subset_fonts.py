"""Subset Pretendard to Latin + KS X 1001 (2,350 common hangul) + jamo + every character
used in the app's code/assets/strings. Run from repo root: python3 tools/subset_fonts.py
Keeps originals in tools/fonts-src/ (gitignored is fine) on first run."""
import glob, os, shutil
from fontTools import subset
from fontTools.ttLib import TTFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FONT_DIR = f"{ROOT}/app/src/main/res/font"
SRC_DIR = f"{ROOT}/tools/fonts-src"
used = set()
for f in glob.glob(f"{ROOT}/app/src/main/java/**/*.kt", recursive=True) + \
        glob.glob(f"{ROOT}/app/src/main/assets/**/*.tsv", recursive=True) + \
        glob.glob(f"{ROOT}/app/src/main/res/values*/strings.xml"):
    used |= set(open(f, encoding="utf-8").read())
ks = {cp for cp in range(0xAC00, 0xD7A4) if len(chr(cp).encode("euc_kr")) == 2}
cps = set(range(0x20, 0x7F)) | set(range(0xA0, 0x180)) | set(range(0x2000, 0x2070)) | \
    set(range(0x2190, 0x2200)) | set(range(0x2460, 0x2500)) | set(range(0x25A0, 0x2700)) | \
    set(range(0x1100, 0x1200)) | set(range(0x3130, 0x3190)) | set(range(0x3000, 0x3040)) | \
    {0x20A9, 0x2122} | ks | {ord(c) for c in used if ord(c) >= 0x20}
os.makedirs(SRC_DIR, exist_ok=True)
for name in ["pretendard_regular", "pretendard_medium", "pretendard_semibold", "pretendard_bold"]:
    src = f"{SRC_DIR}/{name}.otf"
    if not os.path.exists(src):
        shutil.copy(f"{FONT_DIR}/{name}.otf", src)
    font = TTFont(src)
    cmap = font.getBestCmap()
    opts = subset.Options()
    opts.layout_features = ["*"]
    opts.name_IDs = ["*"]
    opts.notdef_outline = True
    opts.hinting = False
    s = subset.Subsetter(opts)
    s.populate(unicodes=[c for c in cps if c in cmap])
    s.subset(font)
    font.save(f"{FONT_DIR}/{name}.otf")
    print(name, os.path.getsize(src) // 1024, "KB ->", os.path.getsize(f"{FONT_DIR}/{name}.otf") // 1024, "KB")
print("KS X 1001 hangul:", len(ks), "| app hangul:", len([c for c in used if 0xAC00 <= ord(c) <= 0xD7A3]))
