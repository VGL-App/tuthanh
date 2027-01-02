# Cấu trúc dữ liệu giữa app và backend (nháp 2)

Ngày: 31/12/2026, sửa 01/01/2027 và 02/01/2027 sau rà soát độc lập, sửa thêm mục 5 ngày 02/01/2027 khi tách ticket và sau rà soát ticket (không còn câu tính điểm nào vì có câu bị từ chối). Hành vi của app theo các quyết định ở [proposal.md](proposal.md), mục 12. Tên trường là đề xuất, dev backend góp ý được.

Căn cứ: các dạng bài đã thấy ở [SuperChinese](com.superchinese.md), [HelloChinese](com.hellochinese.md), [HeyChina](com.eup.heychina.md), [Chinesia](com.zysd.chinesia.md), [ChineseSkill](com.chineseskill.md).

## 1. Nguyên tắc

1. **Bài học là dữ liệu.** App có sẵn bộ vẽ cho từng dạng bài; máy chủ quyết định bài gồm những câu nào.
2. **Từ nằm một chỗ.** Câu hỏi trỏ tới từ bằng mã (`w_...`). Nhờ vậy tra từ, ôn tập và viết chữ dùng chung dữ liệu.
3. **Bài đã phát hành thì không sửa tại chỗ.** Sửa nội dung là tăng `version`. App đang làm dở bản cũ vẫn làm tiếp được.
4. **Dạng bài mới không làm hỏng app cũ.** App gửi danh sách dạng bài nó hiểu (mục 6), nhưng máy chủ không lọc câu: bài luôn trả đủ câu. Gặp dạng lạ thì app bỏ qua câu đó và báo lại khi gửi kết quả (`omitted`, mục 5).
5. **App chấm câu trả lời ngay trên máy**, trừ phát âm. Máy chủ nhận kết quả để tính tiến độ và lịch ôn.
6. **Audio và ảnh nằm ở R2.** API chỉ trả đường dẫn tương đối; app tải qua `:core:assets`. Tải trước và gửi lại kết quả là để chịu mạng chập chờn, không phải chế độ ngoại tuyến (ADR-0024).

## 2. Bài học

```json
{
  "schemaVersion": 1,
  "lessonId": "hsk1-u01-l01",
  "version": 3,
  "title": "Xin chào",
  "hskLevel": 1,
  "passScore": 80,
  "speechQuota": { "remaining": 4, "limit": 5, "premiumLimit": 20, "resetAt": "2027-01-01T17:00:00Z" },
  "newWordIds": ["w_nihao"],
  "words": [
    {
      "id": "w_nihao",
      "hanzi": "你好",
      "syllables": [
        { "hanzi": "你", "pinyin": "nǐ", "initial": "n", "final": "i", "tone": 3 },
        { "hanzi": "好", "pinyin": "hǎo", "initial": "h", "final": "ao", "tone": 3 }
      ],
      "meaning": "xin chào",
      "sinoVietnamese": { "reading": "nhĩ hảo", "note": "Tiếng Việt không dùng từ này để chào.", "sameMeaning": false },
      "audio": "audio/w_nihao.a1b2c3d4.m4a",
      "hskLevel": 1
    }
  ],
  "sections": [
    { "id": "learn", "feedback": "immediate", "exerciseIds": ["e01"] }
  ],
  "exercises": [
    {
      "id": "e01",
      "type": "choose_meaning",
      "wordIds": ["w_nihao"],
      "skill": "listening",
      "prompt": { "audio": "audio/w_nihao.a1b2c3d4.m4a", "hanzi": "你好" },
      "payload": {
        "promptMode": "listen",
        "options": [
          { "id": "a", "text": "xin chào" },
          { "id": "b", "text": "tạm biệt", "whyWrong": "Tạm biệt là 再见." },
          { "id": "c", "text": "cảm ơn", "whyWrong": "Cảm ơn là 谢谢." }
        ],
        "answer": ["a"]
      },
      "explanation": "你 là bạn, 好 là tốt."
    }
  ]
}
```

- `hskLevel` của bài quyết định phần kiểu đề có hiện pinyin không: HSK 1 hiện, HSK 2 ẩn. `hskLevel` của từ là cấp của chính từ đó.
- `newWordIds`: các từ mới của bài, theo thứ tự hiện ở màn kết quả. Rỗng khi bài không có từ mới. Mọi mã phải có trong `words[]`.
- `speechQuota`: xem mục 8.2.
- `whyWrong` cho phép app nói vì sao sai ngay lập tức. ChineseSkill có tính năng này nhưng do AI tạo lúc bấm nên có khi phải chờ.
- `explanation` hiện cả khi trả lời đúng. Giải thích phải giữ nguyên chữ Hán: bản tiếng Việt của Chinesia dịch luôn chữ Hán nên không còn khớp với lựa chọn trên màn hình.
- `sections[].feedback`: `immediate` (báo đúng sai từng câu) hoặc `on_submit` (nộp cả bộ như đề thi HSK).
- Làm lại khi sai chỉ áp cho phần `immediate`: sai lần đầu thì làm lại với thứ tự đáp án khác, sai lần hai thì hiện đáp án. Câu chỉ có hai lựa chọn (`true_false`, `tone_contrast` hai ô) thì sai là hiện đáp án ngay.
- `words[]` cũng là dữ liệu của bảng nghĩa nhỏ trong bài. Chạm từ ở đề bài thì mở bảng, trừ từ đang được hỏi (`wordIds` của câu): từ đó chỉ tra được sau khi đã trả lời, như từ trong ô đáp án. Tra từ khác trước khi trả lời thì ghi `hintUsed`. Phần `on_submit` tắt tra từ tới khi nộp bài. Vì vậy `words[]` phải có đủ các từ xuất hiện trong bài, không chỉ từ mới.
- `prompt.audio` dùng được cho mọi dạng bài, ví dụ nghe rồi xếp câu hay điền chỗ trống.
- `sinoVietnamese.sameMeaning = false` để cảnh báo từ Hán Việt khác nghĩa. Nghĩa gần hay trùng thì là `true`, kèm `note` nếu có. Từ không có dữ liệu Hán Việt thì `sinoVietnamese` là `null`.
- `pinyin` là âm gốc của chữ. Biến điệu (nǐ hǎo đọc thành ní hǎo) do phần chấm phát âm xử lý, xem `expectedTone` ở mục 4.
- Đường dẫn file có thư mục phiên bản (`v1/`), hoặc phiên bản hay mã băm trong tên file (mã băm ít nhất 8 ký tự hex viết thường, 0-9, a-f); nội dung đổi thì đường dẫn đổi. Sai dạng này thì app bỏ qua câu dùng file đó.
- `syllables` có ít nhất một âm tiết; mỗi âm tiết có `hanzi`, `pinyin` không trắng và `tone` là số nguyên 1 tới 5, 5 là thanh nhẹ. Từ không đạt một trong các điều kiện này là từ hỏng: app bỏ cả từ, câu hỏi về từ đó là `invalid_content`. `tone` là thanh gốc, chưa tính biến điệu, và phải khớp dấu của `pinyin`; app không kiểm được điều này, nên phần soạn nội dung phải bảo đảm.

## 3. Các dạng bài của bản 1

| `type` | Người học làm gì | Trường chính trong `payload` |
| --- | --- | --- |
| `intro` | Xem thẻ từ, câu hay ngữ pháp | `blocks`: chữ, ảnh, audio; khối video kèm phụ đề để sau bản 1 |
| `choose_meaning` | Nghe hoặc nhìn, chọn nghĩa; chiều ngược lại thì lựa chọn là chữ Hán | `promptMode` (`hanzi`, `listen`, `text`), `options`, `answer` |
| `choose_image` | Chọn hình | `options` có `image`, `answer` |
| `choose_pinyin` | Nhìn chữ, chọn pinyin | `options`, `answer` |
| `tone_contrast` | Phân biệt hai thanh, hai âm gần giống | `options` (chữ hoặc audio), `answer`, `contrast`, `heardTones` để nói rõ vừa nghe thanh nào; dùng cả cho biến điệu |
| `match_pairs` | Ghép cặp | `pairs` |
| `true_false` | Đúng hay sai; có thể kèm đoạn đọc hay hội thoại ngắn | `statement`, `context` (không bắt buộc), `answer` |
| `build_sentence` | Xếp mảnh thành câu | `tokens`, `distractors`, `answers` |
| `fill_blank` | Điền chỗ trống hoặc đặt từ vào vị trí | `segments`, `options`, `answer` |
| `read_aloud` | Đọc theo | `text`, `wordIds` |
| `speak_hidden` | Nói câu có từ bị ẩn | `text`, `hiddenRanges` |
| `write_character` | Viết chữ theo nét | `character`, `hintLevel`: 0 (tự viết) tới 3 (tô theo mẫu) |
| `remove_extra` | Bỏ từ thừa trong câu | `tokens`, `answer` |
| `dialogue` | Đóng vai hội thoại | `turns`, `role`, `turns[].scored` (mặc định `false`; lượt chào hỏi ngắn không chấm nên không trừ lượt) |
| `type_pinyin` | Gõ pinyin bằng bàn phím pinyin trong app | `answers` |
| `flashcard` | Lật thẻ rồi tự chấm Quên hay Nhớ; chỉ dùng trong ôn tập | `front`, `back`: các phần hiện ở mỗi mặt |

- `build_sentence.answers` là danh sách, vì một câu tiếng Trung có thể có nhiều trật tự đúng.
- `match_pairs`: ghép sai từ hai lần là `wrong`. `write_character`: một nét sai hai lần là `wrong`. Hai dạng này không có làm lại.
- `type_pinyin.answers` là danh sách các cách đọc đúng, chỉ cần bản đủ dấu, ví dụ `["zàijiàn"]`. App tự nhận bản không dấu hay dấu một phần theo luật ở mục 8.2. App có bàn phím riêng để bộ gõ Telex không làm hỏng chữ.
- `flashcard` không nằm trong bài học, chỉ có trong phiên ôn tập. Nút Nhớ ghi `outcome` là `correct`, nút Quên ghi `wrong`.

Mẫu cho thẻ từ, thẻ câu và câu đúng sai. Nội dung tiếng Trung lấy từ [design-screens.md](design-screens.md):

```json
[
  {
    "id": "e01",
    "type": "intro",
    "wordIds": ["w_dongxi"],
    "payload": {
      "blocks": [
        { "kind": "word", "wordId": "w_dongxi", "image": "images/w_dongxi.b2c3d4e5.webp" }
      ]
    }
  },
  {
    "id": "e03",
    "type": "intro",
    "wordIds": ["w_zhe", "w_shi", "w_shenme"],
    "payload": {
      "blocks": [
        {
          "kind": "sentence",
          "tokens": [
            { "text": "这", "wordId": "w_zhe" },
            { "text": "是", "wordId": "w_shi" },
            { "text": "什么", "wordId": "w_shenme" },
            { "text": "？" }
          ],
          "meaning": "Đây là cái gì?",
          "audio": "audio/s_zheshishenme.c3d4e5f6.m4a"
        }
      ]
    }
  },
  {
    "id": "e09",
    "type": "true_false",
    "wordIds": ["w_laoshi", "w_xuesheng"],
    "skill": "reading",
    "payload": {
      "context": {
        "audio": "audio/d_nishilaoshima.d4e5f6a7.m4a",
        "lines": [
          {
            "speaker": "A",
            "tokens": [
              { "text": "你", "wordId": "w_ni" },
              { "text": "是", "wordId": "w_shi" },
              { "text": "老师", "wordId": "w_laoshi" },
              { "text": "吗", "wordId": "w_ma" },
              { "text": "？" }
            ],
            "meaning": "Bạn là giáo viên à?"
          },
          {
            "speaker": "B",
            "tokens": [
              { "text": "我", "wordId": "w_wo" },
              { "text": "是", "wordId": "w_shi" },
              { "text": "学生", "wordId": "w_xuesheng" },
              { "text": "。" }
            ],
            "meaning": "Tôi là học sinh."
          }
        ]
      },
      "statement": { "text": "B là giáo viên." },
      "answer": false
    },
    "explanation": "B nói 我是学生, tức B là học sinh."
  }
]
```

- Khối `word` lấy chữ, pinyin, nghĩa, Hán Việt, âm thanh từ `words[]`; `image` là `null` khi không có hình.
- `tokens` tách câu thành từng từ. Pinyin trên chữ và nghĩa từng từ lấy từ `words[]` theo `wordId`; dấu câu không có `wordId`.
- `context` là `null` khi câu không có đoạn đọc hay hội thoại. `meaning` trong `context` chỉ hiện khi câu đã xong.
- `statement` có `text` khi là tiếng Việt, hoặc `tokens` khi là tiếng Trung. `answer` là `true` hay `false`. Khi gửi kết quả, trường `answer` là `["true"]` hoặc `["false"]`.
- Khối có `kind` mà app chưa biết thì cả câu là `unsupported_type`, như `promptMode` lạ. App xét `type`, `promptMode` và `kind` trước mọi phần khác của câu, nên câu vừa có giá trị lạ vừa có nội dung hỏng là `unsupported_type`, không phải `invalid_content`.
- Mọi câu phải có `id`, và `id` không trùng trong bài. Câu thiếu `id`, hay dùng lại `id` của câu đứng trước, là `invalid_content`; app không đưa nó vào `omitted` vì không có mã để gọi tên. Bài có câu thiếu hay trùng `id` không được phát hành; nếu vẫn có, máy chủ không tính câu đó vào điểm (đây là ngoại lệ của luật tính điểm 1 và của ý `omitted` ở mục 5).
- Mọi câu phải có khóa `wordIds`. Từ trong `wordIds` và từ của khối `word` phải có trong `words[]` và có `audio`; thiếu một trong hai thì câu là `invalid_content`. Ở `intro`, `true_false` `wordIds` được rỗng; `choose_meaning` không được rỗng; các dạng khác chốt khi làm dạng đó.
- Từ chỉ để tra nghĩa (không câu nào hỏi) mà thiếu `audio` thì app vẫn giữ từ đó, chỉ không có tiếng; câu có từ đó không bị bỏ.
- Thiếu khóa `explanation`, `whyWrong`, `sinoVietnamese`, `image`, `context` thì như `null`. Thiếu `newWordIds` thì như rỗng. Thiếu khóa khác mà app cần thì câu hay từ đó hỏng.

**`choose_meaning` có ba kiểu đề**, app phân biệt bằng `promptMode`, không đoán từ các trường có mặt:

| `promptMode` | Đề | Lựa chọn | Hành vi |
| --- | --- | --- | --- |
| `hanzi` | `prompt.hanzi`, `prompt.audio` | `text` tiếng Việt | Hiện chữ và loa; tiếng chỉ phát khi chạm loa |
| `listen` | `prompt.audio`, `prompt.hanzi` | `text` tiếng Việt | Tiếng tự phát một lần lúc vào câu; `prompt.hanzi` che tới khi câu xong |
| `text` | `prompt.text` tiếng Việt | `hanzi` và `pinyin` | Không có loa tới khi câu xong; lúc đó tiếng lấy từ `words[]` theo `wordIds` |

Thiếu `promptMode` hay thiếu trường của kiểu đó thì câu là `invalid_content`. Giá trị app chưa biết thì là `unsupported_type`. `answer` có đúng một mã, là `id` của một lựa chọn; `id` các lựa chọn không trùng nhau. `wordIds` có ít nhất một từ. Mẫu, lần lượt `hanzi`, `listen`, `text`:

```json
[
  {
    "id": "e06",
    "type": "choose_meaning",
    "wordIds": ["w_dongxi"],
    "skill": "reading",
    "prompt": { "hanzi": "东西", "audio": "audio/w_dongxi.e5f6a7b8.m4a" },
    "payload": {
      "promptMode": "hanzi",
      "options": [
        { "id": "a", "text": "đồ vật" },
        { "id": "b", "text": "đông và tây", "whyWrong": "Đây là nghĩa của từng chữ. Ghép lại, 东西 là một từ khác." },
        { "id": "c", "text": "sách", "whyWrong": "Sách là 书." }
      ],
      "answer": ["a"]
    },
    "explanation": "东西 là đồ vật nói chung."
  },
  {
    "id": "e15",
    "type": "choose_meaning",
    "wordIds": ["w_laoshi"],
    "skill": "listening",
    "prompt": { "audio": "audio/w_laoshi.f6a7b8c9.m4a", "hanzi": "老师" },
    "payload": {
      "promptMode": "listen",
      "options": [
        { "id": "a", "text": "giáo viên" },
        { "id": "b", "text": "học sinh", "whyWrong": "Học sinh là 学生." },
        { "id": "c", "text": "người", "whyWrong": "Người là 人." }
      ],
      "answer": ["a"]
    },
    "explanation": "老师 là giáo viên."
  },
  {
    "id": "e16",
    "type": "choose_meaning",
    "wordIds": ["w_shu"],
    "skill": "reading",
    "prompt": { "text": "sách" },
    "payload": {
      "promptMode": "text",
      "options": [
        { "id": "a", "hanzi": "书", "pinyin": "shū" },
        { "id": "b", "hanzi": "东西", "pinyin": "dōngxi", "whyWrong": "东西 là đồ vật." },
        { "id": "c", "hanzi": "学生", "pinyin": "xuésheng", "whyWrong": "学生 là học sinh." }
      ],
      "answer": ["a"]
    },
    "explanation": "书 là sách."
  }
]
```

Để sau bản 1: `odd_one_out` (tìm âm khác thanh trong 4 ô, có ở ChineseSkill), `build_syllable` (ghép âm đầu với vần, có ở HeyChina).

## 4. Chấm phát âm

App gửi file ghi âm kèm `attemptId`, `lessonId`, `version`, `exerciseId`. Máy chủ trả:

```json
{
  "attemptId": "0f8c1c52-6f0e-4a53-9a59-2f3f2a0f7d11",
  "status": "scored",
  "score": 74,
  "passed": true,
  "remaining": 3,
  "resetAt": "2027-01-01T17:00:00Z",
  "syllables": [
    {
      "hanzi": "你",
      "score": 88,
      "initial": { "expected": "n", "heard": "n", "score": 92 },
      "final": { "expected": "i", "heard": "i", "score": 90 },
      "tone": { "expectedTone": 2, "heardTone": 2, "score": 82 },
      "pitchCurve": {
        "learner": [-1.2, -0.8, 0.3, 1.9, 3.1],
        "reference": [-1.0, -0.9, 0.5, 2.2, 3.8]
      },
      "tipCode": null
    },
    {
      "hanzi": "好",
      "score": 58,
      "initial": { "expected": "h", "heard": "h", "score": 90 },
      "final": { "expected": "ao", "heard": "ao", "score": 85 },
      "tone": { "expectedTone": 3, "heardTone": 4, "score": 30 },
      "pitchCurve": {
        "learner": [4.6, 3.2, 0.4, -2.7, -5.1],
        "reference": [-1.8, -3.9, -5.2, -4.0, -1.1]
      },
      "tipCode": "tone3_as_tone4"
    }
  ]
}
```

Khi hết lượt trong ngày:

```json
{
  "attemptId": "3c0e6a0e-5d53-4f0e-9a51-6a7f0f4b2c18",
  "status": "quota_exceeded",
  "remaining": 0,
  "resetAt": "2027-01-01T17:00:00Z"
}
```

- `status`: `scored`, `no_speech`, `too_noisy`, `wrong_text`, `quota_exceeded`. Chỉ `scored` có điểm. `wrong_text` có trừ lượt, vì dịch vụ đã chấm. Im lặng không được có điểm. Ở SuperChinese, hai lần không phát gì vẫn được 75 và 50, nhưng phòng có thể ồn nên chưa chắc là im lặng thật; Chinesia báo đọc sai khi im lặng 15 giây.
- **Lượt chấm.** Mỗi ngày miễn phí 5, trả phí 20, là tham số từ xa; backend giữ số đếm. `no_speech`, `too_noisy` và lỗi máy chủ không trừ lượt. `remaining` là số lượt còn lại sau lần này, `resetAt` là lúc có lượt lại (giờ UTC). Mọi câu trả lời đều có hai trường này. Gửi lại cùng `attemptId` không trừ thêm lượt.
- **Nhịp dùng lượt.** Bài mẫu 14 câu dùng 3 lượt chấm, nên 5 lượt miễn phí đủ khoảng một bài rưỡi mỗi ngày. Người soạn giữ tối đa 3 câu có chấm mỗi bài; số lượt miễn phí xem lại theo số liệu thật.
- **Hết lượt** thì bài vẫn học tiếp: người học nghe lại giọng mình cạnh giọng mẫu rồi tự so. App ghi `outcome` là `self_checked` (mục 5).
- `heardTone` cùng lời sửa bằng tiếng Việt là phần tạo khác biệt. ChineseSkill đã trả điểm riêng cho thanh, âm đầu, vần, nhưng không nói người học đọc thành thanh nào. HeyChina đã có biểu đồ thanh với đường mẫu và chỗ cho đường người học; khảo sát chưa chấm được lần nào nên chưa biết app đó có nói tên thanh không.
- `pitchCurve` có hai dãy cùng độ dài, `learner` và `reference`, đơn vị nửa cung so với giọng trung bình của từng người. Là `null` khi không tính được.
- `heardTone` và `heard` của âm đầu, vần là `null` khi dịch vụ không xác định được; app khi đó chỉ hiện "chưa rõ".
- `tipCode` trỏ tới lời khuyên tiếng Việt soạn sẵn, không để máy sinh tùy ý; `null` khi không có lời khuyên.
- **Cờ thanh tắt** (mặc định): app che cả `heardTone`, `pitchCurve` và mọi `tipCode` nói tên thanh nghe được, tức các mã dạng `toneX_as_toneY`. Điểm thanh (`tone.score`) cũng che. Điểm cả câu, điểm từng chữ, âm đầu, vần và các `tipCode` khác vẫn hiện. Chữ có điểm thấp mà âm đầu và vần đều tốt thì app chỉ nói "Chữ này cần đọc lại".
- File ghi âm được xóa ngay sau khi chấm, cả ở backend lẫn bên dịch vụ. Trên máy, app giữ bản ghi trong bộ nhớ đệm riêng để nghe lại và gửi lại khi máy chủ lỗi, xóa khi rời câu đó hoặc thoát bài; lần mở app sau xóa nốt file còn sót. App nói rõ cả hai điều này trước lần ghi đầu.
- Ngưỡng đạt của câu nói là tham số từ xa, tách khỏi ngưỡng 80% của bài. App theo trường `passed`, không tự so điểm. Từng chữ, âm đầu và vần cũng có `passed` riêng, mẫu trên chưa ghi, xem mục 8.2.
- Nguồn của từng trường, theo [nghiên cứu dịch vụ](pronunciation-service.md): điểm và `heardTone` từ dịch vụ chấm, backend chỉ điền `heardTone` khi độ tin đủ cao; `pitchCurve` do backend tự tính. Với SpeechSuper, `heardTone` chỉ có ở bài đọc từ đơn; bài đọc cả câu để `null`.

## 5. Gửi kết quả

Mẫu gửi và mẫu trả lời dưới đây là một cặp của cùng một lượt học. Bài là bản rút gọn của bài 3, chặng 2, có 9 câu:

| Câu | Dạng | Chuyện xảy ra |
| --- | --- | --- |
| `e01`, `e03` | `intro` | Đã xem, không gửi |
| `e06` | `choose_meaning` | Sai lần đầu, làm lại đúng: hai phần tử, tính là sai |
| `e09`, `e15`, `e16`, `e17` | `true_false`, `choose_meaning` | Đúng ngay lần đầu |
| `e12` | `write_character` | Không tải được nét chữ, bị bỏ |
| `e13` | `speak_hidden` | Chưa nói lúc bài chốt, gửi là bỏ qua |

```json
{
  "sessionId": "5b0b7c0e-31c5-4f0b-8f0e-6a2f6f1f8a20",
  "lessonId": "hsk1-u02-l03",
  "lessonVersion": 3,
  "exerciseCount": 6,
  "results": [
    {
      "attemptId": "7f7c1f3a-0b7a-4a0c-8a2e-2f1d7c9b1e44",
      "exerciseId": "e06",
      "tryNumber": 1,
      "outcome": "wrong",
      "answer": ["b"],
      "durationMs": 4200,
      "answeredAt": "2027-01-01T08:15:30Z"
    },
    {
      "attemptId": "b1d2c3e4-5f60-4a7b-8c9d-0e1f2a3b4c5d",
      "exerciseId": "e06",
      "tryNumber": 2,
      "outcome": "correct",
      "answer": ["a"],
      "durationMs": 3100,
      "answeredAt": "2027-01-01T08:15:41Z"
    },
    {
      "attemptId": "c2e3d4f5-6071-4b8c-9dae-1f203b4c5d6e",
      "exerciseId": "e09",
      "tryNumber": 1,
      "outcome": "correct",
      "answer": ["false"],
      "durationMs": 9800,
      "answeredAt": "2027-01-01T08:16:20Z"
    },
    {
      "attemptId": "d3f4e5a6-7182-4c9d-8ebf-203a4c5d6e7f",
      "exerciseId": "e15",
      "tryNumber": 1,
      "outcome": "correct",
      "answer": ["a"],
      "durationMs": 5100,
      "answeredAt": "2027-01-01T08:16:48Z"
    },
    {
      "attemptId": "e4a5f6b7-8293-4dae-9fc0-314b5d6e7f80",
      "exerciseId": "e16",
      "tryNumber": 1,
      "outcome": "correct",
      "answer": ["a"],
      "durationMs": 3900,
      "answeredAt": "2027-01-01T08:17:05Z"
    },
    {
      "attemptId": "f5b6a7c8-93a4-4ebf-a0d1-425c6e7f8091",
      "exerciseId": "e17",
      "tryNumber": 1,
      "outcome": "correct",
      "answer": ["true"],
      "durationMs": 6400,
      "answeredAt": "2027-01-01T08:17:24Z"
    },
    {
      "attemptId": "a6c7b8d9-a4b5-4fc0-b1e2-536d7f8091a2",
      "exerciseId": "e13",
      "tryNumber": 1,
      "outcome": "skipped",
      "answer": [],
      "durationMs": 0,
      "answeredAt": "2027-01-01T08:17:24Z"
    }
  ],
  "omitted": [
    { "exerciseId": "e12", "reason": "asset_unavailable" }
  ]
}
```

- **Mỗi lần trả lời là một phần tử** của `results`, có `attemptId` riêng. `tryNumber` là 1 ở lần đầu, 2 ở lần làm lại. Thẻ `intro` không gửi.
- **`exerciseCount`** là số câu khác nhau có trong `results` của cả lượt lúc bài chốt, không phải số phần tử. Mẫu trên có 7 phần tử của 6 câu.
- `outcome`: `correct`, `wrong`, `skipped`, `self_checked`. `self_checked` là câu nói người học tự so giọng vì hết lượt chấm: không có điểm nói, không tính là `skipped`. Thêm `hintUsed` (có hay không) và `selfOverride` (người học tự sửa điểm khi ôn). Câu nói bị bỏ qua là `skipped`, tính riêng với điểm bài.
- `attemptId` do app tạo. Gửi lại cùng mã thì máy chủ không ghi thêm lần nữa.
- **Câu nói có chấm** thì `attemptId` là mã của lần chấm được giữ, tức lần điểm cao nhất ([spec lesson](../features/lesson/spec.md), KB-30), và `outcome` theo `passed` của lần đó. Lần gửi kết quả đầu tiên của mã này vẫn là `recorded`, không phải `duplicate`. Câu nói `skipped` hay `self_checked` dùng mã mới. Đoạn hội thoại có nhiều lượt chấm: cách ghi chốt ở plan của lát hội thoại.
- **`omitted`** là các câu app đã bỏ, không có trong `results`. `reason`: `unsupported_type` (dạng app chưa biết), `invalid_content` (nội dung hỏng), `asset_unavailable` (không tải được file), `screen_reader` (bỏ bằng nút dành cho trình đọc màn hình), `rejected` (chỉ dùng khi gửi lại từng kết quả, xem dưới). Câu nói người học bỏ qua là `skipped` trong `results`, không nằm ở đây. Mọi câu tính điểm đều có trong `results` hoặc trong `omitted`.
- Câu có trong `exercises` mà không nằm trong phần nào của `sections`, và mã có trong `sections` mà không có câu trong `exercises`, cũng là `invalid_content`. App coi mã không có câu là câu tính điểm và gửi mã đó trong `omitted`; máy chủ không từ chối lời gọi vì mã lạ đó.
- Bài không có câu nào (`exercises` rỗng và `sections` không ghi mã câu nào) thì cả câu trả lời lấy bài không dùng được.

**Luật tính điểm.** App tính để hiện ngay, máy chủ tính lại theo cùng luật, và kết quả của máy chủ là kết quả cuối:

1. Câu tính điểm là mọi câu của bài, trừ `intro`, các dạng nói (`read_aloud`, `speak_hidden`, `dialogue`) và các câu trong `omitted`. Máy chủ chỉ bỏ thêm câu có lần trả lời đầu bị `rejected`: câu đó ra khỏi cả tử và mẫu.
2. Mỗi câu lấy lần trả lời đầu (`tryNumber` là 1). Lần làm lại không đổi điểm.
3. Câu kiểu đề bỏ trống thì app gửi `outcome` là `wrong`, `answer` rỗng.
4. Câu nói, kể cả `skipped` và `self_checked`, không tính vào điểm.
5. Điểm = số câu đúng ÷ số câu tính điểm × 100. So số thật, chưa làm tròn, với `passScore`: 79,9 là chưa đạt. Màn hình làm tròn xuống.
6. Bài vốn chỉ có thẻ và câu nói, hay mọi câu tính điểm đều bị bỏ vì `screen_reader`, thì học hết là đạt, điểm là `null`. Mọi câu tính điểm đều bị bỏ mà có câu vì lý do khác thì bài không chốt và app không gửi kết quả; riêng lý do `rejected` chỉ có sau khi bài đã chốt, theo ý "Không còn câu tính điểm nào" ở dưới.

**Câu trả lời của máy chủ** cho mẫu trên. Câu tính điểm là `e06`, `e09`, `e15`, `e16`, `e17`; đúng ngay lần đầu 4 trên 5 câu nên điểm là 80, vừa đủ đạt:

```json
{
  "sessionId": "5b0b7c0e-31c5-4f0b-8f0e-6a2f6f1f8a20",
  "attempts": [
    { "attemptId": "7f7c1f3a-0b7a-4a0c-8a2e-2f1d7c9b1e44", "status": "recorded" },
    { "attemptId": "b1d2c3e4-5f60-4a7b-8c9d-0e1f2a3b4c5d", "status": "recorded" },
    { "attemptId": "c2e3d4f5-6071-4b8c-9dae-1f203b4c5d6e", "status": "recorded" },
    { "attemptId": "d3f4e5a6-7182-4c9d-8ebf-203a4c5d6e7f", "status": "recorded" },
    { "attemptId": "e4a5f6b7-8293-4dae-9fc0-314b5d6e7f80", "status": "recorded" },
    { "attemptId": "f5b6a7c8-93a4-4ebf-a0d1-425c6e7f8091", "status": "recorded" },
    { "attemptId": "a6c7b8d9-a4b5-4fc0-b1e2-536d7f8091a2", "status": "recorded" }
  ],
  "lessonResult": {
    "score": 80.0,
    "passed": true,
    "nextLesson": {
      "lessonId": "hsk1-u02-l04",
      "title": "Người Trung Quốc",
      "access": "free",
      "lockReason": null
    },
    "streak": {
      "days": 6,
      "increased": true,
      "studiedDatesThisWeek": ["2026-12-28", "2026-12-29", "2026-12-30", "2026-12-31", "2027-01-01"]
    },
    "minutesToday": 12,
    "dailyGoalMinutes": 10,
    "dueWordCount": 12
  }
}
```

- `attempts[].status`: `recorded` (đã ghi), `duplicate` (đã có) hoặc `rejected` (từ chối hẳn, kèm `errorCode`). App xóa kết quả khỏi hàng chờ theo trạng thái này.
- **Câu bị `rejected`**, ví dụ `{ "attemptId": "...", "status": "rejected", "errorCode": "unknown_exercise" }`: máy chủ loại câu đó khỏi cả tử và mẫu, app ghi log mã lỗi và mã câu, không hiện gì cho người học. Nếu trong mẫu trên `e17` bị từ chối thì điểm là 3 trên 4 câu, tức 75, và màn kết quả theo số này. Chỉ lần làm lại bị từ chối thì điểm không đổi. Lần trả lời đầu bị từ chối thì lần làm lại của câu đó cũng bị bỏ khi tính điểm, dù lần làm lại được ghi.
- **Không còn câu tính điểm nào sau khi trừ `omitted` và câu bị từ chối, và có ít nhất một câu bị từ chối**, trong cùng một lời gọi hay khi gửi lại từng kết quả (câu bị từ chối lúc đó nằm trong `omitted` với `reason` là `rejected`): `lessonResult` có `score` là `null`, `passed` là `false`. Lượt này không đổi `state` và `bestScore` của bài (mục 8.1) và không mở bài sau; bài đã mở từ trước thì giữ nguyên. App không hiện phần trăm, nói chưa tính được điểm và mời làm lại bài. Luật 6 không áp ở đây: `score` là `null` mà `passed` là `true` chỉ có ở bài học hết là đạt.
- **`results` rỗng**, ví dụ bài chỉ có thẻ: `attempts` cũng rỗng. Trả lời thành công có đúng `sessionId` thì app xóa lượt đó khỏi hàng chờ.
- **`lessonResult`** là `null` khi máy chủ chưa nhận đủ lượt học. Đủ là khi số câu đã có lần trả lời đầu, kể cả lần bị `rejected`, bằng `exerciseCount`. Nhận đủ rồi thì mọi câu trả lời sau đều có `lessonResult`.
- **Gửi lại từng kết quả** (ADR-1001, mục 8): mỗi lời gọi luôn kèm đủ `omitted` và `exerciseCount` của cả lượt. Máy chủ gộp theo `sessionId` và chỉ tính điểm khi đủ. Kết quả nào làm cả lời gọi bị từ chối (400, 404, 422 có mã lỗi của backend) thì máy chủ không đếm được; nếu đó là lần trả lời đầu thì các lời gọi sau app đưa câu đó vào `omitted` với `reason` là `rejected` và giảm `exerciseCount` một. Không còn kết quả nào để gửi thì app gửi một lời gọi có `results` rỗng để báo số mới. Máy chủ theo `omitted` và `exerciseCount` của lời gọi mới nhất.
- **Gửi bổ sung** câu nói (mục 8.2) cũng kèm `omitted` và `exerciseCount` của lượt. Tới trước kết quả chính thì máy chủ vẫn trả trạng thái từng `attemptId`, còn `lessonResult` là `null`.
- **Gói hết hạn**: kết quả của bài HSK 2 còn trong hàng chờ vẫn được ghi, không bị từ chối vì thiếu gói. Bài sau trả về với `lockReason` là `premium`.
- `score`, `passed` là của lượt học này. Màn kết quả theo hai trường này khi có câu trả lời.
- `nextLesson` là bài đứng sau bài vừa học, `null` khi không còn bài nào. `lockReason` là `null` khi bài đó đã mở; có giá trị thì theo mục 6, và màn kết quả không có nút vào bài đó.
- `streak.increased`: lượt này có làm chuỗi ngày tăng không. Gửi lại đúng lượt đó vì mất câu trả lời thì trường này vẫn như lần đầu. App chỉ đọc nó ở lần gửi lúc bài chốt, không đọc ở lần gửi bổ sung.
- `studiedDatesThisWeek` là các ngày đã học trong tuần này, tuần bắt đầu từ thứ Hai.
- `minutesToday` đã gồm bài vừa xong.
- Trong câu trả lời này, `lessonResult`, `score`, `nextLesson` và `lockReason` luôn phải có mặt, kể cả khi là `null`. Thiếu khóa thì app coi cả câu trả lời là hỏng, không hiểu là `null`.

## 6. Các API app cần cho bản 1

| Việc | Ghi chú |
| --- | --- |
| Lấy lộ trình | Khóa, chặng, bài; mỗi bài có `state`, `access` và `lockReason` |
| Lấy bài học | App gửi các dạng bài nó hiểu, máy chủ không dựa vào đó để lọc câu; trả JSON ở mục 2 |
| Bài kiểm tra đầu vào, thi vượt | Cùng định dạng bài học, trả thêm chỗ bắt đầu |
| Gửi kết quả | Mục 5 |
| Chấm phát âm | Mục 4; backend đếm lượt mỗi ngày và giữ trần tổng chi |
| Lấy phiên ôn tập | Thẻ theo từ và kỹ năng (nghĩa, cách đọc, viết); mẫu dữ liệu ở mục 8.4 |
| Lưu từ, bỏ lưu, lấy từ đã lưu | Nút Lưu ở bảng nghĩa nhỏ trong bài |
| Báo lỗi một câu | Mã bài, phiên bản, mã câu, loại lỗi |
| Đăng nhập Google, chuyển tiến độ khách | Bản 1 chỉ có khách hoặc Google. Khách có mã riêng từ lần mở đầu |
| Xác minh giao dịch, lấy quyền sử dụng | App gửi purchase token của Google Play; bản 1 chỉ có gói tháng |
| Xóa tài khoản | Có trong app |

`access`: `free` hoặc `premium`. `lockReason`: `previous_lesson`, `score_too_low`, `premium`, để app luôn nói rõ vì sao bài bị khóa.

Giá trị lạ của `state`, `access` hay `feedback` (mục 2) làm hỏng cả câu trả lời chứa nó, nên thêm giá trị mới phải đi cùng bản app mới. `lockReason` lạ thì bài vẫn khóa, và phần còn lại của câu trả lời vẫn dùng được.

## 7. Câu hỏi cho dev backend

1. Duyệt hướng ở [pronunciation-service.md](pronunciation-service.md): thử SpeechSuper, đối chiếu TonePerfect, tự tính đường cao độ?
2. Khách chưa đăng nhập có được lưu tiến độ trên máy chủ không? Đề xuất: có.
3. Dùng nguồn từ vựng và ngữ pháp HSK 3.0 nào? Đề xuất: tài liệu gốc trên chinesetest.cn.
4. Ai duyệt nội dung, Hán Việt và lời khuyên phát âm? Hiện chưa có người, là rủi ro lớn nhất của dự án. AI soạn nháp, người duyệt từng mục, không ghép âm Hán Việt bằng máy theo từng chữ. Mốc đầu là một chặng HSK 1 (5 bài).
5. Có nhận phần thêm ở mục 8 không? Đã trả lời ngày 2027-01-01: có, AI chọn theo ADR-1008. Câu trả lời đầy đủ ghi ở câu hỏi 1 của [spec path](../features/path/spec.md) và [spec lesson](../features/lesson/spec.md).

## 8. Đề xuất thêm cho lộ trình, bài học và thi vượt

**Nhận vào hợp đồng ngày 2027-01-01, do AI chọn** theo lời dev giao AI tự quyết ([ADR-1008](../adr/1008-ai-tu-duyet-o-app-nay.md)); dev chưa xem riêng từng trường. AI chọn nhận vì thiết kế và hai spec cần các thông tin này mà mục 2 tới 6 chưa có. App làm trước với dữ liệu giả có đủ các trường. Backend do dev làm sau; làm khác thì sửa hợp đồng này, rồi sửa app theo. Tên trường có thể đổi lúc đó.

### 8.1. Lộ trình

Gộp trong một lần lấy lộ trình, để trang chỉ có một trạng thái tải.

| Trường | Nằm ở | Ý nghĩa |
| --- | --- | --- |
| `streakDays` | Lộ trình | Chuỗi ngày hiện tại |
| `minutesToday`, `dailyGoalMinutes` | Lộ trình | Số phút đã học hôm nay và mục tiêu ngày. Chỉ tính bài đã gửi kết quả; bài bỏ dở chưa tính |
| `dueWordCount` | Lộ trình | Số từ đến hạn ôn |
| `lastStudiedCourseId` | Lộ trình | Khóa vừa học gần nhất; người mới thì là khóa của bài được xếp ở phần mở đầu |
| `currentUnitId`, `currentLessonId` | Từng khóa | Chặng đang học và bài cần học tiếp của khóa đó. `currentUnitId` là `null` khi khóa đã xong hết. `currentLessonId` là `null` khi khóa không còn bài học được: đã xong hết, hay cần gói mà người học không có gói (kể cả gói hết hạn). App lấy bài nổi bật từ khóa ở `lastStudiedCourseId`, khóa đó `null` thì từ khóa kia |
| `state` | Từng bài | `locked`, `available` (mở, chưa học), `failed` (đã học, chưa đạt), `passed`, `skipped` (chặng đã vượt, bài chưa học; vẫn mở) |
| `state` | Từng chặng | `locked`, `current`, `completed`, `skipped` (đã vượt bằng thi, hay đứng trước chặng được xếp ở phần mở đầu). Ví dụ người được xếp vào chặng 3 thì chặng 1 và 2 là `skipped` |
| `bestScore`, `passScore` | Từng bài | Điểm cao nhất, số thật không làm tròn, và ngưỡng đạt; `bestScore` là `null` khi chưa học hay bài không có câu tính điểm |
| `estimatedMinutes` | Từng bài | Số phút ước chừng của cả bài. App tính số phút còn lại từ chỗ dở trên máy |
| `mainHanzi`, `mainPinyin`, `mainTones` | Từng bài | Chữ chính, pinyin và thanh hiện trên lộ trình. `mainTones` là danh sách số nguyên 1 tới 5, mỗi âm tiết của `mainHanzi` một số, theo thứ tự; là thanh gốc, chưa tính biến điệu, 5 là thanh nhẹ. Backend phải gửi. Nếu vẫn thiếu, `null`, rỗng hay có phần tử ngoài 1 tới 5 thì app không vẽ đường thanh; bài và lộ trình vẫn dùng được |

Mẫu lộ trình. `courseId`, `unitId`, `lessonId`, `title`, `hskLevel` là tên đề xuất như các trường khác. Trường có thể `null` thì vẫn phải có mặt.

```json
{
  "streakDays": 5,
  "minutesToday": 6,
  "dailyGoalMinutes": 10,
  "dueWordCount": 12,
  "lastStudiedCourseId": "hsk1",
  "courses": [
    {
      "courseId": "hsk1",
      "title": "HSK 1 (HSK 3.0)",
      "hskLevel": 1,
      "currentUnitId": "hsk1-u02",
      "currentLessonId": "hsk1-u02-l03",
      "units": [
        {
          "unitId": "hsk1-u02",
          "title": "Đồ vật quanh ta",
          "state": "current",
          "lessons": [
            {
              "lessonId": "hsk1-u02-l02",
              "title": "Đây là ai",
              "state": "passed",
              "access": "free",
              "lockReason": null,
              "bestScore": 83.3,
              "passScore": 80,
              "estimatedMinutes": 6,
              "mainHanzi": "谁",
              "mainPinyin": "shéi",
              "mainTones": [2]
            },
            {
              "lessonId": "hsk1-u02-l03",
              "title": "Đây là cái gì",
              "state": "available",
              "access": "free",
              "lockReason": null,
              "bestScore": null,
              "passScore": 80,
              "estimatedMinutes": 7,
              "mainHanzi": "什么",
              "mainPinyin": "shénme",
              "mainTones": [2, 5]
            },
            {
              "lessonId": "hsk1-u02-l04",
              "title": "Người Trung Quốc",
              "state": "locked",
              "access": "free",
              "lockReason": "previous_lesson",
              "bestScore": null,
              "passScore": 80,
              "estimatedMinutes": 7,
              "mainHanzi": "中国人",
              "mainPinyin": "Zhōngguórén",
              "mainTones": [1, 2, 2]
            }
          ]
        }
      ]
    }
  ]
}
```

### 8.2. Bài học và chấm phát âm

| Phần thêm | Ý nghĩa |
| --- | --- |
| `speechQuota` ở bài học: `remaining`, `limit`, `premiumLimit`, `resetAt` | Lượt chấm còn lại ngay khi mở bài, số lượt mỗi ngày của người này và của gói trả phí, giờ có lượt mới |
| `passed` ở từng phần tử của `syllables`, ở `initial` và `final` | Đạt hay chưa của từng chữ, âm đầu, vần. App không tự so điểm (ADR-1002) |
| Lấy bài theo `version` cụ thể | Học tiếp bài đang dở bằng bản cũ. Không còn bản đó thì trả mã lỗi riêng, app báo bài đã cập nhật |
| Hoàn lượt khi người học rời câu | App gọi hủy theo `attemptId`; máy chủ không trừ, hay hoàn lại lượt, dù hãng đã chấm. App xác nhận đã nhận kết quả; 10 phút không có xác nhận thì máy chủ cũng hoàn. Backend chịu chi phí của các lần này, tính vào trần tổng chi |
| Gửi bổ sung cho bài đã chốt | Lúc chốt, app gửi luôn các câu nói chưa làm là `skipped`. Câu nào làm sau đó thì gửi bổ sung: cùng `sessionId`, mỗi kết quả một `attemptId` khác. Mỗi câu nói, máy chủ giữ kết quả có `answeredAt` mới hơn, trừ một điều: `skipped` không bao giờ đè kết quả thật. Vì vậy kết quả bổ sung tới trước kết quả chính vẫn đúng; lúc đó `lessonResult` là `null` (mục 5). Điểm bài không đổi |
| So đáp án `type_pinyin` | App bỏ dấu cách, đổi về chữ thường. Âm tiết gõ không dấu thì nhận, gõ có dấu thì phải đúng thanh. `answers` chỉ cần bản đủ dấu |

### 8.3. Thi vượt chặng

| Phần thêm | Ý nghĩa |
| --- | --- |
| `maxWrong`, `questionCount`, `estimatedMinutes` | Số câu được sai, số câu đề phải có, thời gian ước chừng. App so `questionCount` với số câu dùng được trước khi cho thi |
| `sourceLessonId` ở từng câu | Câu thuộc bài nào, để gợi ý bài nên học lại |
| Đổi bộ câu mỗi lần thi | Mỗi lần lấy đề, máy chủ chọn bộ câu khác từ kho câu của chặng, để thi lại không thành học thuộc đáp án. Kho câu cần nhiều hơn số câu của một đề |
| `attemptSetId` | Mã của bộ câu, gửi lại cùng kết quả, để máy chủ biết người học đã thi bộ nào |
| Lấy lại đề theo `attemptSetId` | Để thi tiếp khi hệ thống đóng app: trả đúng bộ câu cũ, không đổi bộ. App cho thi tiếp trong 30 phút từ câu trả lời cuối; máy chủ không biết giờ đó nên giữ bộ câu ít nhất 24 giờ từ lúc lấy đề. Không còn bộ đó thì trả mã lỗi riêng, app coi lần thi như đã mất |
| Gửi kết quả bài thi, cả lần vượt lẫn lần chưa vượt | Dạng ở mục 5, thay `lessonId`, `lessonVersion` bằng `unitId`, `attemptSetId`. Chỉ gồm câu đã trả lời: bài thi dừng khi sai quá `maxWrong`, nên lần chưa vượt có ít câu hơn `questionCount`. Trạng thái từng `attemptId` và cách gửi lại như mục 5 |
| Máy chủ xử lý lần chưa vượt | Đưa câu có `outcome` là `wrong` vào ôn tập và sổ lỗi sai như câu sai trong bài. Không đổi `state`, `bestScore` của bài hay `state` của chặng. Kết quả tới muộn, sau khi chặng đã vượt, thì vẫn ghi câu sai và không làm mất trạng thái đã vượt |

### 8.4. Mở đầu, ôn tập, sổ lỗi sai, từ đã lưu

Mẫu dữ liệu của hai phần này nằm trong spec, là bản gốc; không chép lại ở đây để khỏi lệch:

- Mở đầu và bài kiểm tra đầu vào, năm lời gọi: [spec `onboarding`](../features/onboarding/spec.md), mục 6.
- Ôn tập, sổ lỗi sai, từ đã lưu, tám lời gọi: [spec `review`](../features/review/spec.md), mục 6.

Hai phần đó kéo theo các thay đổi ở hợp đồng bài học và lộ trình, làm cùng ticket đầu tiên cần tới:

- Lời gọi lấy lộ trình và gửi kết quả bài gửi thêm `skills`: các kỹ năng ôn mà bản app này hỏi được. Máy chủ chỉ đếm từ đến hạn theo các kỹ năng đó, để lộ trình và tab Ôn tập cùng một số.
- Nội dung bài trả thêm `savedWordIds`, để bảng nghĩa biết từ nào đã lưu từ trước.
- Kết quả bài trả thêm `passScore`, ngưỡng mà máy chủ đã dùng để xét đạt.
- Câu nói đã bỏ qua mà gửi bổ sung sau thì cũng rời sổ lỗi sai.
- Câu trả lời đăng nhập Google thêm `onboardingCompleted`.
