---
ticket: T-008
title: Phông chữ Hán và chữ kèm thanh
status: approved
version: 2
risk_score:
risk_level: high
token_estimate: 15M
blocking_points: [core]
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-008: PHÔNG CHỮ HÁN VÀ CHỮ KÈM THANH

## 1. Tóm tắt

Đóng gói Noto Sans SC 700 và 900 (tập con, tạo bằng script trong repo) vào `:core:designsystem`, rồi làm `ToneContour`, `ToneWord`, `ToneWordHeadline`, `PinyinText`, `HanziText`, `SentenceLine`. Kiểm bằng test đọc thẳng file phông, test đo vị trí và màu điểm ảnh, và ảnh chuẩn của hai trang catalog mới.

## 2. Hiểu yêu cầu

Plan viết theo trạng thái sau khi T-007 đã merge. Ticket thuộc lát 0, không trọn kịch bản nào; tiêu chí lấy từ định nghĩa hoàn thành của ticket và KB-43:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| DOD-1 | Chạy lại script ra cùng tập chữ; có test kiểm phông chứa mọi chữ | Script ra đúng từng byte của bốn file. Test đọc bảng `cmap` của file phông, vì hỏi hệ thống (`Paint.hasGlyph`) tính cả phông thay thế |
| DOD-2 | Test kiểm độ đậm thật của phông ở từng kiểu chữ Hán | Đọc `usWeightClass` trong file mà kiểu chữ trỏ tới |
| DOD-3 | Khung 360 x 640, chữ 200%, hệ số 1,3: không cắt, không đè, pinyin đúng trên chữ của nó | `Density(3f, 2f)`. Compose 1.9.1 phóng chữ không tuyến tính từ hệ số 1,03 trên mọi bản Android, nên đây đúng là cỡ người dùng thấy; cột "phóng tuyến tính" của `components.md` không xảy ra trong app |
| DOD-4 | Ca biên 699 dp và 700 dp của `ToneWord` | Chiều cao cửa sổ app, gồm cả thanh hệ thống |
| DOD-5 | Mỗi thành phần có trang catalog sáng và tối | Hai trang mới, theo quy tắc ba file của T-007 |
| DOD-6 | KB-43: thanh điệu luôn có dấu hay chữ đi kèm màu | Dấu thanh trong pinyin, và hình đường thanh; thanh nhẹ là chấm |
| DOD-7 | KB-43: chữ Hán đọc bằng giọng tiếng Trung nếu máy có | Chữ Hán trong cây trợ năng mang ngôn ngữ `zh-Hans`; câu hỏi cách đọc do nơi gọi che |

Thiết kế tham chiếu: `features/lesson/design/README.md`, mục 2.1 (dòng chọn nghĩa, đề tiếng Việt) và mục 6; `features/lesson/design/context/components.md`, mục 2 và mục 4 (`ToneWord`, `PinyinText`, `SentenceLine`). Ticket không vẽ màn nào.

ADR liên quan: ADR-1007 (mục 2), ADR-0008, ADR-0020, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

**Phông.**

| Việc | Giá trị |
| --- | --- |
| Nguồn | `google/fonts`, commit `a85815a42757630ce188fdad368c2dfc444d4773`, thư mục `ofl/notosanssc/`: `NotoSansSC[wght].ttf` (17.772.300 byte, bản 2.004) và `OFL.txt` |
| Mã băm SHA-256 của phông gốc | `a3041811a78c361b1de50f953c805e0244951c21c5bd412f7232ef0d899af0da` |
| Mã băm của `OFL.txt` | `1c05c68c34f9708415aada51f17e1b0092d2cea709bf4a94cd38114f9e73d7d9` |
| Giấy phép | SIL OFL 1.1; tên giữ riêng là "Source". Tên phông đã cắt là "Noto Sans SC Bold", "Noto Sans SC Black", không có chữ đó |
| Tập chữ, 7.050 | 6.763 chữ của GB 2312; hai hàng dấu câu và chữ rộng của GB 2312; ASCII (từ như "T恤", "卡拉OK"); thêm 啰, 〇, "·" (U+00B7) và "—" (U+2014). Python giải mã hai dấu cuối của GB 2312 thành U+30FB và U+2015, không phải mã mà văn bản tiếng Trung dùng, nên phải thêm |

Hai file tạo ra (đã chạy script ngoài repo, mục 4.1):

| File | Dung lượng | Nén gzip | SHA-256 |
| --- | --- | --- | --- |
| `noto_sans_sc_bold.ttf` (700) | 2.133.760 | 1.391.526 | `55abb05bb4ba2fa9b91693c442455b8584b9865afe95487bb243d16e0233950b` |
| `noto_sans_sc_black.ttf` (900) | 2.132.100 | 1.360.855 | `5cd550fb911374be882507662cd6fe1a5cd3db3eeed1fe52e512d5a8bd5b8161` |
| Cộng | 4,27 MB | 2,75 MB | |

- Cả task làm APK `stagingRelease` nặng thêm 2.752.624 byte (2,75 MB), đo ở mục 4.1. ADR-1007 ghi 2,8 MB, khớp.
- **Chiều cao dòng của phông.** Phông gốc đòi dòng cao 1,448 em (`hhea` 1160 và -288). Compose không vẽ một dòng chữ thấp hơn mức phông đòi, dù `lineHeight` nhỏ hơn: `hanziDisplay` 136/144 sẽ cao 197, `ToneWord` lớn cao 290 thay vì 236. Vì vậy script đặt `hhea` bằng `sTypoAscender` và `sTypoDescender` của chính phông (880 và -120, đúng 1 em); mọi kiểu chữ Hán có dòng cao hơn 1 em nên cao đúng thiết kế. Nét chữ không đổi.
- HSK 3.0: so với `complete.min.json` của [complete-hsk-vocabulary](https://github.com/drkameleon/complete-hsk-vocabulary) (MIT, commit `ca50123cd46c251820c2969a9657879a550df292`). 2.970 chữ của danh sách 2021 đều nằm trong GB 2312. Cả các danh sách khác trong file chỉ thừa ra 啰 (啰唆), nên thêm vào. File này chỉ dùng để đối chiếu lúc viết plan, không vào repo.
- **Chữ ngoài tập** (tên riêng hiếm, chữ phồn thể): hệ thống tự vẽ bằng phông của máy. Chữ vẫn hiện, nhưng nét và độ đậm khác chữ bên cạnh, và ô có thể cao hơn vì phông của máy đòi dòng cao hơn (suy luận, chưa đo). Ngôn ngữ `zh-Hans` có sẵn trong `Type.kt` giữ dạng giản thể. Muốn thêm chữ thì thêm vào `EXTRA` của script rồi chạy lại.
- Pinyin dùng Onest, không dùng phông Hán. Phông Hán cố ý không có nguyên âm mang dấu.

**Plan cần phiên mở với `open_with: local`.** Cách tạo, do phiên làm task chạy, cần mạng tới `raw.githubusercontent.com` và PyPI, mà proxy của phiên `cloud` và `routine` chặn (`docs/ops/session-capabilities.md`). Không tải được thì theo mục 3.4, điểm 3.

```bash
W="${TMPDIR:-/tmp}/hanzi-font"; mkdir -p "$W"
U=https://raw.githubusercontent.com/google/fonts/a85815a42757630ce188fdad368c2dfc444d4773/ofl/notosanssc
curl -sSfL -o "$W/NotoSansSC.ttf" "$U/NotoSansSC%5Bwght%5D.ttf"
curl -sSfL -o "$W/OFL.txt" "$U/OFL.txt"
python3 -m venv "$W/venv"
"$W/venv/bin/pip" install -q fonttools==4.60.1
"$W/venv/bin/python" scripts/hanzi-font.py --source "$W/NotoSansSC.ttf"
"$W/venv/bin/python" scripts/hanzi-font.py --source "$W/NotoSansSC.ttf" --check
```

Lần `--check` phải in bốn dòng `khớp` và `7050 chữ`, mã băm của hai phông đúng bảng trên. `hanzi-charset.txt` là `a7f14e77b0c868aac984356c886c792ec0fd28c85aa9a1008410067d3ad09cb7`.

`scripts/hanzi-font.py`, viết bằng Write đúng nguyên văn:

```python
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
```

**`Type.kt`.** Thêm phông, đổi `fontFamily` trong hàm `hanzi(...)` từ `FontFamily.Default` thành `HanziFamily`, sửa chú thích cạnh hàm đó và KDoc của `AppTextStyleSet` (không còn "font of the device"). Cỡ, dòng, độ đậm, `localeList` giữ nguyên, nên `docs/design-system/tokens.json` không đổi.

```kotlin
/** Chinese typeface, Noto Sans SC (SIL OFL 1.1, see third_party/noto-sans-sc), cut by scripts/hanzi-font.py. */
internal val HanziFamily = FontFamily(
    Font(R.font.noto_sans_sc_bold, FontWeight.Bold),
    Font(R.font.noto_sans_sc_black, FontWeight.Black),
)

/** Language of every Chinese text, for the font of the device and for screen readers. */
internal val HanziLocale = LocaleList("zh-Hans")
```

`HanziLocale` thay giá trị viết thẳng trong `hanzi(...)`, cùng giá trị, và đặt trước `AppTextStyles` trong file vì `AppTextStyles` dùng nó khi khởi tạo.

**Hệ số cỡ chữ Hán**, file `theme/HanziScale.kt`:

```kotlin
const val MAX_HANZI_SCALE = 1.3f

/** Size of Chinese characters against the design, 1 to [MAX_HANZI_SCALE]. A later setting of the app provides it. */
val LocalHanziScale = compositionLocalOf { 1f }

internal fun TextStyle.scaledHanzi(scale: Float): TextStyle // fontSize and lineHeight times scale.coerceIn(1f, MAX_HANZI_SCALE)
```

Mỗi thành phần chữ Hán có tham số `hanziScale: Float = LocalHanziScale.current`. Chỉ chữ Hán và dấu câu đi cùng nó phóng theo; pinyin và đường thanh giữ cỡ. Chưa nơi nào đặt giá trị khác 1.

**Dữ liệu**, file `component/Tone.kt`. `:core:designsystem` không phụ thuộc `:core:api`; `:core:exercise` tự đổi `Syllable` của T-003 sang kiểu này (T-013).

```kotlin
/** The four tones of Mandarin and the neutral one. */
enum class Tone {
    First, Second, Third, Fourth, Neutral;

    companion object {
        /**
         * The tone of [number], 1 to 5 as in the lesson contract. Null for any other number: it must not pass for a
         * neutral tone.
         */
        fun of(number: Int): Tone? = entries.getOrNull(number - 1)
    }
}

/**
 * [hanzi] may be two characters (玩儿). [pinyin] and [tone] are the dictionary reading, without tone sandhi: 你好 is two
 * third tones. Without [pinyin] or [tone] the reading is not known: then only the characters show.
 */
@Immutable
data class ToneSyllable(val hanzi: String, val pinyin: String, val tone: Tone?)

/** The tone to show, or null when the reading of the syllable is not known. */
internal val ToneSyllable.knownTone: Tone?

/** Pinyin of a word as one string: lǎoshī, Xī'ān. Empty when the reading of any syllable is not known. */
internal fun pinyinOf(syllables: List<ToneSyllable>): String

/** Pinyin of one syllable inside its word, with the apostrophe that separates it from the syllable before. */
internal fun pinyinPart(syllables: List<ToneSyllable>, index: Int): String
```

- `Tone.of` trả `null` với số lạ. T-003 đã bỏ từ có `tone` ngoài 1 tới 5; đây là lớp chặn thứ hai: âm tiết chỉ còn chữ Hán, không hiện thành thanh nhẹ.
- Từ đây, "âm tiết thiếu cách đọc" là âm tiết có `pinyin` trắng hay `tone` là `null` (`knownTone` là `null`). Mọi nơi vẽ hỏi `knownTone`, không hỏi riêng `pinyin` hay `tone`.
- `pinyinOf` nối liền các âm tiết, thêm dấu `'` trước âm tiết từ thứ hai bắt đầu bằng a, o, e (kể cả có dấu thanh). Một âm tiết thiếu cách đọc thì cả từ trả chuỗi rỗng, để trình đọc màn hình không đọc nửa từ.
- Hai hàm màu `internal` trong `Tone.kt`: `tone.textColor(onFocus)` là `toneN` hay `toneNOnFocus`, `tone.lineColor()` là `toneNLine`.

**Chữ ký công khai.**

```kotlin
@Composable
fun ToneContour(tone: Tone, height: Dp, modifier: Modifier = Modifier, color: Color = tone.lineColor())

enum class ToneWordSize { Display, DisplayCompact, Large, Medium, Small }

/** A word in one fixed size. Breaks between syllables when it is wider than its parent. */
@Composable
fun ToneWord(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    size: ToneWordSize = ToneWordSize.Large,
    showPinyin: Boolean = true,
    color: Color = MaterialTheme.colorScheme.onBackground,
    hanziScale: Float = LocalHanziScale.current,
)

/** The word a question asks about: picks its size from the window and the width left beside [trailing]. */
@Composable
fun ToneWordHeadline(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    showPinyin: Boolean = true,
    feedbackOpen: Boolean = false,
    hanziScale: Float = LocalHanziScale.current,
    trailing: @Composable () -> Unit = {},
)

@Composable
fun PinyinText(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.textStyles.pinyinSmall,
    onFocus: Boolean = false,
)

/** Chinese text without pinyin, such as an answer. */
@Composable
fun HanziText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.textStyles.hanziMedium,
    color: Color = Color.Unspecified,
    hanziScale: Float = LocalHanziScale.current,
)

sealed interface SentencePiece {
    data class Word(val syllables: List<ToneSyllable>) : SentencePiece

    /** Text without a word: punctuation, or characters whose word is missing. */
    data class Plain(val text: String) : SentencePiece
}

@Composable
fun SentenceLine(
    pieces: List<SentencePiece>,
    modifier: Modifier = Modifier,
    size: ToneWordSize = ToneWordSize.Large,
    showPinyin: Boolean = true,
    showContour: Boolean = size == ToneWordSize.Large,
    color: Color = MaterialTheme.colorScheme.onBackground,
    hanziScale: Float = LocalHanziScale.current,
)
```

`showPinyin = false` thắng `showContour = true`: ẩn pinyin thì không đường thanh nào hiện.

Nơi dùng ở task sau: token của câu có `wordId` thì thành `SentencePiece.Word`, token không có từ (dấu câu, hay chữ có từ bị bỏ vì hỏng) thì thành `SentencePiece.Plain`. T-013 dùng `ToneWordHeadline` cho thẻ từ, `SentenceLine` cho thẻ câu, `HanziText` và `PinyinText` (`pinyinMedium`) cho `GlossTable`. T-014 dùng `ToneWordHeadline` cho đề chữ Hán; lựa chọn chữ Hán là `HanziText`, kèm pinyin một màu `onSurfaceVariant` bằng `Text` thường như README thiết kế. T-009 đặt `AudioButton` vào `trailing`; T-012 truyền `feedbackOpen` khi bảng phản hồi mở, và chữ Hán giữa câu tiếng Việt thì dùng `AppTheme.textStyles.hanziInline.toSpanStyle()`, kiểu này mang sẵn ngôn ngữ.

**Số liệu** (nguồn: `components.md`, mục 4, `ToneWord`, `SentenceLine`):

| Cỡ | Chữ Hán | Pinyin | Đường thanh | Cách giữa âm tiết | Rộng tối thiểu | Cao |
| --- | --- | --- | --- | --- | --- | --- |
| `Display` | `hanziDisplay` | `pinyinLarge` | `contourDisplay` 52 | `md` 16 | không | 52 + 40 + 144 = 236; dựng ra 236,7, vì Onest đòi dòng 1,275 em nên `pinyinLarge` 32/40 cao 40,7 |
| `DisplayCompact` | `hanziDisplayCompact` | `pinyinMedium` | `contourDisplayCompact` 36 | `md` 16 | không | 36 + 28 + 96 = 160 |
| `Large` | `hanziLarge` | `pinyinMedium` | `contourLarge` 24 | `sm` 8 | `syllableLarge` 72 | 24 + 28 + 64 = 116 |
| `Medium` | `hanziMedium` | `pinyinSmall` | không có | `xs` 4 | không | 20 + 36 = 56 |
| `Small` | `hanziSmall` | `labelSmall` | không có | `xs` 4 | 32 | 16 + 28 = 44 |

- `SentenceLine` dùng cùng bảng, khác hai điểm: cách giữa âm tiết luôn `xs`, và `Large` không có bề rộng tối thiểu.
- **Ẩn pinyin thì không chừa chỗ cho pinyin** (AI quyết định theo ADR-1008, khác `components.md`, mục `ToneWord`): `showPinyin = false` thì không âm tiết nào có bề rộng tối thiểu, và khoảng cách là 0, nên chữ Hán đứng liền như câu thường. 你是老师吗？ cỡ `Small` rộng 120 thay vì 196. Riêng `ToneWord` cỡ `Display` và `DisplayCompact` giữ khoảng cách 16: hai cỡ này không có bề rộng tối thiểu, và ảnh thiết kế `choose-pinyin` vẽ 老师 không pinyin vẫn cách 16.
- Hàm `internal fun ToneWordMetrics.spacedFor(showPinyin)` trong `ToneWord.kt` trả số liệu đã bỏ chỗ này; khoảng cách khi ẩn pinyin là `ToneWordMetrics.bareGap`. `SyllableFlow` (vẽ) và `toneWordWidth` (tính) cùng gọi hàm đó, nên hai bên luôn khớp.
- Đang hiện pinyin mà một âm tiết thiếu cách đọc thì âm tiết đó vẫn giữ bề rộng tối thiểu và khoảng cách.
- `Medium` cao 56, thiết kế là 60 vì có gạch chân 4 của chữ đang đọc; gạch chân thuộc lát luyện nói, chưa làm.

**Đường thanh.** `Canvas` cao `height`, rộng `height * 120 / 46`, vẽ trong khung 120 x 46 phóng đều. Nét 15, đầu tròn, không tô. Số liệu: `components.md`, mục 2, "Dạng rộng":

| Thanh | Đường | Nghĩa của hình |
| --- | --- | --- |
| 1 | (10, 12) tới (110, 12) | ngang, cao |
| 2 | (10, 38) tới (110, 8) | đi lên |
| 3 | (10, 14), cong (34, 45) (76, 45), tới (110, 8) | xuống rồi lên |
| 4 | (10, 8) tới (110, 38) | đi xuống |
| 5 | chấm đặc tâm (60, 30), bán kính 9 | nhẹ |

Màu không bao giờ đứng một mình: đường thanh khác hình, pinyin có dấu thanh. Dạng ô 40 x 30 (`WordRow` của màn kết quả, mốc bài của lộ trình) không làm ở đây: T-010 làm trong `:core:designsystem`, dùng `Tone` của task này; T-019 dùng lại (câu hỏi 3).

**Bố cục một âm tiết** (`SyllableCell`, dùng chung cho `ToneWord` và `SentenceLine` qua `internal fun SyllableFlow`): `Column` căn giữa ngang, trên xuống là đường thanh, pinyin, chữ Hán. Ba phần cùng một cột nên pinyin luôn nằm trên chữ của nó và không tách khi xuống dòng. Mỗi `Text` có `maxLines = 1`, `softWrap = false`.

- `showPinyin = false`: bỏ cả pinyin và đường thanh, không giữ chỗ. Đường thanh cho biết thanh, nên để lại là lộ cách đọc; thiết kế `choose-pinyin` cũng chỉ có chữ.
- Âm tiết thiếu cách đọc: bỏ hai phần đó của riêng nó; chữ Hán vẫn thẳng đáy với chữ bên cạnh.
- Các âm tiết xếp trong `FlowRow` của Compose (bản không có `overflow`, không phải API thử nghiệm), `itemVerticalAlignment = Alignment.Bottom`, hàng cách hàng `sm`.
- `SentenceLine` gắn dấu câu vào ô chữ cạnh nó, không thành ô riêng: dấu mở (`“‘《（「『【〈`) đi với chữ sau, dấu khác đi với chữ trước, nên dòng không bắt đầu bằng "。" hay kết thúc bằng "《". Hàm thuần `groupPieces(pieces): List<SyllableGroup>` làm việc này, với `internal data class SyllableGroup(val syllable: ToneSyllable, val before: String = "", val after: String = "")`. Câu dài xuống dòng giữa hai âm tiết bất kỳ. Dấu câu nằm ngang hàng chữ Hán, cùng kiểu chữ, màu `color`, không có pinyin.
- Trong `Plain`, chỉ dấu câu được gắn. Mỗi chữ cái, chữ số hay chữ Hán (`Character.isLetterOrDigit` hay `Character.isIdeographic`, vì 〇 không thuộc nhóm đầu) thành một ô riêng, không pinyin, `tone = null`, nên "吗" của một từ bị bỏ vẫn xuống dòng được. Câu chỉ có dấu câu thì cả chuỗi là một ô.
- Ô có dấu câu là một hàng riêng, căn đáy, khoảng cách 0: dấu mở, `Column` của âm tiết, dấu đóng. Không đặt dấu câu trong `Column`, vì pinyin sẽ căn giữa cả "么？" chứ không trên 么. Hàng này là `FlowRow` chứ không phải `Row`: ở chữ 200% và hệ số 1,3, ô "“《书》”" rộng hơn khung 328, `Row` sẽ làm mất dấu cuối, `FlowRow` đưa nó xuống dòng. Khi ô vừa khung thì hai cách vẽ như nhau.
- `PinyinText` cũng là `FlowRow`, mỗi âm tiết một `Text`, khoảng cách 0, nên chữ lớn thì xuống dòng giữa hai âm tiết, không cắt giữa âm tiết. Dấu `'` thuộc ô của âm tiết sau. Một âm tiết thiếu cách đọc thì `PinyinText` không vẽ gì, như `pinyinOf`.

**`ToneWordHeadline` chọn cỡ** (README thiết kế, mục 6). Hàm thuần, test không cần Compose:

```kotlin
internal sealed interface HeadlineLayout {
    data class Beside(val size: ToneWordSize) : HeadlineLayout
    /** [ToneWordSize.Large] with the trailing part on its own line. */
    data object Below : HeadlineLayout
}

/** Widths are in px. [sideWidth] is the trailing part with the gap before it, 0 without a trailing part. */
internal fun chooseHeadline(
    windowHeight: Dp,
    feedbackOpen: Boolean,
    available: Int,
    sideWidth: Int,
    wordWidth: (ToneWordSize) -> Int,
): HeadlineLayout

/** The width in px that a [ToneWord] on one line needs. */
internal fun Density.toneWordWidth(
    measurer: TextMeasurer,
    syllables: List<ToneSyllable>,
    metrics: ToneWordMetrics, // styles and distances of a ToneWordSize, from ToneWordSize.metrics(hanziScale)
    showPinyin: Boolean,
): Int
```

1. Cỡ bắt đầu: cửa sổ cao từ 700 là `Display`; dưới 700 là `DisplayCompact`; dưới 700 và `feedbackOpen` là `Large`. Hằng 700 là `private val`, không phải token.
2. Từ cỡ đó đi xuống tới `Large`, lấy cỡ đầu tiên có `wordWidth + sideWidth` không quá `available`. `sideWidth` là 8 cộng bề rộng `trailing`, hay 0 khi không có `trailing`.
3. Không cỡ nào vừa: `Below`. `Large`, `trailing` ở dòng dưới, cách `sm`, sát trái; từ vẫn rộng quá thì `FlowRow` xuống dòng giữa hai âm tiết.

Cài đặt bằng `SubcomposeLayout`: đo `trailing` trước, tính `wordWidth` bằng `toneWordWidth` với `rememberTextMeasurer`, chọn cỡ, rồi dựng đúng một `ToneWord`. Không dựng thử nhiều bản của từ, để cây ngữ nghĩa không có bản thừa.

Mọi bề rộng tính và so bằng số nguyên px, mỗi phần làm tròn như khi dựng. `ToneWord` được đo với đúng chỗ còn lại, nên số tính thiếu 1 px là âm tiết cuối rơi xuống dòng hai:

- Bề rộng tối thiểu và khoảng cách lấy từ `metrics.spacedFor(showPinyin)`, như khi vẽ.
- Bề rộng một âm tiết là số lớn nhất của chữ Hán (`TextLayoutResult.size.width`) và bề rộng tối thiểu (`roundToPx()`). Chỉ khi `showPinyin` bật và âm tiết có cách đọc thì xét thêm pinyin và đường thanh.
- Khoảng cách giữa âm tiết tính bằng `ceil(gap.toPx())`. `FlowRow` 1.9.1 làm tròn lên khi quyết định xuống dòng, nhưng vẽ bằng `roundToPx()` (đọc mã máy). Ở 3 px mỗi dp hai số bằng nhau; ở máy 442 dpi, khoảng 16 dp là 44,2 px, cần 45.

`Beside`: cha có giới hạn bề rộng (`constraints.hasBoundedWidth`) thì hàng rộng hết chỗ, từ sát trái, `trailing` sát phải, căn giữa theo chiều dọc; cha không giới hạn thì hàng rộng bằng tổng các phần, và luôn vừa ở cỡ bắt đầu. Chiều cao cửa sổ lấy từ `LocalWindowInfo.current.containerSize`. Vì `SubcomposeLayout` không đo trước được, KDoc ghi không đặt trong cha dùng `IntrinsicSize`.

**Trình đọc màn hình.**

| Thành phần | Đọc |
| --- | --- |
| `ToneWord` | Cả từ là một mục: chữ Hán với ngôn ngữ `zh-Hans`, rồi ", " và `pinyinOf` khi pinyin đang hiện |
| `SentenceLine` | Cả câu là một mục: chữ Hán và dấu câu, `zh-Hans`; không đọc pinyin |
| `PinyinText` | Cả từ, từ `pinyinOf` |
| `HanziText` | Chữ Hán, `zh-Hans` |
| `ToneContour` | Không đọc |

- Ba thành phần đầu dùng `clearAndSetSemantics { text = ... }` ở gốc; `HanziText` đưa thẳng đoạn chữ vào `Text`. Đoạn chữ do `internal fun spokenHanzi(hanzi, reading = "")` trong `HanziText.kt` tạo: một `AnnotatedString` duy nhất có `SpanStyle(localeList = HanziLocale)` trên phần chữ Hán. Ngôn ngữ trong `TextStyle` không tới trình đọc màn hình, phải nằm trong đoạn chữ; đọc mã máy của Compose 1.9.1 thấy `setSpanStyle` đổi nó thành `LocaleSpan`, và chỉ phần tử đầu của `Text` được đọc.
- Không dùng `contentDescription`, vì nó mất ngôn ngữ.
- Câu hỏi cách đọc (lát 3, 4) không được đọc chữ Hán: nơi gọi bọc thành phần trong `Box` có `clearAndSetSemantics` riêng. Ghi ở KDoc của `ToneWord`.
- Test của module khác tìm từ bằng `hasText("东西", substring = true)`. Ghi ở KDoc.
- `clearAndSetSemantics` chỉ che phần con trong cây đã gộp, là cây trình đọc màn hình nhận. Cây chưa gộp vẫn còn mọi `Text` con (đọc mã máy của `SemanticsNode` 1.9.1). Vì vậy test đo từng phần bằng `useUnmergedTree = true` trên chính `ToneWord`, và test "không lộ chữ Hán" dùng cây đã gộp.

**Catalog**, theo quy tắc ba file của T-007; `PinyinAndHanziCatalog.kt` không phải sửa.

- `ToneWordCatalog`: hàng năm `ToneContour` cao 24 (thanh 1 tới 5); `ToneWord` 东西 (dōng thanh 1, xi thanh 5) cỡ `Display`, `DisplayCompact`; 老师 cỡ `Large`; 你好 cỡ `Medium` và `Small` trên cùng một hàng. Cao tự nhiên khoảng 24 + 236 + 160 + 116 + 56 + 28 tiêu đề + 5 x 8 + 32 lề = 692, khung 891.
- `SentenceCatalog`: `PinyinText` 什么 `pinyinSmall`, `pinyinMedium`, và trên nền `focus`; `HanziText` 老师; `SentenceLine` 这是什么？ cỡ `Large`; 你好！ cỡ `Medium`, `Small`; 你是老师吗？ cỡ `Small` ẩn pinyin; `ToneWord` 学生 `hanziScale = 1.3f`.

**Trả lại khi có lỗi.** Không có dữ liệu lưu, quyền hay cờ. Revert commit squash trả lại phông của máy. Sau khi T-009, T-013 đã merge thì sửa tiến.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `scripts/hanzi-font.py` | Script ở mục 3.1 |
| Tạo | `core/designsystem/src/main/res/font/noto_sans_sc_bold.ttf` | Do script tạo |
| Tạo | `core/designsystem/src/main/res/font/noto_sans_sc_black.ttf` | Do script tạo |
| Tạo | `core/designsystem/third_party/noto-sans-sc/LICENSE.txt` | OFL, script chép nguyên văn |
| Tạo | `core/designsystem/src/test/resources/hanzi-charset.txt` | Danh sách chữ, do script tạo |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/theme/Type.kt` | `HanziFamily`, kiểu chữ Hán trỏ tới nó, chú thích |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/theme/HanziScale.kt` | Hệ số cỡ chữ Hán |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/Tone.kt` | `Tone`, `ToneSyllable`, `knownTone`, `pinyinOf`, `pinyinPart`, màu |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneContour.kt` | Đường thanh |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWord.kt` | `ToneWord`, `ToneWordSize`, `ToneWordMetrics`, `spacedFor`, `SyllableGroup`, `SyllableCell`, `SyllableFlow` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWordHeadline.kt` | Chọn cỡ, `chooseHeadline`, `toneWordWidth` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/PinyinText.kt` | `PinyinText` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanziText.kt` | `HanziText`, `spokenHanzi` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/SentenceLine.kt` | `SentenceLine`, `SentencePiece`, `groupPieces` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ToneWordCatalog.kt` | Trang chữ kèm thanh |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/SentenceCatalog.kt` | Trang câu, pinyin |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneTestSupport.kt` | Từ thử, `word`, `part`, `drawnTexts`, `spokenTexts`, `assertSize`, `shows`, `assertTextsAreWhole`, `Unlimited`, `string`, `rect` |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/HanziFontTest.kt` | Đọc file phông: độ đậm, tập chữ, mã băm |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneTest.kt` | `Tone.of`, `pinyinOf`, `chooseHeadline`, `groupPieces`, `scaledHanzi` |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneContourTest.kt` | Hình, màu, cỡ |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordTest.kt` | Cỡ, vị trí, chữ lớn, ngữ nghĩa |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordHeadlineTest.kt` | Chọn cỡ theo khung |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SentenceLineTest.kt` | `SentenceLine`, `PinyinText`, `HanziText` |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordCatalogScreenshotTest.kt` | Ba ảnh |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SentenceCatalogScreenshotTest.kt` | Hai ảnh |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordCatalogLayoutTest.kt` | Trang vừa khung, đủ phần |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SentenceCatalogLayoutTest.kt` | Trang vừa khung, đủ phần |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_tone_word_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_tone_word_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_tone_word_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200%, hệ số 1,3 |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_sentence_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_sentence_dark.png` | Ảnh chuẩn mới |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_pinyin_hanzi_light.png` | Ghi lại: chữ Hán bằng phông mới |

Chỉ một ảnh cũ đổi. Ngoài `:core:designsystem`, không code hay tài nguyên nào của app dùng kiểu chữ Hán (đã tìm `textStyles` và chữ Hán trong mọi file `.kt`, `.xml`).

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. fontTools chỉ chạy trên máy lúc tạo phông, không vào app hay CI

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** (1) `LocalWindowInfo.current.containerSize` trên Robolectric có đúng chiều cao của khung `@Config` không. (2) Ảnh mới vẽ trên Linux có khác máy dev không. (3) Phiên có tải được phông gốc và fontTools không.
- **Điều kiện chuyển:** (1) `ToneWordHeadlineTest.window700_isDisplay` hay `window699_isCompact` đỏ trong khi test của `chooseHeadline` xanh, và chiều cao in ra khác 700, 699. (2) `pr-check` đỏ ở sáu ảnh của mục 3.2. (3) `curl` hay `pip` của mục 3.1 chạy mà lỗi (lỗi mạng hay lỗi của pip) sau khi thử lại một lần; lệnh bị từ chối quyền không tính.
- **Cách làm thay:** (1) lấy `LocalView.current.rootView.height`, đổi ra dp; cửa sổ của app tràn cạnh nên số này cũng gồm thanh hệ thống. Test giữ nguyên. (2) Lấy ảnh `_actual.png` từ artifact `build-and-test-reports` theo mục 3.4, bước 1 và 2 của plan T-007: chỉ khi mép chữ hay nét lệch không quá 1 điểm ảnh. (3) Dùng bốn file dev tạo sẵn bằng chính script này (hai phông, `hanzi-charset.txt`, `LICENSE.txt`), nằm trong `~/.local/share/tuthanh/drafts/t008-src/` theo đúng cây thư mục repo, chép vào đúng đường dẫn ở mục 3.2, rồi so `shasum -a 256` với mục 3.1; ghi vào mô tả PR là chưa chạy `--check`. Chỉ dùng bốn file này khi lỗi mạng hay pip lỗi. Lệnh bị bộ phân loại quyền từ chối thì dừng theo mục 7, không dùng file sẵn để đi vòng. Không có file sẵn, hay mã băm không khớp, thì dừng theo mục 7.

### 3.5. Hành vi đã có bị đổi

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Kiểu chữ Hán dùng phông của máy | Dùng `HanziFamily` | Ảnh `DesignSystem_pinyin_hanzi_light` của `DesignSystemCatalogScreenshotTest` | Ghi lại ảnh |
| Cỡ, dòng, độ đậm của kiểu chữ Hán | Không đổi | `BrandTokensTest` (`typographyHanzi`), `DesignTokensTest.tokensFile_matchesTheDesignSystem` | Giữ |
| Onest chỉ cho chữ Latin và pinyin | Không đổi | `BrandTokensTest` (câu `OnestFamily`) | Giữ |
| Trang pinyin và chữ Hán vừa khung | Chiều cao dòng cố định nên không đổi | `CatalogPageLayoutTest.pinyinAndHanziCatalog_fitsFrame` | Giữ |

`scripts/existing-tests.py` liệt kê thêm `DesignTokensTest.appTextStyles_listEveryFieldOfAppTextStyleSet`: plan không thêm hay bớt kiểu chữ nào, giữ nguyên.

## 4. Kiểm thử

Viết trước code trên khung biên dịch được. Commit test gồm file test, `hanzi-charset.txt` (chạy script rồi chỉ `git add` file này cùng `scripts/hanzi-font.py` và `LICENSE.txt`, để hai phông cho commit code), và khung:

- `Type.kt` chưa đổi, nên test phông đỏ ở câu "kiểu chữ trỏ tới file trong app". Test lấy file qua kiểu chữ, không viết `R.font.noto_...`.
- Các composable mới là `Box(modifier)` rỗng. `Tone.of` trả `Neutral`, `pinyinOf` trả "?", `chooseHeadline` trả `Below`, `toneWordWidth` trả -1, `groupPieces` trả một ô "?", `scaledHanzi` trả `this`. `ToneWordSize.metrics` và `HanziLocale` viết đủ ngay, vì test cần chúng để biên dịch và chúng không phải hành vi được kiểm riêng.
- Trang catalog mới chỉ có tiêu đề.

Khung `@Config(qualifiers = "w411dp-h891dp-xxhdpi")`, `NATIVE`, trừ khi ghi khác. Màu đọc bằng `drawWindow`, `pixelAt` của `CatalogTestSupport.kt`. Từ thử: 东西 (`dōng` 1, `xi` 5), 出租车 (`chū` 1, `zū` 1, `chē` 1), và từ giả "装装" (`zhuāng` 1 hai lần), vì `zhuāng` là pinyin dài mà thiết kế dùng để đo. "Đo phần trong" là tìm từng `Text` con bằng `useUnmergedTree = true`. Từ rộng nhất của test 200% là "装东西" (`zhuāng`, `dōng`, `xi`). Sai số khi so với số của thiết kế: bề rộng 1 dp, chiều cao 0,5 dp (36 x 1,3 là 140,4 px và 64 x 1,3 là 249,6 px, khi dựng bị làm tròn); `Display` có pinyin so với 236,7, lý do ở bảng cỡ của mục 3.1. So số tính với số dựng thì phải bằng nhau từng px.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| DOD-2 | Robolectric | `HanziFontTest.everyHanziStyle_usesAFontOfItsExactWeight`: với sáu kiểu của `hanziStyles(AppTextStyles)`, `fontFamily` là `FontListFontFamily` có đúng một phông cùng độ đậm; phông đó là `ResourceFont`; `usWeightClass` đọc từ file bằng độ đậm của kiểu (900, 900, 900, 700, 700, 700) |
| DOD-2 | Robolectric | `HanziFontTest.everyHanziStyle_isSimplifiedChinese`: `localeList` là `zh-Hans`. Có sẵn nên xanh ngay, xem ngoại lệ |
| DOD-1 | Robolectric | `HanziFontTest.bothFonts_haveEveryCharacterOfTheList`: danh sách có 7.050 chữ, gồm "啰", "〇", "。", "《", "·", "—", "…"; mọi chữ có trong `cmap` của hai file, chỉ số glyph khác 0. Đối chứng trong test: "龘" và "ǎ" không có trong `cmap`. Đọc danh sách thì chỉ bỏ ký tự xuống dòng, không `trim()`: dòng đầu bắt đầu bằng dấu cách và danh sách có U+3000 |
| DOD-1 | Robolectric | `HanziFontTest.bothFonts_areTheFilesOfTheScript`: SHA-256 của hai phông bằng số ở mục 3.1, vì CI không chạy được `--check` |
| DOD-1 | Lệnh | `scripts/hanzi-font.py --check` ở mục 3.1 in bốn dòng `khớp`; dán vào mô tả PR |
| Dữ liệu | Unit test | `ToneTest.toneOf_mapsContractNumbers`: 1 tới 5; 0, 6, -1 ra `null` |
| Dữ liệu | Unit test | `ToneTest.pinyinOf_joinsSyllables`: `lǎoshī`, `Xī'ān`, `Tiān'ānmén`, `nǚ'ér`; `dōngxi` không có dấu `'`. `pinyinOf_isEmpty_whenOneReadingIsMissing`: một âm tiết có pinyin rỗng, hay `tone` là `null`, thì cả từ là chuỗi rỗng |
| Hệ số | Unit test | `ToneTest.scaledHanzi_isLimited`: 1,3 với kiểu 56/64 là 72,8 và 83,2; 2 cũng bằng 1,3; 0,5 thành 1. Dùng `TextStyle` dựng trong test, vì `AppTextStyles` cần lớp Android |
| Đường thanh, hình | Compose UI test | `ToneContourTest.eachTone_hasItsOwnShape`: cao 92 (gấp đôi khung, rộng 240), điểm đo tính theo khung 120 x 46. Có màu: thanh 1 (60, 12); thanh 2 (14, 37) và (106, 9); thanh 3 (14, 19), (57, 37), (106, 13); thanh 4 (14, 9) và (106, 37); thanh nhẹ (60, 30) và (60, 37). Là nền: thanh 1 (60, 38); thanh 2 (14, 9); thanh 3 (57, 12); thanh 4 (14, 37); thanh nhẹ (20, 30), (100, 35), (60, 42). Đã tính: điểm có màu của bốn thanh đầu cách giữa nét không quá 0,6, điểm nền cách từ 24, nửa bề rộng nét là 7,5. Với thanh nhẹ, (60, 37) và (60, 42) cách tâm 7 và 12, kiểm bán kính 9; (100, 35) nằm đúng trên đường thanh 4, nên vẽ nhầm đường đó thì đỏ |
| Đường thanh, màu | Compose UI test | `ToneContourTest.colors_followTheTone`: năm màu `toneNLine`, sáng và tối, ở điểm có màu của từng thanh; `size_keepsItsRatio`: cao 52, 36, 24 rộng 135,7, 93,9, 62,6 |
| `ToneWord`, cỡ | Compose UI test | `ToneWordTest.sizes_matchTheDesign`: 东西 năm cỡ. `Display` 288 x 236,7, `DisplayCompact` 204 x 160, `Large` 152 x 116; `Medium` cao 56, `Small` rộng 68, cao 44 |
| `ToneWord`, vị trí | Compose UI test | `ToneWordTest.pinyinIsAboveItsOwnCharacter` (đo phần trong): tâm ngang của pinyin và chữ cùng âm tiết lệch không quá 0,5; đáy pinyin không quá đỉnh chữ; hai âm tiết không chồng khung |
| `ToneWord`, ẩn pinyin | Compose UI test | `ToneWordTest.hiddenPinyin_leavesOnlyCharacters`: `Display` cao 144, rộng 288; không có chữ "dōng"; lúc hiện pinyin thì cao 236,7. Điểm trong vùng chữ không có màu `tone1Line`. `hiddenPinyin_needsNoRoomForPinyin`: 东西 năm cỡ, ẩn pinyin: 288 x 144, 192 x 96, 112 x 64, 56 x 36, 40 x 28 |
| `ToneWord`, màu | Compose UI test | `ToneWordTest.pinyin_usesTheToneColor`: trong khung của từng pinyin có điểm ảnh đúng `tone1` và `tone5`, sáng và tối; chữ Hán có điểm `onBackground` |
| DOD-6 | Compose UI test | `eachTone_hasItsOwnShape`, và `ToneWordTest.missingPinyin_keepsTheCharacterAligned`: âm tiết `pinyin` rỗng, và âm tiết có pinyin nhưng `tone` là `null`, chỉ còn chữ Hán: không pinyin, không đường thanh, không điểm nào màu `tone5Line`, đáy chữ bằng đáy chữ bên cạnh; trình đọc màn hình chỉ đọc chữ Hán |
| DOD-4 | Unit test | `ToneTest.chooseHeadline_start`: cao 700 là `Display`, 699 là `DisplayCompact`, 699 kèm `feedbackOpen` là `Large`, 700 kèm `feedbackOpen` là `Display`. `chooseHeadline_width`: bằng đúng bề rộng thì vừa, thiếu 1 px thì xuống cỡ sau; `sideWidth` 0 thì chỉ xét từ; không cỡ nào vừa là `Below` |
| DOD-4 | Compose UI test | `ToneWordHeadlineTest.window700_isDisplay` (`w411dp-h700dp-xxhdpi`): từ cao 236,7; `window699_isCompact` (`w411dp-h699dp-xxhdpi`): cao 160. `trailing` là hộp 56 x 56, bề rộng chỗ chứa 379 |
| Chọn cỡ, 100% | Compose UI test | `ToneWordHeadlineTest.narrowWindow_isCompact` (`w360dp-h800dp-xxhdpi`, chỗ chứa 328): 东西 cao 160; `threeSyllables_areLarge`: 出租车 cùng khung cao 116; `feedbackOpen_onShortWindow_isLarge` (`w411dp-h640dp-xxhdpi`): cao 116; `trailing_isAtTheRight_centered`: mép phải của hộp bằng mép phải chỗ chứa, tâm dọc bằng tâm của từ |
| Chọn cỡ, 200% | Compose UI test | `ToneWordHeadlineTest.fontScale2_besideOn411`: "装装" vẫn là `Display`, 294 x 247, cùng hàng với hộp; `fontScale2_belowOn360` (`w360dp-h640dp-xxhdpi`): "装东西" là `Large`, 291 x 141,6 trên một dòng, đỉnh hộp bằng đáy từ + 8, hai mép trái bằng nhau; `fontScale2_hiddenPinyin_besideOn360`: cùng từ, cùng khung, ẩn pinyin thì 183 x 70, hộp cùng hàng |
| Bề rộng tính và dựng | Compose UI test | `ToneWordHeadlineTest.measuredWidth_isTheDrawnWidth`: bốn từ (东西, 出租车, "装装", "装装" có một `tone` `null`), ba cỡ, chữ 100% và 200%, hệ số 1 và 1,3, hiện và ẩn pinyin: `toneWordWidth` bằng đúng bề rộng `ToneWord` dựng ra, không sai số |
| Bề rộng vừa khít | Compose UI test | `ToneWordHeadlineTest.exactWidth_keepsTheWordOnOneLine`: chỗ chứa đúng bằng từ + 8 + hộp thì `Display` một hàng, cao 236,7; hẹp hơn 1 px thì cao 160. `exactWidth_keepsTheWordOnOneLine_atAnOddDensity`: như trên ở `Density(2.7625f)`, nơi khoảng cách 16 dp là 44,2 px |
| DOD-3 | Compose UI test | `ToneWordTest.fontScale2_scale13_isNotCut` (`w360dp-h640dp-xxhdpi`, chỗ chứa 328, `hanziScale = 1.3f`, `Large`, "装装装", đo phần trong): hai âm tiết ở hàng một, một ở hàng hai; mọi khung nằm trong bề rộng 328; mỗi `Text` có `lineCount` 1, `getLineRight(0)` và `multiParagraph.intrinsics.maxIntrinsicWidth` không quá bề rộng node (chữ thiếu chỗ có thể đẩy chữ cuối xuống dòng hai không được vẽ, mà `lineCount` và `getLineRight` vẫn đúng), `multiParagraph.height` không quá chiều cao node; các khung không chồng nhau; pinyin vẫn đúng tâm chữ |
| DOD-3 | Compose UI test | `SentenceLineTest.fontScale2_scale13_isNotCut`: cùng khung, 这是什么？ `Large`, cùng các câu trên, và "？" cùng hàng với 么, `Text` của nó không ở đầu hàng. `cellWiderThanTheLine_isNotCut`: cùng khung, “《书》” `Large` hiện đủ năm chữ, không chữ nào bị cắt |
| `SentenceLine` | Unit test | `ToneTest.groupPieces_attachesPunctuation`: 《你好》。 thì "《" đi với 你, "》。" đi với 好; câu chỉ có dấu câu không mất chữ nào; "？！" liền nhau giữ thứ tự. `groupPieces_givesPlainCharactersTheirOwnCell`: 你好 + `Plain("吗")` + `Plain("？")` thì 吗 là ô riêng, không pinyin, "？" đi với 吗; `Plain` có cả chữ Hán, chữ cái, chữ số, 〇 và dấu câu thì tách đúng |
| `SentenceLine`, vị trí | Compose UI test | `SentenceLineTest.pinyin_staysAboveItsCharacter_besidePunctuation`: 这是什么？ ở 100%, `Large` và `Small`: tâm của "me" trùng tâm của 么, không phải của "么？"; "？" cùng đáy và ở bên phải 么 |
| `SentenceLine` | Compose UI test | `SentenceLineTest.sizes_matchTheDesign`: 这是什么？ `Large` rộng 318 (262 + 56), cao 116; 你好！ `Small` rộng 88, cao 44, không có đường thanh; `hiddenPinyin_leavesOnlyCharacters`: `Large` cao 64 |
| `SentenceLine`, ẩn pinyin | Compose UI test | `SentenceLineTest.hiddenPinyin_isAsWideAsPlainText`: 你是老师吗？ `Small` ẩn pinyin rộng bằng `HanziText` cùng chữ, kiểu `hanziSmall` (sai số 1 dp), cao 28. Đối chứng trong test: hiện pinyin thì rộng 196, cao 44, và 吗 thiếu cách đọc thì vẫn 196. `hiddenPinyin_breaksBetweenSyllables`: chỗ chứa 110 thì bốn chữ ở hàng một, 吗 và "？" cùng xuống hàng hai, "？" ở bên phải 吗 |
| `PinyinText` | Compose UI test | `SentenceLineTest.pinyinText_colorsEachSyllable`: 什么: có điểm `tone2` và `tone5`; `onFocus = true` thì `tone2OnFocus`, `tone5OnFocus`; `pinyinText_breaksBetweenSyllables`: chỗ chứa hẹp hơn cả từ 1 dp thì hai hàng, mỗi `Text` một dòng; `pinyinText_showsNothing_whenOneReadingIsMissing` |
| `HanziText` | Compose UI test | `SentenceLineTest.hanziText_scales` (sai số 0,5 dp): `hanziMedium` một dòng cao 36; hệ số 1,3 cao 46,8; `LocalHanziScale` đặt 1,3 cũng cho 46,8 ở `HanziText`, và `ToneWord` `Large` cao 24 + 28 + 83,2 = 135,2 |
| DOD-7 | Compose UI test | `ToneWordTest.screenReader_readsOneChineseWord`: đúng một node có chữ; `SemanticsProperties.Text` có một phần tử "东西, dōngxi"; `spanStyles` chỉ có một đoạn, từ 0 tới 2, `localeList` là `zh-Hans`. Ẩn pinyin thì là "东西". `SentenceLineTest.screenReader_readsTheSentence`: "这是什么？" cả câu `zh-Hans`; `hanziText_isChinese`; `pinyinText_readsTheWord`: "shénme", không có ngôn ngữ |
| DOD-7, che được | Compose UI test | `ToneWordTest.caller_canHideTheReading`: bọc trong `Box(Modifier.clearAndSetSemantics { contentDescription = "x" })` thì không node nào của cây đã gộp có chữ 东; `ToneWord` 出租车 không bọc ở cùng màn thì vẫn có |
| DOD-5, vừa khung | Compose UI test | `ToneWordCatalogLayoutTest.toneWordCatalog_fitsFrame`, `SentenceCatalogLayoutTest.sentenceCatalog_fitsFrame`: `assertCatalogPageFitsFrame`, kèm đủ các phần ở mục 3.1 và cỡ tự nhiên của từng `ToneWord` (236,7, 160, 116) |
| DOD-5, ảnh | Screenshot test | `ToneWordCatalogScreenshotTest` (`light`, `dark`, `small`), `SentenceCatalogScreenshotTest` (`light`, `dark`), chụp bằng `captureRoboImage("src/test/screenshots/<Tên>.png") { ... }`. `small`: khung `w360dp-h640dp-xxhdpi`, `Density(3f, 2f)`, hệ số 1,3, `ToneWordHeadline` 出租车 có hộp 56 ở `trailing`, lề 16 |
| Ảnh đúng ý thiết kế | Kiểm tra thủ công (người: xem ảnh chuẩn) | Xem sáu ảnh: nét chữ 900 và 700 khác nhau rõ, dạng giản thể, đường thanh đúng hướng, dấu thanh không dính đường thanh hay chữ |

TalkBack trên máy thật chưa kiểm được ở task này vì chưa màn nào dùng các thành phần; T-013 và T-014 kiểm.

Đọc file phông trong `HanziFontTest` (số nguyên lớn trước, `ByteBuffer` mặc định):

```kotlin
private class FontFile(private val data: ByteBuffer) {
    private val tables = (0 until data.getShort(4)).associate { index ->
        val record = 12 + 16 * index
        val tag = String(ByteArray(4) { data.get(record + it) }, Charsets.US_ASCII)
        tag to data.getInt(record + 8)
    }

    val weight: Int get() = u16(tables.getValue("OS/2") + 4)

    /** Glyph of [char] in the format 4 table of the Windows BMP encoding; 0 when the font does not have it. */
    fun glyph(char: Char): Int {
        val cmap = tables.getValue("cmap")
        val record = (0 until u16(cmap + 2)).map { cmap + 4 + 8 * it }.first { u16(it) == 3 && u16(it + 2) == 1 }
        val table = cmap + data.getInt(record + 4)
        check(u16(table) == 4)
        val doubled = u16(table + 6)
        val ends = table + 14
        val starts = ends + doubled + 2
        val segment = (0 until doubled step 2).first { u16(ends + it) >= char.code }
        if (u16(starts + segment) > char.code) return 0
        val delta = u16(starts + doubled + segment)
        val rangeAt = starts + 2 * doubled + segment
        val range = u16(rangeAt)
        if (range == 0) return (char.code + delta) and 0xFFFF
        val glyph = u16(rangeAt + range + 2 * (char.code - u16(starts + segment)))
        return if (glyph == 0) 0 else (glyph + delta) and 0xFFFF
    }

    private fun u16(at: Int) = data.getShort(at).toInt() and 0xFFFF
}
```

File mở bằng `context.resources.openRawResource(resourceFont.resId)`. Mọi chữ của danh sách nằm trong BMP nên bảng format 4 đủ.

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`:

```bash
./gradlew :core:designsystem:recordRoborazziDebug :core:designsystem:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
```

Đối chứng, mỗi lần đổi một chỗ bằng Edit, xem `git diff --stat -- <tệp>`, thấy đúng test đỏ rồi trả bằng `git checkout -- <tệp>`:

1. `Type.kt`: `Font(R.font.noto_sans_sc_black, FontWeight.Black)` thành `Font(R.font.noto_sans_sc_bold, FontWeight.Black)`; `everyHanziStyle_usesAFontOfItsExactWeight` đỏ (700 thay vì 900).
2. `ToneContour.kt`: đổi chỗ đường của thanh 2 và thanh 4; `eachTone_hasItsOwnShape` đỏ.
3. `ToneWordHeadline.kt`: so sánh `>=` với 700 thành `>`; `chooseHeadline_start` và `window700_isDisplay` đỏ.
4. `HanziText.kt`: `SpanStyle(localeList = HanziLocale)` thành `SpanStyle()`; `screenReader_readsOneChineseWord` đỏ.
5. `SentenceLine.kt`: trong `groupPieces`, nhánh `else -> attachToLast(mark)` thành `else -> addSyllable(ToneSyllable(hanzi = mark, pinyin = "", tone = null))`; `groupPieces_attachesPunctuation` và `SentenceLineTest.fontScale2_scale13_isNotCut` đỏ.
6. `ToneWord.kt`: `metrics.hanzi.scaledHanzi(hanziScale)` thành `metrics.hanzi`; `hanziText_scales` (câu về `ToneWord`) đỏ.
7. `ToneContour.kt`: nhánh `Tone.Neutral` vẽ đường của `Tone.Fourth`; `eachTone_hasItsOwnShape` đỏ.
8. `Tone.kt`: `entries.getOrNull(number - 1)` thành `entries.getOrElse(number - 1) { Neutral }`; `toneOf_mapsContractNumbers` đỏ.
9. `ToneWordHeadline.kt`: `ceil(spaced.gap.toPx()).toInt()` thành `spaced.gap.roundToPx()`; `exactWidth_keepsTheWordOnOneLine_atAnOddDensity` đỏ.
10. `ToneWordHeadline.kt`: bỏ điều kiện `showPinyin &&` trong `toneWordWidth`; `fontScale2_hiddenPinyin_besideOn360` và `measuredWidth_isTheDrawnWidth` đỏ.
11. `ToneWord.kt`: trong `SyllableCell`, đổi `FlowRow(itemVerticalAlignment = Alignment.Bottom)` thành `Row(verticalAlignment = Alignment.Bottom)`; `cellWiderThanTheLine_isNotCut` đỏ.
12. `ToneWord.kt`: trong `spacedFor`, `copy(gap = bareGap, minWidth = 0.dp)` thành `copy(gap = bareGap)`; `hiddenPinyin_isAsWideAsPlainText`, `hiddenPinyin_breaksBetweenSyllables`, `hiddenPinyin_needsNoRoomForPinyin` và `fontScale2_hiddenPinyin_besideOn360` đỏ.
13. `ToneWordHeadline.kt`: `metrics.spacedFor(showPinyin)` thành `metrics`; `measuredWidth_isTheDrawnWidth` đỏ.

**Ngoại lệ viết test trước:**

- `everyHanziStyle_isSimplifiedChinese` xanh ngay, vì `Type.kt` đã có `zh-Hans`; giữ để lần đổi phông không làm mất.
- Năm screenshot test mới chỉ đỏ ở `verifyRoborazziDebug` khi chưa có ảnh. Ở commit test, `scripts/check.sh` tự ghi ảnh từ khung rỗng: không commit, xóa trước khi làm tiếp.
- Script tạo phông kiểm bằng `--check`, không có test tự động trong CI vì cần tải 17,8 MB.

### 4.1. Chạy thử

- **Đã chạy thử, không dùng Gradle**, ngày 2027-01-02, ở thư mục tạm ngoài repo:
  - Tải phông gốc, chạy script, chạy lại với `--check`: bốn file khớp từng byte; dung lượng, mã băm ở mục 3.1. Cảnh báo của fontTools không ảnh hưởng kết quả.
  - Đọc hai file bằng fontTools: `usWeightClass` 700 và 900, đủ 7.050 chữ, bảng `cmap` format 4 cho Windows BMP. Chạy cách đọc của `FontFile` (mục 4, viết lại bằng Python) trên hai file: độ đậm đúng, 0 chữ thiếu, "龘" và "ǎ" ra 0. Chữ Hán (U+4E00 tới U+9FFF) cao nhất 0,879 và thấp nhất -0,121 em, tức đúng 1 em, nên không thò khỏi khung dòng. Ký tự Latin và dấu thì có: `g` xuống -0,24 em, `j`, `y`, `p`, `q`, `Q` khoảng -0,21 tới -0,23, `|` -0,29, dấu phẩy của bản 900 -0,23; `g` ở `hanziMedium` thò khoảng 2,5 dp (tính tay). Vì vậy không đặt `clip` ở ô âm tiết.
  - Bề rộng tính từ bảng `hmtx` của Onest và cỡ ở mục 3.1, mỗi phần làm tròn lên px ở 3 px mỗi dp: 东西 288; 204; 152. 出租车 440; 314; 232. 这是什么？ `Large` 318,7. Khớp bảng của `components.md` trong sai số 1 dp.
  - Dòng "中国人 56/64" của trang catalog cũ rộng 338,8 bằng phông mới, vừa bề rộng 379.
  - Đọc mã máy của Compose 1.9.1: ngôn ngữ trong `SpanStyle` thành `LocaleSpan`; trợ năng chỉ đọc phần tử đầu của `Text`; `FlowRow` không có `overflow` không mang dấu thử nghiệm, và làm tròn khoảng cách lên khi quyết định xuống dòng; cây ngữ nghĩa chưa gộp vẫn có phần con của `clearAndSetSemantics`.
- **Đã chạy thử bằng Gradle**, ngày 2027-01-02, trên bản sao của nhánh T-007 (commit `8a1893f`), máy macOS:
  - **Lệnh:** `./gradlew :core:designsystem:testDebugUnitTest --tests '*Tone*' --tests '*Hanzi*' --tests '*Sentence*'`; `recordRoborazziDebug`; `ktlintCheck`; `:app:assembleStagingRelease` trước và sau; `scripts/check.sh`.
  - **Khung rỗng:** 56 test chạy, 48 đỏ vì thiếu phần plan thêm. 8 xanh: năm screenshot test mới, `everyHanziStyle_isSimplifiedChinese`, và hai test có sẵn của trang pinyin.
  - **Code đủ:** 56 test xanh; cả module 134 test xanh. `containerSize` ở khung 699 và 700 đúng, không cần phương án dự phòng (1). Đáy chữ của các ô cao khác nhau thẳng hàng.
  - **Code phải đổi:** script phông đặt lại `hhea` (lý do ở mục 3.1; trước đó 17 test đỏ vì `Text` cao theo phông), nên mã băm hai phông đổi; `ToneWordHeadline.kt` thêm import `constrainWidth`, `constrainHeight`.
  - **Test phải đổi:** `ToneContourTest` dùng `List<Color>` vì Kotlin cấm `vararg` với `Color`. `Display` có pinyin so với 236,7 (bảng cỡ, mục 3.1). Số của chữ 200% tính lại theo cách phóng không tuyến tính của Compose (đọc mã máy `FontScaling`, không kiểm bản Android); "装东西" thay "装装" ở hai test khung 360 vì "装装" nay vừa cạnh hộp ở cỡ gọn. `cellWiderThanTheLine_isNotCut` dùng “《书》”, vì 《书》 nay vừa dòng. `assertTextsAreWhole` kiểm thêm `maxIntrinsicWidth`: thiếu câu này thì đối chứng 11 vẫn xanh.
  - **Đối chứng:** cả 11 đột biến đỏ đúng test ghi ở mục 4. Tên test ở mục 4 là ít nhất: đột biến 1, 2, 4, 5, 6 làm đỏ thêm test khác cùng đo điều đó, không tính là lệch plan.
  - **Ảnh:** năm ảnh mới, và chỉ `DesignSystem_pinyin_hanzi_light` đổi trong các ảnh cũ. Đã mở xem cả sáu: đường thanh đúng hình, pinyin thẳng cột, dấu câu sát chữ trước, không chữ nào bị cắt, nét 900 và 700 khác nhau rõ.
  - **Cỡ APK `stagingRelease`:** 26.585.953 byte, thành 29.338.577 byte: thêm 2.752.624 byte.
  - **`scripts/check.sh`:** qua, 2.626 test, 0 lỗi, không tệp nào bị lệnh này làm đổi.
- **Chạy thử lại sau khi đổi bề rộng lúc ẩn pinyin** (mục 3.1, Số liệu), cùng ngày, cùng bản sao:
  - **Trước khi sửa code:** ba test mới đỏ đúng lý do (`Small` rộng 196 thay vì 120, `Large` rộng 152 thay vì 112, chữ thứ tư xuống hàng sai chỗ).
  - **Sau khi sửa:** 59 test của bộ lọc trên và cả module 137 test xanh; `ktlintCheck`, `verifyRoborazziDebug` qua.
  - **Test phải đổi:** chỉ `fontScale2_hiddenPinyin_besideOn360`, bề rộng 232 (3 x 72 + 2 x 8) thành 183 (3 x 61). Ý định giữ nguyên: ẩn pinyin thì hộp ở cùng hàng.
  - **Đối chứng:** 9, 10, 11, 12, 13 đỏ đúng test ghi ở mục 4. Đột biến 1 tới 8 không chạm phần bề rộng nên không chạy lại.
  - **Ảnh:** chỉ `DesignSystem_sentence_light` và `DesignSystem_sentence_dark` đổi; đã mở xem, 你是老师吗？ đứng liền, các phần khác giữ nguyên.
  - **Không chạy lại:** `scripts/check.sh` và phép đo cỡ APK ở trên là của code trước lần đổi này.
- **Chưa kiểm:** ảnh vẽ trên Linux (mục 3.4, điểm 2); chữ 200% và giọng đọc trên máy thật.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Nhiều phần trong một module, thêm API công khai |
| B. Độ rõ của yêu cầu | 1 | Thiết kế có đủ số liệu; AI tự quyết phần đọc của trình đọc màn hình và cách xuống dòng của câu |
| C. Khả năng kiểm chứng tự động | 1 | Cỡ, màu, phông, ngữ nghĩa đều có test; giọng đọc thật phải chờ màn dùng nó |
| D. Ảnh hưởng chéo | 1 | Đổi kiểu chữ Hán, nhưng chưa màn nào dùng |
| E. Độ mới của kỹ thuật | 2 | Lần đầu tạo tập con phông, và lần đầu dùng `SubcomposeLayout` với `TextMeasurer` để chọn cỡ |
| **Tổng** | 7 | **Mức: Cao**, do điểm chặn |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `Type.kt`. `tokens.json`, `CatalogPageLayoutTest.kt`, `DesignSystemCatalogScreenshotTest.kt`, `CatalogTestSupport.kt` không sửa.
- T-007: phải merge trước, vì plan dùng `Sizes`, `Spacing.smd`, `CatalogPage` tách file và `CatalogTestSupport.kt`.
- T-009, T-010: chạy sau task này, song song với nhau. Hai task có ảnh chuẩn chứa chữ Hán; làm trước thì các ảnh đó phải ghi lại khi đổi phông. `ToneWordHeadline` nhận nút loa qua `trailing` nên không phụ thuộc `AudioButton`. T-010 làm thêm dạng ô 40 x 30 của đường thanh.
- T-013, T-014, T-012, T-022: dùng API ở mục 3.1, chạy sau task này. T-012 truyền `feedbackOpen`.
- T-003: bỏ từ có `tone` ngoài 1 tới 5, `syllables` rỗng hay `pinyin` trắng; `Tone.of` nhận số đó và trả `null` với số lạ.
- **Cho ticket sau:** plan của câu hỏi cách đọc (lát 3, 4) phải có test rằng không node nào của cây ngữ nghĩa đã gộp chứa chữ Hán khi đang hỏi. `showPinyin = false` không đủ: trình đọc màn hình vẫn đọc chữ Hán, tức là lộ đáp án.
- **Cho ticket sau:** một PR tài liệu riêng sửa `features/lesson/design/context/components.md`, mục `ToneWord`. (1) Ghi rằng khi ẩn pinyin thì không có bề rộng tối thiểu và khoảng cách là 0, trừ cỡ `Display` và `DisplayCompact` giữ 16 (mục 3.1, Số liệu). (2) Bỏ câu về chữ hệ thống 200% phóng tuyến tính (Android 13 trở xuống), vì Compose phóng không tuyến tính trên mọi bản Android; sửa cùng ý đó ở `features/lesson/design/README.md`, mục 6.
- `scripts/hanzi-font.py` là script riêng của app, không có ở dự án mẫu: ghi vào mô tả PR, để các đợt đồng bộ sau không coi là thay đổi cần đề xuất về mẫu.
- Đề xuất thứ tự chạy: ngay sau T-007, trước T-013 và T-014.
- Màn giấy phép của app chưa có. Trước khi phát hành, màn đó phải có OFL của Noto Sans SC và Onest (ADR-1007).

Phông và thành phần chữ Hán là riêng của app này, không đề xuất về dự án mẫu.

## 7. Điều kiện dừng riêng

- Mã băm của phông gốc không khớp, hay script ra file khác mã băm ở mục 3.1: dừng, không tự đổi nguồn hay phiên bản fontTools.
- Lệnh tải phông, cài fontTools hay chạy script bị bộ phân loại quyền từ chối: dừng và báo, không dùng file tạo sẵn ở mục 3.4.
- Ảnh chuẩn cũ khác `DesignSystem_pinyin_hanzi_light` đổi quá ngưỡng so ảnh.
- Hai file phông cộng lại quá 5 MB.
- Cỡ của `ToneWord` ở chữ 100% lệch quá 1 dp so với bảng ở mục 3.1 mà chỉ sửa được bằng cách đổi cỡ chữ hay co chữ.

## 8. Câu hỏi cho người duyệt

1. `ToneWord` đọc chữ Hán rồi pinyin? Spec chỉ yêu cầu chữ Hán đọc bằng giọng Trung, còn T-013 yêu cầu đọc cả pinyin. Đề xuất: đọc cả hai khi pinyin đang hiện. Giọng tiếng Việt đọc pinyin không chuẩn, nhưng máy không có giọng Trung thì đó là phần duy nhất nghe được.
   - Trả lời theo ADR-1008: đồng ý. Không lộ nghĩa; câu hỏi cách đọc thì nơi gọi che (mục 6, Cho ticket sau).
2. Câu dài chỉ đọc chữ Hán, không đọc pinyin cả câu? Đề xuất: đúng, vì ở thẻ câu `GlossTable` đã đọc pinyin từng từ.
   - Trả lời theo ADR-1008: đồng ý. Câu đúng sai của T-022 không có `GlossTable`, nên plan T-022 tự quyết có cần đọc pinyin không.
3. Dạng ô 40 x 30 của đường thanh (`WordRow` của màn kết quả, mốc bài của lộ trình) có làm ở task này không? Đề xuất: không, vì ticket này chỉ dùng dạng rộng.
   - Trả lời theo ADR-1008: đồng ý không làm ở T-008. T-010 làm trong `:core:designsystem`, dùng `Tone` của task này; T-019 dùng lại, vì đã phụ thuộc T-010.
4. Ẩn pinyin thì ẩn luôn đường thanh? Đề xuất: ẩn cả hai. Spec chỉ nói pinyin, nhưng đường thanh cũng cho biết cách đọc.
   - Trả lời theo ADR-1008: đồng ý. Khớp thiết kế `choose-pinyin`; `showPinyin = false` thắng `showContour = true`.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-02.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-02, phiên bản plan 2

- **Kết quả:** đã merge (f96b4d1)
- **Nhánh, PR:** `claude/T-008-phong-han`, PR #15
- **Đã làm:** phông chữ Hán 7050 chữ, chữ Hán kèm pinyin và đường thanh; 5 ảnh mới, 1 ảnh ghi lại (`DesignSystem_pinyin_hanzi_light`)
- **Test viết trước:** ở 39f5f62, bộ lọc có 59 test, 51 đỏ đúng lý do, 8 xanh như plan ghi. Code ở ed2721a
- **Rà soát độc lập:** 0 chặn; một điểm nên sửa thuộc T-009 và T-010 (chữ ký của `ToneTestSupport`), đã chuyển sang hai plan đó
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2726 test; 13/13 đột biến đỏ; bản `stagingRelease` nặng 29.338.497 byte; `hanzi-font --check` khớp cả bốn dòng
- **Lệch so với plan:** thêm test `wrappedWord_withoutTrailing_hasNoGapBelow` trong commit code (đã đỏ trước khi sửa); thêm luật "dấu sau dấu mở còn chờ" trong `groupPieces`; thêm hằng `CATALOG_CONTOUR_TAG`
- **Việc còn lại:** `scripts/design-compare.sh lesson` chưa so được vì `:feature:lesson` chưa có ảnh
- **Cần người xem:** Không có
