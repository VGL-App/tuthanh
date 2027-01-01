#!/usr/bin/env python3
"""Builds the two Chinese fonts of :core:designsystem from Noto Sans SC (ADR-1007, section 2).

  scripts/hanzi-font.py --source <NotoSansSC[wght].ttf>          write the character list and the two fonts
  scripts/hanzi-font.py --source <NotoSansSC[wght].ttf> --check  build again and compare with the files in the repo

Needs fontTools, at the version below: python3 -m venv <dir> && <dir>/bin/pip install fonttools==4.60.1
The source font (17.8 MB) is not in the repo. Download it and its license, OFL.txt, from SOURCE_URL into one folder.
"""
import argparse
import hashlib
import io
import pathlib
import sys

FONTTOOLS = "4.60.1"
SOURCE_URL = (
    "https://raw.githubusercontent.com/google/fonts/a85815a42757630ce188fdad368c2dfc444d4773/ofl/notosanssc/"
)  # + NotoSansSC%5Bwght%5D.ttf and OFL.txt
SOURCE_SHA256 = "a3041811a78c361b1de50f953c805e0244951c21c5bd412f7232ef0d899af0da"
LICENSE_SHA256 = "1c05c68c34f9708415aada51f17e1b0092d2cea709bf4a94cd38114f9e73d7d9"
# Not in the GB 2312 table of Python: two characters of HSK 3.0 words or common text, and the middle dot (U+00B7) and
# the dash (U+2014) as Chinese text writes them. Python decodes the GB 2312 codes of these two to U+30FB and U+2015.
EXTRA = "啰〇·—"
WEIGHTS = {700: ("bold", "Bold"), 900: ("black", "Black")}

MODULE = pathlib.Path(__file__).resolve().parent.parent / "core" / "designsystem"
LICENSE = MODULE / "third_party" / "noto-sans-sc" / "LICENSE.txt"
CHARSET = MODULE / "src" / "test" / "resources" / "hanzi-charset.txt"
FONTS = MODULE / "src" / "main" / "res" / "font"


def gb2312(rows):
    for row in rows:
        for cell in range(0xA1, 0xFF):
            try:
                yield bytes([row, cell]).decode("gb2312")
            except UnicodeDecodeError:
                pass


def charset():
    """ASCII, the punctuation and full width rows of GB 2312, its 6763 characters, and EXTRA."""
    chars = {chr(code) for code in range(0x20, 0x7F)}
    chars.update(gb2312([0xA1, 0xA3]), gb2312(range(0xB0, 0xF8)), EXTRA)
    return sorted(chars)


def charset_text(chars):
    lines = ["".join(chars[i : i + 64]) for i in range(0, len(chars), 64)]
    return "\n".join(lines) + "\n"


def build(source, weight, style, chars):
    from fontTools import subset
    from fontTools.ttLib import TTFont
    from fontTools.varLib import instancer

    font = TTFont(io.BytesIO(source), recalcTimestamp=False)
    font = instancer.instantiateVariableFont(font, {"wght": weight})
    options = subset.Options()
    options.layout_features = []
    options.hinting = False
    options.notdef_outline = True
    options.name_IDs = [0, 1, 2, 4, 6, 7, 13, 14]
    subsetter = subset.Subsetter(options)
    subsetter.populate(unicodes=[ord(char) for char in chars])
    subsetter.subset(font)
    missing = [char for char in chars if ord(char) not in font.getBestCmap()]
    if missing:
        sys.exit(f"LỖI: phông gốc thiếu {len(missing)} chữ: {''.join(missing)}")
    names = {1: f"Noto Sans SC {style}", 2: "Regular", 4: f"Noto Sans SC {style}", 6: f"NotoSansSC-{style}"}
    for name_id, value in names.items():
        font["name"].setName(value, name_id, 3, 1, 0x409)
    font["OS/2"].usWeightClass = weight
    # The source asks for lines of 1.448 em, and Compose never draws a line of text lower than its font asks. The square
    # of a character is 1 em, which fits every line height of the design.
    font["hhea"].ascent, font["hhea"].descent = font["OS/2"].sTypoAscender, font["OS/2"].sTypoDescender
    out = io.BytesIO()
    font.save(out)
    return out.getvalue()


def main():
    parser = argparse.ArgumentParser(description="Tạo phông chữ Hán của :core:designsystem")
    parser.add_argument("--source", required=True, type=pathlib.Path, help="file NotoSansSC[wght].ttf")
    parser.add_argument("--check", action="store_true", help="chỉ so với file trong repo, không ghi")
    args = parser.parse_args()

    import fontTools

    if fontTools.version != FONTTOOLS:
        sys.exit(f"LỖI: cần fontTools {FONTTOOLS}, đang có {fontTools.version}")
    source = args.source.read_bytes()
    terms = (args.source.parent / "OFL.txt").read_bytes()
    for data, expected in ((source, SOURCE_SHA256), (terms, LICENSE_SHA256)):
        if hashlib.sha256(data).hexdigest() != expected:
            sys.exit(f"LỖI: phông gốc hay OFL.txt không đúng mã băm. Tải từ {SOURCE_URL}")

    chars = charset()
    files = {LICENSE: terms, CHARSET: charset_text(chars).encode("utf-8")}
    for weight, (suffix, style) in WEIGHTS.items():
        files[FONTS / f"noto_sans_sc_{suffix}.ttf"] = build(source, weight, style, chars)

    different = 0
    for path, data in files.items():
        if args.check:
            same = path.exists() and path.read_bytes() == data
            different += not same
            result = "khớp" if same else "KHÁC"
        else:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
            result = "đã ghi"
        print(f"{result}  {path.name}  {len(data)} byte  sha256 {hashlib.sha256(data).hexdigest()}")
    print(f"{len(chars)} chữ")
    sys.exit(different > 0)


if __name__ == "__main__":
    main()
