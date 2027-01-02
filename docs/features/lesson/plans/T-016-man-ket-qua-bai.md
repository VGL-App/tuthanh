---
ticket: T-016
title: Màn kết quả bài
status: draft
version: 1
risk_score: 8
risk_level: high
token_estimate: 15M
blocking_points: [core]
run_order:
reviewer:
cross_reviewer:
approved_at:
lane:
---

# PLAN T-016: MÀN KẾT QUẢ BÀI

## 1. Tóm tắt

Vẽ màn cuối bài trong `:feature:lesson` từ trạng thái `LessonUiState.Finished` mà T-015 đã có: điểm, đạt hay chưa, câu sai, từ mới, gửi lại, bài tiếp theo. Toàn bộ code, test và khung nằm trong plan, đã chạy thử (mục 4.1): 55 test mới, trong đó 12 screenshot test, và 68 đột biến đối chứng. Chưa nơi nào mở màn này; T-017 nối nó vào bài học.

**Nền.** `origin/main` sau khi T-015, T-022 và T-013 đã merge; T-016 chạy cuối trong bốn ticket. T-022 sửa `QuestionParts.kt` của `:core:exercise`, ngay trên dòng mà plan này sửa; T-013 dựng trên T-022, cùng module. Bản chạy thử đứng trên `488b774`: nhánh chính `b478376` cộng bản thử của ba plan đó, đúng thứ tự trên. Chỉ bắt đầu task khi đủ hai điều:

- Plan của T-015, T-022 và T-013 ở trạng thái `done`, code của chúng đã có trên `origin/main`.
- Các khối `diff` ở mục 3.1 áp được nguyên văn. Code lúc merge khác đi ở đúng các dòng đó thì theo mục 7.

## 2. Hiểu yêu cầu

Ticket làm phần lát 1 của ba kịch bản trong `features/lesson/spec.md`. Thiết kế: `docs/features/lesson/design/`, bốn ảnh `LessonResultScreen_passed_light`, `LessonResultScreen_passed_dark`, `LessonResultScreen_failed_light`, `LessonResultScreen_submit-error_light` và số liệu cùng tên trong `design/context/`.

| Kịch bản | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| KB-36 | Máy chủ đã trả lời thì điểm, đạt hay chưa, bài tiếp theo theo máy chủ | T-015 đã thay số trong `Finished`; màn chỉ vẽ `Finished` |
| KB-36 | Đang chờ: điểm app tự tính, chưa có nút vào bài sau, chưa báo lỗi, "Về lộ trình" bấm được | Nút chính ghi "Đang gửi kết quả", có vòng chờ, không bấm được |
| KB-36 | 12 trên 13 câu ghi 92%; từ mới liệt kê chữ, pinyin, nghĩa; nút chính ghi tên bài tiếp theo | Điểm làm tròn xuống |
| KB-36 | Bài sau cần gói hay không còn bài nào: nút chính là "Về lộ trình" | `openLesson` là `null`; khi đó chỉ có một nút |
| KB-36 | Bài chỉ có thẻ: đạt, không ghi phần trăm | `LessonOutcome.Studied` |
| KB-37 | Thấy điểm, ngưỡng, còn thiếu bao nhiêu, các câu sai; "Học lại bài"; "Về lộ trình" | Ngưỡng làm tròn lên khi chưa đạt, nên 79,9% không bao giờ trông như đủ. Ngoại lệ khi máy chủ dùng ngưỡng khác: mục 3.1 |
| KB-37 | `score` là `null`, `passed` là `false`: chưa tính được điểm, không phần trăm, có nút làm lại | `LessonOutcome.NotScored`, vẽ bằng `StateMessage`, không kèm danh sách nào |
| Ticket, KB-36 | Gửi lỗi, hay `lessonResult` là `null`: vẫn thấy điểm, có "Gửi lại", không nói bài sau đã mở | T-015 gộp cả hai thành `ResultDelivery.NotSent` |
| KB-43 | 360 x 640, chữ 200% cùng cỡ chữ Hán lớn nhất, xoay ngang, chế độ tối, trình đọc màn hình | Cỡ chữ Hán lớn nhất là 1,3 lần |

Các tiêu chí khác của KB-36 và KB-37 để lại cho lát sau theo bảng ở mục 9 của spec: thẻ điểm nói, câu nói sau câu tính điểm cuối, phần kiểu đề, vòng ôn câu sai, giữ điểm cao nhất, giữ chỗ dở.

## 3. Giải pháp

### 3.1. Cách làm

File mới viết đúng nguyên văn bằng Write. File có sẵn sửa bằng Edit theo khối `diff`: dòng `-` là chữ cũ, dòng `+` là chữ mới, các dòng khác giữ nguyên.

**Sửa code có sẵn.**

- **`Finished.wrongQuestions` đổi kiểu**, từ `List<Exercise>` sang `List<WrongQuestion(number, type, words)>`. Màn không có bảng từ của bài nên không tự tìm được chữ và nghĩa, và không biết số câu.
  - `number` là con số người học đã thấy trên thanh tiến độ, như "6/14", nhớ lại lúc câu hiện ra (`LessonAttempt.enteredId`). Không tính lại từ vị trí trong bài: câu đã bỏ không được đếm, và câu quay lại sau "Tải lại bài" (KB-11) được hỏi sau các thẻ vốn đứng sau nó.
  - `words` là mọi từ mà câu hỏi tới (`wordIds`), xếp theo chỗ gặp đầu tiên trong câu của đề: `context` rồi tới `statement` tiếng Trung. Từ không có trong câu nào đứng cuối. Từ có trong câu mà không được hỏi thì không hiện.
- **`Word.toneSyllables` và `guardedTap` của `:core:exercise` thành công khai.** Chỉ bỏ chữ `internal` (và thêm một dòng chú thích), không đổi hành vi. Màn dùng lại để không chép phần đổi âm tiết và phần chặn chạm hai lần.

**Quyết định đã chọn.**

- **Số bài:** dữ liệu không có số thứ tự bài, nên chữ dùng tên bài: "Đạt bài: Đây là cái gì?", "Học bài tiếp: Người Trung Quốc", và "Học lại bài".
- **Làm tròn:** điểm luôn làm tròn xuống bằng `shownPercent`. Ngưỡng làm tròn lên khi chưa đạt, làm tròn xuống khi đạt, để hai số không mâu thuẫn với kết luận khi ngưỡng có phần lẻ.
- **Máy chủ dùng ngưỡng khác ngưỡng của bài trên máy** (ngưỡng đã đổi sau khi tải bài): kết luận theo máy chủ. Đạt mà điểm thấp hơn ngưỡng trên máy, hay chưa đạt mà điểm từ ngưỡng đó trở lên, thì chỉ hiện điểm và kết luận: bỏ dòng "Cần đạt từ", thước điểm và "Cần thêm". So bằng số chính xác, không bằng số đã làm tròn. Theo `design/README.md`, mục 2.3.
- **Gửi lỗi:** thẻ "Chưa gửi được kết quả", "Hãy gửi lại trước khi rời màn này, nếu không kết quả lượt này sẽ mất." Lát 1 chưa có hàng chờ nên không được nói "đã giữ trên máy" như ảnh thiết kế. Thẻ ở lại trong lúc gửi lại, để màn không nhảy.
- **Chưa đạt mà đang chờ hay gửi lỗi** thì chưa mời học lại: nút chính là vòng chờ hay "Gửi lại". Học lại lúc này làm mất kết quả.
- **Đạt thì không liệt kê câu sai.** Danh sách câu sai tính trên máy, máy chủ có thể đã bỏ một câu, nên có thể có 100% mà danh sách không rỗng.
- **Câu bị máy chủ từ chối vẫn nằm trong danh sách câu sai khi chưa đạt.** Chấp nhận ở lát 1: câu đó đúng là người học đã trả lời sai, chỉ không tính vào điểm.
- **Câu hỏi nhiều từ** hiện đủ các từ, mỗi từ kèm pinyin của nó, hết chỗ thì xuống dòng. Nghĩa nối bằng "; " vì một nghĩa có thể có dấu phẩy. Thiếu cách đọc của một âm tiết thì không vẽ thanh nào, như `WordRow`.
- **Dạng bài app chưa biết tên** ghi "Câu 5", không ghi dạng bài. Câu không có từ nào thì hàng chỉ có dòng đó.
- **Chặn chạm nhầm nút sau:** nút không nhận chạm trong 500 ms từ lúc hiện ra hay đổi chữ, vì nút "Tiếp tục" của câu cuối và "Gửi lại" nằm đúng chỗ của nút sau.
- **Chặn rời màn hai lần:** `guardedTap` không chặn lần chạm thứ hai trên cùng một nút. "Học bài tiếp", "Học lại bài" và "Về lộ trình" dùng chung một chốt (`rememberLeaveOnce`): chạm một nút xong thì cả ba không nhận chạm trong 1 giây, dài hơn 700 ms chuyển màn mặc định của Navigation Compose. Chốt tự mở lại, để người học bấm quay lại giữa chừng không gặp nút chết. "Gửi lại" không cần: ViewModel bỏ qua lần thứ hai.
- **Nút ghim đáy, phần trên cuộn.** Khối nút cao nhất 60% khung rồi tự cuộn, để khung rất thấp với chữ 200% vẫn còn chỗ cho kết quả. Màn tự chừa lề hệ thống (`windowInsets`).
- **Trình đọc màn hình:** hai vùng `liveRegion` luôn có mặt, một cho kết quả, một cho việc gửi. Trình đọc chỉ đọc thay đổi của vùng nó đã biết, nên vùng kết quả mang chữ chung "Kết quả bài" trong 500 ms đầu rồi mới đổi sang kết quả. Vùng gửi đổi chữ ở mỗi bước, nên lỗi lặp lại vẫn là một thay đổi. Lần gửi đầu không báo gì, và khi chưa có gì để nói thì vùng gửi không mang `contentDescription`, kể cả chuỗi rỗng: chuỗi rỗng vẫn là một điểm dừng, không có tiếng. Câu đọc nối bằng dấu chấm, trừ khi phần trước đã có dấu kết câu ("Đây là cái gì?").

**Khung ngang.** Ở 640 x 360, dải kết quả cao hơn phần còn lại phía trên nút, nên lúc mới mở phải cuộn mới thấy hết điểm (ảnh `LessonResultScreen_passed_landscape`). KB-43 đòi cuộn được tới hết và nút bấm được, không đòi thấy hết ngay; trình đọc vẫn nghe đủ điểm.

**Khác thiết kế, có chủ ý:**

1. Tên bài thay cho số bài, ở dải kết quả và ở nút.
2. Không có thẻ điểm nói (lát 7 và 8), nên danh sách từ mới nằm cao hơn 88 dp.
3. Không có dòng của phần kiểu đề trong các câu sai (lát 6).
4. Chữ của thẻ gửi lỗi, như trên.
5. Ảnh không vẽ thanh trạng thái và thanh điều hướng của hệ thống.
6. Điểm của máy chủ trái với ngưỡng trên máy thì không có dòng ngưỡng hay thước điểm.

Ý 1, 4 và 6 đã ghi ở `design/README.md`, mục 2.3.

**Chữ hiển thị** ở file riêng `strings_lesson_result.xml`, để không đụng file chữ của T-017. So với `design/README.md`:

- Khóa đã có nhưng đổi chữ, đúng nguyên văn cột "Làm theo spec" của mục 2.3: `lesson_result_passed_title`, `lesson_result_failed_title`, `lesson_result_retake`, `lesson_result_next_lesson` (tên bài thay số bài), `lesson_result_submit_error_message` (chưa có hàng chờ).
- Khóa mới, ảnh thiết kế không có, chữ đã ghi ở `design/README.md`, mục 2.1, và plan dùng đúng nguyên văn: `lesson_result_description`, `lesson_result_mistake_number`, `lesson_result_type_choose_meaning`, `lesson_result_type_true_false`, `lesson_result_not_scored_title`, `lesson_result_not_scored_message`, `lesson_result_sending`, `lesson_result_sent`.
- Chữ của thước điểm dùng khóa `result_gauge_*` có sẵn của `:core:designsystem`, không khai báo `lesson_result_gauge_*`.

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt`:

```diff
--- a/core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt
+++ b/core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt
@@ -55,5 +55,6 @@ internal fun QuestionOption(question: Question<*>, optionId: String, content: @C
     )
 }
 
-internal val Word.toneSyllables: List<ToneSyllable>
+/** The reading of a word, for the components that draw it. */
+val Word.toneSyllables: List<ToneSyllable>
     get() = syllables.map { ToneSyllable(hanzi = it.hanzi, pinyin = it.pinyin, tone = Tone.of(it.tone)) }
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TapGuard.kt`:

```diff
--- a/core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TapGuard.kt
+++ b/core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TapGuard.kt
@@ -17,7 +17,7 @@ internal const val TAP_GUARD_MILLIS = 500L
 
 /** [onTap], ignored for [TAP_GUARD_MILLIS] from the moment any of [meaning], what the button stands for, changes. */
 @Composable
-internal fun guardedTap(vararg meaning: Any?, onTap: () -> Unit): () -> Unit {
+fun guardedTap(vararg meaning: Any?, onTap: () -> Unit): () -> Unit {
     val isOpen = remember(*meaning) { mutableStateOf(false) }
     LaunchedEffect(isOpen) {
         delay(TAP_GUARD_MILLIS)
```

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonUiState.kt`:

```diff
--- a/feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonUiState.kt
+++ b/feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonUiState.kt
@@ -1,6 +1,5 @@
 package com.vglstudio.tuthanh.feature.lesson
 
-import com.vglstudio.tuthanh.core.api.Exercise
 import com.vglstudio.tuthanh.core.api.NextLesson
 import com.vglstudio.tuthanh.core.api.Word
 import com.vglstudio.tuthanh.core.exercise.question.LessonSounds
@@ -43,11 +42,17 @@ sealed interface LessonUiState {
         val outcome: LessonOutcome,
         val delivery: ResultDelivery,
         /** Questions whose first answer was wrong, in the order of the lesson. */
-        val wrongQuestions: List<Exercise>,
+        val wrongQuestions: List<WrongQuestion>,
         val newWords: List<Word>,
     ) : LessonUiState
 }
 
+/**
+ * [number] is the one that the bar at the top showed with the question. [type] is one of `ExerciseTypes`. [words] are
+ * all those it asks about, in the order of its sentences; empty if it names none.
+ */
+data class WrongQuestion(val number: Int, val type: String, val words: List<Word>)
+
 /** Worked out by the app until the server has answered, then always what the server said. */
 sealed interface LessonOutcome {
     /** [percent] is exact. Show it with `shownPercent`. */
```

Sửa từ khung ở commit test (cuối mục 4):

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt`:

```diff
--- a/feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt
+++ b/feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt
@@ -2,8 +2,11 @@ package com.vglstudio.tuthanh.feature.lesson
 
 import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
 import com.vglstudio.tuthanh.core.api.AttemptOutcome
+import com.vglstudio.tuthanh.core.api.Exercise
 import com.vglstudio.tuthanh.core.api.Lesson
 import com.vglstudio.tuthanh.core.api.LessonResult
+import com.vglstudio.tuthanh.core.api.Statement
+import com.vglstudio.tuthanh.core.api.TrueFalseExercise
 import com.vglstudio.tuthanh.core.exercise.question.LessonSounds
 import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
 import com.vglstudio.tuthanh.core.exercise.run.LessonRun
@@ -21,8 +24,13 @@ internal class LessonAttempt(
     /** Ends with this go at the lesson, so nothing of it reaches the next one. */
     val scope: CoroutineScope,
 ) {
-    /** The question whose files were asked for last. */
+    /** The question whose files were asked for last. Set it while [run] is at that question: its number is kept. */
     var enteredId: String? = null
+        set(value) {
+            field = value
+            if (value != null) shownNumbers[value] = run.state.value.progress.current
+        }
+    private val shownNumbers = mutableMapOf<String, Int>()
     var askingToExit = false
     var reloading = false
 
@@ -63,10 +71,39 @@ internal class LessonAttempt(
         passScore = lesson.passScore,
         outcome = outcome(settled),
         delivery = delivery(),
-        wrongQuestions = emptyList(),
+        wrongQuestions = wrongQuestions(settled),
         newWords = lesson.newWordIds.mapNotNull { lesson.words[it] },
     )
 
+    /**
+     * Numbered as the progress was. The place in the lesson is not enough: dropped questions do not count, and one
+     * that came back with "Tải lại bài" was asked after the cards behind it.
+     */
+    private fun wrongQuestions(settled: SettledLesson): List<WrongQuestion> {
+        val wrong = settled.submission.results
+            .filter { it.tryNumber == 1 && it.outcome == AttemptOutcome.WRONG }
+            .map { it.exerciseId }
+            .toSet()
+        return lesson.exercises.filter { it.id in wrong }.map { exercise ->
+            WrongQuestion(
+                number = shownNumbers.getValue(exercise.id),
+                type = exercise.type,
+                words = exercise.askedWordIds().mapNotNull { lesson.words[it] },
+            )
+        }
+    }
+
+    /** As its sentences have them. A word that is in none of them comes last. */
+    private fun Exercise.askedWordIds(): List<String> {
+        val tokens = if (this is TrueFalseExercise) {
+            context?.lines.orEmpty().flatMap { it.tokens } + (statement as? Statement.Chinese)?.tokens.orEmpty()
+        } else {
+            emptyList()
+        }
+        val inSentences = tokens.mapNotNull { it.wordId }.filter { it in wordIds }
+        return (inSentences + wordIds).distinct()
+    }
+
     /**
      * Spec lesson, section 6. A lesson without a percentage leaves `score` out. [lessonId] is the one of the
      * destination, as in the other events.
```

`feature/lesson/src/main/res/values-vi/strings_lesson_result.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="lesson_result_description">Kết quả bài</string>
    <string name="lesson_result_passed_title">Đạt bài: %1$s</string>
    <string name="lesson_result_score_label">điểm bài</string>
    <string name="lesson_result_score_required">Cần đạt từ %1$d%%</string>
    <string name="lesson_result_failed_title">Chưa đạt bài: %1$s</string>
    <string name="lesson_result_failed_gap">Cần thêm %1$d%%</string>
    <plurals name="lesson_result_new_words">
        <item quantity="other">%1$d từ mới</item>
    </plurals>
    <plurals name="lesson_result_mistakes">
        <item quantity="other">%1$d câu sai</item>
    </plurals>
    <string name="lesson_result_mistake_source">Câu %1$d, %2$s</string>
    <string name="lesson_result_mistake_number">Câu %1$d</string>
    <string name="lesson_result_type_choose_meaning">chọn nghĩa</string>
    <string name="lesson_result_type_true_false">đúng hay sai</string>
    <string name="lesson_result_not_scored_title">Chưa tính được điểm</string>
    <string name="lesson_result_not_scored_message">Máy chủ chưa ghi nhận được câu trả lời của lượt này. Học lại bài để có điểm nhé.</string>
    <string name="lesson_result_sending">Đang gửi kết quả</string>
    <string name="lesson_result_sent">Đã gửi kết quả</string>
    <string name="lesson_result_submit_error_title">Chưa gửi được kết quả</string>
    <string name="lesson_result_submit_error_message">Hãy gửi lại trước khi rời màn này, nếu không kết quả lượt này sẽ mất.</string>
    <string name="lesson_result_resend">Gửi lại</string>
    <string name="lesson_result_retake">Học lại bài</string>
    <string name="lesson_result_next_lesson">Học bài tiếp: %1$s</string>
    <string name="lesson_result_back_to_path">Về lộ trình</string>
</resources>
```

`feature/lesson/src/main/res/values/strings_lesson_result.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="lesson_result_description">Lesson result</string>
    <string name="lesson_result_passed_title">Lesson passed: %1$s</string>
    <string name="lesson_result_score" translatable="false">%1$d%%</string>
    <string name="lesson_result_score_label">lesson score</string>
    <string name="lesson_result_score_required">%1$d%% or more needed</string>
    <string name="lesson_result_failed_title">Lesson not passed yet: %1$s</string>
    <string name="lesson_result_failed_gap">%1$d%% more to go</string>
    <plurals name="lesson_result_new_words">
        <item quantity="one">%1$d new word</item>
        <item quantity="other">%1$d new words</item>
    </plurals>
    <plurals name="lesson_result_mistakes">
        <item quantity="one">%1$d mistake</item>
        <item quantity="other">%1$d mistakes</item>
    </plurals>
    <string name="lesson_result_mistake_source">Question %1$d, %2$s</string>
    <string name="lesson_result_mistake_number">Question %1$d</string>
    <string name="lesson_result_type_choose_meaning">choose the meaning</string>
    <string name="lesson_result_type_true_false">true or false</string>
    <string name="lesson_result_not_scored_title">No score yet</string>
    <string name="lesson_result_not_scored_message">The server could not record your answers this time. Retake the lesson to get a score.</string>
    <string name="lesson_result_sending">Sending your result</string>
    <string name="lesson_result_sent">Your result has been sent</string>
    <string name="lesson_result_submit_error_title">Your result has not been sent</string>
    <string name="lesson_result_submit_error_message">Resend it before you leave this screen, or this result will be lost.</string>
    <string name="lesson_result_resend">Resend</string>
    <string name="lesson_result_retake">Retake lesson</string>
    <string name="lesson_result_next_lesson">Next lesson: %1$s</string>
    <string name="lesson_result_back_to_path">Back to path</string>
</resources>
```

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultScreen.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.component.InfoCardStyle
import com.vglstudio.tuthanh.core.designsystem.component.PinyinText
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneMarker
import com.vglstudio.tuthanh.core.designsystem.component.WordRow
import com.vglstudio.tuthanh.core.designsystem.component.hanziInText
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.question.guardedTap
import com.vglstudio.tuthanh.core.exercise.question.toneSyllables
import kotlinx.coroutines.delay

/**
 * The end of a lesson: everything it shows comes from [result]. The buttons stay, the rest scrolls. Until the server
 * has answered there is no way on to the next lesson.
 */
@Composable
internal fun LessonResultScreen(
    result: LessonUiState.Finished,
    onSendAgain: () -> Unit,
    onLearnAgain: () -> Unit,
    onNextLesson: (NextLesson) -> Unit,
    onBackToPath: () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) {
    Surface(
        modifier = modifier.fillMaxSize().testTag(LessonResultTestTags.SCREEN),
        color = MaterialTheme.colorScheme.background,
    ) {
        BoxWithConstraints(modifier = Modifier.windowInsetsPadding(windowInsets)) {
            val maxActionsHeight = maxHeight * ACTIONS_MAX_SHARE
            Column {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .testTag(LessonResultTestTags.CONTENT),
                    // Only the message without a score is lower than the space there is and wants its middle.
                    verticalArrangement = if (result.outcome == LessonOutcome.NotScored) {
                        Arrangement.Center
                    } else {
                        Arrangement.Top
                    },
                ) {
                    Verdict(result)
                    if (result.outcome != LessonOutcome.NotScored) {
                        DeliveryNotice(result.delivery)
                        Details(result)
                    }
                }
                Column(
                    modifier = Modifier
                        .heightIn(max = maxActionsHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.md, vertical = Spacing.sm)
                        .testTag(LessonResultTestTags.ACTIONS),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    Actions(result, onSendAgain, onLearnAgain, onNextLesson, onBackToPath)
                }
            }
        }
    }
}

/**
 * The score and what it means, read by itself when the screen opens and again when the server changes it. A screen
 * reader only reads what changes in a live region it already knows, so the result comes into it a moment later.
 */
@Composable
private fun Verdict(result: LessonUiState.Finished) {
    val verdict = verdictOf(result)
    val opening = stringResource(R.string.lesson_result_description)
    var isKnown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(LIVE_REGION_KNOWN_MILLIS)
        isKnown = true
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(LessonResultTestTags.VERDICT)
            .saysChanges(if (isKnown) verdict.spoken else opening, isHeading = true),
    ) {
        VerdictLook(verdict, tones = tonesOf(result.newWords.take(1)))
    }
}

/**
 * Says that the result has not been sent. It stays while it is sent again, so nothing jumps and a screen reader hears
 * each step, also when it fails once more. The region is always here, as the space above the details.
 */
@Composable
private fun DeliveryNotice(delivery: ResultDelivery) {
    var hasFailed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(delivery) { if (delivery == ResultDelivery.NotSent) hasFailed = true }
    val title = stringResource(R.string.lesson_result_submit_error_title)
    val message = stringResource(R.string.lesson_result_submit_error_message)
    val spoken = when {
        delivery == ResultDelivery.NotSent -> "$title. $message"
        !hasFailed -> null
        delivery == ResultDelivery.Sending -> stringResource(R.string.lesson_result_sending)
        else -> stringResource(R.string.lesson_result_sent)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.mdl)
            .testTag(LessonResultTestTags.DELIVERY)
            .saysChanges(spoken),
    ) {
        if (delivery == ResultDelivery.NotSent || (hasFailed && delivery == ResultDelivery.Sending)) {
            InfoCard(
                icon = painterResource(DesignR.drawable.ic_cloud_off),
                title = title,
                modifier = Modifier.padding(horizontal = Spacing.md).padding(top = Spacing.mdl, bottom = Spacing.md),
                detail = message,
                style = InfoCardStyle.Error,
            )
        }
    }
}

/**
 * One stop for a screen reader that says [spoken], by itself whenever that changes. Null is no stop: even an empty
 * description would be one, without a word. The region stays known, so the first words in it are said.
 */
private fun Modifier.saysChanges(spoken: String?, isHeading: Boolean = false) = clearAndSetSemantics {
    liveRegion = LiveRegionMode.Polite
    if (spoken != null) contentDescription = spoken
    if (isHeading) heading()
}

/**
 * The new words after a pass. Otherwise the questions to look at again; a passed result has none of them, because the
 * list is from the phone and may name an answer that the server left out of the score.
 */
@Composable
private fun Details(result: LessonUiState.Finished) {
    Column(
        modifier = Modifier.padding(start = Spacing.md, end = Spacing.md, bottom = Spacing.mdl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        if (result.outcome.isPassed) {
            if (result.newWords.isNotEmpty()) {
                DetailsTitle(
                    pluralStringResource(R.plurals.lesson_result_new_words, result.newWords.size, result.newWords.size),
                )
            }
            result.newWords.forEach { WordRow(syllables = it.toneSyllables, title = it.meaning) }
        } else {
            val count = result.wrongQuestions.size
            if (count > 0) DetailsTitle(pluralStringResource(R.plurals.lesson_result_mistakes, count, count))
            result.wrongQuestions.forEach { WrongQuestionRow(it) }
        }
    }
}

@Composable
private fun DetailsTitle(text: String) = Text(
    text = text,
    modifier = Modifier.semantics { heading() },
    color = MaterialTheme.colorScheme.onBackground,
    style = MaterialTheme.typography.titleMedium,
)

@Composable
private fun WrongQuestionRow(question: WrongQuestion) {
    val type = when (question.type) {
        ExerciseTypes.CHOOSE_MEANING -> R.string.lesson_result_type_choose_meaning
        ExerciseTypes.TRUE_FALSE -> R.string.lesson_result_type_true_false
        else -> null
    }
    val source = if (type == null) {
        stringResource(R.string.lesson_result_mistake_number, question.number)
    } else {
        stringResource(R.string.lesson_result_mistake_source, question.number, stringResource(type))
    }
    when (question.words.size) {
        0 -> Text(
            text = source,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleSmall,
        )

        1 -> question.words.single().let {
            WordRow(syllables = it.toneSyllables, title = it.meaning, detail = source)
        }

        else -> WordsRow(question.words, source)
    }
}

/**
 * [WordRow] for several words: each with its own pinyin, all on one line as long as there is room, then their meanings
 * in the same order.
 */
@Composable
private fun WordsRow(words: List<Word>, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToneMarker(tones = tonesOf(words))
        Column(modifier = Modifier.weight(1f)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                words.forEach { word ->
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        HanziText(
                            text = word.hanzi,
                            style = AppTheme.textStyles.hanziInline,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        PinyinText(syllables = word.toneSyllables)
                    }
                }
            }
            Text(
                text = hanziInText(words.joinToString("; ") { it.meaning }),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = detail,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * The main button, and below it the way back to the path, which is the main one itself when there is nothing else to
 * do. They take no taps right after they changed: the button of the last question was on the same spot.
 */
@Composable
private fun Actions(
    result: LessonUiState.Finished,
    onSendAgain: () -> Unit,
    onLearnAgain: () -> Unit,
    onNextLesson: (NextLesson) -> Unit,
    onBackToPath: () -> Unit,
) {
    val leaveOnce = rememberLeaveOnce()
    val back = stringResource(R.string.lesson_result_back_to_path)
    val onBack = { leaveOnce(onBackToPath) }
    val openLesson = (result.delivery as? ResultDelivery.Sent)?.openLesson
    val main: Pair<String, () -> Unit>? = when {
        result.delivery == ResultDelivery.Sending -> stringResource(R.string.lesson_result_sending) to {}
        result.delivery == ResultDelivery.NotSent -> stringResource(R.string.lesson_result_resend) to onSendAgain
        !result.outcome.isPassed -> stringResource(R.string.lesson_result_retake) to { leaveOnce(onLearnAgain) }
        openLesson != null -> stringResource(R.string.lesson_result_next_lesson, openLesson.title) to
            { leaveOnce { onNextLesson(openLesson) } }
        else -> null
    }
    val whole = Modifier.fillMaxWidth()
    if (main == null) {
        PrimaryButton(text = back, onClick = guardedTap(onTap = onBack), modifier = whole)
    } else {
        val (text, onClick) = main
        PrimaryButton(
            text = text,
            onClick = guardedTap(text, onTap = onClick),
            modifier = whole,
            loading = result.delivery == ResultDelivery.Sending,
        )
        AppButton(
            text = back,
            onClick = guardedTap(onTap = onBack),
            style = AppButtonStyle.Text,
            modifier = whole,
        )
    }
}

/**
 * Runs what leaves this screen, but not a second time right after: a double tap would open the next lesson twice. It is
 * shared by the buttons, and ends by itself, because the learner can be back here before the screen is gone.
 */
@Composable
private fun rememberLeaveOnce(): (() -> Unit) -> Unit {
    var isLeaving by remember { mutableStateOf(false) }
    LaunchedEffect(isLeaving) {
        if (isLeaving) {
            delay(LEAVING_MILLIS)
            isLeaving = false
        }
    }
    return { leave ->
        if (!isLeaving) {
            isLeaving = true
            leave()
        }
    }
}

/** None when the reading of any syllable is not known, as in [WordRow]. */
internal fun tonesOf(words: List<Word>): List<Tone> {
    val syllables = words.flatMap { it.toneSyllables }
    val tones = syllables.mapNotNull { syllable -> syllable.tone.takeIf { syllable.pinyin.isNotBlank() } }
    return tones.takeIf { it.size == syllables.size }.orEmpty()
}

/** So much of the height at most, so that a large font in a low frame leaves room for the result. */
private const val ACTIONS_MAX_SHARE = 0.6f

/** Compose tells Android about new parts of a screen every 100 ms. */
private const val LIVE_REGION_KNOWN_MILLIS = 500L

/** Navigation Compose fades from one screen to the next in 700 ms, and the old one still takes taps then. */
private const val LEAVING_MILLIS = 1_000L

internal object LessonResultTestTags {
    const val SCREEN = "lesson_result_screen"
    const val CONTENT = "lesson_result_content"
    const val VERDICT = "lesson_result_verdict"
    const val DELIVERY = "lesson_result_delivery"
    const val ACTIONS = "lesson_result_actions"
}
```

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/ResultVerdict.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.ResultBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBandStyle
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGauge
import com.vglstudio.tuthanh.core.designsystem.component.ScoreLine
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.StateMessageStyle
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.exercise.run.shownPercent
import kotlin.math.ceil

internal val LessonOutcome.isPassed: Boolean
    get() = this == LessonOutcome.Studied || (this is LessonOutcome.Scored && passed)

/** What the result says, in the words of the screen. [spoken] is all of it for a screen reader. */
internal sealed interface Verdict {
    val title: String
    val spoken: String

    /** [required] is null when there is no needed score to show. */
    data class Passed(override val title: String, val score: Score?, val required: String?) : Verdict {
        override val spoken = sentences(title, score?.spoken, required)
    }

    /** [gauge] is null when there is no needed score to show. */
    data class Failed(override val title: String, val score: Score, val gauge: Gauge?) : Verdict {
        override val spoken =
            if (gauge == null) sentences(title, score.spoken) else sentences(title, gauge.gap, gauge.spoken)
    }

    data class NotScored(override val title: String, val message: String) : Verdict {
        override val spoken = sentences(title, message)
    }

    data class Score(val value: String, val label: String) {
        val spoken = "$value $label"
    }

    data class Gauge(val score: Int, val required: Int, val gap: String, val spoken: String)
}

/** The name of a lesson can bring its own end, as in "Đây là cái gì?". */
private fun sentences(vararg parts: String?): String =
    parts.filterNotNull().reduce { said, next -> if (said.last() in SENTENCE_ENDS) "$said $next" else "$said. $next" }

private const val SENTENCE_ENDS = ".?!…。？！"

/**
 * The score is rounded down. After a fail the needed score is rounded up, so the one never looks like enough for the
 * other; after a pass it is rounded down too, so 80.5 for a needed 80.5 does not read as 80 of 81.
 *
 * The server decides with its own needed score, which may no longer be the one this lesson came with. When the two
 * disagree about this score, the one of the lesson is left out: it would contradict the verdict.
 */
@Composable
internal fun verdictOf(result: LessonUiState.Finished): Verdict = when (val outcome = result.outcome) {
    is LessonOutcome.Scored -> {
        val score = Verdict.Score(
            value = stringResource(R.string.lesson_result_score, shownPercent(outcome.percent)),
            label = stringResource(R.string.lesson_result_score_label),
        )
        val isLimitKnown = outcome.passed == (outcome.percent >= result.passScore)
        if (outcome.passed) {
            Verdict.Passed(
                title = stringResource(R.string.lesson_result_passed_title, result.title),
                score = score,
                required = if (isLimitKnown) {
                    stringResource(R.string.lesson_result_score_required, shownPercent(result.passScore))
                } else {
                    null
                },
            )
        } else {
            Verdict.Failed(
                title = stringResource(R.string.lesson_result_failed_title, result.title),
                score = score,
                gauge = if (isLimitKnown) gaugeOf(outcome.percent, result.passScore) else null,
            )
        }
    }

    LessonOutcome.Studied -> Verdict.Passed(
        title = stringResource(R.string.lesson_result_passed_title, result.title),
        score = null,
        required = null,
    )

    LessonOutcome.NotScored -> Verdict.NotScored(
        title = stringResource(R.string.lesson_result_not_scored_title),
        message = stringResource(R.string.lesson_result_not_scored_message),
    )
}

@Composable
private fun gaugeOf(percent: Double, passScore: Double): Verdict.Gauge {
    val score = shownPercent(percent)
    val required = ceil(passScore).toInt()
    return Verdict.Gauge(
        score = score,
        required = required,
        gap = stringResource(R.string.lesson_result_failed_gap, required - score),
        spoken = stringResource(DesignR.string.result_gauge_description, score, required),
    )
}

@Composable
internal fun VerdictLook(verdict: Verdict, tones: List<Tone>) = when (verdict) {
    is Verdict.Passed -> ResultBand(
        style = ResultBandStyle.Good,
        label = verdict.title,
        tones = tones,
        labelIcon = painterResource(DesignR.drawable.ic_check),
    ) {
        verdict.score?.let { ScoreLine(value = it.value, label = it.label, detail = verdict.required) }
    }

    is Verdict.Failed -> ResultBand(
        style = ResultBandStyle.Flat,
        label = verdict.title,
        tones = tones,
        labelIcon = painterResource(DesignR.drawable.ic_replay),
        headline = verdict.gauge?.gap,
    ) {
        val gauge = verdict.gauge
        if (gauge == null) {
            ScoreLine(value = verdict.score.value, label = verdict.score.label)
        } else {
            ScoreGauge(score = gauge.score, required = gauge.required)
        }
    }

    is Verdict.NotScored -> StateMessage(
        icon = painterResource(DesignR.drawable.ic_replay),
        title = verdict.title,
        message = verdict.message,
        style = StateMessageStyle.Notice,
    )
}
```

**Trả lại khi có lỗi.** Chưa nơi nào mở màn này: revert commit squash là đủ. Sau khi T-017 đã merge thì sửa tiến.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `feature/lesson/src/main/res/values-vi/strings_lesson_result.xml` | Chữ tiếng Việt |
| Tạo | `feature/lesson/src/main/res/values/strings_lesson_result.xml` | Chữ tiếng Anh |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt` | `Word.toneSyllables` thành công khai |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TapGuard.kt` | `guardedTap` thành công khai |
| Sửa | `feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt` | Câu sai kèm số câu và các từ (khung ở commit test) |
| Tạo | `feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultScreen.kt` | `LessonResultScreen`, thẻ gửi lỗi, câu sai, nút, `LessonResultTestTags` (khung ở commit test) |
| Sửa | `feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonUiState.kt` | `WrongQuestion`, kiểu mới của `Finished.wrongQuestions` |
| Tạo | `feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/ResultVerdict.kt` | Chữ và phần vẽ của kết quả |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultFrameTest.kt` | Test ở mục 4 |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultSamples.kt` | Kết quả mẫu, khung, hàm đo chữ |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultScreenTest.kt` | Test ở mục 4 |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultScreenshotTest.kt` | 12 ảnh chuẩn |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultSpeechTest.kt` | Test ở mục 4 |
| Sửa | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultTest.kt` | Ba test mới, một câu khẳng định đổi (mục 3.5) |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_failed-submit-error_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_failed_dark.png` | Ảnh chuẩn mới |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_failed_large-font_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_failed_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_not-scored_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_passed_dark.png` | Ảnh chuẩn mới |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_passed_landscape.png` | Ảnh chuẩn mới: 640 x 360 |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_passed_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_studied_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_submit-error_en.png` | Ảnh chuẩn mới |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_submit-error_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/lesson/src/test/screenshots/LessonResultScreen_waiting_light.png` | Ảnh chuẩn mới |
| Tạo | `docs/features/lesson/design/review/summary.md` | Do `scripts/design-compare.sh lesson` sinh ra |
| Tạo | `docs/features/lesson/design/review/LessonResultScreen_failed_light_compare.png` | Do `scripts/design-compare.sh lesson` sinh ra |
| Tạo | `docs/features/lesson/design/review/LessonResultScreen_passed_dark_compare.png` | Do `scripts/design-compare.sh lesson` sinh ra |
| Tạo | `docs/features/lesson/design/review/LessonResultScreen_passed_light_compare.png` | Do `scripts/design-compare.sh lesson` sinh ra |
| Tạo | `docs/features/lesson/design/review/LessonResultScreen_submit-error_light_compare.png` | Do `scripts/design-compare.sh lesson` sinh ra |

Quy trình không đổi, nên không sửa tài liệu nào khác. Các chữ đã có trong `design/README.md`, mục 2.1 và 2.3; task không sửa file đó.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có. Lối vào bài học do T-017 và T-020 xét
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm. `lesson_completed` do T-015 ghi
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** 12 ảnh ghi trên macOS, có thể lệch ảnh do CI Linux vẽ.
- **Điều kiện chuyển:** `pr-check` đỏ ở một trong 12 ảnh của mục 3.2, mọi test khác xanh.
- **Cách làm thay:** lấy `feature/lesson/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports` của lần chạy trên commit code, chép về `feature/lesson/src/test/screenshots/<Tên>.png`. Chỉ làm khi đã mở `_compare.png` và thấy chỉ lệch ở mép chữ không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code. Phiên chạy trên Linux thì ghi cả 12 ảnh ngay trong phiên. Thay một trong bốn ảnh cùng tên thiết kế thì chạy lại `scripts/design-compare.sh lesson` và commit `docs/features/lesson/design/review/` cùng ảnh đó.

### 3.5. Hành vi đã có bị đổi

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| `Finished.wrongQuestions` là danh sách `Exercise` | `Finished.wrongQuestions` là danh sách `WrongQuestion(number, type, words)` | `LessonResultTest.whileSending_theAppsOwnScoreIsShown`: `wrongQuestions = listOf(choose("e2")),` | Câu mới: `wrongQuestions = listOf(WrongQuestion(number = 2, "choose_meaning", words = listOf(word("w_shu")))),` |

**Theo ADR-0031, không phải ADR-0029:** câu cũ không thiếu dữ liệu, nó khẳng định kiểu mà plan đổi. Đủ sáu điều:

1. Mục 3.1 nói rõ kiểu mới.
2. Ý định được giữ: trong lúc chờ máy chủ, `Finished` có đúng câu sai ở lần đầu (e2), không có câu trả lời đúng (e1).
3. Không nới: vẫn một `assertEquals` trên cả `Finished`, nay kiểm thêm số câu và từ.
4. Đối chứng: đột biến a02 (số câu đếm trong các câu sai) làm chính test này đỏ.
5. Là câu khẳng định của unit test JVM, không phải ảnh chuẩn, không phải tiêu chí của spec bị đổi.
6. Một câu, dưới mức tối đa ba câu.

`scripts/existing-tests.py`, chạy trên `488b774` (có code của T-015, T-022, T-013; `main` lúc viết plan mới có T-015): không test nào ở nhóm "Cần xem trước". Nhóm "Nên xem" đã xem đủ 26 test, đều giữ nguyên:

- `LoadingViewModelTest` chỉ trùng tên `Finished` của module `:feature:loading`.
- `LessonRunTest`, `LessonFilesTest` chỉ trùng tên bước `Finished` của `:core:exercise`.
- `LessonOpeningTest`, `LessonWithFakeServerTest` và các test khác của `LessonResultTest` đọc `outcome` và `delivery`, hai phần không đổi.

Các test của `:core:exercise` dùng `toneSyllables` và `guardedTap` không đổi, vì chỉ phạm vi truy cập đổi.

## 4. Kiểm thử

Thứ tự làm:

1. Viết các file test (kể cả phần sửa của `LessonResultTest.kt`), `LessonUiState.kt` theo mục 3.1, và hai khung ở cuối mục này. Chưa viết `ResultVerdict.kt`, hai file chữ, chưa sửa `:core:exercise`. Chạy lệnh dưới, phải thấy: 119 test, 44 đỏ, không lỗi biên dịch. Commit test gồm các file đó.
2. Viết các file còn lại của mục 3.1; `LessonResultScreen.kt` đè lên khung, `LessonAttempt.kt` sửa từ khung. Chạy lại: mọi test xanh.
3. Ghi ảnh, mở xem cả 12 ảnh, rồi chạy `scripts/check.sh`.
4. Chạy `scripts/design-compare.sh lesson`, mở xem bốn ảnh ghép. Commit code gồm code, 12 ảnh chuẩn và năm file của `docs/features/lesson/design/review/`; dán `summary.md` vào mô tả PR.

```bash
./gradlew :feature:lesson:testDebugUnitTest --continue
./gradlew :feature:lesson:ktlintCheck :core:exercise:ktlintCheck checkModuleDependencies --continue
```

**Test xanh ở khung là bình thường** với hai nhóm: 12 screenshot test, vì `testDebugUnitTest` không so ảnh; và mọi test của T-015 mà plan không đổi. Các test còn lại đỏ vì khung không vẽ chữ hay nút nào, các vùng cao 0, `wrongQuestions` và `tonesOf` rỗng. Lỗi biên dịch không tính là đỏ đúng lý do.

**Bảy test đỏ vì ngoại lệ, không phải vì câu khẳng định**, do khung thiếu đúng phần mà test đọc:

- Bốn trong năm test của `LessonResultSpeechTest` (`opening_saysTheVerdictOnce`, `serverAnswer_saysOnlyWhatIsNew`, `noScoreAfterAll_isSaid`, `everyFailure_isSaid_alsoTheSameAgain`): `NullPointerException` ở `said`, vì vùng rỗng cao 0 không có node trợ năng. Test thứ năm, `aSwipe_neverStopsWhereNothingIsSaid`, đỏ ở câu khẳng định.
- `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` và `spokenVerdict_endsTheNameOnlyOnce`: `IllegalStateException`, vì vùng kết quả chưa có `ContentDescription`.
- `LessonResultTest.wrongQuestion_hasItsWordsInTheOrderOfTheSentences`: `NoSuchElementException`, vì `wrongQuestions` rỗng.

Màu đỏ trên khung chưa cho thấy câu khẳng định của bảy test này bắt được lỗi. Các đột biến trên code cuối cho thấy điều đó: v07, v08, v09, s12 làm đỏ lần lượt bốn test đầu theo thứ tự trên; v01 làm đỏ test trình đọc; v15, v16 làm đỏ test dấu kết câu; a04 làm đỏ test thứ tự từ.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| KB-36: chốt là gửi ngay | Unit test có sẵn của T-015 | `LessonResultTest.lastScoredAnswer_isSentAtOnce_andTheLessonGoesOn` |
| KB-36: máy chủ trả lời thì theo máy chủ | Unit test có sẵn của T-015, và Compose UI test | `LessonResultTest.serverAnswer_replacesTheAppsScore`; `LessonResultSpeechTest.serverAnswer_saysOnlyWhatIsNew` |
| KB-36: đang chờ thì có điểm app, chưa có nút vào bài sau, chưa báo lỗi, "Về lộ trình" bấm được | Unit test đổi theo plan, và Compose UI test | `LessonResultTest.whileSending_theAppsOwnScoreIsShown`; `LessonResultScreenTest.waiting_showsTheScore_andOnlyTheWayBack`, `waitingAfterAFail_doesNotOfferTheLessonAgainYet` |
| KB-36: 12 trên 13 câu ghi 92%, từ mới, nút ghi tên bài tiếp theo, "Về lộ trình" | Compose UI test | `LessonResultScreenTest.passed_showsTheScoreAndTheNewWords_andOpensTheNextLesson`, `withoutNewWords_thereIsNoTitleForThem` |
| KB-36: đạt thì không liệt kê câu sai | Compose UI test | `LessonResultScreenTest.passed_neverListsMistakes` |
| KB-36: bài sau cần gói hay không còn bài | Unit test có sẵn của T-015, và Compose UI test | `LessonResultTest.nextLesson_isOffered_onlyWhenItIsOpenAndThisOneIsPassed`; `LessonResultScreenTest.passed_withoutAnOpenLesson_leadsBackToThePath` |
| KB-36: bài chỉ có thẻ là đạt, không phần trăm | Unit test có sẵn của T-015, và Compose UI test | `LessonResultTest.lessonOfCards_isPassedWithoutAScore`; `LessonResultScreenTest.studied_isPassed_withoutAPercentage` |
| KB-36: gửi lỗi, hay `lessonResult` là `null`: điểm app tự tính, "Gửi lại" cùng mã, không có nút vào bài sau | Unit test có sẵn của T-015, và Compose UI test | `LessonResultTest.failedSending_keepsTheScore_andSendsTheSameAgain`, `answerWithoutResult_countsAsNotSent`; `LessonResultScreenTest.notSent_keepsTheScore_andSendsAgain_withoutPromises`, `notSentAfterAFail_sendsFirst`, `sendingAgain_keepsTheNotice_untilItIsSent` |
| KB-36: chạm hai lần không bấm nhầm nút sau, không rời màn hai lần | Compose UI test | `LessonResultScreenTest.doubleTap_doesNotReachTheNextButton`, `doubleTap_leavesOnlyOnce` |
| KB-37: điểm, ngưỡng, còn thiếu bao nhiêu, các câu sai | Compose UI test | `LessonResultScreenTest.failed_showsWhatIsMissing_andTheMistakes`, `failed_withoutMistakes_hasNoTitleForThem`, `almostEnough_isNotShownAsEnough` |
| KB-36, KB-37: ngưỡng trên máy chủ khác ngưỡng trên máy, cả hai chiều, kể cả đúng bằng ngưỡng | Compose UI test | `LessonResultScreenTest.failedAtTheLimitOfTheLesson_showsNoLimit`, `passedBelowTheLimitOfTheLesson_showsNoLimit` |
| KB-37: số câu và các từ của câu sai | Unit test và Compose UI test | `LessonResultTest.wrongQuestion_hasTheNumberThatTheLearnerSaw`, `wrongQuestion_thatCameBack_hasTheNumberOfItsSecondTurn`, `wrongQuestion_hasItsWordsInTheOrderOfTheSentences`; `LessonResultScreenTest.mistakeAboutSeveralWords_namesAllOfThem_inOrder_asOneStop`, `mistake_withoutAWordOrAKnownType_saysItsNumber`, `tones_areOnlyDrawnWhenAllAreKnown`; `LessonResultFrameTest.severalWords_areOnOneLine_andWrapWhenItIsFull` |
| KB-37: "Học lại bài" bắt đầu lại từ câu 1 | Unit test có sẵn của T-015 | `LessonResultTest.learnAgain_isANewGo` |
| KB-37: 79,9% chưa đạt, không ghi 80% | Compose UI test | `LessonResultScreenTest.almostEnough_isNotShownAsEnough`, `neededScoreWithAFraction_neverContradictsTheVerdict` |
| KB-37: `score` là `null`, `passed` là `false` | Unit test có sẵn của T-015, và Compose UI test | `LessonResultTest.everyAnswerRefused_isNeitherPassedNorFailed`; `LessonResultScreenTest.notScored_saysSo_andOffersTheLessonAgain`; `LessonResultFrameTest.notScored_isInTheMiddle`; `LessonResultSpeechTest.noScoreAfterAll_isSaid` |
| KB-43: 360 x 640, chữ 200% cùng cỡ chữ Hán lớn nhất, tiếng Việt và tiếng Anh: không chữ nào bị cắt hay đè, cuộn tới hết, nút không bị che | Compose UI test | `LessonResultFrameTest.smallPhone_allCanBeReached`, `smallPhone_largestText_allCanBeReached`, `smallPhone_largestText_english_allCanBeReached`, `longName_takesMoreLines_andIsNotCut` |
| KB-43: xoay ngang, khung rất thấp | Compose UI test, khung 640 x 360 và 360 x 300 | `LessonResultFrameTest.landscape_allCanBeReached`, `landscape_largestText_allCanBeReached`, `halfAScreen_largestText_leavesRoomForTheResult` |
| KB-43: chế độ tối | Screenshot test | `LessonResultScreen_passed_dark`, `LessonResultScreen_failed_dark` |
| KB-43: đạt hay chưa có chữ đi kèm màu | Compose UI test | `LessonResultScreenTest.passed_showsTheScoreAndTheNewWords_andOpensTheNextLesson`, `failed_showsWhatIsMissing_andTheMistakes` (chữ "Đạt bài", "Chưa đạt bài") |
| KB-43: trình đọc nghe kết quả, tìm được các tiêu đề | Compose UI test | `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles`, `spokenVerdict_endsTheNameOnlyOnce` |
| KB-43: trình đọc không dừng ở chỗ không có chữ | Compose UI test, đọc `AccessibilityNodeInfo` | `LessonResultSpeechTest.aSwipe_neverStopsWhereNothingIsSaid` |
| KB-43: kết quả và việc gửi tự được báo | Compose UI test, đếm báo đổi chữ mà Android nhận | `LessonResultSpeechTest.opening_saysTheVerdictOnce`, `everyFailure_isSaid_alsoTheSameAgain` |
| Vị trí theo thiết kế | Compose UI test | `LessonResultFrameTest.passed_isWhereTheDesignHasIt`, `notSent_hasItsCardAboveTheWords` |
| Ảnh cùng tên thiết kế | Screenshot test | `LessonResultScreen_passed_light`, `LessonResultScreen_passed_dark`, `LessonResultScreen_failed_light`, `LessonResultScreen_submit-error_light` |
| Màn hình thấp | Screenshot test khung `w360dp-h640dp-xxhdpi` | `LessonResultScreen_failed-submit-error_small`, `LessonResultScreen_failed_large-font_small` (chữ 200%) |
| Ảnh thêm, thiết kế không vẽ | Screenshot test | `LessonResultScreen_waiting_light`, `LessonResultScreen_not-scored_light`, `LessonResultScreen_studied_light`, `LessonResultScreen_submit-error_en`, `LessonResultScreen_passed_landscape` |
| Ảnh đúng ý thiết kế | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở 12 ảnh chuẩn và bốn ảnh ghép do `scripts/design-compare.sh lesson` sinh ra. Khác biệt được phép ở mục 3.1 |
| Trình đọc màn hình thật | Kiểm tra thủ công (máy thật: TalkBack) | Làm ở T-017, khi màn đã nối vào bài học; các bước ở mục 6 |

**Giới hạn của test trình đọc.** `LessonResultSpeechTest` chỉ đếm các báo đổi chữ (`contentDescription`) của hai vùng. Khi vùng kết quả đổi cả chữ lẫn chiều cao, Android nhận thêm một báo `SUBTREE` của cùng vùng; test chỉ đòi báo thêm đó không thuộc loại khác. TalkBack có đọc kết quả hai lần vì báo thêm đó hay không thì chưa biết: T-017 nghe trên máy thật.

**Ảnh thiết kế không thuộc task này.** `design/screens/` có 67 ảnh của cả feature, bốn ảnh là của ticket này. Các ảnh còn lại, theo ticket vẽ chúng:

- Ảnh thiết kế của ticket khác (T-013): `LessonScreen_intro-word_light`, `LessonScreen_intro-sentence_light`
- Ảnh thiết kế của ticket khác (T-014): `LessonScreen_choose-meaning_light`, `LessonScreen_correct_light`, `LessonScreen_correct_dark`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-final_light`, `LessonScreen_wrong-final_dark`
- Ảnh thiết kế của ticket khác (T-017): `LessonScreen_loading_light`, `LessonScreen_error_light`, `LessonScreen_exit-dialog_light`
- Ảnh thiết kế của ticket khác (T-022): `LessonScreen_true-false_light`
- Ảnh thiết kế của ticket khác (T-027): `LessonScreen_resume-dialog_light`
- Ảnh thiết kế của ticket khác (T-028): `LessonScreen_intro-grammar_light`, `LessonScreen_choose-image_light`, `LessonScreen_choose-pinyin_light`, `LessonScreen_tone-contrast_light`, `LessonScreen_match-pairs_light`, `LessonScreen_build-sentence_light`, `LessonScreen_fill-blank_light`, `LessonScreen_remove-extra_light`
- Ảnh thiết kế của ticket khác (T-029): `LessonScreen_type-pinyin_light`
- Ảnh thiết kế của ticket khác (T-030): `LessonScreen_word-sheet_light`, `LessonScreen_report-dialog_light`, `LessonScreen_review-mistakes_light`
- Ảnh thiết kế của ticket khác (T-031): `LessonScreen_exam-question_light`, `LessonScreen_exam-submit-dialog_light`, `LessonScreen_exam-review_light`
- Ảnh thiết kế của ticket khác (T-032): `LessonScreen_read-aloud_light`, `LessonScreen_speak-hidden_light`, `LessonScreen_mic-rationale_light`, `LessonScreen_mic-denied_light`, `LessonScreen_mic-blocked_light`, `LessonScreen_recording_light`, `LessonScreen_scoring_light`, `LessonScreen_speech-passed_light`, `LessonScreen_speech-failed_dark`, `LessonScreen_speech-failed_light`, `LessonScreen_speech-sentence_light`
- Ảnh thiết kế của ticket khác (T-033): `LessonScreen_speech-tone-named_light`, `LessonScreen_speech-tone-unknown_light`, `LessonScreen_no-speech_light`, `LessonScreen_too-noisy_light`, `LessonScreen_wrong-text_light`, `LessonScreen_scoring-error_light`, `LessonScreen_quota-before-recording_light`, `LessonScreen_quota-exceeded_light`, `LessonScreen_speaking-off-dialog_light`, `LessonResultScreen_speaking-skipped_light`
- Ảnh thiết kế của ticket khác (T-034): `LessonScreen_dialogue-partner-turn_light`, `LessonScreen_dialogue-user-turn_light`, `LessonScreen_dialogue-scored_light`, `LessonScreen_dialogue-last-turn_light`
- Ảnh thiết kế của ticket khác (T-035): `LessonScreen_write-character-hint-3_light`, `LessonScreen_write-character-hint-2_light`, `LessonScreen_write-character-hint-1_light`, `LessonScreen_write-character-hint-0_light`, `LessonScreen_write-character-wrong-direction_light`, `LessonScreen_write-character-wrong-order_light`
- Ảnh thiết kế của ticket khác (T-036): `LessonResultScreen_streak_light`, `LessonResultScreen_signup-prompt_light`, `LessonResultScreen_reminder-prompt_light`, `LessonResultScreen_reminder-denied_light`

So với thiết kế, sau `scripts/check.sh`:

```bash
scripts/design-compare.sh lesson
```

Kết quả phải có: bốn ảnh của ticket này có tỉ lệ khác gần với bảng ở mục 4.1; mọi ảnh khác ghi "thiếu ảnh chuẩn screenshot". Với ảnh của T-013, T-014, T-022 thì câu đó chỉ có nghĩa là script không đọc `core/exercise/src/test/screenshots/`, nơi các dạng câu hỏi để ảnh, không có nghĩa là các ticket đó thiếu ảnh. Tỉ lệ khác không chặn merge.

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`. Chỉ 12 ảnh mới được thêm:

```bash
./gradlew :feature:lesson:recordRoborazziDebug :feature:lesson:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
./gradlew :feature:lesson:verifyRoborazziDebug
```

**Ngoại lệ viết test trước:** 12 screenshot test. Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung rỗng: không commit các ảnh đó.

**Đột biến đối chứng.** Đã thử 68 đột biến trên code cuối: 67 có test đỏ, 1 còn sống. Phiên chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Cột cuối là số test đỏ đã thấy và một test trong số đó. Khoảng trắng đầu dòng đã bỏ trong bảng.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| v01, chạy lại | `ResultVerdict.kt` | `R.string.lesson_result_score, shownPercent(outcome.percent)`<br>và<br>`val score = shownPercent(percent)` | `R.string.lesson_result_score, ceil(outcome.percent).toInt()`<br>và<br>`val score = ceil(percent).toInt()` | 15, `LessonResultScreenTest.notSentAfterAFail_sendsFirst` |
| v02 | `ResultVerdict.kt` | `val required = ceil(passScore).toInt()` | `val required = shownPercent(passScore)` | 1, `LessonResultScreenTest.neededScoreWithAFraction_neverContradictsTheVerdict` |
| v03 | `ResultVerdict.kt` | `R.string.lesson_result_score_required, shownPercent(result.passScore)` | `R.string.lesson_result_score_required, ceil(result.passScore).toInt()` | 1, `LessonResultScreenTest.neededScoreWithAFraction_neverContradictsTheVerdict` |
| v04, chạy lại | `ResultVerdict.kt` | `gauge = if (isLimitKnown) gaugeOf(outcome.percent, result.passScore) else null` | `gauge = gaugeOf(outcome.percent, result.passScore)` | 1, `LessonResultScreenTest.failedAtTheLimitOfTheLesson_showsNoLimit` |
| v05 | `ResultVerdict.kt` | `score = null,` | `score = Verdict.Score("100%", "điểm bài"),` | 1, `LessonResultScreenTest.studied_isPassed_withoutAPercentage` |
| v06, chạy lại | `ResultVerdict.kt` | `this == LessonOutcome.Studied \|\| (` | `(` | 1, `LessonResultScreenTest.studied_isPassed_withoutAPercentage` |
| v07 | `ResultVerdict.kt` | `sentences(title, score?.spoken, required)` | `sentences(title, score?.spoken)` | 3, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| v08 | `ResultVerdict.kt` | `sentences(title, gauge.gap, gauge.spoken)` | `sentences(title, gauge.gap)` | 2, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| v09 | `ResultVerdict.kt` | `sentences(title, message)` | `title` | 2, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| v10 | `ResultVerdict.kt` | `style = ResultBandStyle.Good,`<br>`label = verdict.title,`<br>`tones = tones,` | `style = ResultBandStyle.Good,`<br>`label = verdict.title,`<br>`tones = emptyList(),` | 2, `LessonResultFrameTest.passed_isWhereTheDesignHasIt` |
| v11, chạy lại | `ResultVerdict.kt` | `required = if (isLimitKnown) {` | `required = if (isLimitKnown \|\| outcome.passed) {` | 1, `LessonResultScreenTest.passedBelowTheLimitOfTheLesson_showsNoLimit` |
| v12, chạy lại | `ResultVerdict.kt` | `outcome.percent >= result.passScore` | `outcome.percent > result.passScore` | 3, `LessonResultScreenTest.passedBelowTheLimitOfTheLesson_showsNoLimit` |
| v13 | `ResultVerdict.kt` | `outcome.percent >= result.passScore` | `shownPercent(outcome.percent) >= shownPercent(result.passScore)` | 1, `LessonResultScreenTest.neededScoreWithAFraction_neverContradictsTheVerdict` |
| v14 | `ResultVerdict.kt` | `ScoreLine(value = verdict.score.value, label = verdict.score.label)` | `Unit` | 1, `LessonResultScreenTest.failedAtTheLimitOfTheLesson_showsNoLimit` |
| v15, chạy lại | `ResultVerdict.kt` | `if (said.last() in SENTENCE_ENDS) "$said $next" else "$said. $next"` | `"$said. $next"` | 6, `LessonResultScreenTest.passedBelowTheLimitOfTheLesson_showsNoLimit` |
| v16 | `ResultVerdict.kt` | `else "$said. $next"` | `else "$said $next"` | 5, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| s01, chạy lại | `LessonResultScreen.kt` | `if (result.outcome != LessonOutcome.NotScored) {`<br>`Delivery` | `if (result.title.isNotEmpty()) {`<br>`Delivery` | 3, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| s02 | `LessonResultScreen.kt` | `Arrangement.Center` | `Arrangement.Top` | 1, `LessonResultFrameTest.notScored_isInTheMiddle` |
| s03 | `LessonResultScreen.kt` | `.verticalScroll(rememberScrollState())`<br>`.testTag(LessonResultTestTags.CONTENT)` | `.testTag(LessonResultTestTags.CONTENT)` | 6, `LessonResultFrameTest.landscape_allCanBeReached` |
| s04, chạy lại | `LessonResultScreen.kt` | `ACTIONS_MAX_SHARE = 0.6f` | `ACTIONS_MAX_SHARE = 1f` | 1, `LessonResultFrameTest.halfAScreen_largestText_leavesRoomForTheResult` |
| s05 | `LessonResultScreen.kt` | `.verticalScroll(rememberScrollState())`<br>`.padding(horizontal` | `.padding(horizontal` | 1, `LessonResultFrameTest.halfAScreen_largestText_leavesRoomForTheResult` |
| s06 | `LessonResultScreen.kt` | `Modifier.windowInsetsPadding(windowInsets)` | `Modifier` | 8, `LessonResultFrameTest.passed_isWhereTheDesignHasIt` |
| s07, chạy lại | `LessonResultScreen.kt` | `delay(LIVE_REGION_KNOWN_MILLIS)`<br>và<br>`mutableStateOf(false) }`<br>`LaunchedEffect(Unit)` | bỏ<br>và<br>`mutableStateOf(true) }`<br>`LaunchedEffect(Unit)` | 1, `LessonResultSpeechTest.opening_saysTheVerdictOnce` |
| s08 | `LessonResultScreen.kt` | `liveRegion = LiveRegionMode.Polite` | bỏ | 5, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| s09 | `LessonResultScreen.kt` | `if (isHeading) heading()` | bỏ | 1, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| s10, chạy lại | `LessonResultScreen.kt` | `\|\| (hasFailed && delivery == ResultDelivery.Sending)` | bỏ | 1, `LessonResultScreenTest.sendingAgain_keepsTheNotice_untilItIsSent` |
| s11 | `LessonResultScreen.kt` | `(hasFailed && delivery == ResultDelivery.Sending)` | `delivery == ResultDelivery.Sending` | 1, `LessonResultScreenTest.waiting_showsTheScore_andOnlyTheWayBack` |
| s12 | `LessonResultScreen.kt` | `delivery == ResultDelivery.Sending -> stringResource(R.string.lesson_result_sending)` | `delivery == ResultDelivery.Sending -> "$title. $message"` | 1, `LessonResultSpeechTest.everyFailure_isSaid_alsoTheSameAgain` |
| s13, chạy lại | `LessonResultScreen.kt` | `!hasFailed -> null` | bỏ | 3, `LessonResultSpeechTest.aSwipe_neverStopsWhereNothingIsSaid` |
| s14, chạy lại | `LessonResultScreen.kt` | `result.newWords.forEach { WordRow` | `result.wrongQuestions.forEach { WrongQuestionRow(it) }`<br>`result.newWords.forEach { WordRow` | 2, `LessonResultScreenTest.passed_neverListsMistakes` |
| s15 | `LessonResultScreen.kt` | `if (result.newWords.isNotEmpty())` | `if (result.title.isNotEmpty())` | 1, `LessonResultScreenTest.withoutNewWords_thereIsNoTitleForThem` |
| s16 | `LessonResultScreen.kt` | `if (count > 0)` | bỏ | 1, `LessonResultScreenTest.failed_withoutMistakes_hasNoTitleForThem` |
| s17 | `LessonResultScreen.kt` | `else -> null`<br>`}`<br>`val source` | `else -> R.string.lesson_result_type_true_false`<br>`}`<br>`val source` | 1, `LessonResultScreenTest.mistake_withoutAWordOrAKnownType_saysItsNumber` |
| s18 | `LessonResultScreen.kt` | `CHOOSE_MEANING -> R.string.lesson_result_type_choose_meaning` | `CHOOSE_MEANING -> R.string.lesson_result_type_true_false` | 1, `LessonResultScreenTest.failed_showsWhatIsMissing_andTheMistakes` |
| s19 | `LessonResultScreen.kt` | `modifier = Modifier.semantics { heading() },` | bỏ | 1, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| s20, chạy lại | `LessonResultScreen.kt` | `!hasFailed -> null` | `!hasFailed -> ""` | 2, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| s21 | `LessonResultScreen.kt` | `liveRegion = LiveRegionMode.Polite`<br>`if (spoken != null) contentDescription = spoken` | `if (spoken == null) return@clearAndSetSemantics`<br>`liveRegion = LiveRegionMode.Polite`<br>`contentDescription = spoken` | 4, `LessonResultScreenTest.screenReader_hearsTheVerdictAsOne_andFindsTheTitles` |
| w01, chạy lại | `LessonResultScreen.kt` | `else -> WordsRow(question.words, source)` | `else -> WordsRow(question.words.take(1), source)` | 2, `LessonResultScreenTest.mistakeAboutSeveralWords_namesAllOfThem_inOrder_asOneStop` |
| w02 | `LessonResultScreen.kt` | `words.joinToString("; ") { it.meaning }` | `words.first().meaning` | 2, `LessonResultFrameTest.severalWords_areOnOneLine_andWrapWhenItIsFull` |
| w03 | `LessonResultScreen.kt` | `FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {` | `Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {` | 3, `LessonResultFrameTest.smallPhone_largestText_english_allCanBeReached` |
| w04 | `LessonResultScreen.kt` | `FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {` | `Column {` | 1, `LessonResultFrameTest.severalWords_areOnOneLine_andWrapWhenItIsFull` |
| w05 | `LessonResultScreen.kt` | `modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},` | `modifier = Modifier.fillMaxWidth(),` | 1, `LessonResultScreenTest.mistakeAboutSeveralWords_namesAllOfThem_inOrder_asOneStop` |
| w06 | `LessonResultScreen.kt` | `FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {` | `FlowRow {` | 1, `LessonResultFrameTest.severalWords_areOnOneLine_andWrapWhenItIsFull` |
| w07, chạy lại | `LessonResultScreen.kt` | `return tones.takeIf { it.size == syllables.size }.orEmpty()` | `return tones` | 1, `LessonResultScreenTest.tones_areOnlyDrawnWhenAllAreKnown` |
| b01, chạy lại | `LessonResultScreen.kt` | `stringResource(R.string.lesson_result_sending) to {}`<br>và<br>`loading = result.delivery == ResultDelivery.Sending,` | `stringResource(R.string.lesson_result_sending) to onSendAgain`<br>và<br>bỏ | 1, `LessonResultScreenTest.waiting_showsTheScore_andOnlyTheWayBack` |
| b02 | `LessonResultScreen.kt` | `loading = result.delivery == ResultDelivery.Sending,` | bỏ | 1, `LessonResultScreenTest.waiting_showsTheScore_andOnlyTheWayBack` |
| b03, chạy lại | `LessonResultScreen.kt` | `result.delivery == ResultDelivery.NotSent -> stringResource(R.string.lesson_result_resend) to onSendAgain`<br>`!result.outcome.isPassed -> stringResource(R.string.lesson_result_retake) to { leaveOnce(onLearnAgain) }` | `!result.outcome.isPassed -> stringResource(R.string.lesson_result_retake) to { leaveOnce(onLearnAgain) }`<br>`result.delivery == ResultDelivery.NotSent -> stringResource(R.string.lesson_result_resend) to onSendAgain` | 1, `LessonResultScreenTest.notSentAfterAFail_sendsFirst` |
| b04 | `LessonResultScreen.kt` | `onClick = guardedTap(text, onTap = onClick)` | `onClick = onClick` | 1, `LessonResultScreenTest.doubleTap_doesNotReachTheNextButton` |
| b05, chạy lại | `LessonResultScreen.kt` | `guardedTap(text, onTap = onClick)` | `guardedTap(onTap = onClick)` | 1, `LessonResultScreenTest.doubleTap_doesNotReachTheNextButton` |
| b06 | `LessonResultScreen.kt` | `onClick = guardedTap(onTap = onBack),`<br>`style` | `onClick = onBack,`<br>`style` | 1, `LessonResultScreenTest.doubleTap_doesNotReachTheNextButton` |
| b07, chạy lại | `LessonResultScreen.kt` | `PrimaryButton(text = back, onClick = guardedTap(onTap = onBack)` | `PrimaryButton(text = back, onClick = onBack` | 1, `LessonResultScreenTest.passed_withoutAnOpenLesson_leadsBackToThePath` |
| b08, chạy lại | `LessonResultScreen.kt` | `{ leaveOnce { onNextLesson(openLesson) } }` | `onBack` | 3, `LessonResultScreenTest.passed_showsTheScoreAndTheNewWords_andOpensTheNextLesson` |
| b09, chạy lại | `LessonResultScreen.kt` | `isLeaving = true` | bỏ | 1, `LessonResultScreenTest.doubleTap_leavesOnlyOnce` |
| b10 | `LessonResultScreen.kt` | `isLeaving = false` | bỏ | 4, `LessonResultScreenTest.passed_showsTheScoreAndTheNewWords_andOpensTheNextLesson` |
| b11, chạy lại | `LessonResultScreen.kt` | `LEAVING_MILLIS = 1_000L` | `LEAVING_MILLIS = 500L` | 1, `LessonResultScreenTest.doubleTap_leavesOnlyOnce` |
| b12 | `LessonResultScreen.kt` | `{ leaveOnce(onLearnAgain) }` | `onLearnAgain` | 1, `LessonResultScreenTest.doubleTap_leavesOnlyOnce` |
| b13 | `LessonResultScreen.kt` | `{ leaveOnce(onBackToPath) }` | `onBackToPath` | 1, `LessonResultScreenTest.doubleTap_leavesOnlyOnce` |
| b14 | `LessonResultScreen.kt` | `{ leaveOnce { onNextLesson(openLesson) } }` | `{ onNextLesson(openLesson) }` | 1, `LessonResultScreenTest.doubleTap_leavesOnlyOnce` |
| a01, chạy lại | `LessonAttempt.kt` | `shownNumbers.getValue(exercise.id)` | `lesson.exercises.indexOf(exercise) + 1` | 2, `LessonResultTest.wrongQuestion_thatCameBack_hasTheNumberOfItsSecondTurn` |
| a02 | `LessonAttempt.kt` | `.map { exercise ->`<br>và<br>`shownNumbers.getValue(exercise.id)` | `.mapIndexed { index, exercise ->`<br>và<br>`index + 1` | 3, `LessonResultTest.wrongQuestion_thatCameBack_hasTheNumberOfItsSecondTurn` |
| a03 | `LessonAttempt.kt` | `it.tryNumber == 1 && it.outcome` | `it.outcome` | không có, xem dưới |
| a04, chạy lại | `LessonAttempt.kt` | `(inSentences + wordIds).distinct()` | `wordIds.distinct()` | 1, `LessonResultTest.wrongQuestion_hasItsWordsInTheOrderOfTheSentences` |
| a05 | `LessonAttempt.kt` | `(inSentences + wordIds).distinct()` | `inSentences.distinct().ifEmpty { wordIds }` | 1, `LessonResultTest.wrongQuestion_hasItsWordsInTheOrderOfTheSentences` |
| a06, chạy lại | `LessonAttempt.kt` | `.filter { it in wordIds }` | bỏ | 1, `LessonResultTest.wrongQuestion_hasItsWordsInTheOrderOfTheSentences` |
| a07 | `LessonAttempt.kt` | `(inSentences + wordIds).distinct()` | `inSentences + (wordIds - inSentences.toSet())` | 1, `LessonResultTest.wrongQuestion_hasItsWordsInTheOrderOfTheSentences` |
| a08 | `LessonAttempt.kt` | `(statement as? Statement.Chinese)?.tokens.orEmpty()`<br>và<br>`import com.vglstudio.tuthanh.core.api.Statement` | `emptyList()`<br>và<br>bỏ | 1, `LessonResultTest.wrongQuestion_hasItsWordsInTheOrderOfTheSentences` |
| a09, chạy lại | `LessonAttempt.kt` | `shownNumbers.getValue(exercise.id)` | `(lesson.exercises.map { it.id } - settled.submission.omitted.map { it.exerciseId }.toSet()).indexOf(exercise.id) + 1` | 1, `LessonResultTest.wrongQuestion_thatCameBack_hasTheNumberOfItsSecondTurn` |
| a10 | `LessonAttempt.kt` | `shownNumbers[value] = run.state.value.progress.current` | `shownNumbers.getOrPut(value) { run.state.value.progress.current }` | 1, `LessonResultTest.wrongQuestion_thatCameBack_hasTheNumberOfItsSecondTurn` |

**Đột biến còn sống:** a03 (câu sai tính cả lần trả lời hai) không đổi hành vi, vì lần hai chỉ có khi lần một đã sai. Giữ điều kiện cho rõ nghĩa "theo lần đầu".

**Test.**

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultTest.kt`:

```diff
--- a/feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultTest.kt
+++ b/feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultTest.kt
@@ -2,8 +2,14 @@ package com.vglstudio.tuthanh.feature.lesson
 
 import androidx.lifecycle.viewModelScope
 import com.vglstudio.tuthanh.core.api.ApiError
+import com.vglstudio.tuthanh.core.api.DialogueLine
 import com.vglstudio.tuthanh.core.api.MeaningOption
 import com.vglstudio.tuthanh.core.api.OptionLabel
+import com.vglstudio.tuthanh.core.api.SentenceToken
+import com.vglstudio.tuthanh.core.api.Statement
+import com.vglstudio.tuthanh.core.api.TrueFalseContext
+import com.vglstudio.tuthanh.core.api.TrueFalseExercise
+import com.vglstudio.tuthanh.core.assets.AssetFailureReason
 import kotlinx.coroutines.job
 import org.junit.Assert.assertEquals
 import org.junit.Assert.assertFalse
@@ -59,7 +65,7 @@ class LessonResultTest {
                 passScore = 80.0,
                 outcome = LessonOutcome.Scored(50.0, passed = false),
                 delivery = ResultDelivery.Sending,
-                wrongQuestions = listOf(choose("e2")),
+                wrongQuestions = listOf(WrongQuestion(number = 2, "choose_meaning", words = listOf(word("w_shu")))),
                 newWords = listOf(word("w_shu"), word("w_ren")),
             ),
             host.state,
@@ -67,6 +73,70 @@ class LessonResultTest {
         assertEquals("the server may still refuse the score", listOf(started()), host.events)
     }
 
+    @Test
+    fun wrongQuestion_hasTheNumberThatTheLearnerSaw() {
+        val host = LessonHost(folder.root)
+        host.bundled.fail(DONGXI, AssetFailureReason.NOT_FOUND)
+        host.server.give(lessonOf(card("e0"), choose("e1", sound = DONGXI), choose("e2"), choose("e3")))
+        host.next()
+        host.skip()
+        val seen = host.learning.progress.current
+        host.failAndNext()
+        host.answerAndNext("a")
+
+        assertEquals(2, seen)
+        assertEquals(listOf(seen), host.finished.wrongQuestions.map { it.number })
+    }
+
+    /** "Tải lại bài" asks the question after the card that stands behind it in the lesson. */
+    @Test
+    fun wrongQuestion_thatCameBack_hasTheNumberOfItsSecondTurn() {
+        val host = LessonHost(folder.root)
+        host.bundled.fail(DONGXI, AssetFailureReason.NOT_FOUND)
+        host.server.give(lessonOf(choose("e1", sound = DONGXI), card("e2")))
+        host.skip()
+        host.next()
+        host.bundled.recover(DONGXI)
+        host.viewModel.onRetry()
+        assertEquals("e1", host.askedId)
+        val seen = host.learning.progress.current
+        host.failAndNext()
+
+        assertEquals(2, seen)
+        assertEquals(listOf(seen), host.finished.wrongQuestions.map { it.number })
+    }
+
+    /** Each asked word once, where the learner first read it. What is in no sentence comes last, others not at all. */
+    @Test
+    fun wrongQuestion_hasItsWordsInTheOrderOfTheSentences() {
+        fun line(vararg ids: String?) = DialogueLine(speaker = null, ids.map { SentenceToken("字", it) }, meaning = null)
+        fun wordsOf(
+            context: TrueFalseContext?,
+            statement: Statement,
+            asked: List<String> = listOf("w_ren", "w_shu", "w_wo"),
+        ): List<String> {
+            val question = TrueFalseExercise(
+                id = "e1",
+                wordIds = asked,
+                explanation = null,
+                context = context,
+                statement = statement,
+                answer = true,
+            )
+            val host = LessonHost(folder.root)
+            host.server.give(lessonOf(question))
+            host.answerAndNext("false")
+            return host.finished.wrongQuestions.single().words.map { it.id }
+        }
+        val chinese = Statement.Chinese(line("w_wo", "w_shu").tokens)
+        val dialogue = TrueFalseContext(audio = null, lines = listOf(line("w_shi", null, "w_shu"), line("w_shu")))
+
+        assertEquals(listOf("w_shu", "w_wo", "w_ren"), wordsOf(dialogue, chinese))
+        assertEquals(listOf("w_wo", "w_shu", "w_ren"), wordsOf(context = null, chinese))
+        assertEquals("not asked about", listOf("w_shu"), wordsOf(dialogue, chinese, asked = listOf("w_shu")))
+        assertEquals(listOf("w_ren", "w_shu", "w_wo"), wordsOf(context = null, Statement.Vietnamese("B là giáo viên.")))
+    }
+
     @Test
     fun serverAnswer_replacesTheAppsScore() {
         val host = finishedHost(right = 1)
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultSamples.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

/** Syllables as "dōng1 xi5", one for each character of [hanzi]. */
internal fun wordOf(hanzi: String, reading: String, meaning: String) = Word(
    id = "w_$hanzi",
    hanzi = hanzi,
    syllables = reading.split(" ").mapIndexed { index, syllable ->
        Syllable(hanzi[index].toString(), syllable.dropLast(1), null, null, syllable.last().digitToInt())
    },
    meaning = meaning,
    sinoVietnamese = null,
    audio = null,
    hskLevel = 1,
)

internal val Thing = wordOf("东西", "dōng1 xi5", "đồ vật")
internal val Teacher = wordOf("老师", "lǎo3 shī1", "giáo viên")
internal val Student = wordOf("学生", "xué2 sheng5", "học sinh, sinh viên")
internal val NewWords = listOf(Thing, wordOf("书", "shū1", "sách"), wordOf("什么", "shén2 me5", "cái gì"))

internal val FourthLesson = NextLesson("l4", "Người Trung Quốc", Access.FREE, lockReason = null)

/** `LessonResultScreen_passed`. */
internal val Passed = LessonUiState.Finished(
    title = "Đây là cái gì?",
    passScore = 80.0,
    outcome = LessonOutcome.Scored(1200.0 / 13, passed = true),
    delivery = ResultDelivery.Sent(FourthLesson),
    wrongQuestions = listOf(WrongQuestion(6, "choose_meaning", listOf(Thing))),
    newWords = NewWords,
)

/** `LessonResultScreen_failed`. */
internal val Failed = Passed.copy(
    outcome = LessonOutcome.Scored(900.0 / 13, passed = false),
    delivery = ResultDelivery.Sent(openLesson = null),
    wrongQuestions = listOf(
        WrongQuestion(6, "choose_meaning", listOf(Thing)),
        WrongQuestion(8, "true_false", listOf(Teacher, Student)),
        WrongQuestion(10, "choose_meaning", listOf(NewWords[1])),
        WrongQuestion(12, "true_false", listOf(NewWords[2])),
    ),
)

/** `LessonResultScreen_submit-error`. */
internal val NotSent = Passed.copy(delivery = ResultDelivery.NotSent)
internal val Waiting = Passed.copy(delivery = ResultDelivery.Sending)
internal val NotScored = Failed.copy(outcome = LessonOutcome.NotScored)

/** What was tapped, in order. */
internal class ResultTaps {
    val all = mutableListOf<String>()
}

/** The screen in a frame of [size], or in the whole window, between the bars of the system. 3 pixels for each dp. */
@Composable
internal fun ResultFrame(
    result: LessonUiState.Finished,
    darkTheme: Boolean = false,
    fontScale: Float = 1f,
    size: DpSize? = null,
    taps: ResultTaps = ResultTaps(),
) = CompositionLocalProvider(
    LocalDensity provides Density(density = 3f, fontScale = fontScale),
    LocalHanziScale provides if (fontScale > 1f) 1.3f else 1f,
) {
    AppTheme(darkTheme = darkTheme) {
        Box(modifier = if (size == null) Modifier else Modifier.size(size)) {
            LessonResultScreen(
                result = result,
                onSendAgain = { taps.all += "send again" },
                onLearnAgain = { taps.all += "learn again" },
                onNextLesson = { taps.all += "open ${it.lessonId}" },
                onBackToPath = { taps.all += "path" },
                windowInsets = WindowInsets(top = 24.dp, bottom = 24.dp),
            )
        }
    }
}

private val isText = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)

/** Every text, also those that a screen reader hears as a part of something else. */
internal fun ComposeContentTestRule.textNodes(): List<SemanticsNode> =
    onAllNodes(isText, useUnmergedTree = true).fetchSemanticsNodes()

internal val SemanticsNode.string: String
    get() = config.getOrNull(SemanticsProperties.Text)?.joinToString().orEmpty()

internal fun ComposeContentTestRule.shownTexts(): List<String> = textNodes().map { it.string }

/** Every text is whole, inside the frame from side to side, and no two of them overlap. */
internal fun ComposeContentTestRule.assertTextsFit() {
    val texts = textNodes()
    val frameWidth = onRoot().fetchSemanticsNode().size.width
    assertTrue("there is text", texts.isNotEmpty())
    texts.forEach { node ->
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("${node.string} is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        val needed = layout.multiParagraph.intrinsics.run {
            if (layout.lineCount == 1) maxIntrinsicWidth else minIntrinsicWidth
        }
        assertTrue("${node.string} needs $needed px, has ${node.size.width}", needed <= node.size.width)
        val left = node.positionInRoot.x
        assertTrue("${node.string} leaves the frame", left >= 0f && left + node.size.width <= frameWidth)
    }
    texts.forEachIndexed { index, node ->
        texts.drop(index + 1).forEach { other ->
            assertFalse("${node.string} and ${other.string} overlap", node.boundsInRoot.overlaps(other.boundsInRoot))
        }
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultFrameTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Where things are, and that all of it can be reached on a small phone and with a large font (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w800dp-h3000dp-xxhdpi")
class LessonResultFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val result = mutableStateOf(Passed)
    private val size = mutableStateOf(DESIGN)
    private val fontScale = mutableStateOf(1f)

    @Before
    fun holdTheClock() {
        composeRule.mainClock.autoAdvance = false
    }

    private fun show() {
        composeRule.setContent { ResultFrame(result.value, fontScale = fontScale.value, size = size.value) }
        settle()
    }

    /** A change of a state reaches the composition only once the main thread is idle, so that comes before the time. */
    private fun settle() {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.waitForIdle()
    }

    /** `performScrollTo` waits for an animation that never goes on while the clock is held. */
    private fun scrollDownTo(text: String, tag: String) {
        val below = boundsOfText(text).bottom - bounds(tag).bottom
        composeRule.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.ScrollBy) { scroll ->
            scroll(0f, maxOf(below.value, 0f) * 3)
        }
        settle()
    }

    private fun bounds(tag: String): DpRect = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun boundsOfText(text: String): DpRect =
        composeRule.onNode(hasText(text), useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun buttons(): List<SemanticsNode> = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()

    /** `LessonResultScreen_passed_light.md`, section 3, without the card for speaking (88 with its space). */
    @Test
    fun passed_isWhereTheDesignHasIt() {
        show()

        val band = bounds(LessonResultTestTags.VERDICT)
        assertEquals("band top", 24f, band.top.value, 0.5f)
        assertEquals("band bottom", 252f, band.bottom.value, 1f)
        assertEquals("band width", 411f, (band.right - band.left).value, 0.5f)
        val title = boundsOfText("3 từ mới")
        assertEquals("title top", 272f, title.top.value, 1f)
        assertEquals("title left", 16f, title.left.value, 0.5f)
        // The row is at 312 and 56 high. Its 20 and 24 high lines are in the middle of that.
        assertEquals("first word", 318f, boundsOfText("东西").top.value, 1f)
        assertEquals("its meaning", 338f, boundsOfText("đồ vật").top.value, 1f)
        val (main, back) = buttons().map { it.boundsInRoot }
        assertEquals("main top", 751f, main.top / 3, 1f)
        assertEquals("main height", 52f, main.height / 3, 0.5f)
        assertEquals("main left", 16f, main.left / 3, 0.5f)
        assertEquals("main width", 379f, main.width / 3, 0.5f)
        assertEquals("back top", 807f, back.top / 3, 1f)
        assertEquals("back height", 52f, back.height / 3, 0.5f)
    }

    /** `LessonResultScreen_submit-error_light.md`: the card is 20 below the band, and the titles 16 below the card. */
    @Test
    fun notSent_hasItsCardAboveTheWords() {
        result.value = NotSent
        show()

        val card = boundsOfText("Chưa gửi được kết quả")
        assertEquals("text of the card", 288f, card.top.value, 1f)
        assertEquals("left of the text", 76f, card.left.value, 1f)
        val end = bounds(LessonResultTestTags.DELIVERY).bottom
        assertEquals("title below the card", end.value, boundsOfText("3 từ mới").top.value, 0.5f)
    }

    private fun linesOf(text: String): Int {
        val node = composeRule.onNode(hasText(text), useUnmergedTree = true).fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        composeRule.runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts) }
        val layout = layouts.single()
        assertEquals("the end of $text", text.length, layout.getLineEnd(layout.lineCount - 1, visibleEnd = true))
        assertFalse("$text ends in dots", (0 until layout.lineCount).any { layout.isLineEllipsized(it) })
        return layout.lineCount
    }

    /** The lesson has no number to show, so its whole name is there. */
    @Test
    fun longName_takesMoreLines_andIsNotCut() {
        size.value = SMALL
        result.value = Passed.copy(
            title = LONG_TITLE,
            delivery = ResultDelivery.Sent(FourthLesson.copy(title = LONG_TITLE)),
        )
        show()
        assertEquals(2, linesOf("Đạt bài: $LONG_TITLE"))
        assertEquals(2, linesOf("Học bài tiếp: $LONG_TITLE"))
        composeRule.assertTextsFit()

        composeRule.runOnIdle { result.value = Failed.copy(title = LONG_TITLE) }
        settle()
        assertEquals(2, linesOf("Chưa đạt bài: $LONG_TITLE"))
        composeRule.assertTextsFit()
    }

    /** `LessonResultScreen_failed_light.md`: 20 for the words, 24 for what they mean, 20 for the question. */
    @Test
    fun severalWords_areOnOneLine_andWrapWhenItIsFull() {
        size.value = DpSize(411.dp, 1_200.dp)
        result.value = Failed
        show()
        assertEquals(boundsOfText("老师").top, boundsOfText("学生").top)
        assertTrue(boundsOfText("lǎoshī").right + 16.dp <= boundsOfText("学生").left + 1.dp)
        assertEquals(20f, (boundsOfText("giáo viên; học sinh, sinh viên").top - boundsOfText("老师").top).value, 1f)

        val words = listOf(Teacher, Student, Thing, NewWords[2], NewWords[1])
        composeRule.runOnIdle {
            result.value = Failed.copy(wrongQuestions = listOf(WrongQuestion(8, "true_false", words)))
        }
        settle()
        composeRule.assertTextsFit()
        val tops = words.map { boundsOfText(it.hanzi).top }
        assertEquals("in order", tops.sorted(), tops)
        assertEquals("lines", 2, tops.distinct().size)
        words.forEach { word ->
            val pinyin = word.syllables.joinToString("") { it.pinyin }
            // The word and, when it has one syllable, also that syllable.
            val reading = composeRule.onAllNodes(hasText(pinyin), useUnmergedTree = true).onFirst()
            val top = reading.getUnclippedBoundsInRoot().top
            assertEquals("$pinyin is next to its word", boundsOfText(word.hanzi).top, top)
        }
    }

    @Test
    fun notScored_isInTheMiddle() {
        result.value = NotScored
        show()

        val content = bounds(LessonResultTestTags.CONTENT)
        val message = bounds(LessonResultTestTags.VERDICT)
        assertTrue("room around it", message.top - content.top > 50.dp)
        assertEquals((message.top - content.top).value, (content.bottom - message.bottom).value, 1f)
    }

    /**
     * In [frame] every part is as high as in a frame without an end, every text is whole, the buttons stay in view
     * below the rest, and the rest scrolls to its last text.
     */
    private fun assertUsable(frame: DpSize, font: Float) {
        size.value = frame
        fontScale.value = font
        show()
        val states = mapOf(
            "passed" to Passed.copy(delivery = ResultDelivery.Sent(FourthLesson.copy(title = LONG_TITLE))),
            "failed" to Failed,
            "failed without a limit" to Failed.copy(outcome = LessonOutcome.Scored(85.0, passed = false)),
            "waiting" to Waiting,
            "not sent" to NotSent,
            "not sent after a fail" to Failed.copy(delivery = ResultDelivery.NotSent),
            "not scored" to NotScored,
        )
        states.forEach { (name, state) ->
            composeRule.runOnIdle {
                result.value = state
                size.value = DpSize(frame.width, 2_900.dp)
            }
            settle()
            val natural = composeRule.textNodes().map { it.string to it.size }
            val naturalButtons = buttons().map { it.size }

            composeRule.runOnIdle { size.value = frame }
            settle()
            composeRule.assertTextsFit()
            assertEquals(name, natural, composeRule.textNodes().map { it.string to it.size })
            assertEquals(name, naturalButtons, buttons().map { it.size })

            val content = bounds(LessonResultTestTags.CONTENT)
            val actions = bounds(LessonResultTestTags.ACTIONS)
            assertTrue("$name: room for the result", content.height >= frame.height * 0.25f)
            buttons().forEach { button ->
                val shown = button.boundsInRoot
                assertEquals("$name: ${button.string} is whole", button.size.height.toFloat(), shown.height, 1f)
                assertTrue("$name: ${button.string} above the bar", shown.bottom / 3 <= frame.height.value - 24f)
            }
            assertTrue("$name: no overlap", content.bottom <= actions.top)

            val last = composeRule.textNodes().last { it.string !in BUTTONS }
            scrollDownTo(last.string, LessonResultTestTags.CONTENT)
            val reached = boundsOfText(last.string)
            assertTrue("$name: ${last.string} can be reached", reached.bottom <= content.bottom + 1.dp)
            assertTrue("$name: ${last.string} can be reached", reached.top >= content.top - 1.dp)
        }
    }

    @Test
    fun smallPhone_allCanBeReached() = assertUsable(SMALL, font = 1f)

    @Test
    fun smallPhone_largestText_allCanBeReached() = assertUsable(SMALL, font = 2f)

    @Test
    fun landscape_allCanBeReached() = assertUsable(LANDSCAPE, font = 1f)

    @Test
    fun landscape_largestText_allCanBeReached() = assertUsable(LANDSCAPE, font = 2f)

    @Test
    @Config(qualifiers = "en-w800dp-h3000dp-xxhdpi")
    fun smallPhone_largestText_english_allCanBeReached() = assertUsable(SMALL, font = 2f)

    /** Half a screen: the buttons may not take all of it, so they scroll. */
    @Test
    fun halfAScreen_largestText_leavesRoomForTheResult() {
        size.value = DpSize(360.dp, 300.dp)
        fontScale.value = 2f
        show()

        assertTrue(bounds(LessonResultTestTags.CONTENT).height >= 90.dp)
        scrollDownTo("Về lộ trình", LessonResultTestTags.ACTIONS)
        assertTrue(boundsOfText("Về lộ trình").bottom <= 276.dp)
    }

    private companion object {
        val DESIGN = DpSize(411.dp, 891.dp)
        val SMALL = DpSize(360.dp, 640.dp)
        val LANDSCAPE = DpSize(640.dp, 360.dp)
        const val LONG_TITLE = "Bạn là giáo viên à? Không, tôi là học sinh"
        val BUTTONS = setOf(
            "Học bài tiếp: $LONG_TITLE", "Học lại bài", "Gửi lại", "Đang gửi kết quả", "Về lộ trình",
            "Next lesson: $LONG_TITLE", "Retake lesson", "Resend", "Sending your result", "Back to path",
        )
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultScreenTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButtonTestTags
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** What the result says and what it offers (spec lesson, KB-36, KB-37). */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class LessonResultScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val result = mutableStateOf(Passed)
    private val taps = ResultTaps()

    /** The spinner never rests. */
    @Before
    fun holdTheClock() {
        composeRule.mainClock.autoAdvance = false
    }

    /** Also past the time in which the buttons take no taps. */
    private fun show(state: LessonUiState.Finished) {
        result.value = state
        composeRule.setContent { ResultFrame(result.value, taps = taps) }
        advance()
    }

    private fun change(state: LessonUiState.Finished) {
        composeRule.runOnIdle { result.value = state }
        advance()
    }

    /** A change of a state reaches the composition only once the main thread is idle, so that comes before the time. */
    private fun advance(millis: Long = 1_500) {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(millis)
        composeRule.waitForIdle()
    }

    private fun tap(text: String) {
        composeRule.onNodeWithText(text).performClick()
        advance()
    }

    private fun buttons(): List<String> =
        composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes().map { it.string }

    private fun spoken(tag: String): String =
        composeRule.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()

    private fun assertShows(vararg expected: String) {
        val texts = composeRule.shownTexts()
        expected.forEach { assertTrue("$it in $texts", it in texts) }
    }

    /** Pinyin is drawn syllable by syllable, and is one word only in the semantics. */
    private fun assertReading(pinyin: String) {
        val nodes = composeRule.onAllNodes(hasTextExactly(pinyin), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue(pinyin, nodes.isNotEmpty())
    }

    private fun assertNoPercent() {
        val texts = composeRule.shownTexts() + spoken(LessonResultTestTags.VERDICT)
        assertTrue("a percentage in $texts", texts.isNotEmpty() && texts.none { "%" in it })
    }

    @Test
    fun passed_showsTheScoreAndTheNewWords_andOpensTheNextLesson() {
        show(Passed)

        assertShows("Đạt bài: Đây là cái gì?", "92%", "điểm bài", "Cần đạt từ 80%", "3 từ mới")
        assertShows("东西", "đồ vật", "书", "sách", "什么", "cái gì")
        listOf("dōngxi", "shū", "shénme").forEach(::assertReading)
        assertEquals(listOf("Học bài tiếp: Người Trung Quốc", "Về lộ trình"), buttons())
        tap("Học bài tiếp: Người Trung Quốc")
        tap("Về lộ trình")
        assertEquals(listOf("open l4", "path"), taps.all)
    }

    /** The list of the phone can name an answer that the server left out of the score. */
    @Test
    fun passed_neverListsMistakes() {
        show(Passed.copy(outcome = LessonOutcome.Scored(100.0, passed = true)))

        assertShows("100%")
        assertTrue(composeRule.shownTexts().none { "câu sai" in it || "Câu 6" in it })
    }

    @Test
    fun passed_withoutAnOpenLesson_leadsBackToThePath() {
        result.value = Passed.copy(delivery = ResultDelivery.Sent(openLesson = null))
        composeRule.setContent { ResultFrame(result.value, taps = taps) }
        advance(300)
        assertEquals(listOf("Về lộ trình"), buttons())
        composeRule.onNodeWithText("Về lộ trình").performClick()
        assertEquals("just opened", emptyList<String>(), taps.all)

        advance()
        tap("Về lộ trình")
        assertEquals(listOf("path"), taps.all)
    }

    /** Half a reading would be a wrong one. */
    @Test
    fun tones_areOnlyDrawnWhenAllAreKnown() {
        val known = listOf(Tone.Third, Tone.First, Tone.Second, Tone.Neutral)
        assertEquals(known, tonesOf(listOf(Teacher, Student)))

        val (first, second) = Student.syllables
        listOf(first.copy(pinyin = ""), first.copy(tone = 0)).forEach {
            assertEquals(emptyList<Tone>(), tonesOf(listOf(Teacher, Student.copy(syllables = listOf(it, second)))))
        }
    }

    @Test
    fun withoutNewWords_thereIsNoTitleForThem() {
        show(Passed.copy(newWords = emptyList()))

        assertShows("92%")
        assertTrue(composeRule.shownTexts().none { "từ mới" in it })
    }

    @Test
    fun studied_isPassed_withoutAPercentage() {
        show(Passed.copy(outcome = LessonOutcome.Studied, wrongQuestions = emptyList()))

        assertShows("Đạt bài: Đây là cái gì?", "3 từ mới")
        assertNoPercent()
        assertEquals("Đạt bài: Đây là cái gì?", spoken(LessonResultTestTags.VERDICT))
        assertEquals(listOf("Học bài tiếp: Người Trung Quốc", "Về lộ trình"), buttons())
    }

    @Test
    fun failed_showsWhatIsMissing_andTheMistakes() {
        show(Failed)

        assertShows("Chưa đạt bài: Đây là cái gì?", "Cần thêm 11%", "Bạn được 69%", "Cần 80%", "4 câu sai")
        assertShows("东西", "đồ vật", "Câu 6, chọn nghĩa", "Câu 8, đúng hay sai")
        assertReading("dōngxi")
        assertTrue(composeRule.shownTexts().none { "từ mới" in it })
        assertEquals(listOf("Học lại bài", "Về lộ trình"), buttons())
        tap("Học lại bài")
        tap("Về lộ trình")
        assertEquals(listOf("learn again", "path"), taps.all)
    }

    @Test
    fun failed_withoutMistakes_hasNoTitleForThem() {
        show(Failed.copy(wrongQuestions = emptyList()))

        assertShows("Cần thêm 11%")
        assertTrue(composeRule.shownTexts().none { "câu sai" in it })
    }

    @Test
    fun mistake_withoutAWordOrAKnownType_saysItsNumber() {
        show(
            Failed.copy(
                wrongQuestions = listOf(
                    WrongQuestion(3, "true_false", words = emptyList()),
                    WrongQuestion(5, "order_words", listOf(Teacher)),
                ),
            ),
        )

        assertShows("2 câu sai", "Câu 3, đúng hay sai", "giáo viên", "Câu 5")
    }

    /** One word alone would say that the question was about that one. */
    @Test
    fun mistakeAboutSeveralWords_namesAllOfThem_inOrder_asOneStop() {
        show(Failed)

        val said = composeRule.onNode(hasText("Câu 8, đúng hay sai")).fetchSemanticsNode()
            .config[SemanticsProperties.Text].map { it.text }
        assertEquals(
            listOf("老师", "lǎoshī", "学生", "xuésheng", "giáo viên; học sinh, sinh viên", "Câu 8, đúng hay sai"),
            said,
        )
    }

    @Test
    fun almostEnough_isNotShownAsEnough() {
        show(Failed.copy(outcome = LessonOutcome.Scored(79.9, passed = false)))

        assertShows("Cần thêm 1%", "Bạn được 79%", "Cần 80%")
        assertTrue(composeRule.shownTexts().none { "được 80%" in it })
    }

    @Test
    fun neededScoreWithAFraction_neverContradictsTheVerdict() {
        show(Failed.copy(passScore = 80.5, outcome = LessonOutcome.Scored(80.2, passed = false)))
        assertShows("Cần thêm 1%", "Bạn được 80%", "Cần 81%")

        change(Passed.copy(passScore = 80.5, outcome = LessonOutcome.Scored(80.5, passed = true)))
        assertShows("80%", "Cần đạt từ 80%")
    }

    /** The server has the last word, also with a limit that the lesson on the phone does not know yet. */
    @Test
    fun failedAtTheLimitOfTheLesson_showsNoLimit() {
        show(Failed.copy(outcome = LessonOutcome.Scored(79.9, passed = false)))
        assertShows("Cần 80%")

        listOf(80.0 to "80%", 85.0 to "85%").forEach { (percent, shown) ->
            change(Failed.copy(outcome = LessonOutcome.Scored(percent, passed = false)))
            assertShows("Chưa đạt bài: Đây là cái gì?", shown, "điểm bài", "4 câu sai")
            val texts = composeRule.shownTexts()
            assertTrue("$texts", texts.none { it.startsWith("Cần") || "Bạn được" in it })
            assertEquals("Chưa đạt bài: Đây là cái gì? $shown điểm bài", spoken(LessonResultTestTags.VERDICT))
        }
    }

    @Test
    fun passedBelowTheLimitOfTheLesson_showsNoLimit() {
        show(Passed.copy(outcome = LessonOutcome.Scored(80.0, passed = true)))
        assertShows("80%", "Cần đạt từ 80%")

        listOf(79.9 to "79%", 60.0 to "60%").forEach { (percent, shown) ->
            change(Passed.copy(outcome = LessonOutcome.Scored(percent, passed = true)))
            assertShows("Đạt bài: Đây là cái gì?", shown, "điểm bài", "3 từ mới")
            val texts = composeRule.shownTexts()
            assertTrue("$texts", texts.none { it.startsWith("Cần") })
            assertEquals("Đạt bài: Đây là cái gì? $shown điểm bài", spoken(LessonResultTestTags.VERDICT))
        }
    }

    @Test
    fun waiting_showsTheScore_andOnlyTheWayBack() {
        show(Waiting)

        assertShows("Đạt bài: Đây là cái gì?", "92%", "3 từ mới", "Đang gửi kết quả")
        assertTrue(composeRule.shownTexts().none { "Chưa gửi" in it })
        composeRule.onNodeWithTag(PrimaryButtonTestTags.SPINNER, useUnmergedTree = true).assertExists()
        assertEquals(listOf("Đang gửi kết quả", "Về lộ trình"), buttons())
        tap("Đang gửi kết quả")
        assertEquals(emptyList<String>(), taps.all)
        tap("Về lộ trình")
        assertEquals(listOf("path"), taps.all)
    }

    @Test
    fun waitingAfterAFail_doesNotOfferTheLessonAgainYet() {
        show(Failed.copy(delivery = ResultDelivery.Sending))

        assertShows("Cần thêm 11%", "4 câu sai")
        assertEquals(listOf("Đang gửi kết quả", "Về lộ trình"), buttons())
    }

    @Test
    fun notSent_keepsTheScore_andSendsAgain_withoutPromises() {
        show(NotSent)

        assertShows("92%", "Chưa gửi được kết quả", "3 từ mới")
        val all = composeRule.shownTexts().joinToString()
        listOf("giữ trên máy", "đã lưu", "bài tiếp", "mở").forEach { assertTrue("$it in $all", it !in all) }
        assertEquals(listOf("Gửi lại", "Về lộ trình"), buttons())
        tap("Gửi lại")
        tap("Về lộ trình")
        assertEquals(listOf("send again", "path"), taps.all)
    }

    @Test
    fun notSentAfterAFail_sendsFirst() {
        show(Failed.copy(delivery = ResultDelivery.NotSent))

        assertShows("Cần thêm 11%", "Chưa gửi được kết quả", "4 câu sai")
        assertEquals(listOf("Gửi lại", "Về lộ trình"), buttons())
    }

    @Test
    fun sendingAgain_keepsTheNotice_untilItIsSent() {
        show(NotSent)
        change(Waiting)
        assertShows("Chưa gửi được kết quả", "Đang gửi kết quả")

        change(Passed)
        assertTrue(composeRule.shownTexts().none { "Chưa gửi" in it })
        assertEquals(listOf("Học bài tiếp: Người Trung Quốc", "Về lộ trình"), buttons())
    }

    @Test
    fun notScored_saysSo_andOffersTheLessonAgain() {
        show(NotScored)

        assertShows("Chưa tính được điểm")
        assertNoPercent()
        assertTrue(composeRule.shownTexts().none { "ạt bài" in it || "câu sai" in it || "từ mới" in it })
        assertEquals(listOf("Học lại bài", "Về lộ trình"), buttons())
        tap("Học lại bài")
        tap("Về lộ trình")
        assertEquals(listOf("learn again", "path"), taps.all)
    }

    /** The button of the last question and "Gửi lại" are on the spot of the next button. */
    @Test
    fun doubleTap_doesNotReachTheNextButton() {
        result.value = NotSent
        composeRule.setContent { ResultFrame(result.value, taps = taps) }
        advance(300)
        composeRule.onNodeWithText("Về lộ trình").performClick()
        composeRule.onNodeWithText("Gửi lại").performClick()
        assertEquals("just opened", emptyList<String>(), taps.all)

        advance()
        composeRule.runOnIdle { result.value = Passed }
        advance(300)
        composeRule.onNodeWithText("Học bài tiếp: Người Trung Quốc").performClick()
        assertEquals("just changed", emptyList<String>(), taps.all)
        tap("Học bài tiếp: Người Trung Quốc")
        tap("Học bài tiếp: Người Trung Quốc")
        assertEquals("open l4", taps.all.first())
    }

    /** [text] twice, and then the way back: as fast as it gets, and while the next screen comes in. */
    private fun assertLeavesOnce(state: LessonUiState.Finished, text: String, expected: String) {
        change(state)
        taps.all.clear()
        composeRule.onNodeWithText(text).performClick()
        composeRule.onNodeWithText(text).performClick()
        advance(700)
        composeRule.onNodeWithText(text).performClick()
        composeRule.onNodeWithText("Về lộ trình").performClick()
        assertEquals(text, listOf(expected), taps.all)

        advance()
        tap(text)
        assertEquals("$text, still here later", listOf(expected, expected), taps.all)
    }

    @Test
    fun doubleTap_leavesOnlyOnce() {
        show(Passed)
        assertLeavesOnce(Passed, "Học bài tiếp: Người Trung Quốc", "open l4")
        assertLeavesOnce(Failed, "Học lại bài", "learn again")
        assertLeavesOnce(Failed, "Về lộ trình", "path")
        assertLeavesOnce(Passed.copy(delivery = ResultDelivery.Sent(openLesson = null)), "Về lộ trình", "path")
    }

    @Test
    fun spokenVerdict_endsTheNameOnlyOnce() {
        show(Passed)
        val names = mapOf("Tôi là Lan" to "Tôi là Lan.", "Tôi là Lan." to "Tôi là Lan.", "你好吗？" to "你好吗？")
        names.forEach { (name, said) ->
            change(Passed.copy(title = name))
            assertEquals("Đạt bài: $said 92% điểm bài. Cần đạt từ 80%", spoken(LessonResultTestTags.VERDICT))
        }
    }

    @Test
    fun screenReader_hearsTheVerdictAsOne_andFindsTheTitles() {
        show(Passed)
        assertEquals(
            "Đạt bài: Đây là cái gì? 92% điểm bài. Cần đạt từ 80%",
            spoken(LessonResultTestTags.VERDICT),
        )
        composeRule.onNodeWithTag(LessonResultTestTags.VERDICT).assert(isHeading())
        composeRule.onNodeWithText("3 từ mới").assert(isHeading())
        composeRule.onNodeWithTag(LessonResultTestTags.DELIVERY)
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))

        change(Failed)
        assertEquals(
            "Chưa đạt bài: Đây là cái gì? Cần thêm 11%. Được 69%, cần 80%",
            spoken(LessonResultTestTags.VERDICT),
        )
        composeRule.onNode(hasText("4 câu sai")).assert(isHeading())

        change(NotScored)
        assertTrue(spoken(LessonResultTestTags.VERDICT).startsWith("Chưa tính được điểm. "))
        assertEquals(0, composeRule.onAllNodesWithTag(LessonResultTestTags.DELIVERY).fetchSemanticsNodes().size)
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Reference images (Roborazzi). `passed`, `failed` and `submit-error` have the name of a design image in
 * docs/features/lesson/design/screens/ (ADR-0020). They differ from it where slice 1 does: the name of the lesson
 * instead of its number, no score for speaking, no row for a test at the end, and no word of a result that is kept on
 * the phone. The spinner moves forever, so the clock stands still at a fixed time.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class LessonResultScreenshotTest {
    @Test
    fun passed_light() = runComposeUiTest {
        showStill(Passed)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_passed_light.png")
    }

    @Test
    fun passed_dark() = runComposeUiTest {
        showStill(Passed, darkTheme = true)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_passed_dark.png")
    }

    @Test
    fun failed_light() = runComposeUiTest {
        showStill(Failed)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_failed_light.png")
    }

    @Test
    fun failed_dark() = runComposeUiTest {
        showStill(Failed, darkTheme = true)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_failed_dark.png")
    }

    @Test
    fun submitError_light() = runComposeUiTest {
        showStill(NotSent)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_submit-error_light.png")
    }

    @Test
    fun waiting_light() = runComposeUiTest {
        showStill(Waiting)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_waiting_light.png")
    }

    @Test
    fun notScored_light() = runComposeUiTest {
        showStill(NotScored)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_not-scored_light.png")
    }

    @Test
    fun studied_light() = runComposeUiTest {
        showStill(
            Passed.copy(outcome = LessonOutcome.Studied, delivery = ResultDelivery.Sent(openLesson = null)),
        )
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_studied_light.png")
    }

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun submitError_en() = runComposeUiTest {
        showStill(NotSent)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_submit-error_en.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun failedSubmitError_small() = runComposeUiTest {
        showStill(Failed.copy(delivery = ResultDelivery.NotSent))
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_failed-submit-error_small.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun failed_largeFont_small() = runComposeUiTest {
        showStill(Failed, fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_failed_large-font_small.png")
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun passed_landscape() = runComposeUiTest {
        showStill(Passed)
        onRoot().captureRoboImage("src/test/screenshots/LessonResultScreen_passed_landscape.png")
    }

    private fun ComposeUiTest.showStill(
        result: LessonUiState.Finished,
        darkTheme: Boolean = false,
        fontScale: Float = 1f,
    ) {
        mainClock.autoAdvance = false
        setContent { ResultFrame(result, darkTheme, fontScale) }
        mainClock.advanceTimeBy(CLOCK_MILLIS)
    }

    private companion object {
        const val SMALL = "vi-w360dp-h640dp-xxhdpi"
        const val CLOCK_MILLIS = 800L
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultSpeechTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * What a screen reader says by itself (spec lesson, KB-43): Android reports a change in a live region that it already
 * knew, with the words below.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class LessonResultSpeechTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val result = mutableStateOf(Waiting)
    private val changedNodes = mutableListOf<Int>()

    /** Changes without new words, as node and kind. */
    private val otherChanges = mutableListOf<Pair<Int, Int>>()

    @Before
    fun turnOnAScreenReader() {
        composeRule.mainClock.autoAdvance = false
        val context = ApplicationProvider.getApplicationContext<Context>()
        shadowOf(context.getSystemService(AccessibilityManager::class.java)).apply {
            setEnabled(true)
            setTouchExplorationEnabled(true)
            setEnabledAccessibilityServiceList(listOf(AccessibilityServiceInfo()))
        }
    }

    private fun composeView() = (composeRule.onRoot().fetchSemanticsNode().root as ViewRootForTest).view

    private fun open(state: LessonUiState.Finished) {
        result.value = state
        composeRule.setContent { ResultFrame(result.value) }
        (composeView().parent as ViewGroup).accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onRequestSendAccessibilityEvent(
                host: ViewGroup,
                child: View,
                event: AccessibilityEvent,
            ): Boolean {
                val isChange = event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                val newWords = AccessibilityEvent.CONTENT_CHANGE_TYPE_CONTENT_DESCRIPTION
                // A region that gets another height is reported once more, as another subtree with the same words.
                if (isChange && event.contentChangeTypes and newWords != 0) {
                    changedNodes += shadowOf(event).virtualDescendantId
                } else if (isChange) {
                    otherChanges += shadowOf(event).virtualDescendantId to event.contentChangeTypes
                }
                return true
            }
        }
    }

    /** A change of a state reaches the composition only once the main thread is idle, so that comes before the time. */
    private fun advance(millis: Long) {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(millis)
        composeRule.waitForIdle()
    }

    private fun change(state: LessonUiState.Finished) {
        changedNodes.clear()
        composeRule.runOnIdle { result.value = state }
        advance(1_000)
    }

    /** The words of each change that Android got of the region [tag]. */
    private fun said(tag: String): List<String> {
        val id = composeRule.onNodeWithTag(tag).fetchSemanticsNode().id
        val info = composeView().accessibilityNodeProvider.createAccessibilityNodeInfo(id)!!
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, info.liveRegion)
        val kinds = otherChanges.filter { it.first == id }.map { it.second }
        assertTrue("$tag: $kinds", kinds.all { it == AccessibilityEvent.CONTENT_CHANGE_TYPE_SUBTREE })
        return changedNodes.filter { it == id }.map { info.contentDescription?.toString().orEmpty() }
    }

    private val verdict get() = said(LessonResultTestTags.VERDICT)
    private val delivery get() = said(LessonResultTestTags.DELIVERY)

    private val SemanticsNode.hasWords: Boolean
        get() = string.isNotBlank() ||
            config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.isNotBlank() } ||
            !infoOf(this)?.stateDescription.isNullOrBlank() ||
            children.any { it.hasWords }

    private fun infoOf(node: SemanticsNode): AccessibilityNodeInfo? =
        composeView().accessibilityNodeProvider.createAccessibilityNodeInfo(node.id)

    /** What a swipe stops at, as Android has it. */
    private fun stops(): List<SemanticsNode> =
        composeRule.onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { infoOf(it)?.isScreenReaderFocusable == true }

    private fun assertEveryStopHasWords(isDeliveryOne: Boolean) {
        val stops = stops()
        fun tags(nodes: List<SemanticsNode>) = nodes.map { it.config.getOrNull(SemanticsProperties.TestTag) }
        assertTrue("the verdict", LessonResultTestTags.VERDICT in tags(stops))
        assertEquals("the delivery", isDeliveryOne, LessonResultTestTags.DELIVERY in tags(stops))
        assertEquals("without words", emptyList<String?>(), tags(stops.filterNot { it.hasWords }))
    }

    /** An empty description would be a stop without a word. */
    @Test
    fun aSwipe_neverStopsWhereNothingIsSaid() {
        open(Waiting)
        advance(1_500)
        assertEveryStopHasWords(isDeliveryOne = false)
        change(Passed)
        assertEveryStopHasWords(isDeliveryOne = false)

        change(NotSent)
        assertEveryStopHasWords(isDeliveryOne = true)
        change(Passed)
        assertEveryStopHasWords(isDeliveryOne = true)
    }

    @Test
    fun opening_saysTheVerdictOnce() {
        open(Waiting)
        advance(400)
        changedNodes.clear()
        advance(1_000)

        assertEquals(listOf("Đạt bài: Đây là cái gì? 92% điểm bài. Cần đạt từ 80%"), verdict)
        assertEquals("nothing failed", emptyList<String>(), delivery)
    }

    @Test
    fun serverAnswer_saysOnlyWhatIsNew() {
        open(Waiting)
        advance(1_500)

        change(Passed)
        assertEquals("the same score", emptyList<String>(), verdict)
        assertEquals("the usual way", emptyList<String>(), delivery)

        change(Failed)
        assertEquals(listOf("Chưa đạt bài: Đây là cái gì? Cần thêm 11%. Được 69%, cần 80%"), verdict)
    }

    @Test
    fun noScoreAfterAll_isSaid() {
        open(Waiting)
        advance(1_500)

        change(NotScored)
        assertEquals(
            listOf(
                "Chưa tính được điểm. " +
                    "Máy chủ chưa ghi nhận được câu trả lời của lượt này. Học lại bài để có điểm nhé.",
            ),
            verdict,
        )
    }

    @Test
    fun everyFailure_isSaid_alsoTheSameAgain() {
        open(Waiting)
        advance(1_500)
        val failure = "Chưa gửi được kết quả. " +
            "Hãy gửi lại trước khi rời màn này, nếu không kết quả lượt này sẽ mất."

        change(NotSent)
        assertEquals(listOf(failure), delivery)
        change(Waiting)
        assertEquals(listOf("Đang gửi kết quả"), delivery)
        change(NotSent)
        assertEquals(listOf(failure), delivery)
        change(Waiting)
        change(Passed)
        assertEquals(listOf("Đã gửi kết quả"), delivery)
    }
}
```

**Khung cho commit test.** `LessonAttempt.kt` ở commit test, sửa từ bản của T-015; mục 3.1 sửa tiếp từ bản này:

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt`:

```diff
--- a/feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt
+++ b/feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt
@@ -58,20 +58,14 @@ internal class LessonAttempt(
         else -> ResultDelivery.Sending
     }
 
-    fun finished(settled: SettledLesson): LessonUiState.Finished {
-        val wrong = settled.submission.results
-            .filter { it.tryNumber == 1 && it.outcome == AttemptOutcome.WRONG }
-            .map { it.exerciseId }
-            .toSet()
-        return LessonUiState.Finished(
-            title = lesson.title,
-            passScore = lesson.passScore,
-            outcome = outcome(settled),
-            delivery = delivery(),
-            wrongQuestions = lesson.exercises.filter { it.id in wrong },
-            newWords = lesson.newWordIds.mapNotNull { lesson.words[it] },
-        )
-    }
+    fun finished(settled: SettledLesson) = LessonUiState.Finished(
+        title = lesson.title,
+        passScore = lesson.passScore,
+        outcome = outcome(settled),
+        delivery = delivery(),
+        wrongQuestions = emptyList(),
+        newWords = lesson.newWordIds.mapNotNull { lesson.words[it] },
+    )
 
     /**
      * Spec lesson, section 6. A lesson without a percentage leaves `score` out. [lessonId] is the one of the
```

`LessonResultScreen.kt` ở commit test, chưa vẽ gì:

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultScreen.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.Tone

/**
 * The end of a lesson: everything it shows comes from [result]. The buttons stay, the rest scrolls. Until the server
 * has answered there is no way on to the next lesson.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun LessonResultScreen(
    result: LessonUiState.Finished,
    onSendAgain: () -> Unit,
    onLearnAgain: () -> Unit,
    onNextLesson: (NextLesson) -> Unit,
    onBackToPath: () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) {
    Surface(
        modifier = modifier.fillMaxSize().testTag(LessonResultTestTags.SCREEN),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.windowInsetsPadding(windowInsets)) {
            Box(Modifier.testTag(LessonResultTestTags.CONTENT))
            Box(Modifier.testTag(LessonResultTestTags.VERDICT))
            Box(Modifier.testTag(LessonResultTestTags.DELIVERY))
            Box(Modifier.testTag(LessonResultTestTags.ACTIONS))
        }
    }
}

@Suppress("UNUSED_PARAMETER")
internal fun tonesOf(words: List<Word>): List<Tone> = emptyList()

internal object LessonResultTestTags {
    const val SCREEN = "lesson_result_screen"
    const val CONTENT = "lesson_result_content"
    const val VERDICT = "lesson_result_verdict"
    const val DELIVERY = "lesson_result_delivery"
    const val ACTIONS = "lesson_result_actions"
}
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code, test và khung của plan, ngày 2027-01-02, máy macOS, trên `488b774`.
- **Nền:** `488b774` là nhánh chính `b478376` (đã có T-014) cộng bản thử của T-015, T-022, T-013, theo thứ tự sẽ chạy thật. Phải chạy lại cả mục 4 khi bắt đầu task, vì code thật của T-022 và T-013 có thể khác bản thử. T-015 đã merge (`b9b691b`) và code ngoài `docs/` giống hệt bản thử trong nền này.

| Lệnh | Trên | Kết quả |
| --- | --- | --- |
| Lệnh test ở đầu mục 4 | Khung | 119 test, 44 đỏ: mọi test của `LessonResultScreenTest` (24), `LessonResultFrameTest` (11), `LessonResultSpeechTest` (5) và bốn test của `LessonResultTest`. 37 test dừng ở câu khẳng định hay không thấy node, 7 test dừng vì ngoại lệ (mục 4) |
| `:feature:lesson:ktlintCheck checkModuleDependencies` | Khung | Qua |
| Lệnh test ở đầu mục 4 | Code cuối | 119 test, 0 đỏ |
| `:feature:lesson:verifyRoborazziDebug`, test của `:core:exercise`, `ktlintCheck` của hai module, `checkModuleDependencies` | Code cuối | Qua; 12 ảnh chuẩn khớp |
| `scripts/check.sh` | Code cuối | Qua: 3518 test JVM, 0 lỗi, 203 ảnh |
| `./gradlew :app:assembleStagingRelease` | Code cuối | Build được |
| `scripts/design-compare.sh lesson` | Code cuối | Chạy xong, kết quả ở cuối mục này |
| 68 đột biến đối chứng | Code cuối | 67 có test đỏ, 1 còn sống (a03), không đột biến nào lỗi biên dịch. Cả 68 đã chạy lại trên code này; phiên làm task chạy lại 26 dòng ghi "chạy lại" ở mục 4 |

- **Chưa chạy:** máy ảo, máy thật, TalkBack, Linux. Bản staging release build được nhưng chưa nơi nào mở màn này, nên lúc chạy thật sau R8 chưa được kiểm.

**So với thiết kế.** Bốn ảnh ghép sinh ra từ code cuối trên `488b774` và đã mở xem cả bốn. Mọi khác biệt nhìn thấy nằm trong danh sách ở mục 3.1 hay do dữ liệu mẫu:

| Ảnh | Điểm ảnh khác | Nhìn thấy trên ảnh ghép |
| --- | --- | --- |
| `LessonResultScreen_passed_light` | 7,0% | Tên bài thay số bài, không có thẻ điểm nói nên từ mới nằm cao hơn, không có thanh trạng thái và thanh điều hướng của hệ thống |
| `LessonResultScreen_passed_dark` | 6,8% | Như trên |
| `LessonResultScreen_failed_light` | 5,2% | Tên bài thay số bài; không có thẻ điểm nói và dòng phần kiểu đề, thay bằng hai câu sai thường; câu thứ hai của dữ liệu mẫu hỏi hai từ nên hiện cả hai; không có thanh trạng thái và thanh điều hướng của hệ thống |
| `LessonResultScreen_submit-error_light` | 7,3% | Như `passed`, thêm chữ của thẻ gửi lỗi |

**Lỗi tìm ra khi chạy thử, đã sửa trong plan:**

- `clearAndSetSemantics` xóa luôn `testTag` đứng sau nó, nên test không thấy vùng kết quả. `testTag` nay đứng trước.
- Câu hỏi nhiều từ chỉ hiện từ đầu, như thể câu chỉ hỏi từ đó. Nay hiện đủ.
- Ba đột biến a06, b07, w07 lúc đầu còn sống. Đã thêm câu kiểm cho cả ba.
- Rà soát: khi chưa có gì để nói, vùng gửi mang chuỗi rỗng, nên TalkBack dừng ở một chỗ không có tiếng. Nay vùng đó không có `contentDescription` (`aSwipe_neverStopsWhereNothingIsSaid`, s20).
- Rà soát: máy chủ dùng ngưỡng khác ngưỡng trên máy thì dòng ngưỡng hay thước điểm mâu thuẫn với kết luận. Nay bỏ các phần đó ở cả hai chiều (v04, v11, v12).
- Rà soát: số câu sai tính từ vị trí trong bài, nên lệch với số người học đã thấy khi câu quay lại sau "Tải lại bài". Nay nhớ số lúc câu hiện ra (`wrongQuestion_thatCameBack_hasTheNumberOfItsSecondTurn`, a09, a10).
- Rà soát: chạm hai lần vào cùng một nút thì rời màn hai lần, vì `guardedTap` chỉ chặn chạm ngay sau khi nút hiện ra hay đổi chữ. Nay ba nút rời màn dùng chung một chốt (`doubleTap_leavesOnlyOnce`, b09 tới b14).
- Trong test có đồng hồ đứng, đổi trạng thái xong phải `waitForIdle()` rồi mới `advanceTimeBy`, và không dùng `performScrollTo`: nó chờ một hiệu ứng không bao giờ chạy, tới khi hết bộ nhớ. Test dùng hành động `ScrollBy`.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm 7 (module core dùng chung, `:core:exercise`). Mức Cao theo điểm chặn, dù hai file chỉ đổi từ nội bộ sang công khai.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | Hai module; `:core:exercise` có thêm hai hàm công khai |
| B. Độ rõ của yêu cầu | 1 | Spec, ticket và thiết kế rõ; AI tự chốt chữ của thẻ gửi lỗi, trạng thái chưa tính được điểm, cách làm tròn ngưỡng |
| C. Khả năng kiểm chứng tự động | 1 | Mọi tiêu chí của lát 1 có test; TalkBack phải nghe trên máy thật |
| D. Ảnh hưởng chéo | 2 | Đổi kiểu của một trạng thái mà T-017 dựng trên |
| E. Độ mới của kỹ thuật | 1 | Theo mẫu của `PathScreen`; `liveRegion` đã dùng ở T-019. Vẫn chạy thử đủ |
| **Tổng** | 8 | **Mức: Cao**, vì chạm điểm chặn |

**Điểm rủi ro cần rà kỹ:**

- Chữ và nút không được nói hay gợi ý bài sau đã mở khi máy chủ chưa xác nhận.
- Điểm, ngưỡng và phần còn thiếu không được mâu thuẫn với kết luận đạt hay chưa.

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `QuestionParts.kt` và `TapGuard.kt` của `:core:exercise`, chỉ bỏ `internal` ở `Word.toneSyllables` và `guardedTap`, kèm một dòng chú thích. T-022 cũng sửa `QuestionParts.kt`, ngay trên `Word.toneSyllables` (thêm `QuestionOption`), nên khối `diff` ở mục 3.1 chỉ áp được sau T-022. Khác ngữ cảnh thì theo mục 7.
- Chỗ duy nhất dùng `Finished.wrongQuestions` ngoài plan là test của T-015 (mục 3.5).
- Đổi sau này ở `ResultBand`, `ScoreLine`, `ScoreGauge`, `InfoCard`, `WordRow`, `StateMessage` hay nút làm lệch 12 ảnh của màn này: ticket đổi chúng phải ghi lại ảnh.
- Thứ tự chạy: sau T-015, T-022 và T-013, trước T-017. T-016 cần code của T-015; đứng sau T-022 vì cùng sửa `QuestionParts.kt`; đứng sau T-013 vì T-013 dựng trên T-022 và bản thử đã chạy đúng thứ tự này.
- Chưa đề xuất về dự án mẫu: màn này là của riêng app.

**Cho ticket sau:**

- T-017, nối màn: `LessonResultScreen` là `internal`, cùng module. `onSendAgain`, `onLearnAgain` nối với ViewModel; `onBackToPath` gọi `onExitClick()`; `onNextLesson` mở bài tiếp theo với `popUpTo` bài cũ như plan T-015 dặn. Màn tự chừa lề hệ thống, nơi gọi không cộng thêm.
- T-017, học lại hay sang bài mới phải dựng lại màn kết quả từ đầu: hai cờ `rememberSaveable` (đã báo kết quả, đã từng gửi lỗi) không được sống sang lượt sau. Cần một test hai lượt liền nhau, lượt đầu gửi lỗi: lượt sau mới vào kết quả không có thẻ lỗi.
- T-017, nghe TalkBack trên máy thật: mở màn có nghe kết quả đúng một lần không; máy chủ đổi kết quả thì nghe một hay hai lần (báo `SUBTREE` nói trên); bấm "Gửi lại" mà lỗi lần nữa thì có nghe lại câu lỗi không.
- T-017, xem khung ngang trên máy: có cần cho thấy trọn điểm ngay khi mở không.
- T-020, nghe TalkBack trên máy thật: lời đọc của dải kết quả là một `String`, nên chữ Hán trong tên bài mất đánh dấu ngôn ngữ của `HanziText`. Nghe xem giọng Việt đọc tên có chữ Hán thế nào.
- Lát 2, hàng chờ: đổi câu của thẻ gửi lỗi về đúng chữ thiết kế ("Kết quả đã giữ trên máy này"), và xét lại việc chưa mời học lại khi gửi lỗi.
- Lát 2, học lại bài đã đạt mà lần này điểm thấp: màn đang nói "Chưa đạt bài", trong khi KB-36 giữ bài là đã đạt. Ticket T-027 chọn chữ cho trường hợp này.
- Hợp đồng dữ liệu, chưa có mã: kết quả máy chủ trả không có ngưỡng. Máy chủ đổi ngưỡng mà hai bên vẫn cùng kết luận thì màn còn ghi ngưỡng cũ của bài. Muốn hết hẳn thì máy chủ trả thêm `passScore`.
- Lát 3 trở đi, mỗi dạng bài mới: thêm một khóa `lesson_result_type_*` và một nhánh trong `WrongQuestionRow`. `askedWordIds()` mới đọc câu của dạng đúng sai; dạng khác xếp từ theo `wordIds`.
- Lát 6: câu sai của phần kiểu đề gộp một dòng. Lát 7 và 8: thẻ điểm nói nằm trên danh sách từ mới.

## 7. Điều kiện dừng riêng

- Khối `diff` của `QuestionParts.kt` hay `TapGuard.kt` không áp được vì ngữ cảnh khác: chỉ bỏ `internal` ở đúng `Word.toneSyllables` và `guardedTap` (thêm dòng chú thích như trong khối), không sửa gì khác trong file, ghi vào mục 10. Một trong hai khai báo đó không còn, hay đổi kiểu, thì dừng.
- Code của T-015 trên `origin/main` khác các dòng `-` của khối `diff` ở `:feature:lesson`: chỉ khác tên hay vị trí thì sửa cho khớp và ghi vào mục 10. `Finished`, `LessonOutcome` hay `ResultDelivery` có thêm hay bớt trạng thái thì dừng.
- Số đo ở `LessonResultFrameTest` chỉ đạt được bằng cách đổi số trong test: dừng.

## 8. Câu hỏi cho người duyệt

1. Chữ của thẻ gửi lỗi: "Hãy gửi lại trước khi rời màn này, nếu không kết quả lượt này sẽ mất."? Đề xuất: đồng ý cho lát 1, lát 2 đổi về chữ thiết kế.
2. Tên bài thay cho số bài ở dải kết quả và các nút? Đề xuất: đồng ý. Muốn có số thì hợp đồng dữ liệu phải thêm trường.
3. Năm khóa đổi chữ dùng đúng cột "Làm theo spec" của `design/README.md`, mục 2.3? Đề xuất: đồng ý. Mục 2.1 của file đó giữ chữ trên ảnh cho năm khóa này, và đã có đủ tám khóa mới.
4. Câu bị máy chủ từ chối vẫn hiện trong danh sách câu sai? Đề xuất: đồng ý ở lát 1.
5. Khung ngang phải cuộn để thấy hết điểm? Đề xuất: đồng ý, KB-43 chỉ đòi cuộn được tới hết.
6. Khi kết luận của máy chủ trái với ngưỡng trên máy thì bỏ dòng ngưỡng, thước và "Cần thêm", dù KB-37 ghi "thấy điểm, ngưỡng và còn thiếu bao nhiêu"? Đề xuất: đồng ý, như `design/README.md`, mục 2.3: nói số sai còn tệ hơn không nói.

## 9. Quyết định duyệt

- **Quyết định:**
- **Người duyệt:** , **duyệt chéo:**
- **Ghi chú:**

## 10. Nhật ký thực hiện
