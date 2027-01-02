---
ticket: T-004
title: Module core:api-fake, máy chủ giả và JSON mẫu
status: approved
version: 1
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

# PLAN T-004: `:CORE:API-FAKE`: MÁY CHỦ GIẢ VÀ JSON MẪU

## 1. Tóm tắt

Viết một máy chủ giả trong bộ nhớ: đọc ba file JSON mẫu (một lộ trình, hai bài) bằng `ContractReader` của T-003, nhận kết quả, chấm lại điểm theo mục 5 của hợp đồng và mở bài sau. Hai repository giả dùng chung một `FakeServer`, staging nối chúng bằng Hilt. Test đặt được độ trễ, lỗi mạng, lỗi máy chủ và câu bị từ chối. Mọi luật có unit test; nội dung tiếng Trung có test kiểm số thanh khớp dấu của pinyin.

Plan viết theo nhánh chính sau khi T-003 merge.

## 2. Hiểu yêu cầu

Ticket chưa trọn kịch bản nào (`scenarios: []`). Nó chuẩn bị dữ liệu cho `lesson` KB-36, KB-37. Tiêu chí lấy từ phạm vi và Định nghĩa hoàn thành của ticket:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| TC-1 | JSON mẫu đọc được bằng phần đọc của T-003, chỉ câu dạng lạ bị bỏ | Một chặng, hai bài, mỗi bài đúng 5 câu tính điểm đọc được. Câu lạ là câu thứ sáu của bài 2, dạng `odd_one_out` mà hợp đồng để sau bản 1 |
| TC-2 | Đủ các dạng của lát 1, thẻ từ có hình và không có hình | Thẻ từ, thẻ câu, chọn nghĩa đủ ba kiểu đề, đúng sai có và không có đoạn hội thoại. Từ có hình chỉ lấy trong các từ đã có `picture_*.svg` |
| TC-3 | Mọi đường dẫn qua được `AssetPath`, theo thư mục phiên bản | `audio/v1/....m4a`, `images/v1/....webp` |
| TC-4 | Chấm lại điểm, mở bài sau khi đạt, trạng thái từng câu, gửi trùng | Theo luật ở mục 5 của hợp đồng. Máy chủ giả tính điểm từ `outcome`, không so lại `answer` với đáp án (hợp đồng, mục 1, ý 5) |
| TC-5 | Câu bị từ chối: một câu, mọi câu, một phần `omitted` và phần còn lại bị từ chối | Câu bị từ chối ra khỏi cả tử và mẫu; không còn câu nào thì `score` là `null`, `passed` là `false`, bài không đổi |
| TC-6 | `lessonResult` là `null` khi chưa nhận đủ, gửi lại đủ thì có | So số câu đã có lần trả lời đầu với `exerciseCount` |
| TC-7 | Độ trễ và lỗi đặt được trong test; lỗi mạng báo `NetworkFailureReporter`, lỗi máy chủ thì không | `FakeConditions`, đặt riêng cho từng loại lời gọi. Lỗi đặt được ở hai chỗ: trước khi máy chủ xử lý, hay sau khi máy chủ đã ghi mà câu trả lời bị mất. Đặt được cả lần gửi đủ mà `lessonResult` là `null` |
| TC-8 | Staging chạy bằng bản giả; production không chứa JSON mẫu hay lớp giả | Hilt module ở `app/src/staging`; `ProductionModulesTest` có sẵn canh production |

Nội dung mẫu theo bảng từ ở `docs/research/design-screens.md`, chỉ thêm 他 và 吗 vốn đã nằm trong các câu mẫu của tài liệu đó. Không ảnh thiết kế nào thuộc ticket này.

Thiết kế tham chiếu: không có thiết kế riêng. Không ảnh chuẩn nào đổi.

ADR liên quan: ADR-1001 (mục 2, 7, 8), ADR-0001, ADR-0015, ADR-0024, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Code Kotlin nằm ở gói `com.vglstudio.tuthanh.core.api.fake`. Không đổi `core/api-fake/build.gradle.kts`: T-001 đã khai đủ phụ thuộc. Các lớp của module không mang chú thích Hilt: test dựng thẳng bằng hàm tạo, chỉ module ở `app/src/staging` biết Hilt.

**Bước 1 (commit test).** Ba file test ở mục 4, cùng phần khung để test biên dịch được: `FakeConditions.kt` và `FakeRepositories.kt` như bước 3, và `FakeServer.kt` có đúng hàm tạo của bước 4 nhưng ba hàm `loadPath`, `loadLesson`, `submit` đều trả `ApiResult.Failure(ApiError.InvalidResponse)`. Chưa có JSON, chưa sửa `StagingApiModule`; test của module đó (`StagingApiModuleTest`) vào commit code ở bước 5, vì nó gọi hàm chưa có nên làm hỏng biên dịch của mọi test trong `:app`.

**Bước 2. JSON mẫu.** Ba file là tài nguyên Java của module, không phải `assets/` của Android: đọc được mà không cần `Context`, nên unit test của mọi module dùng được máy chủ giả mà không cần Robolectric. Mỗi bài một file, tên file là mã bài.

`core/api-fake/src/main/resources/fake-api/path.json`:

```json
{
  "streakDays": 5,
  "minutesToday": 0,
  "dailyGoalMinutes": 10,
  "dueWordCount": 12,
  "lastStudiedCourseId": "hsk1",
  "courses": [
    {
      "courseId": "hsk1",
      "title": "HSK 1 (HSK 3.0)",
      "hskLevel": 1,
      "currentUnitId": "hsk1-u01",
      "currentLessonId": "hsk1-u01-l01",
      "units": [
        {
          "unitId": "hsk1-u01",
          "title": "Hỏi và trả lời",
          "state": "current",
          "lessons": [
            {
              "lessonId": "hsk1-u01-l01",
              "title": "Đây là cái gì?",
              "state": "available",
              "access": "free",
              "lockReason": null,
              "bestScore": null,
              "passScore": 80,
              "estimatedMinutes": 4,
              "mainHanzi": "东西",
              "mainPinyin": "dōngxi",
              "mainTones": [1, 5]
            },
            {
              "lessonId": "hsk1-u01-l02",
              "title": "Bạn là giáo viên à?",
              "state": "locked",
              "access": "free",
              "lockReason": "previous_lesson",
              "bestScore": null,
              "passScore": 80,
              "estimatedMinutes": 4,
              "mainHanzi": "老师",
              "mainPinyin": "lǎoshī",
              "mainTones": [3, 1]
            }
          ]
        }
      ]
    }
  ]
}
```

`core/api-fake/src/main/resources/fake-api/hsk1-u01-l01.json`:

```json
{
  "schemaVersion": 1,
  "lessonId": "hsk1-u01-l01",
  "version": 1,
  "title": "Đây là cái gì?",
  "hskLevel": 1,
  "passScore": 80,
  "speechQuota": { "remaining": 5, "limit": 5, "premiumLimit": 20, "resetAt": "2027-01-02T17:00:00Z" },
  "newWordIds": ["w_dongxi", "w_shu", "w_shenme"],
  "words": [
    {
      "id": "w_dongxi",
      "hanzi": "东西",
      "syllables": [
        { "hanzi": "东", "pinyin": "dōng", "initial": "d", "final": "ong", "tone": 1 },
        { "hanzi": "西", "pinyin": "xi", "initial": "x", "final": "i", "tone": 5 }
      ],
      "meaning": "đồ vật",
      "sinoVietnamese": { "reading": "đông tây", "note": null, "sameMeaning": false },
      "audio": "audio/v1/w_dongxi.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_shu",
      "hanzi": "书",
      "syllables": [
        { "hanzi": "书", "pinyin": "shū", "initial": "sh", "final": "u", "tone": 1 }
      ],
      "meaning": "sách",
      "sinoVietnamese": { "reading": "thư", "note": "Như trong “thư viện”.", "sameMeaning": true },
      "audio": "audio/v1/w_shu.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_shenme",
      "hanzi": "什么",
      "syllables": [
        { "hanzi": "什", "pinyin": "shén", "initial": "sh", "final": "en", "tone": 2 },
        { "hanzi": "么", "pinyin": "me", "initial": "m", "final": "e", "tone": 5 }
      ],
      "meaning": "cái gì",
      "sinoVietnamese": null,
      "audio": "audio/v1/w_shenme.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_zhe",
      "hanzi": "这",
      "syllables": [
        { "hanzi": "这", "pinyin": "zhè", "initial": "zh", "final": "e", "tone": 4 }
      ],
      "meaning": "này, đây",
      "sinoVietnamese": null,
      "audio": "audio/v1/w_zhe.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_shi",
      "hanzi": "是",
      "syllables": [
        { "hanzi": "是", "pinyin": "shì", "initial": "sh", "final": "i", "tone": 4 }
      ],
      "meaning": "là",
      "sinoVietnamese": null,
      "audio": "audio/v1/w_shi.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_ren",
      "hanzi": "人",
      "syllables": [
        { "hanzi": "人", "pinyin": "rén", "initial": "r", "final": "en", "tone": 2 }
      ],
      "meaning": "người",
      "sinoVietnamese": { "reading": "nhân", "note": "Như trong “nhân loại”.", "sameMeaning": true },
      "audio": "audio/v1/w_ren.m4a",
      "hskLevel": 1
    }
  ],
  "sections": [
    {
      "id": "learn",
      "feedback": "immediate",
      "exerciseIds": ["e01", "e02", "e03", "e04", "e05", "e06", "e07", "e08", "e09"]
    }
  ],
  "exercises": [
    {
      "id": "e01",
      "type": "intro",
      "wordIds": ["w_dongxi"],
      "payload": {
        "blocks": [
          { "kind": "word", "wordId": "w_dongxi", "image": "images/v1/w_dongxi.webp" }
        ]
      },
      "explanation": "Khi 西 đọc nhẹ (dōngxi), từ này chỉ đồ vật."
    },
    {
      "id": "e02",
      "type": "choose_meaning",
      "wordIds": ["w_dongxi"],
      "skill": "reading",
      "prompt": { "hanzi": "东西", "audio": "audio/v1/w_dongxi.m4a" },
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
      "id": "e03",
      "type": "intro",
      "wordIds": ["w_shu"],
      "payload": {
        "blocks": [
          { "kind": "word", "wordId": "w_shu", "image": "images/v1/w_shu.webp" }
        ]
      }
    },
    {
      "id": "e04",
      "type": "choose_meaning",
      "wordIds": ["w_shu"],
      "skill": "reading",
      "prompt": { "text": "sách" },
      "payload": {
        "promptMode": "text",
        "options": [
          { "id": "a", "hanzi": "人", "pinyin": "rén", "whyWrong": "人 là người." },
          { "id": "b", "hanzi": "书", "pinyin": "shū" },
          { "id": "c", "hanzi": "东西", "pinyin": "dōngxi", "whyWrong": "东西 là đồ vật nói chung." }
        ],
        "answer": ["b"]
      },
      "explanation": "书 là sách."
    },
    {
      "id": "e05",
      "type": "intro",
      "wordIds": ["w_shenme"],
      "payload": {
        "blocks": [
          { "kind": "word", "wordId": "w_shenme", "image": null }
        ]
      }
    },
    {
      "id": "e06",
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
            "audio": "audio/v1/s_zheshishenme.m4a"
          }
        ]
      }
    },
    {
      "id": "e07",
      "type": "true_false",
      "wordIds": ["w_shu"],
      "skill": "reading",
      "payload": {
        "context": {
          "audio": "audio/v1/d_zheshishenme.m4a",
          "lines": [
            {
              "speaker": "A",
              "tokens": [
                { "text": "这", "wordId": "w_zhe" },
                { "text": "是", "wordId": "w_shi" },
                { "text": "什么", "wordId": "w_shenme" },
                { "text": "？" }
              ],
              "meaning": "Đây là cái gì?"
            },
            {
              "speaker": "B",
              "tokens": [
                { "text": "这", "wordId": "w_zhe" },
                { "text": "是", "wordId": "w_shi" },
                { "text": "书", "wordId": "w_shu" },
                { "text": "。" }
              ],
              "meaning": "Đây là sách."
            }
          ]
        },
        "statement": { "text": "Vật mà A hỏi là sách." },
        "answer": true
      },
      "explanation": "B trả lời 这是书, tức “Đây là sách”."
    },
    {
      "id": "e08",
      "type": "choose_meaning",
      "wordIds": ["w_shenme"],
      "skill": "listening",
      "prompt": { "audio": "audio/v1/w_shenme.m4a", "hanzi": "什么" },
      "payload": {
        "promptMode": "listen",
        "options": [
          { "id": "a", "text": "này, đây", "whyWrong": "Này, đây là 这." },
          { "id": "b", "text": "người", "whyWrong": "Người là 人." },
          { "id": "c", "text": "cái gì" }
        ],
        "answer": ["c"]
      },
      "explanation": "什么 là cái gì, dùng để hỏi."
    },
    {
      "id": "e09",
      "type": "true_false",
      "wordIds": ["w_shenme"],
      "skill": "reading",
      "payload": {
        "context": null,
        "statement": { "text": "Từ hỏi “cái gì” trong tiếng Trung luôn đứng đầu câu." },
        "answer": false
      },
      "explanation": "Câu hỏi giữ nguyên trật tự: thay 书 trong 这是书 bằng 什么 thì thành 这是什么？"
    }
  ]
}
```

`core/api-fake/src/main/resources/fake-api/hsk1-u01-l02.json`:

```json
{
  "schemaVersion": 1,
  "lessonId": "hsk1-u01-l02",
  "version": 1,
  "title": "Bạn là giáo viên à?",
  "hskLevel": 1,
  "passScore": 80,
  "speechQuota": { "remaining": 5, "limit": 5, "premiumLimit": 20, "resetAt": "2027-01-02T17:00:00Z" },
  "newWordIds": ["w_laoshi", "w_xuesheng"],
  "words": [
    {
      "id": "w_laoshi",
      "hanzi": "老师",
      "syllables": [
        { "hanzi": "老", "pinyin": "lǎo", "initial": "l", "final": "ao", "tone": 3 },
        { "hanzi": "师", "pinyin": "shī", "initial": "sh", "final": "i", "tone": 1 }
      ],
      "meaning": "giáo viên",
      "sinoVietnamese": {
        "reading": "lão sư",
        "note": "“Lão” ở đây không có nghĩa là già.",
        "sameMeaning": false
      },
      "audio": "audio/v1/w_laoshi.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_xuesheng",
      "hanzi": "学生",
      "syllables": [
        { "hanzi": "学", "pinyin": "xué", "initial": "x", "final": "üe", "tone": 2 },
        { "hanzi": "生", "pinyin": "sheng", "initial": "sh", "final": "eng", "tone": 5 }
      ],
      "meaning": "học sinh, sinh viên",
      "sinoVietnamese": { "reading": "học sinh", "note": null, "sameMeaning": true },
      "audio": "audio/v1/w_xuesheng.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_ni",
      "hanzi": "你",
      "syllables": [
        { "hanzi": "你", "pinyin": "nǐ", "initial": "n", "final": "i", "tone": 3 }
      ],
      "meaning": "bạn",
      "sinoVietnamese": null,
      "audio": "audio/v1/w_ni.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_wo",
      "hanzi": "我",
      "syllables": [
        { "hanzi": "我", "pinyin": "wǒ", "initial": null, "final": "uo", "tone": 3 }
      ],
      "meaning": "tôi",
      "sinoVietnamese": null,
      "audio": "audio/v1/w_wo.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_ta",
      "hanzi": "他",
      "syllables": [
        { "hanzi": "他", "pinyin": "tā", "initial": "t", "final": "a", "tone": 1 }
      ],
      "meaning": "anh ấy",
      "sinoVietnamese": null,
      "audio": "audio/v1/w_ta.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_shi",
      "hanzi": "是",
      "syllables": [
        { "hanzi": "是", "pinyin": "shì", "initial": "sh", "final": "i", "tone": 4 }
      ],
      "meaning": "là",
      "sinoVietnamese": null,
      "audio": "audio/v1/w_shi.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_ma",
      "hanzi": "吗",
      "syllables": [
        { "hanzi": "吗", "pinyin": "ma", "initial": "m", "final": "a", "tone": 5 }
      ],
      "meaning": "à, không (đứng cuối câu hỏi)",
      "sinoVietnamese": null,
      "audio": "audio/v1/w_ma.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_ren",
      "hanzi": "人",
      "syllables": [
        { "hanzi": "人", "pinyin": "rén", "initial": "r", "final": "en", "tone": 2 }
      ],
      "meaning": "người",
      "sinoVietnamese": { "reading": "nhân", "note": "Như trong “nhân loại”.", "sameMeaning": true },
      "audio": "audio/v1/w_ren.m4a",
      "hskLevel": 1
    }
  ],
  "sections": [
    {
      "id": "learn",
      "feedback": "immediate",
      "exerciseIds": ["e01", "e02", "e03", "e04", "e05", "e06", "e07", "e08", "e09"]
    }
  ],
  "exercises": [
    {
      "id": "e01",
      "type": "intro",
      "wordIds": ["w_laoshi"],
      "payload": {
        "blocks": [
          { "kind": "word", "wordId": "w_laoshi", "image": "images/v1/w_laoshi.webp" }
        ]
      }
    },
    {
      "id": "e02",
      "type": "choose_meaning",
      "wordIds": ["w_laoshi"],
      "skill": "listening",
      "prompt": { "audio": "audio/v1/w_laoshi.m4a", "hanzi": "老师" },
      "payload": {
        "promptMode": "listen",
        "options": [
          { "id": "a", "text": "học sinh", "whyWrong": "Học sinh là 学生." },
          { "id": "b", "text": "giáo viên" },
          { "id": "c", "text": "người", "whyWrong": "Người là 人." }
        ],
        "answer": ["b"]
      },
      "explanation": "老师 là giáo viên."
    },
    {
      "id": "e03",
      "type": "intro",
      "wordIds": ["w_xuesheng"],
      "payload": {
        "blocks": [
          { "kind": "word", "wordId": "w_xuesheng", "image": "images/v1/w_xuesheng.webp" }
        ]
      }
    },
    {
      "id": "e04",
      "type": "choose_meaning",
      "wordIds": ["w_xuesheng"],
      "skill": "reading",
      "prompt": { "hanzi": "学生", "audio": "audio/v1/w_xuesheng.m4a" },
      "payload": {
        "promptMode": "hanzi",
        "options": [
          { "id": "a", "text": "giáo viên", "whyWrong": "Giáo viên là 老师." },
          { "id": "b", "text": "bạn", "whyWrong": "Bạn là 你." },
          { "id": "c", "text": "học sinh, sinh viên" }
        ],
        "answer": ["c"]
      },
      "explanation": "学生 dùng cho cả học sinh và sinh viên."
    },
    {
      "id": "e05",
      "type": "intro",
      "wordIds": ["w_ni", "w_shi", "w_laoshi", "w_ma"],
      "payload": {
        "blocks": [
          {
            "kind": "sentence",
            "tokens": [
              { "text": "你", "wordId": "w_ni" },
              { "text": "是", "wordId": "w_shi" },
              { "text": "老师", "wordId": "w_laoshi" },
              { "text": "吗", "wordId": "w_ma" },
              { "text": "？" }
            ],
            "meaning": "Bạn là giáo viên à?",
            "audio": "audio/v1/s_nishilaoshima.m4a"
          }
        ]
      },
      "explanation": "Thêm 吗 vào cuối câu kể thì thành câu hỏi có hay không."
    },
    {
      "id": "e06",
      "type": "true_false",
      "wordIds": ["w_laoshi", "w_xuesheng"],
      "skill": "reading",
      "payload": {
        "context": {
          "audio": "audio/v1/d_nishilaoshima.m4a",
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
    },
    {
      "id": "e07",
      "type": "odd_one_out",
      "wordIds": ["w_wo"],
      "skill": "reading",
      "prompt": { "text": "Chữ nào khác thanh với ba chữ còn lại?" },
      "payload": {
        "options": [
          { "id": "a", "hanzi": "人", "pinyin": "rén" },
          { "id": "b", "hanzi": "学", "pinyin": "xué" },
          { "id": "c", "hanzi": "我", "pinyin": "wǒ" },
          { "id": "d", "hanzi": "国", "pinyin": "guó" }
        ],
        "answer": ["c"]
      },
      "explanation": "我 là thanh 3, ba chữ còn lại là thanh 2."
    },
    {
      "id": "e08",
      "type": "choose_meaning",
      "wordIds": ["w_wo"],
      "skill": "reading",
      "prompt": { "text": "tôi" },
      "payload": {
        "promptMode": "text",
        "options": [
          { "id": "a", "hanzi": "我", "pinyin": "wǒ" },
          { "id": "b", "hanzi": "你", "pinyin": "nǐ", "whyWrong": "你 là bạn." },
          { "id": "c", "hanzi": "他", "pinyin": "tā", "whyWrong": "他 là anh ấy." }
        ],
        "answer": ["a"]
      },
      "explanation": "我 là tôi."
    },
    {
      "id": "e09",
      "type": "true_false",
      "wordIds": ["w_laoshi", "w_xuesheng"],
      "skill": "reading",
      "payload": {
        "context": {
          "audio": "audio/v1/s_tashilaoshi.m4a",
          "lines": [
            {
              "speaker": null,
              "tokens": [
                { "text": "他", "wordId": "w_ta" },
                { "text": "是", "wordId": "w_shi" },
                { "text": "老师", "wordId": "w_laoshi" },
                { "text": "。" }
              ],
              "meaning": "Anh ấy là giáo viên."
            }
          ]
        },
        "statement": {
          "tokens": [
            { "text": "他", "wordId": "w_ta" },
            { "text": "是", "wordId": "w_shi" },
            { "text": "学生", "wordId": "w_xuesheng" },
            { "text": "。" }
          ]
        },
        "answer": false
      },
      "explanation": "他是老师 nghĩa là “Anh ấy là giáo viên”."
    }
  ]
}
```

Ghi chú về nội dung:

- `tone` là thanh gốc của chữ trong từ đó, không tính biến điệu. 西 trong 东西 (đồ vật), 生 trong 学生, 么 trong 什么 và 吗 là thanh nhẹ, nên pinyin không có dấu và `tone` là 5.
- Mỗi bài có đúng 5 câu tính điểm đọc được, nên đúng 4 câu là vừa đủ 80%.
- Lúc mở app, chuỗi là 5 ngày và hôm nay chưa học. `minutesToday` là 0 vì hợp đồng (mục 8.1) chỉ tính bài đã gửi, mà gửi bài hôm nay thì chuỗi đã tăng. Ảnh thiết kế ghi 6/10 phút; T-019 chụp ảnh đó bằng dữ liệu riêng của nó.

**Bước 3. Điều kiện giả lập và hai repository.**

`core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeConditions.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.AttemptResult
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration

/** The calls of the fake server, each can fail on its own. */
enum class FakeCall { LOAD_PATH, LOAD_LESSON, SUBMIT }

sealed interface FakeFailure {
    /** No connection or a timeout: also told to `NetworkFailureReporter` (ADR-1001, section 7). */
    data object Network : FakeFailure

    /** The server answered with an error. Never told to `NetworkFailureReporter`. */
    data class Server(val code: String? = null) : FakeFailure
}

/** How the fake server behaves. A test may change it at any time, from any thread. */
class FakeConditions(delay: Duration = Duration.ZERO) {
    /** Time before every answer, failures too. */
    @Volatile
    var delay: Duration = delay

    private val failures = ConcurrentHashMap<FakeCall, PlannedFailure>()
    private val refusals = ConcurrentHashMap<Pair<String, Int>, String>()
    private val withholdsResult = AtomicBoolean()

    /**
     * Every [call] fails until [recover]. By default the server does nothing for a failed call. With [afterWork] it does
     * the work and only its answer is lost: results sent again with the same ids are then duplicates.
     */
    fun fail(call: FakeCall, failure: FakeFailure, afterWork: Boolean = false) {
        failures[call] = PlannedFailure(failure, afterWork)
    }

    fun recover(call: FakeCall) {
        failures.remove(call)
    }

    /** From now on, new answers to [exerciseId] are refused for good; by default only the first try. */
    fun reject(exerciseId: String, tryNumber: Int = 1, errorCode: String = UNKNOWN_EXERCISE) {
        refusals[exerciseId to tryNumber] = errorCode
    }

    /**
     * The next submission the server handles is recorded but gets no `lessonResult`, as if the server had not received
     * the whole session yet. The one after it gets the result. For a session without a result so far: the contract never
     * takes a result back.
     */
    fun withholdNextResult() {
        withholdsResult.set(true)
    }

    internal fun failureOf(call: FakeCall): PlannedFailure? = failures[call]

    internal fun refusalOf(result: AttemptResult): String? = refusals[result.exerciseId to result.tryNumber]

    /** True once for each [withholdNextResult]. */
    internal fun takeWithheldResult(): Boolean = withholdsResult.getAndSet(false)
}

internal data class PlannedFailure(val failure: FakeFailure, val afterWork: Boolean)

/** Error code of the contract, section 5. */
internal const val UNKNOWN_EXERCISE = "unknown_exercise"
```

`core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeRepositories.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.api.SubmissionReceipt

/** Give it the same [FakeServer] as [FakeLessonRepository], so that a passed lesson opens the next one here. */
class FakePathRepository(private val server: FakeServer) : PathRepository {
    override suspend fun loadPath(): ApiResult<LearningPath> = server.loadPath()
}

class FakeLessonRepository(private val server: FakeServer) : LessonRepository {
    override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        server.loadLesson(lessonId, supportedTypes)

    override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> = server.submit(submission)
}
```

**Bước 4. Máy chủ giả.** `FakeServer` giữ toàn bộ trạng thái trong bộ nhớ: lộ trình đang đổi, các ngày đã học, các lượt đã nhận. Mất khi đóng app, đúng phần không bao gồm của ticket.

`core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeServer.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptReceipt
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.SubmissionReceipt
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * A server in memory with the sample content of this module, following docs/research/lesson-contract.md. Staging and
 * tests only, never production (ADR-1001, section 2). Share one between the repositories; the progress is lost when
 * the app closes. Safe to call from any thread.
 */
class FakeServer(
    private val reader: ContractReader,
    private val networkFailures: NetworkFailureReporter,
    private val conditions: FakeConditions = FakeConditions(),
    private val clock: Clock = Clock.systemDefaultZone(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    // Everything below is read and written under this lock: a submission changes the path and the sessions together.
    private val lock = Any()
    private var startedProgress: FakeProgress? = null
    private val sessions = mutableMapOf<String, FakeSession>()

    /** Lessons as the server sees them, with every question. */
    private val ownLessons = mutableMapOf<String, Lesson>()

    internal suspend fun loadPath(): ApiResult<LearningPath> = answer(FakeCall.LOAD_PATH) {
        progress().map { it.pathOn(today()) }
    }

    /** A locked lesson is served too: opening it is up to the app. */
    internal suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        answer(FakeCall.LOAD_LESSON) { readLesson(lessonId, supportedTypes) }

    internal suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> = answer(FakeCall.SUBMIT) {
        ownLesson(submission.lessonId).flatMap { lesson ->
            progress().flatMap { progress ->
                val session = sessions.getOrPut(submission.sessionId) { FakeSession(lesson.id) }
                if (session.lessonId == lesson.id) {
                    ApiResult.Success(record(submission, session, lesson, progress))
                } else {
                    ApiResult.Failure(ApiError.Server(SESSION_MISMATCH))
                }
            }
        }
    }

    private fun record(
        submission: LessonSubmission,
        session: FakeSession,
        lesson: Lesson,
        progress: FakeProgress,
    ): SubmissionReceipt {
        // The latest call wins: results sent one by one may leave out more questions each time.
        session.exerciseCount = submission.exerciseCount
        session.omitted = submission.omitted.associate { it.exerciseId to it.reason }
        return SubmissionReceipt(
            sessionId = submission.sessionId,
            attempts = submission.results.map { AttemptReceipt(it.attemptId, receive(it, session, lesson)) },
            lessonResult = if (conditions.takeWithheldResult()) null else resultOf(session, lesson, progress),
        )
    }

    private suspend fun <T> answer(call: FakeCall, work: () -> ApiResult<T>): ApiResult<T> {
        delay(conditions.delay)
        val planned = conditions.failureOf(call)
        if (planned != null && !planned.afterWork) return failed(planned.failure)
        val answer = withContext(dispatcher) { synchronized(lock) { work() } }
        return if (planned == null) answer else failed(planned.failure)
    }

    private fun failed(failure: FakeFailure): ApiResult.Failure = when (failure) {
        FakeFailure.Network -> {
            networkFailures.reportNetworkFailure(SOURCE)
            ApiResult.Failure(ApiError.Network)
        }

        is FakeFailure.Server -> ApiResult.Failure(ApiError.Server(failure.code))
    }

    /** An id is known in every session. One of another session is not added to this one, so this one stays incomplete. */
    private fun receive(result: AttemptResult, session: FakeSession, lesson: Lesson): AttemptStatus {
        val known = sessions.values.firstNotNullOfOrNull { it.attempts[result.attemptId] }
        if (known != null) return known.refusal ?: AttemptStatus.Duplicate
        val errorCode = conditions.refusalOf(result)
            ?: UNKNOWN_EXERCISE.takeIf { result.exerciseId !in lesson.scoredIds + lesson.unscoredIds }
        val refusal = errorCode?.let { AttemptStatus.Rejected(it) }
        session.attempts[result.attemptId] = ReceivedAttempt(result, refusal)
        return refusal ?: AttemptStatus.Recorded
    }

    /** Null until every question of the session has its first try. After that, every answer has a result. */
    private fun resultOf(session: FakeSession, lesson: Lesson, progress: FakeProgress): LessonResult? {
        if (session.streakIncreased == null && session.firstTries().size != session.exerciseCount) return null
        val verdict = judge(lesson, session)
        val streakIncreased = session.streakIncreased ?: progress.study(today(), session.minutes())
        session.streakIncreased = streakIncreased
        if (verdict.changesLesson) progress.record(lesson.id, verdict)
        return progress.resultOf(lesson.id, verdict, streakIncreased, today())
    }

    private fun progress(): ApiResult<FakeProgress> {
        startedProgress?.let { return ApiResult.Success(it) }
        return reader.readPath(sampleText("path")).map { path ->
            FakeProgress(path, today()).also { startedProgress = it }
        }
    }

    private fun ownLesson(lessonId: String): ApiResult<Lesson> {
        ownLessons[lessonId]?.let { return ApiResult.Success(it) }
        return readLesson(lessonId, READABLE_TYPES).map { lesson -> lesson.also { ownLessons[lessonId] = it } }
    }

    private fun readLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        progress().flatMap { progress ->
            if (progress.hasLesson(lessonId)) {
                reader.readLesson(sampleText(lessonId), supportedTypes)
            } else {
                ApiResult.Failure(ApiError.Server(UNKNOWN_LESSON))
            }
        }

    private fun today(): LocalDate = LocalDate.now(clock)

    private companion object {
        const val SOURCE = "api"
        const val UNKNOWN_LESSON = "unknown_lesson"

        /** A rule of this fake server only, the contract has no such code. */
        const val SESSION_MISMATCH = "session_mismatch"
        val READABLE_TYPES = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)

        fun sampleText(name: String): String =
            checkNotNull(FakeServer::class.java.getResource("/fake-api/$name.json")) { "no sample $name" }.readText()
    }
}

private inline fun <T, R> ApiResult<T>.flatMap(next: (T) -> ApiResult<R>): ApiResult<R> = when (this) {
    is ApiResult.Success -> next(value)
    is ApiResult.Failure -> this
}

private inline fun <T, R> ApiResult<T>.map(change: (T) -> R): ApiResult<R> = flatMap { ApiResult.Success(change(it)) }
```

`core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeScoring.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.OmitReason

/** One learning session as received so far, over one or more calls. */
internal class FakeSession(val lessonId: String) {
    val attempts = linkedMapOf<String, ReceivedAttempt>()
    var exerciseCount = 0
    var omitted: Map<String, OmitReason> = emptyMap()

    /** Set once, when the session is complete; sending it again must not change it (contract, section 5). */
    var streakIncreased: Boolean? = null

    /** By question, refused ones too. A second first try with a new id changes nothing: the one received first counts. */
    fun firstTries(): Map<String, ReceivedAttempt> = attempts.values.filter { it.result.tryNumber == 1 }
        .groupBy { it.result.exerciseId }
        .mapValues { (_, sameQuestion) -> sameQuestion.first() }

    /** Time of the whole session, rounded up: a finished lesson is never 0 minutes. */
    fun minutes(): Int {
        val millis = attempts.values.sumOf { it.result.durationMs }
        return ((millis + MILLIS_PER_MINUTE - 1) / MILLIS_PER_MINUTE).toInt().coerceAtLeast(1)
    }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}

/** [refusal] is null when the attempt was recorded. */
internal data class ReceivedAttempt(val result: AttemptResult, val refusal: AttemptStatus.Rejected?)

/** [changesLesson] is false when nothing can be concluded: the state and best score of the lesson stay. */
internal data class Verdict(val score: Double?, val passed: Boolean, val changesLesson: Boolean)

internal val Lesson.scoredIds: Set<String>
    get() = (exercises.filter { it.isScored }.map { it.id } + skipped.filter { it.scored }.mapNotNull { it.id }).toSet()

internal val Lesson.unscoredIds: Set<String>
    get() = (exercises.filter { !it.isScored }.map { it.id } + skipped.filter { !it.scored }.mapNotNull { it.id })
        .toSet()

/** The scoring rules of the contract, section 5. A scored question that was not sent at all counts as wrong. */
internal fun judge(lesson: Lesson, session: FakeSession): Verdict {
    val firstTries = session.firstTries()
    val refused = firstTries.filterValues { it.refusal != null }.keys +
        session.omitted.filterValues { it == OmitReason.REJECTED }.keys
    val counted = lesson.scoredIds - session.omitted.keys - refused
    if (counted.isEmpty()) {
        // Nothing to score is a pass only when no question was lost (rule 6).
        val passed = (refused - lesson.unscoredIds).isEmpty() &&
            lesson.scoredIds.all { session.omitted[it] == OmitReason.SCREEN_READER }
        return Verdict(score = null, passed = passed, changesLesson = passed)
    }
    val right = counted.count { firstTries[it]?.result?.outcome == AttemptOutcome.CORRECT }
    val score = right * 100.0 / counted.size
    return Verdict(score, passed = score >= lesson.passScore, changesLesson = true)
}
```

`core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeProgress.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.Course
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.PathUnit
import com.vglstudio.tuthanh.core.api.Streak
import com.vglstudio.tuthanh.core.api.UnitState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** Progress of the one learner. Starts from the sample path: its streak ends yesterday, today is not studied yet. */
internal class FakeProgress(private var path: LearningPath, startDate: LocalDate) {
    private val studiedDates = (1L..path.streakDays).map { startDate.minusDays(it) }.toMutableSet()
    private val minutesByDate = mutableMapOf(startDate to path.minutesToday)

    private val lessons: List<PathLesson> get() = path.courses.flatMap { it.units }.flatMap { it.lessons }

    fun hasLesson(lessonId: String): Boolean = lessons.any { it.id == lessonId }

    fun pathOn(today: LocalDate): LearningPath =
        path.copy(streakDays = streakDays(today), minutesToday = minutesOn(today))

    /** Counts a finished session, passed or not. True when it makes the streak longer. */
    fun study(today: LocalDate, minutes: Int): Boolean {
        minutesByDate[today] = minutesOn(today) + minutes
        return studiedDates.add(today)
    }

    /** Same outcome when called again with the same verdict. */
    fun record(lessonId: String, verdict: Verdict) {
        val studied = lessons.first { it.id == lessonId }.studiedWith(verdict)
        val nextId = lessonAfter(lessonId)?.id
        val courses = path.courses.map { course ->
            val units = course.units.map { unit ->
                val changed = unit.lessons.map { lesson ->
                    when (lesson.id) {
                        lessonId -> studied
                        nextId -> lesson.after(studied)
                        else -> lesson
                    }
                }
                unit.copy(lessons = changed).completedWhenDone()
            }
            course.copy(units = units).withCurrent()
        }
        path = path.copy(courses = courses)
    }

    fun resultOf(lessonId: String, verdict: Verdict, streakIncreased: Boolean, today: LocalDate): LessonResult {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return LessonResult(
            score = verdict.score,
            passed = verdict.passed,
            nextLesson = lessonAfter(lessonId)?.let { NextLesson(it.id, it.title, it.access, it.lockReason) },
            streak = Streak(streakDays(today), streakIncreased, studiedDates.filter { it in monday..today }.sorted()),
            minutesToday = minutesOn(today),
            dailyGoalMinutes = path.dailyGoalMinutes,
            dueWordCount = path.dueWordCount,
        )
    }

    private fun lessonAfter(lessonId: String): PathLesson? =
        lessons.getOrNull(lessons.indexOfFirst { it.id == lessonId } + 1)

    private fun minutesOn(date: LocalDate): Int = minutesByDate[date] ?: 0

    /** A streak is still alive on a day not studied yet. */
    private fun streakDays(today: LocalDate): Int {
        val last = if (today in studiedDates) today else today.minusDays(1)
        return generateSequence(last) { it.minusDays(1) }.takeWhile { it in studiedDates }.count()
    }
}

private val PathLesson.isDone: Boolean get() = state == LessonState.PASSED || state == LessonState.SKIPPED

/** A passed lesson stays passed, and the best score never goes down (spec lesson, KB-36). */
private fun PathLesson.studiedWith(verdict: Verdict): PathLesson = copy(
    state = if (verdict.passed || state == LessonState.PASSED) LessonState.PASSED else LessonState.FAILED,
    lockReason = null,
    bestScore = listOfNotNull(bestScore, verdict.score).maxOrNull(),
)

private fun PathLesson.after(previous: PathLesson): PathLesson = when {
    state != LessonState.LOCKED || lockReason == LockReason.PREMIUM -> this
    previous.isDone -> copy(state = LessonState.AVAILABLE, lockReason = null)
    else -> copy(lockReason = LockReason.SCORE_TOO_LOW)
}

private fun PathUnit.completedWhenDone(): PathUnit =
    if (lessons.all { it.isDone }) copy(state = UnitState.COMPLETED) else this

private fun Course.withCurrent(): Course {
    val open = setOf(LessonState.AVAILABLE, LessonState.FAILED)
    return copy(
        currentUnitId = units.firstOrNull { it.state == UnitState.CURRENT }?.id,
        currentLessonId = units.flatMap { it.lessons }.firstOrNull { it.state in open }?.id,
    )
}
```

Các chỗ hợp đồng chưa nói hay dễ hiểu hai cách, plan chốt cho bản giả:

- **Khóa chung.** Đọc nội dung, nhận kết quả và đổi lộ trình chạy trong cùng một `synchronized`, ở `dispatcher` nền. Hai lời gửi trùng chạy đồng thời thì mỗi `attemptId` chỉ được ghi một lần và chuỗi ngày tăng một lần. Độ trễ nằm ngoài khóa, nên một lời gọi chậm không giữ lời gọi khác.
- **Hai lần trả lời đầu của cùng một câu** trong một lượt (app sinh `attemptId` mới khi gửi lại): cả hai được ghi, điểm theo lần nhận trước, đúng chữ của luật 2.
- **`attemptId` là duy nhất trên mọi lượt**, không chỉ trong một lượt: hợp đồng nói gửi lại cùng mã thì không ghi thêm. Mã đã thuộc lượt khác thì trả `duplicate` (hay `rejected` như lần đầu) và không tính vào lượt mới, nên lượt mới không đủ câu và `lessonResult` là `null`. App dùng mã cố định cho mỗi câu sẽ lộ lỗi ngay ở lần học lại.
- **`sessionId` gắn với một bài** (luật riêng của bản giả, hợp đồng chưa có mã lỗi này). Dùng lại `sessionId` cho bài khác thì cả lời gọi trả `ApiError.Server("session_mismatch")`, không ghi gì. App không được xử lý riêng mã này: nó chỉ để lộ lỗi quên đổi `sessionId`.
- **Bản giả dễ dãi ở hai chỗ.** Thẻ `intro` gửi nhầm trong `results` vẫn là `recorded`, chỉ không tính điểm; nhưng nó được đếm khi so với `exerciseCount`. `lessonVersion` không được so với bản của bài.
- **Lượt không còn câu nào được ghi** (`results` rỗng, mọi câu trong `omitted` là `rejected`) vẫn tính là một ngày học, 1 phút. Hợp đồng chưa nói; `sessionWithNothingRecorded_countsAsStudied` ghi lại lựa chọn này để backend biết.
- **Gửi lại câu đã bị từ chối** thì vẫn là `rejected` với cùng mã lỗi, không phải `duplicate`: máy chủ chưa bao giờ ghi nó.
- **Câu bị từ chối hàng loạt.** Chỉ câu tính điểm bị từ chối mới dẫn tới "chưa tính được điểm". Lỗi của thẻ hay câu nói không làm mất kết quả "học hết là đạt" của bài không có câu tính điểm.
- **Mọi câu tính điểm đều bị bỏ vì lý do khác `screen_reader`.** App không gửi trường hợp này (luật 6). Lỡ gửi thì bản giả trả `score` là `null`, `passed` là `false` và không đổi bài.
- **Câu tính điểm không có trong `results` lẫn `omitted`** thì nằm ở mẫu số như câu sai, đúng chữ của luật 1. App quên khai câu dạng lạ thì điểm thấp đi và lộ lỗi ngay.
- **Chưa đạt** thì bài sau vẫn khóa, `lockReason` đổi từ `previous_lesson` sang `score_too_low` (spec `path`, "Cần 80% ở bài 3").
- **Chuỗi ngày và số phút** tính theo ngày trên đồng hồ của `clock`, cho mọi lượt đã nhận đủ, kể cả chưa đạt hay chưa tính được điểm. Số phút là tổng `durationMs` của lượt, làm tròn lên, ít nhất 1. Lượt gửi lại không cộng thêm.
- **Bài đang khóa** vẫn lấy được: chặn chạm bài khóa là việc của lộ trình, và hợp đồng chưa có mã lỗi cho việc này. Mã bài lạ trả `ApiError.Server("unknown_lesson")`.
- **`dueWordCount`** giữ nguyên 12 (ôn tập thuộc lát sau).

**Bước 5. Hilt.** Thay toàn bộ nội dung của file tạm mà T-003 để lại.

`app/src/staging/kotlin/com/vglstudio/tuthanh/di/StagingApiModule.kt`:

```kotlin
package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.api.fake.FakeConditions
import com.vglstudio.tuthanh.core.api.fake.FakeLessonRepository
import com.vglstudio.tuthanh.core.api.fake.FakePathRepository
import com.vglstudio.tuthanh.core.api.fake.FakeServer
import com.vglstudio.tuthanh.core.network.NetworkFailureReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

/** Staging runs on the fake server of :core:api-fake until the backend is there (ADR-1001, section 2). */
@Module
@InstallIn(SingletonComponent::class)
object StagingApiModule {
    /** One for the whole app: a lesson sent through one repository must open the next one in the other. */
    @Provides
    @Singleton
    fun fakeServer(reader: ContractReader, networkFailures: NetworkFailureReporter): FakeServer =
        FakeServer(reader, networkFailures, FakeConditions(delay = ANSWER_DELAY))

    @Provides
    fun pathRepository(server: FakeServer): PathRepository = FakePathRepository(server)

    @Provides
    fun lessonRepository(server: FakeServer): LessonRepository = FakeLessonRepository(server)

    /** Long enough to see the loading states. */
    private val ANSWER_DELAY = 600.milliseconds
}
```

**Cho ticket sau:**

- T-005: file cần tạo là mọi đường dẫn mà bài mẫu dùng. Lấy danh sách bằng cách đọc hai bài qua `FakeServer` như `SampleContentTest.assetPaths`, không chép tay. Hiện có 12 file tiếng của từ, 5 file tiếng của câu và đoạn thoại, 4 hình: `w_dongxi` từ `picture_things.svg`, `w_shu` từ `picture_book.svg`, `w_laoshi` từ `picture_teacher.svg`, `w_xuesheng` từ `picture_student.svg`.
- T-011, T-015, T-018: test dùng được `FakeServer` thật thay cho repository tự viết bằng `testImplementation(project(":core:api-fake"))`, truyền `dispatcher` là dispatcher của test để giữ thời gian ảo. Production không bị ảnh hưởng: `ProductionModulesTest` canh điều đó.
- T-011: hàm tạo của `FakeServer` cần `NetworkFailureReporter`, mà `:core:exercise` không phụ thuộc `:core:network`. Muốn dùng `FakeServer` trong test thì khai thêm `testImplementation(project(":core:network"))`.
- T-015, ba ca gửi lại có sẵn trong `FakeConditions`. Máy chủ chưa ghi: `fail(FakeCall.SUBMIT, FakeFailure.Network)`. Máy chủ đã ghi mà mất câu trả lời: thêm `afterWork = true`; gửi lại đúng mã cũ thì mọi câu là `duplicate` và `streak.increased` như lần đầu, sinh mã mới thì là `recorded`. Gửi đủ mà `lessonResult` là `null`: `withholdNextResult()`, lần gửi sau có kết quả.
- T-018, T-020: bản giả vẫn trả nội dung của bài đang khóa, nên không lộ lỗi app mở nhầm bài. Hai ticket này phải có test chạm bài khóa thì không vào bài.
- Ticket đầu tiên có màn gọi `PathRepository` hay `LessonRepository` phải mở thử bản staging release: R8 chưa được kiểm với các lớp `@Serializable` (mục 4.1).
- Thêm chặng thứ hai vào `path.json`: `FakeProgress` chỉ đúng với một chặng. Xong chặng thì chặng sau vẫn `locked` và `currentUnitId` thành `null`, không báo lỗi gì; phải viết phần mở chặng sau trước. Với một chặng, `StagePeek` của T-019 cũng chưa thấy được trên staging.
- Lát 3 làm thêm dạng mới: thêm dạng đó vào `READABLE_TYPES` của `FakeServer`. Quên thì điểm vẫn đúng, vì câu ở `skipped` vẫn giữ mã và cờ tính điểm.

**Quay lui.** Revert PR thì staging về module tạm của T-003; không có dữ liệu trên máy.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `core/api-fake/src/main/resources/fake-api/path.json` | Bước 2 |
| Tạo | `core/api-fake/src/main/resources/fake-api/hsk1-u01-l01.json` | Bước 2 |
| Tạo | `core/api-fake/src/main/resources/fake-api/hsk1-u01-l02.json` | Bước 2 |
| Tạo | `core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeConditions.kt` | Bước 3 |
| Tạo | `core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeRepositories.kt` | Bước 3 |
| Tạo | `core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeServer.kt` | Khung ở bước 1, code ở bước 4 |
| Tạo | `core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeScoring.kt` | Bước 4 |
| Tạo | `core/api-fake/src/main/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeProgress.kt` | Bước 4 |
| Sửa | `app/src/staging/kotlin/com/vglstudio/tuthanh/di/StagingApiModule.kt` | Bước 5: nối bản giả thay cho bản "chưa có máy chủ" |
| Tạo | `core/api-fake/src/test/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeServerFixture.kt` | Hàm dựng máy chủ và lượt học cho test, mục 4 |
| Tạo | `core/api-fake/src/test/kotlin/com/vglstudio/tuthanh/core/api/fake/SampleContentTest.kt` | Mục 4 |
| Tạo | `core/api-fake/src/test/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeServerTest.kt` | Mục 4 |
| Tạo | `app/src/testStaging/kotlin/com/vglstudio/tuthanh/di/StagingApiModuleTest.kt` | Mục 4, trong commit code |

Không sửa: `core/api-fake/build.gradle.kts`, `core/api/`, `app/build.gradle.kts`, `app/src/production/`, `gradle/libs.versions.toml`, `docs/research/lesson-contract.md`.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có. Chưa màn nào dùng phần này
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm. JSON chỉ ghi đường dẫn; file do T-005 đóng sẵn trong staging
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. `java.time` có sẵn từ API 26, đúng `minSdk`; coroutines do convention plugin khai cho mọi module

### 3.4. Phương án dự phòng

Không có. Lỗi biên dịch hay ktlint thì sửa tại chỗ (ADR-0051, L5).

### 3.5. Hành vi đã có bị đổi

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Staging trả `ApiError.NoServer` cho mọi lời gọi | Staging trả dữ liệu của máy chủ giả (bước 5) | Không test nào. `ApiBindingsSourceTest` chỉ kiểm hai biến thể đều có hàm trả từng repository | Giữ nguyên: hai hàm `pathRepository`, `lessonRepository` vẫn có đúng kiểu trả về, thêm tham số không làm đỏ mẫu tìm của test |

`NoServerRepositoriesTest` của T-003 kiểm hai lớp `NoServer...`, vẫn dùng ở production, không đổi.

## 4. Kiểm thử

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| TC-1 | Unit test | `SampleContentTest.onlyTheUnknownType_isSkipped`, `everyLesson_hasFiveScoredQuestions`, `path_isOneUnitWithTheLessons` |
| TC-2 | Unit test | `SampleContentTest.firstSliceTypes_areAllUsed`, `wordCards_withAndWithoutImage` |
| TC-3 | Unit test | `SampleContentTest.assetPaths_useTheVersionFolder` |
| Nội dung tiếng Trung đúng: số thanh, pinyin và chỗ đặt dấu, đáp án câu chọn nghĩa, chữ giản thể | Unit test | `SampleContentTest.tones_matchThePinyin`, `toneMarks_areOnTheRightVowel`, `chooseMeaning_answerIsTheAskedWord`, `words_matchTheirSyllables`, `sentencesAndOptions_useTheWordsOfTheLesson`, `hanzi_isSimplified`, `mainWord_isTaughtInTheLesson`, `mainTones_matchTheWordInTheLesson`, `sameWord_isTheSameInEveryLesson` |
| TC-4, chấm điểm | Unit test | `FakeServerTest.exactlyEightyPercent_passes`, `belowEightyPercent_fails`, `firstTryOnly_countsForTheScore`, `retryReceivedFirst_isNotTheFirstTry`, `secondFirstTry_doesNotReplaceTheFirst`, `omittedQuestion_isNotScored`, `questionNeitherSentNorOmitted_countsAsWrong` |
| TC-4, lộ trình | Unit test | `FakeServerTest.passing_opensTheNextLesson`, `failing_keepsTheNextLessonLocked`, `lowerScoreLater_keepsPassedAndBestScore`, `passingEveryLesson_completesTheUnit` |
| TC-4, gửi trùng, chuỗi ngày | Unit test | `FakeServerTest.sendingAgain_isDuplicateWithTheSameResult`, `sameAttemptWithOtherContent_keepsTheFirst`, `attemptOfAnotherSession_isDuplicateAndNotCounted`, `sessionOfAnotherLesson_isRefused`, `secondSessionOfTheDay_doesNotIncreaseTheStreak`, `nextDay_startsWithNoMinutes`, `sessionWithNothingRecorded_countsAsStudied`, `concurrentCopies_areRecordedOnce` |
| TC-5 | Unit test | `FakeServerTest.oneRejected_leavesTheScore`, `rejectedRetry_doesNotChangeTheScore`, `everyQuestionRejected_hasNoScore`, `omittedAndTheRestRejected_hasNoScore`, `rejectedInOmitted_hasNoScore`, `rejectedAgain_staysRejected`, `unknownQuestion_isRejected` |
| Luật 6, bỏ bằng nút của trình đọc màn hình | Unit test | `FakeServerTest.everyQuestionOmittedForScreenReader_passesWithoutScore`, `everyQuestionOmittedForMissingFiles_doesNotPass` |
| TC-6 | Unit test | `FakeServerTest.incompleteSession_hasNoResult_untilTheRestArrives`, `sentOneByOne_followsTheLatestCount`, `smallerCallAfterTheWhole_stillHasTheResult` |
| TC-7 | Unit test | `FakeServerTest.networkFailure_isReported`, `serverFailure_isNotReported`, `lostAnswer_isRecordedAnyway`, `withheldResult_comesWithTheNextSubmission`, `delay_isBeforeTheAnswer`, `unknownLesson_isAServerError` |
| TC-8, staging | Unit test | `StagingApiModuleTest.repositories_shareOneServer`, `fakeServer_isSingleton`; `ApiBindingsSourceTest` có sẵn |
| TC-8, production | Unit test có sẵn | `ProductionModulesTest.production_hasNoFakeApi`: `:core:api-fake` không có trên classpath chạy của `productionDebug`, `productionRelease`. JSON và lớp giả chỉ nằm trong module này nên không có đường nào khác vào production. Không sửa test này |

`core/api-fake/src/test/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeServerFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

internal const val LESSON_1 = "hsk1-u01-l01"
internal const val LESSON_2 = "hsk1-u01-l02"

/** Scored questions of lesson 1. Each lesson has five, so four right ones are exactly 80%. */
internal val SCORED_1 = listOf("e02", "e04", "e07", "e08", "e09")

internal val FIRST_SLICE_TYPES = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)

/** A Saturday, so the week has studied days before it. */
internal val SATURDAY: Instant = Instant.parse("2027-01-02T08:00:00Z")

internal class FakeServerFixture(now: Instant = SATURDAY) {
    val logger = RecordingAppLogger()
    val reportedFailures = mutableListOf<String>()
    val conditions = FakeConditions()
    val clock = MovableClock(now)
    val server = FakeServer(ContractReader(logger), { reportedFailures += it }, conditions, clock)
    val pathRepository = FakePathRepository(server)
    val lessonRepository = FakeLessonRepository(server)

    suspend fun path(): LearningPath = pathRepository.loadPath().value()

    suspend fun lesson(id: String): Lesson = lessonRepository.loadLesson(id, FIRST_SLICE_TYPES).value()

    suspend fun lessonOnPath(id: String): PathLesson =
        path().courses.flatMap { it.units }.flatMap { it.lessons }.first { it.id == id }

    suspend fun submit(submission: LessonSubmission) = lessonRepository.submit(submission).value()
}

internal class MovableClock(var now: Instant) : Clock() {
    override fun instant(): Instant = now

    override fun getZone() = ZoneOffset.UTC

    override fun withZone(zone: java.time.ZoneId?): Clock = this
}

internal fun <T> ApiResult<T>.value(): T = when (this) {
    is ApiResult.Success -> value
    is ApiResult.Failure -> throw AssertionError("failed: $error")
}

internal fun attempt(
    exerciseId: String,
    outcome: AttemptOutcome,
    tryNumber: Int = 1,
    session: String = "s1",
): AttemptResult = AttemptResult(
    attemptId = "$session-$exerciseId-$tryNumber",
    exerciseId = exerciseId,
    tryNumber = tryNumber,
    outcome = outcome,
    answer = listOf("a"),
    durationMs = 20_000,
    answeredAt = SATURDAY,
)

/** First tries at the scored questions of lesson 1: [right] right ones, then wrong ones. */
internal fun answers(right: Int, session: String = "s1", ids: List<String> = SCORED_1): List<AttemptResult> =
    ids.mapIndexed { index, id ->
        attempt(id, if (index < right) AttemptOutcome.CORRECT else AttemptOutcome.WRONG, session = session)
    }

internal fun submission(
    results: List<AttemptResult>,
    omitted: Map<String, OmitReason> = emptyMap(),
    exerciseCount: Int = results.distinctBy { it.exerciseId }.size,
    session: String = "s1",
    lessonId: String = LESSON_1,
): LessonSubmission = LessonSubmission(
    sessionId = session,
    lessonId = lessonId,
    lessonVersion = 1,
    exerciseCount = exerciseCount,
    results = results,
    omitted = omitted.map { (id, reason) -> OmittedExercise(id, reason) },
)
```

`core/api-fake/src/test/kotlin/com/vglstudio/tuthanh/core/api/fake/SampleContentTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SentenceToken
import com.vglstudio.tuthanh.core.api.SkippedExercise
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import java.lang.Character.UnicodeScript
import java.nio.charset.Charset
import java.text.Normalizer
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The sample content is only for trying the app, but what it teaches must be right. */
class SampleContentTest {
    private val fixture = FakeServerFixture()

    private suspend fun lessons(): List<Lesson> = listOf(LESSON_1, LESSON_2).map { fixture.lesson(it) }

    private suspend fun words(): List<Word> = lessons().flatMap { it.words.values }

    @Test
    fun path_isOneUnitWithTheLessons() = runTest {
        val units = fixture.path().courses.flatMap { it.units }
        assertEquals(1, units.size)
        val onPath = units.single().lessons
        assertEquals(listOf(LESSON_1, LESSON_2), onPath.map { it.id })
        // The same title and pass score in both places.
        assertEquals(onPath.map { it.title to it.passScore }, lessons().map { it.title to it.passScore })
    }

    @Test
    fun onlyTheUnknownType_isSkipped() = runTest {
        assertEquals(
            listOf(SkippedExercise("e07", "odd_one_out", OmitReason.UNSUPPORTED_TYPE, scored = true)),
            lessons().flatMap { it.skipped },
        )
        // Nothing else was dropped: no broken word, no bad path.
        assertEquals(1, fixture.logger.entries.size)
    }

    @Test
    fun everyLesson_hasFiveScoredQuestions() = runTest {
        assertEquals(listOf(5, 5), lessons().map { lesson -> lesson.exercises.count { it.isScored } })
    }

    @Test
    fun firstSliceTypes_areAllUsed() = runTest {
        val exercises = lessons().flatMap { it.exercises }
        assertEquals(FIRST_SLICE_TYPES, exercises.map { it.type }.toSet())
        assertEquals(
            setOf(MeaningPrompt.Hanzi::class, MeaningPrompt.Listen::class, MeaningPrompt.Text::class),
            exercises.filterIsInstance<ChooseMeaningExercise>().map { it.prompt::class }.toSet(),
        )
        val statements = exercises.filterIsInstance<TrueFalseExercise>()
        assertEquals(setOf(true, false), statements.map { it.context != null }.toSet())
        assertEquals(setOf(true, false), statements.map { it.answer }.toSet())
        assertEquals(setOf(true, false), statements.map { it.statement is Statement.Chinese }.toSet())
        assertTrue(exercises.flatMap { it.blocks() }.any { it is IntroBlock.SentenceCard })
    }

    @Test
    fun wordCards_withAndWithoutImage() = runTest {
        val cards = lessons().flatMap { it.exercises }.flatMap { it.blocks() }.filterIsInstance<IntroBlock.WordCard>()
        // Only words that have a picture in the design package.
        assertEquals(
            setOf("w_dongxi", "w_shu", "w_laoshi", "w_xuesheng"),
            cards.filter { it.image != null }.map { it.word.id }.toSet(),
        )
        assertEquals(listOf("w_shenme"), cards.filter { it.image == null }.map { it.word.id })
    }

    @Test
    fun assetPaths_useTheVersionFolder() = runTest {
        val paths = lessons().flatMap { assetPaths(it) }.map { it.value }.toSet()
        assertEquals(21, paths.size)
        val pattern = Regex("audio/v1/[wsd]_[a-z]+\\.m4a|images/v1/w_[a-z]+\\.webp")
        assertEquals(emptyList<String>(), paths.filterNot { pattern.matches(it) })
    }

    @Test
    fun tones_matchThePinyin() = runTest {
        // Control: the marks are read right.
        assertEquals(listOf(1, 2, 3, 4, 5), listOf("mā", "xué", "lǎo", "shì", "ma").map { toneOf(it) })
        assertTrue(words().isNotEmpty())
        words().flatMap { it.syllables }.forEach { assertEquals(it.toString(), toneOf(it.pinyin), it.tone) }
    }

    @Test
    fun toneMarks_areOnTheRightVowel() = runTest {
        // Control: wrong places are seen, right ones are not.
        val right = listOf("xué", "lǎo", "wǒ", "gǒu", "shuǐ", "lǜ", "ma")
        val wrong = listOf("xúe", "laǒ", "ẃo", "goǔ", "shǔi")
        assertEquals(right, (right + wrong).filter { isMarkInPlace(it) })
        assertTrue(words().isNotEmpty())
        words().flatMap { it.syllables }.forEach { assertTrue(it.toString(), isMarkInPlace(it.pinyin)) }
    }

    @Test
    fun chooseMeaning_answerIsTheAskedWord() = runTest {
        lessons().forEach { lesson ->
            val questions = lesson.exercises.filterIsInstance<ChooseMeaningExercise>()
            assertEquals(3, questions.size)
            questions.forEach { question ->
                val word = lesson.words.getValue(question.wordIds.single())
                val audio = requireNotNull(word.audio)
                val meaning = OptionLabel.Meaning(word.meaning)
                val hanzi = OptionLabel.Hanzi(word.hanzi, word.pinyin)
                val (prompt, answer) = when (question.prompt) {
                    is MeaningPrompt.Hanzi -> MeaningPrompt.Hanzi(word.hanzi, audio) to meaning
                    is MeaningPrompt.Listen -> MeaningPrompt.Listen(audio, word.hanzi) to meaning
                    is MeaningPrompt.Text -> MeaningPrompt.Text(word.meaning) to hanzi
                }
                assertEquals(question.id, prompt, question.prompt)
                assertEquals(question.id, answer, question.options.single { it.id == question.answerId }.label)
            }
        }
    }

    @Test
    fun words_matchTheirSyllables() = runTest {
        assertTrue(words().isNotEmpty())
        words().forEach { word ->
            assertEquals(word.hanzi, word.syllables.joinToString("") { it.hanzi })
            word.syllables.forEach { assertEquals(it.toString(), withoutMarks(it.pinyin), spelling(it)) }
            assertNotNull(word.id, word.audio)
        }
    }

    @Test
    fun sentencesAndOptions_useTheWordsOfTheLesson() = runTest {
        lessons().forEach { lesson ->
            val tokens = lesson.exercises.flatMap { tokensOf(it) }
            assertTrue(tokens.isNotEmpty())
            tokens.forEach { token ->
                val isPunctuation = token.text in setOf("？", "。")
                assertEquals(token.text.takeUnless { isPunctuation }, token.wordId?.let { lesson.words[it]?.hanzi })
            }
            val readings = lesson.words.values.associate { it.hanzi to it.pinyin }
            lesson.exercises.filterIsInstance<ChooseMeaningExercise>()
                .flatMap { it.options }
                .map { it.label }
                .filterIsInstance<OptionLabel.Hanzi>()
                .forEach { assertEquals(it.hanzi, readings[it.hanzi], it.pinyin) }
        }
    }

    @Test
    fun mainWord_isTaughtInTheLesson() = runTest {
        lessons().forEach { lesson ->
            val onPath = fixture.lessonOnPath(lesson.id)
            val newWords = lesson.newWordIds.map { lesson.words.getValue(it) }.map { it.hanzi to it.pinyin }
            assertTrue(onPath.mainHanzi, (onPath.mainHanzi to onPath.mainPinyin) in newWords)
        }
    }

    @Test
    fun mainTones_matchTheWordInTheLesson() = runTest {
        lessons().forEach { lesson ->
            val onPath = fixture.lessonOnPath(lesson.id)
            val word = lesson.words.values.single { it.hanzi == onPath.mainHanzi }
            assertEquals(onPath.mainHanzi, word.syllables.map { it.tone }, onPath.mainTones)
        }
    }

    @Test
    fun sameWord_isTheSameInEveryLesson() = runTest {
        val byId = words().groupBy { it.id }.mapValues { (_, same) -> same.toSet() }
        // Control: some words are in both lessons.
        assertTrue(words().size > byId.size)
        byId.forEach { (id, same) -> assertEquals(id, 1, same.size) }
    }

    @Test
    fun hanzi_isSimplified() {
        // GB 2312 has the simplified characters only.
        val simplified = Charset.forName("GB2312").newEncoder()
        assertEquals(listOf(true, false), listOf('东', '東').map { simplified.canEncode(it) })
        listOf("path", LESSON_1, LESSON_2).forEach { name ->
            val resource = requireNotNull(javaClass.getResource("/fake-api/$name.json")) { name }
            val hanzi = resource.readText().filter { UnicodeScript.of(it.code) == UnicodeScript.HAN }
            assertTrue(name, hanzi.isNotEmpty())
            assertEquals(name, "", hanzi.filterNot { simplified.canEncode(it) })
        }
    }

    private val Word.pinyin: String get() = syllables.joinToString("") { it.pinyin }

    private fun Exercise.blocks(): List<IntroBlock> = (this as? IntroExercise)?.blocks.orEmpty()

    private fun tokensOf(exercise: Exercise): List<SentenceToken> = when (exercise) {
        is IntroExercise -> exercise.blocks.filterIsInstance<IntroBlock.SentenceCard>().flatMap { it.tokens }

        is TrueFalseExercise -> exercise.context?.lines.orEmpty().flatMap { it.tokens } +
            (exercise.statement as? Statement.Chinese)?.tokens.orEmpty()

        is ChooseMeaningExercise -> emptyList()
    }

    private fun assetPaths(lesson: Lesson): List<AssetPath> = lesson.words.values.mapNotNull { it.audio } +
        lesson.exercises.flatMap { exercise ->
            when (exercise) {
                is IntroExercise -> exercise.blocks.mapNotNull { block ->
                    when (block) {
                        is IntroBlock.WordCard -> block.image
                        is IntroBlock.SentenceCard -> block.audio
                    }
                }

                is TrueFalseExercise -> listOfNotNull(exercise.context?.audio)

                is ChooseMeaningExercise -> when (val prompt = exercise.prompt) {
                    is MeaningPrompt.Hanzi -> listOf(prompt.audio)
                    is MeaningPrompt.Listen -> listOf(prompt.audio)
                    is MeaningPrompt.Text -> emptyList()
                }
            }
        }

    /** Combining macron, acute, caron, grave are the tones 1 to 4; no mark is the neutral tone. */
    private fun toneOf(pinyin: String): Int {
        val marks = Normalizer.normalize(pinyin, Normalizer.Form.NFD).filter { it in TONE_MARKS }
        return if (marks.isEmpty()) 5 else TONE_MARKS.indexOf(marks.single()) + 1
    }

    /** The mark is on a or e, else on the o of "ou", else on the last vowel. No mark is never in a wrong place. */
    private fun isMarkInPlace(pinyin: String): Boolean {
        val marked = Normalizer.normalize(pinyin, Normalizer.Form.NFC).indexOfFirst { toneOf(it.toString()) != 5 }
        val plain = Normalizer.normalize(withoutMarks(pinyin), Normalizer.Form.NFC)
        val lastVowel = plain.indexOfLast { it in "iouü" }
        val place = listOf(plain.indexOfAny(charArrayOf('a', 'e')), plain.indexOf("ou"), lastVowel).first { it >= 0 }
        return marked == -1 || marked == place
    }

    private fun withoutMarks(pinyin: String): String =
        Normalizer.normalize(pinyin, Normalizer.Form.NFD).filterNot { it in TONE_MARKS }

    /** Pinyin writes ü as u after x, and a syllable without initial "uo" as "wo". */
    private fun spelling(syllable: Syllable): String {
        val final = requireNotNull(syllable.finalSound) { syllable }
        return when (val initial = syllable.initialSound) {
            null -> final.replaceFirst("u", "w")
            "x" -> initial + final.replace("ü", "u")
            else -> initial + final
        }
    }

    private companion object {
        const val TONE_MARKS = "\u0304\u0301\u030C\u0300"
    }
}
```

`core/api-fake/src/test/kotlin/com/vglstudio/tuthanh/core/api/fake/FakeServerTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.UnitState
import java.time.Duration
import java.time.LocalDate
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rules of docs/research/lesson-contract.md, section 5. */
class FakeServerTest {
    private val fixture = FakeServerFixture()
    private val refused = AttemptStatus.Rejected("unknown_exercise")

    @Test
    fun exactlyEightyPercent_passes() = runTest {
        val receipt = fixture.submit(submission(answers(right = 4)))
        assertEquals("s1", receipt.sessionId)
        assertEquals(SCORED_1.map { "s1-$it-1" }, receipt.attempts.map { it.attemptId })
        assertEquals(setOf(AttemptStatus.Recorded), receipt.attempts.map { it.status }.toSet())
        val result = requireNotNull(receipt.lessonResult)
        assertEquals(80.0, result.score)
        assertTrue(result.passed)
        assertEquals(6, result.streak.days)
        assertTrue(result.streak.increased)
        assertEquals(
            listOf("2026-12-28", "2026-12-29", "2026-12-30", "2026-12-31", "2027-01-01", "2027-01-02"),
            result.streak.studiedDatesThisWeek.map { it.toString() },
        )
        // Five answers of 20 seconds.
        assertEquals(2, result.minutesToday)
        assertEquals(10, result.dailyGoalMinutes)
        assertEquals(12, result.dueWordCount)
    }

    @Test
    fun belowEightyPercent_fails() = runTest {
        val result = requireNotNull(fixture.submit(submission(answers(right = 3))).lessonResult)
        assertEquals(60.0, result.score)
        assertFalse(result.passed)
        assertTrue(result.streak.increased)
    }

    @Test
    fun firstTryOnly_countsForTheScore() = runTest {
        val results = answers(right = 3) + attempt("e08", AttemptOutcome.CORRECT, tryNumber = 2)
        assertEquals(60.0, fixture.submit(submission(results)).lessonResult?.score)
    }

    @Test
    fun retryReceivedFirst_isNotTheFirstTry() = runTest {
        val all = answers(right = 3)
        val retry = attempt("e09", AttemptOutcome.CORRECT, tryNumber = 2)
        assertNull(fixture.submit(submission(all.take(4) + retry, exerciseCount = 5)).lessonResult)
        assertEquals(60.0, fixture.submit(submission(all)).lessonResult?.score)
    }

    @Test
    fun omittedQuestion_isNotScored() = runTest {
        val results = answers(right = 3, ids = SCORED_1.take(4))
        val omitted = mapOf("e09" to OmitReason.ASSET_UNAVAILABLE)
        assertEquals(75.0, fixture.submit(submission(results, omitted)).lessonResult?.score)
    }

    @Test
    fun questionNeitherSentNorOmitted_countsAsWrong() = runTest {
        // Lesson 2 has a sixth scored question, of a type the app does not know.
        val results = answers(right = 5, ids = listOf("e02", "e04", "e06", "e08", "e09"))
        val omitted = mapOf("e07" to OmitReason.UNSUPPORTED_TYPE)
        val forgotten = fixture.submit(submission(results, lessonId = LESSON_2))
        assertEquals(500.0 / 6, requireNotNull(forgotten.lessonResult?.score), 0.0)
        val told = fixture.submit(submission(results, omitted, lessonId = LESSON_2))
        assertEquals(100.0, told.lessonResult?.score)
    }

    @Test
    fun passing_opensTheNextLesson() = runTest {
        assertEquals(LessonState.LOCKED, fixture.lessonOnPath(LESSON_2).state)
        val result = fixture.submit(submission(answers(right = 4))).lessonResult
        val next = fixture.lessonOnPath(LESSON_2)
        assertEquals(LessonState.AVAILABLE, next.state)
        assertNull(next.lockReason)
        assertEquals(NextLesson(LESSON_2, next.title, next.access, lockReason = null), result?.nextLesson)
        val passed = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.PASSED to 80.0, passed.state to passed.bestScore)
        val path = fixture.path()
        assertEquals(LESSON_2, path.courses.single().currentLessonId)
        assertEquals(6 to 2, path.streakDays to path.minutesToday)
    }

    @Test
    fun failing_keepsTheNextLessonLocked() = runTest {
        val result = fixture.submit(submission(answers(right = 3))).lessonResult
        val next = fixture.lessonOnPath(LESSON_2)
        assertEquals(LessonState.LOCKED to LockReason.SCORE_TOO_LOW, next.state to next.lockReason)
        assertEquals(LockReason.SCORE_TOO_LOW, result?.nextLesson?.lockReason)
        val failed = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.FAILED to 60.0, failed.state to failed.bestScore)
        assertEquals(LESSON_1, fixture.path().courses.single().currentLessonId)
    }

    @Test
    fun lowerScoreLater_keepsPassedAndBestScore() = runTest {
        fixture.submit(submission(answers(right = 5)))
        val again = fixture.submit(submission(answers(right = 2, session = "s2"), session = "s2"))
        assertEquals(40.0 to false, again.lessonResult?.score to again.lessonResult?.passed)
        val lesson = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.PASSED to 100.0, lesson.state to lesson.bestScore)
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_2).state)
    }

    @Test
    fun passingEveryLesson_completesTheUnit() = runTest {
        fixture.submit(submission(answers(right = 5)))
        val ids = listOf("e02", "e04", "e06", "e08", "e09")
        val last = fixture.submit(
            submission(
                answers(right = 5, session = "s2", ids = ids),
                mapOf("e07" to OmitReason.UNSUPPORTED_TYPE),
                session = "s2",
                lessonId = LESSON_2,
            ),
        )
        assertNotNull(last.lessonResult)
        assertNull(last.lessonResult?.nextLesson)
        val course = fixture.path().courses.single()
        assertEquals(UnitState.COMPLETED, course.units.single().state)
        assertNull(course.currentUnitId)
        assertNull(course.currentLessonId)
    }

    @Test
    fun sendingAgain_isDuplicateWithTheSameResult() = runTest {
        val first = fixture.submit(submission(answers(right = 4)))
        val again = fixture.submit(submission(answers(right = 4)))
        assertEquals(setOf(AttemptStatus.Duplicate), again.attempts.map { it.status }.toSet())
        // Also the streak still counts as increased, and the minutes are not added twice.
        assertNotNull(again.lessonResult)
        assertEquals(first.lessonResult, again.lessonResult)
    }

    @Test
    fun secondFirstTry_doesNotReplaceTheFirst() = runTest {
        // The app made a new id for an answer it had already sent, or used the session again to learn once more.
        val again = attempt("e09", AttemptOutcome.CORRECT).copy(attemptId = "new-id")
        val receipt = fixture.submit(submission(answers(right = 3) + again))
        assertEquals(AttemptStatus.Recorded, receipt.attempts.last().status)
        assertEquals(60.0, receipt.lessonResult?.score)
    }

    @Test
    fun sameAttemptWithOtherContent_keepsTheFirst() = runTest {
        fixture.submit(submission(answers(right = 3)))
        val again = fixture.submit(submission(answers(right = 5)))
        assertEquals(setOf(AttemptStatus.Duplicate), again.attempts.map { it.status }.toSet())
        assertEquals(60.0, again.lessonResult?.score)
    }

    @Test
    fun attemptOfAnotherSession_isDuplicateAndNotCounted() = runTest {
        // An app with fixed ids, for example the ids of the questions, would lose every session after the first.
        val results = answers(right = 4)
        fixture.submit(submission(results))
        val second = fixture.submit(submission(results, session = "s2"))
        assertEquals(List(5) { AttemptStatus.Duplicate }, second.attempts.map { it.status })
        assertNull(second.lessonResult)
        assertEquals(2, fixture.path().minutesToday)
    }

    @Test
    fun sessionOfAnotherLesson_isRefused() = runTest {
        val first = fixture.submit(submission(answers(right = 4)))
        val wrongLesson = submission(listOf(attempt("e06", AttemptOutcome.CORRECT)), lessonId = LESSON_2)
        val failed = ApiResult.Failure(ApiError.Server("session_mismatch"))
        assertEquals(failed, fixture.lessonRepository.submit(wrongLesson))
        assertEquals(emptyList<String>(), fixture.reportedFailures)
        // Nothing of it was kept.
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_2).state)
        assertEquals(first.lessonResult, fixture.submit(submission(answers(right = 4))).lessonResult)
    }

    @Test
    fun lostAnswer_isRecordedAnyway() = runTest {
        fixture.conditions.fail(FakeCall.SUBMIT, FakeFailure.Network, afterWork = true)
        val lost = fixture.lessonRepository.submit(submission(answers(right = 4)))
        assertEquals(ApiResult.Failure(ApiError.Network), lost)
        assertEquals(listOf("api"), fixture.reportedFailures)
        assertEquals(LessonState.PASSED, fixture.lessonOnPath(LESSON_1).state)
        fixture.conditions.recover(FakeCall.SUBMIT)
        val again = fixture.submit(submission(answers(right = 4)))
        assertEquals(List(5) { AttemptStatus.Duplicate }, again.attempts.map { it.status })
        val result = requireNotNull(again.lessonResult)
        assertEquals(80.0, result.score)
        assertEquals(6 to true, result.streak.days to result.streak.increased)
        assertEquals(2, result.minutesToday)
    }

    @Test
    fun withheldResult_comesWithTheNextSubmission() = runTest {
        fixture.conditions.withholdNextResult()
        val first = fixture.submit(submission(answers(right = 4)))
        assertEquals(List(5) { AttemptStatus.Recorded }, first.attempts.map { it.status })
        assertNull(first.lessonResult)
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_1).state)
        val again = fixture.submit(submission(answers(right = 4)))
        assertEquals(List(5) { AttemptStatus.Duplicate }, again.attempts.map { it.status })
        assertEquals(80.0 to true, again.lessonResult?.score to again.lessonResult?.streak?.increased)
    }

    @Test
    fun smallerCallAfterTheWhole_stillHasTheResult() = runTest {
        val whole = fixture.submit(submission(answers(right = 4)))
        // One result of the session, and a count that does not match what was received.
        val later = fixture.submit(submission(answers(right = 4).take(1)))
        assertNotNull(later.lessonResult)
        assertEquals(whole.lessonResult, later.lessonResult)
    }

    @Test
    fun secondSessionOfTheDay_doesNotIncreaseTheStreak() = runTest {
        fixture.submit(submission(answers(right = 4)))
        val second = fixture.submit(submission(answers(right = 4, session = "s2"), session = "s2")).lessonResult
        assertEquals(6 to false, second?.streak?.days to second?.streak?.increased)
        assertEquals(4, second?.minutesToday)
    }

    @Test
    fun nextDay_startsWithNoMinutes() = runTest {
        fixture.submit(submission(answers(right = 4)))
        // Monday: Sunday was not studied, so the streak is over and the week starts again.
        fixture.clock.now = SATURDAY.plus(Duration.ofDays(1))
        assertEquals(6 to 0, fixture.path().let { it.streakDays to it.minutesToday })
        fixture.clock.now = SATURDAY.plus(Duration.ofDays(2))
        assertEquals(0, fixture.path().streakDays)
        val result = fixture.submit(submission(answers(right = 4, session = "s2"), session = "s2")).lessonResult
        assertEquals(1, result?.streak?.days)
        assertEquals(listOf(LocalDate.of(2027, 1, 4)), result?.streak?.studiedDatesThisWeek)
    }

    @Test
    fun oneRejected_leavesTheScore() = runTest {
        fixture.conditions.reject("e02")
        val results = answers(right = 4) + attempt("e02", AttemptOutcome.CORRECT, tryNumber = 2)
        val receipt = fixture.submit(submission(results))
        assertEquals(refused, receipt.attempts.first().status)
        // The second try is recorded, but does not bring the question back into the score.
        assertEquals(AttemptStatus.Recorded, receipt.attempts.last().status)
        assertEquals(75.0 to false, receipt.lessonResult?.score to receipt.lessonResult?.passed)
    }

    @Test
    fun rejectedRetry_doesNotChangeTheScore() = runTest {
        fixture.conditions.reject("e09", tryNumber = 2, errorCode = "too_late")
        val results = answers(right = 4) + attempt("e09", AttemptOutcome.CORRECT, tryNumber = 2)
        val receipt = fixture.submit(submission(results))
        assertEquals(AttemptStatus.Rejected("too_late"), receipt.attempts.last().status)
        assertEquals(80.0, receipt.lessonResult?.score)
    }

    @Test
    fun everyQuestionRejected_hasNoScore() = runTest {
        SCORED_1.forEach { fixture.conditions.reject(it) }
        val receipt = fixture.submit(submission(answers(right = 5)))
        assertEquals(List(5) { refused }, receipt.attempts.map { it.status })
        assertNoScore(requireNotNull(receipt.lessonResult).let { it.score to it.passed })
    }

    @Test
    fun omittedAndTheRestRejected_hasNoScore() = runTest {
        fixture.conditions.reject("e02")
        fixture.conditions.reject("e04")
        val omitted = SCORED_1.drop(2).associateWith { OmitReason.ASSET_UNAVAILABLE }
        val receipt = fixture.submit(submission(answers(right = 2, ids = listOf("e02", "e04")), omitted))
        assertNoScore(requireNotNull(receipt.lessonResult).let { it.score to it.passed })
    }

    @Test
    fun rejectedInOmitted_hasNoScore() = runTest {
        // Every whole call was refused, so the app reports the questions as rejected (ADR-1001, section 8).
        val omitted = SCORED_1.associateWith { OmitReason.REJECTED }
        val receipt = fixture.submit(submission(emptyList(), omitted))
        assertNoScore(requireNotNull(receipt.lessonResult).let { it.score to it.passed })
    }

    @Test
    fun sessionWithNothingRecorded_countsAsStudied() = runTest {
        // A choice of this fake server, the contract says nothing about it.
        val omitted = SCORED_1.associateWith { OmitReason.REJECTED }
        val result = requireNotNull(fixture.submit(submission(emptyList(), omitted)).lessonResult)
        assertEquals(6 to true, result.streak.days to result.streak.increased)
        assertEquals(1, result.minutesToday)
    }

    /** No score, not passed, and nothing changed on the path. */
    private suspend fun assertNoScore(result: Pair<Double?, Boolean>) {
        assertEquals(null to false, result)
        val lesson = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.AVAILABLE to null, lesson.state to lesson.bestScore)
        val next = fixture.lessonOnPath(LESSON_2)
        assertEquals(LessonState.LOCKED to LockReason.PREVIOUS_LESSON, next.state to next.lockReason)
    }

    @Test
    fun rejectedAgain_staysRejected() = runTest {
        fixture.conditions.reject("e02")
        fixture.submit(submission(answers(right = 4)))
        val again = fixture.submit(submission(answers(right = 4)))
        assertEquals(listOf(refused) + List(4) { AttemptStatus.Duplicate }, again.attempts.map { it.status })
        assertEquals(75.0, again.lessonResult?.score)
    }

    @Test
    fun unknownQuestion_isRejected() = runTest {
        val receipt = fixture.submit(submission(answers(right = 5) + attempt("e99", AttemptOutcome.CORRECT)))
        assertEquals(refused, receipt.attempts.last().status)
        assertEquals(100.0, receipt.lessonResult?.score)
    }

    @Test
    fun everyQuestionOmittedForScreenReader_passesWithoutScore() = runTest {
        val omitted = SCORED_1.associateWith { OmitReason.SCREEN_READER }
        val result = requireNotNull(fixture.submit(submission(emptyList(), omitted)).lessonResult)
        assertEquals(null to true, result.score to result.passed)
        val lesson = fixture.lessonOnPath(LESSON_1)
        assertEquals(LessonState.PASSED to null, lesson.state to lesson.bestScore)
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_2).state)
    }

    @Test
    fun everyQuestionOmittedForMissingFiles_doesNotPass() = runTest {
        val omitted = SCORED_1.associateWith { OmitReason.SCREEN_READER } + ("e02" to OmitReason.ASSET_UNAVAILABLE)
        val receipt = fixture.submit(submission(emptyList(), omitted))
        assertNoScore(requireNotNull(receipt.lessonResult).let { it.score to it.passed })
    }

    @Test
    fun incompleteSession_hasNoResult_untilTheRestArrives() = runTest {
        val all = answers(right = 4)
        val part = fixture.submit(submission(all.take(2), exerciseCount = 5))
        assertEquals(List(2) { AttemptStatus.Recorded }, part.attempts.map { it.status })
        assertNull(part.lessonResult)
        assertEquals(LessonState.AVAILABLE, fixture.lessonOnPath(LESSON_1).state)
        assertEquals(5, fixture.path().streakDays)
        val whole = fixture.submit(submission(all))
        assertEquals(80.0, whole.lessonResult?.score)
        assertEquals(
            List(2) { AttemptStatus.Duplicate } + List(3) { AttemptStatus.Recorded },
            whole.attempts.map { it.status },
        )
    }

    @Test
    fun sentOneByOne_followsTheLatestCount() = runTest {
        val all = answers(right = 4)
        all.take(4).forEach { assertNull(fixture.submit(submission(listOf(it), exerciseCount = 5)).lessonResult) }
        // The call with the last answer was refused as a whole, so the app sends only the new count.
        val closing = submission(emptyList(), mapOf("e09" to OmitReason.REJECTED), exerciseCount = 4)
        assertEquals(100.0, fixture.submit(closing).lessonResult?.score)
    }

    @Test
    fun concurrentCopies_areRecordedOnce() {
        repeat(20) { round ->
            val session = "round$round"
            val copies = runBlocking {
                List(32) {
                    async(Dispatchers.Default) {
                        fixture.submit(submission(answers(right = 4, session = session), session = session))
                    }
                }.awaitAll()
            }
            val recorded = copies.flatMap { it.attempts }.count { it.status == AttemptStatus.Recorded }
            assertEquals(5, recorded)
            assertEquals(setOf(80.0), copies.map { it.lessonResult?.score }.toSet())
        }
        // Two minutes for each of the sessions, and one day.
        val path = runBlocking { fixture.path() }
        assertEquals(6 to 40, path.streakDays to path.minutesToday)
    }

    @Test
    fun networkFailure_isReported() = runTest {
        FakeCall.entries.forEach { fixture.conditions.fail(it, FakeFailure.Network) }
        val failed = ApiResult.Failure(ApiError.Network)
        assertEquals(failed, fixture.pathRepository.loadPath())
        assertEquals(failed, fixture.lessonRepository.loadLesson(LESSON_1, FIRST_SLICE_TYPES))
        assertEquals(failed, fixture.lessonRepository.submit(submission(answers(right = 4))))
        assertEquals(List(3) { "api" }, fixture.reportedFailures)
        // The failed call reached nothing: after recovery the answers are new.
        fixture.conditions.recover(FakeCall.SUBMIT)
        val receipt = fixture.submit(submission(answers(right = 4)))
        assertEquals(setOf(AttemptStatus.Recorded), receipt.attempts.map { it.status }.toSet())
    }

    @Test
    fun serverFailure_isNotReported() = runTest {
        FakeCall.entries.forEach { fixture.conditions.fail(it, FakeFailure.Server("busy")) }
        val failed = ApiResult.Failure(ApiError.Server("busy"))
        assertEquals(failed, fixture.pathRepository.loadPath())
        assertEquals(failed, fixture.lessonRepository.loadLesson(LESSON_1, FIRST_SLICE_TYPES))
        assertEquals(failed, fixture.lessonRepository.submit(submission(answers(right = 4))))
        assertEquals(emptyList<String>(), fixture.reportedFailures)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun delay_isBeforeTheAnswer() = runTest {
        fixture.conditions.delay = 3.seconds
        fixture.path()
        assertEquals(3_000, currentTime)
        fixture.conditions.fail(FakeCall.LOAD_PATH, FakeFailure.Network)
        fixture.pathRepository.loadPath()
        assertEquals(6_000, currentTime)
    }

    @Test
    fun unknownLesson_isAServerError() = runTest {
        val failed = ApiResult.Failure(ApiError.Server("unknown_lesson"))
        assertEquals(failed, fixture.lessonRepository.loadLesson("nope", FIRST_SLICE_TYPES))
        assertEquals(failed, fixture.lessonRepository.submit(submission(emptyList(), lessonId = "nope")))
    }
}
```

`app/src/testStaging/kotlin/com/vglstudio/tuthanh/di/StagingApiModuleTest.kt`:

```kotlin
package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.fake.FakeServer
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.Instant
import java.util.UUID
import javax.inject.Singleton
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StagingApiModuleTest {
    private val server = StagingApiModule.fakeServer(ContractReader(RecordingAppLogger())) {}
    private val paths = StagingApiModule.pathRepository(server)
    private val lessons = StagingApiModule.lessonRepository(server)

    private suspend fun lessonStates(): List<LessonState> {
        val path = (paths.loadPath() as ApiResult.Success).value
        return path.courses.flatMap { it.units }.flatMap { it.lessons }.map { it.state }
    }

    private fun newId(): String = UUID.randomUUID().toString()

    /** A whole lesson through the two repositories of staging, as the app will do it. */
    @Test
    fun repositories_shareOneServer() = runTest {
        assertEquals(listOf(LessonState.AVAILABLE, LessonState.LOCKED), lessonStates())
        val types = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)
        val lesson = (lessons.loadLesson("hsk1-u01-l01", types) as ApiResult.Success).value
        val results = lesson.exercises.filter { it.isScored }.map {
            // A new id for every answer: the server knows an id again in any later session.
            AttemptResult(newId(), it.id, 1, AttemptOutcome.CORRECT, listOf("a"), 1_000, Instant.EPOCH)
        }
        lessons.submit(LessonSubmission(newId(), lesson.id, lesson.version, results.size, results, emptyList()))
        assertEquals(listOf(LessonState.PASSED, LessonState.AVAILABLE), lessonStates())
    }

    /** Without it each repository would get a server of its own, and no lesson would ever open. */
    @Test
    fun fakeServer_isSingleton() {
        val provider = StagingApiModule::class.java.methods.single { it.returnType == FakeServer::class.java }
        assertTrue(provider.isAnnotationPresent(Singleton::class.java))
    }
}
```

**Test viết trước thất bại vì đâu.** Với khung của bước 1, cả 52 test của `:core:api-fake` đỏ: mọi lời gọi trả `InvalidResponse`, và `hanzi_isSimplified` đỏ vì chưa có file JSON (đã chạy, mục 4.1).

**Đột biến đối chứng.** Đổi tạm bằng công cụ sửa tệp, chạy `git diff --stat -- <tệp>`, chạy test của module, rồi trả về bằng `git checkout -- <tệp>`. `S` là `FakeServer.kt`, `C` là `FakeScoring.kt`, `P` là `FakeProgress.kt`, `L1` là `hsk1-u01-l01.json`, `L2` là `hsk1-u01-l02.json`, `M` là `StagingApiModule.kt`.

Cả 24 đột biến đã chạy thử (mục 4.1). Cột cuối là đúng các test đã đỏ, không có test nào khác đỏ trong lần chạy đó.

| Số | Tệp và chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- |
| 1 | C: `score >= lesson.passScore` | `score > lesson.passScore` | `exactlyEightyPercent_passes`, `passing_opensTheNextLesson`, `lostAnswer_isRecordedAnyway`, `sessionOfAnotherLesson_isRefused` |
| 2 | C: `.filter { it.result.tryNumber == 1 }` | xóa đoạn này | `retryReceivedFirst_isNotTheFirstTry` (các test khác xanh vì lần làm lại tới sau lần đầu) |
| 3 | C: `lesson.scoredIds - session.omitted.keys - refused` | `lesson.scoredIds - session.omitted.keys` | `oneRejected_leavesTheScore`, `everyQuestionRejected_hasNoScore`, `omittedAndTheRestRejected_hasNoScore`, `rejectedAgain_staysRejected` |
| 4 | C: `changesLesson = passed` | `changesLesson = true` | `everyQuestionRejected_hasNoScore`, `omittedAndTheRestRejected_hasNoScore`, `rejectedInOmitted_hasNoScore`, `everyQuestionOmittedForMissingFiles_doesNotPass` |
| 5 | C: `session.omitted[it] == OmitReason.SCREEN_READER` | `it in session.omitted` | `everyQuestionOmittedForMissingFiles_doesNotPass` |
| 6 | S: `return known.refusal ?: AttemptStatus.Duplicate` | `return AttemptStatus.Duplicate` | `rejectedAgain_staysRejected` |
| 7 | S: `session.firstTries().size != session.exerciseCount` | `session.firstTries().isEmpty()` | `incompleteSession_hasNoResult_untilTheRestArrives`, `sentOneByOne_followsTheLatestCount`, `retryReceivedFirst_isNotTheFirstTry`, `sessionWithNothingRecorded_countsAsStudied`, `everyQuestionOmittedForScreenReader_passesWithoutScore`, `rejectedInOmitted_hasNoScore`, `everyQuestionOmittedForMissingFiles_doesNotPass` |
| 8 | S: `synchronized(lock) { work() }` | `work()` | `concurrentCopies_areRecordedOnce`, đỏ 5 trên 5 lần chạy |
| 9 | S: `networkFailures.reportNetworkFailure(SOURCE)` | xóa dòng | `networkFailure_isReported`, `lostAnswer_isRecordedAnyway` |
| 10 | P: `previous.isDone -> copy(state = LessonState.AVAILABLE, lockReason = null)` | xóa dòng | `passing_opensTheNextLesson`, `lowerScoreLater_keepsPassedAndBestScore`, `everyQuestionOmittedForScreenReader_passesWithoutScore`, `sessionOfAnotherLesson_isRefused` |
| 11 | L1: `"pinyin": "zhè", "initial": "zh", "final": "e", "tone": 4` | `"tone": 3` ở cuối đoạn đó | `tones_matchThePinyin` |
| 12 | M: dòng `@Singleton` | xóa dòng | `fakeServer_isSingleton` |
| 13 | M: `FakePathRepository(server)` | `NoServerPathRepository()` kèm import | `repositories_shareOneServer` |
| 14 | C: `sameQuestion.first()` | `sameQuestion.last()` (như `associateBy`) | `secondFirstTry_doesNotReplaceTheFirst` |
| 15 | S: `sessions.values.firstNotNullOfOrNull { it.attempts[result.attemptId] }` | `session.attempts[result.attemptId]` | `attemptOfAnotherSession_isDuplicateAndNotCounted` |
| 16 | S: `session.lessonId == lesson.id` | `true` | `sessionOfAnotherLesson_isRefused` |
| 17 | S: `planned != null && !planned.afterWork` | `planned != null` | `lostAnswer_isRecordedAnyway` |
| 18 | S: `if (conditions.takeWithheldResult()) null else resultOf(` | `resultOf(` | `withheldResult_comesWithTheNextSubmission` |
| 19 | S: `session.streakIncreased == null && ` | xóa đoạn này | `smallerCallAfterTheWhole_stillHasTheResult` |
| 20 | S: `progress.study(today(), session.minutes())` | `(verdict.changesLesson && progress.study(today(), session.minutes()))` | `sessionWithNothingRecorded_countsAsStudied` |
| 21 | S: dòng `if (known != null) return ...` | thêm ngay trước nó dòng `if (known != null) session.attempts[result.attemptId] = ReceivedAttempt(result, known.refusal)` | `sameAttemptWithOtherContent_keepsTheFirst`, `attemptOfAnotherSession_isDuplicateAndNotCounted` |
| 22 | L1: `"answer": ["a"]` (câu `e02`) | `"answer": ["b"]` | `chooseMeaning_answerIsTheAskedWord` |
| 23 | L2: `"pinyin": "xué", "initial"` (từ `w_xuesheng`) | `"pinyin": "xúe", "initial"` | `toneMarks_areOnTheRightVowel` |
| 24 | `path.json`: `"mainTones": [1, 5]` | `"mainTones": [1, 1]` | `mainTones_matchTheWordInTheLesson` |

**Ngoại lệ viết test trước:** `StagingApiModuleTest` vào commit code vì gọi hàm chưa có (bước 1). Đột biến 12 và 13 chứng minh nó bắt được lỗi. `ApiBindingsSourceTest`, `ProductionModulesTest` là test có sẵn, xanh trước và sau.

### 4.1. Chạy thử

Chạy ngày 2027-01-02 trên máy dev (macOS), ở bản sao có đủ code của plan T-003 (chưa merge). Mọi file chép bằng máy từ chính plan này. Sau rà soát độc lập, code và test đổi, nên các dòng đầu bảng là của lần chạy lại với bản cuối; dòng nào là của bản trước rà soát thì ghi rõ.

| Việc | Lệnh | Kết quả |
| --- | --- | --- |
| Khung của bước 1 và test | `./gradlew :core:api-fake:testDebugUnitTest --continue` | 52 test, 52 đỏ |
| Code đủ | Lệnh trên | Xanh, 52 test |
| Code đủ, `path.json` chưa có `mainTones` | Lệnh trên | Đúng một test đỏ: `mainTones_matchTheWordInTheLesson` |
| `FakeServer.kt`, `FakeScoring.kt` và JSON của bản trước rà soát, test của bản cuối | Lệnh trên | Đúng 5 test đỏ: `secondFirstTry_doesNotReplaceTheFirst`, `attemptOfAnotherSession_isDuplicateAndNotCounted`, `sessionOfAnotherLesson_isRefused`, `lostAnswer_isRecordedAnyway`, `withheldResult_comesWithTheNextSubmission`. Sáu test thêm còn lại xanh vì code cũ đã đúng; đột biến 2, 19 đến 23 chứng minh chúng bắt được lỗi |
| Định dạng | `./gradlew :core:api-fake:ktlintCheck :app:ktlintCheck` | Qua. Một chỗ xuống dòng trong `FakeScoring.kt` làm lần trước đó đỏ, đã sửa ngay trong plan |
| Test của `:app` | `./gradlew :app:testStagingDebugUnitTest --tests '*StagingApiModuleTest'` | Xanh, 2 test. `ApiBindingsSourceTest` (1 test) và `ProductionModulesTest` (3 test) cũng xanh, chạy lại ở bản có `mainTones` |
| `StagingApiModuleTest` khi `StagingApiModule` còn bản của T-003 (bản trước rà soát) | Lệnh trên | Đỏ vì không biên dịch được: thiếu `fakeServer`, hai hàm kia chưa nhận tham số. Đỏ ở câu khẳng định thì xem đột biến 12, 13 |
| 24 đột biến | Đột biến 12, 13: `:app`, chỉ `*StagingApiModuleTest`; còn lại: `./gradlew :core:api-fake:testDebugUnitTest --rerun` | Đủ 24 đột biến đỏ. Đột biến 8 chạy 5 lần, đỏ cả 5. Đột biến 1 tới 23 chạy trước khi thêm `mainTones`, chưa chạy lại; đột biến 24 chạy sau |
| Bản staging debug (bản trước rà soát) | `./gradlew :app:assembleStagingDebug`, rồi `unzip -l` | Qua; APK có đủ ba file `fake-api/*.json` |
| Bản staging release (bản trước rà soát) | `./gradlew :app:assembleStagingRelease`, rồi `unzip -l` | Qua; APK có đủ ba file `fake-api/*.json`. R8 bỏ hết code dùng chúng, xem dưới |
| Test có sẵn | `scripts/existing-tests.py <plan>` | 0 test ở code của T-003, khớp mục 3.5. Ở bản sao có code của plan này: 5 test, plan đã nhắc tới cả 5 |

**R8 với lớp `@Serializable` vẫn chưa được kiểm.** Chưa màn nào gọi `PathRepository` hay `LessonRepository`, nên R8 bỏ cả `ContractReader`, `FakeServer` và `StagingApiModule` khỏi bản release (có tên trong `usage.txt`). Build qua không chứng minh việc đọc JSON chạy được trên bản rút gọn. Ticket đầu tiên có màn gọi một trong hai repository phải mở thử bản release.

**Cổng chất lượng:** `scripts/check.sh` qua ở bản sao có code của T-003, T-004, T-018 (bản sau rà soát): 2662 test, 0 lỗi, 102 ảnh không đổi. Sau lần đó chỉ đổi chữ `whyWrong` của câu `e02` ở bài 1, theo tiêu chí cuối của KB-13.

**Chưa chạy:** app trên máy thật.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm 7, module core dùng chung. Mức Cao, không tính tổng. Không chạm điểm 8: JSON chỉ dùng cách đặt tên theo thư mục phiên bản mà ADR-0015 và `AssetPath` đã có, không đưa file nào lên R2.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | `:core:api-fake` và `:app`, giao diện công khai mới cho test của các ticket sau |
| B. Độ rõ của yêu cầu | 1 | Luật chấm có trong hợp đồng; vài ca biên plan tự chốt (cuối bước 4) |
| C. Khả năng kiểm chứng tự động | 1 | Mọi luật có unit test; nghĩa tiếng Việt và Hán Việt chỉ người đọc kiểm được |
| D. Ảnh hưởng chéo | 2 | T-005, T-011, T-015, T-018 dùng dữ liệu và lớp này; sửa `StagingApiModule` của T-003 |
| E. Độ mới của kỹ thuật | 1 | Kotlin thuần và coroutines; tài nguyên Java trong module thư viện là biến thể nhỏ |
| **Tổng** | 8 | **Mức: Cao** (do điểm chặn) |

## 6. Ảnh hưởng chéo

- **File dùng chung bị chạm:** `StagingApiModule.kt`. T-005 thêm module riêng cho `LocalAssetSource`, không cần sửa file này.
- **Test quét mã nguồn có sẵn:** `LocalRemoteValuesSourceSetTest` và các test `...SourceSetTest` quét `app/src/` tìm ký hiệu quảng cáo và Remote Config; file mới không có ký hiệu đó.
- **Task có thể chạy song song:** T-002, T-006, T-007, T-008, T-011, T-018 không sửa file nào ở mục 3.2. T-018 merge trước thì staging của nó từ lỗi "chưa có máy chủ" thành có dữ liệu sau task này, không phải sửa gì.
- **Cho ticket sau** (chi tiết ở cuối bước 5): T-018 và T-020 có test chạm bài khóa không vào bài; ticket đầu tiên có màn gọi repository mở thử bản release, vì R8 chưa được kiểm.
- **Hợp đồng:** dòng về đường dẫn file ở mục 2 được sửa ở bước 6 của plan T-003 để nhận thư mục phiên bản `v1/` mà JSON mẫu dùng. T-003 merge mà chưa có dòng đó thì dừng, báo.
- **Đề xuất thứ tự chạy:** sau T-003, trước T-005, T-015.

## 7. Điều kiện dừng riêng

- Chữ ký của `:core:api` sau khi T-003 merge khác bản mà plan này dựa vào tới mức phải đổi luật chấm hay thêm API cho `:core:api`: dừng. Chỉ đổi tên hay thứ tự tham số thì sửa theo.
- Phải cho `:core:api-fake` vào classpath của production, hay nới `ProductionModulesTest`, mới qua: dừng.
- Phải đổi luật ở mục 5 của hợp đồng để test qua: dừng.

## 8. Câu hỏi cho người duyệt

1. Lúc chưa đạt, bản giả đổi `lockReason` của bài sau sang `score_too_low`. Ticket không nhắc, hợp đồng có giá trị này. Đề xuất: làm, để T-018 thấy cả hai lý do trên staging. **Trả lời:** có (AI theo ADR-1008, 2027-01-02).
2. Bài đang khóa vẫn lấy được bằng `loadLesson`. Đề xuất: giữ vậy, vì hợp đồng chưa có mã lỗi; đặt mã lỗi là việc của backend. Bù lại, T-018 và T-020 phải có test chạm bài khóa không vào bài (cuối bước 5). **Trả lời:** có (AI theo ADR-1008, 2027-01-02).
3. Nghĩa và Hán Việt trong bài mẫu do AI soạn theo bảng ở `docs/research/design-screens.md`, chưa có giáo viên duyệt. Đề xuất: chấp nhận cho staging; điều kiện phát hành ở mục 9 của spec đã cấm đưa vào bản phát hành. **Trả lời:** có (AI theo ADR-1008, 2027-01-02).

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-02.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-02, phiên bản plan 1

- **Kết quả:** đã merge (0b8a5b4)
- **Nhánh, PR:** `claude/T-004-may-chu-gia`, PR #16
- **Đã làm:** máy chủ giả chỉ có ở staging, JSON mẫu của một lộ trình và hai bài; 13 file, đúng mục 3.2
- **Test viết trước:** 52 test mới ở d6ae883, 52 đỏ đúng lý do. Code ở 3402474 không sửa test; `StagingApiModuleTest` đi cùng code theo ngoại lệ plan đã ghi
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 3 ghi chú
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2780 test, 113 ảnh không đổi, `:app:assembleStagingRelease` qua, `ProductionModulesTest` xanh; 24/24 đột biến đỏ
- **Lệch so với plan:** Không có
- **Việc còn lại:** `FakeProgress.kt:84`, bài `SKIPPED` học lại mà chưa đạt thì thành `FAILED`; chốt khi làm thi vượt
- **Cần người xem:** nội dung tiếng Trung và Hán Việt của bài mẫu do AI soạn, chưa có giáo viên duyệt
