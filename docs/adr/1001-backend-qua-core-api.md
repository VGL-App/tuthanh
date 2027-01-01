---
id: ADR-1001
title: App có backend, gọi qua `:core:api` bằng Retrofit và OkHttp; file tĩnh vẫn ở R2 chỉ thêm mới
status: accepted             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [AI theo ADR-1008]
supersedes: ADR-0006         # chỉ trong app này; file ADR-0006 của dự án mẫu giữ nguyên
superseded_by:
---

# ADR-1001: APP CÓ BACKEND, GỌI QUA `:CORE:API`; FILE TĨNH VẪN Ở R2 CHỈ THÊM MỚI

**Chấp nhận:** 2027-01-01, AI ghi theo lời giao chung của dev (anh Nhật). AI xin duyệt bảy ADR, hai spec và phần backend trả thêm; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Lời này giao AI tự quyết, không phải lời duyệt riêng cho nội dung ADR này ([ADR-1008](1008-ai-tu-duyet-o-app-nay.md)).

## Bối cảnh

ADR-0006 nói không có backend, dữ liệu người dùng nằm trên máy. Tứ Thanh cần máy chủ cho nội dung bài, tiến độ, lịch ôn, chấm phát âm, tài khoản và gói trả phí ([proposal.md](../research/proposal.md), mục 9). Backend do dev làm và chưa có, nên app phải code và thử được trước. Cấu trúc dữ liệu nháp ở [lesson-contract.md](../research/lesson-contract.md).

## Quyết định

**1. Phần nào của ADR-0006 đổi.**

| Quy tắc của ADR-0006 | Trong app này |
| --- | --- |
| Không xây dựng backend | Bỏ |
| Dữ liệu người dùng lưu trên máy | Bỏ. Tiến độ, lịch ôn, từ đã lưu, quyền dùng gói nằm ở máy chủ. Máy chỉ giữ các thứ ở bảng dưới |
| File trên R2 truy cập qua `:core:assets` | Giữ, theo ADR-0015 |
| File đã phát hành không sửa, không xóa; đường dẫn có phiên bản hay mã băm | Giữ |
| CI chỉ ghi được vào phần staging của R2; đẩy lên production là việc của người | Giữ |

Dữ liệu trên máy, đủ danh sách. Thêm loại khác thì nêu trong plan:

| Dữ liệu | Ghi chú |
| --- | --- |
| Cài đặt, gồm giờ nhắc học và mốc "đã mời nhắc" | Thuộc về máy |
| Chỗ đang làm dở; kết quả chưa gửi được | Gắn mã người học đã tạo ra nó |
| Mã khách, mã phiên, mã làm mới, khóa của lời gọi tạo khách, tên và email để hiện | Chỉ `:core:api` giữ (ADR-1003) |
| Bản ghi âm tạm | ADR-1002 |
| Mốc "hôm nay đã học" | Chỉ dùng cho nhắc học (ADR-1005), không dùng tính chuỗi ngày |
| File tải từ R2 | ADR-0015 |

**2. Module.**

- `:core:api` chứa HTTP, JSON, mã phiên, các interface repository dùng chung và model. Dịch vụ HTTP, DTO và lớp cài đặt là `internal`.
- Feature chỉ thấy interface repository và model. Nhiều feature dùng chung một repository (tiến độ, từ đã lưu, quyền dùng gói), nên interface nằm ở core, không nằm trong một feature.
- `:core:api-fake` là bản giả chạy bằng JSON mẫu theo đúng hợp đồng, có cả độ trễ và lỗi giả lập. Chỉ staging và test phụ thuộc module này; bản production không chứa nó. Staging chuyển từng repository sang bản thật khi API của nó sẵn.

**3. Thư viện** (kiểm trên Maven Central ngày 2027-01-01).

- Retrofit 3.0.0 cùng `converter-kotlinx-serialization` 3.0.0, khai báo OkHttp 5.5.1 thay bản 4.12.0 mà Retrofit kéo theo.
- JSON dùng kotlinx.serialization 1.9.0 đã có trong dự án. Bản mới nhất 1.13.0 cần kotlin-stdlib 2.4.10, còn dự án ở Kotlin 2.2.10, nên chưa nâng.
- `:core:assets` giữ `HttpURLConnection` (ADR-0015).

**4. Địa chỉ máy chủ** theo biến thể build, chỉ https. Staging khai báo trong `app/build.gradle.kts`. Production là tham số `-PapiBaseUrl` do người phát hành đưa vào; thiếu thì build production dừng, như `-PassetsBaseUrl`.

**5. Khách.** Máy chủ cấp mã khách và mã phiên ở lần gọi API đầu. App không tự sinh mã người dùng và không dùng mã thiết bị. Chi tiết tài khoản, phiên và khóa chống trùng của lời gọi tạo khách ở ADR-1003.

**6. Nội dung.** App gửi danh sách dạng bài nó hiểu. Gặp `type` lạ, hay một câu đọc không được, thì bỏ qua đúng câu đó, ghi log loại câu và mã câu, bài vẫn chạy. Không còn câu nào thì báo lỗi kèm nút thử lại. Trường JSON lạ thì bỏ qua.

`AssetPath` ném lỗi khi đường dẫn sai dạng, ví dụ mã băm dưới 8 ký tự hex. Vì vậy `:core:api` kiểm đường dẫn ngay khi đọc JSON: đường dẫn sai dạng trong một câu, hay trong từ mà câu đó hỏi, thì câu đó tính là không đọc được; ở từ chỉ để tra nghĩa thì bỏ file đó.

**7. Lỗi và thử lại.**

| Tình huống | App làm |
| --- | --- |
| Không kết nối được, quá thời gian | Báo `NetworkFailureReporter` để hiện popup chung (ADR-0024); repository trả lỗi mạng. Có một ngoại lệ ở dòng dưới |
| Chờ chấm phát âm quá 15 giây, máy vẫn có mạng | Không báo `NetworkFailureReporter`; repository trả lỗi quá thời gian để màn câu nói hiện trạng thái lỗi chấm. Bản ghi còn, gửi lại cùng `attemptId` |
| 5xx, 429 | Lời gọi đọc và lời gọi có mã chống trùng tự thử lại tối đa 2 lần, chờ tăng dần, theo `Retry-After` khi có; vẫn lỗi thì vào `UiState` kèm nút thử lại |
| 401 | Làm mới mã phiên đúng một lần, nhiều lời gọi dùng chung một lần làm mới; vẫn 401 thì báo mất phiên, xử lý theo ADR-1003, mục 2 |
| 4xx khác | Không tự thử lại |
| Ghi kết quả bài | Mỗi lượt có `attemptId` do app tạo. Chưa gửi được thì giữ trên máy, gửi lại khi có mạng hay khi mở app |

Ngoại lệ khi chờ chấm phát âm:

- **Lý do:** `NetworkDialogController.reportNetworkFailure` hiện popup mất mạng ngay, không kiểm máy có mạng hay không. Máy chủ chấm chậm không phải là mất mạng, mà popup lại che nút gửi lại và nút bỏ qua.
- **Cách xét:** 15 giây tính từ lúc gửi bản ghi, gồm cả các lần tự thử lại. Lời gọi chấm không đặt giới hạn chờ trả lời nào ngắn hơn (mặc định của OkHttp là 10 giây). Hết giờ thì `:core:api` hỏi trạng thái kết nối của `:core:network` (có Internet dùng được, theo ADR-0024, mục 1). Máy không có mạng thì vẫn báo `NetworkFailureReporter`. Không kết nối được tới máy chủ, hay đứt giữa chừng, thì vẫn báo như dòng đầu của bảng.
- **Việc cần thêm:** `:core:network` hiện chỉ dùng trạng thái này trong nội bộ module, nên plan phải mở nó ra cho module core khác đọc. Feature vẫn không đọc trạng thái mạng.
- **So với ADR-0024, mục 5:** mục đó bắt popup hiện ngay khi **tải file** quá thời gian, kể cả khi hệ thống báo có mạng. Gửi bản ghi đi chấm không phải là tải file, nên ngoại lệ không trái chữ của mục đó, chỉ hẹp hơn ý chung "quá thời gian thì hiện popup". Phạm vi lệch chỉ là lời gọi chấm phát âm. Tải file qua `:core:assets` và mọi lời gọi API khác vẫn báo popup khi quá thời gian; mọi mục khác của ADR-0024 còn nguyên.

**8. Hàng chờ kết quả không được kẹt.** Máy chủ trả trạng thái của từng `attemptId`:

| Trạng thái | App làm |
| --- | --- |
| `recorded` (đã ghi), `duplicate` (đã có) | Xóa khỏi hàng chờ |
| `rejected` (từ chối hẳn), kèm mã lỗi | Ghi log mã lỗi và mã câu, rồi xóa khỏi hàng chờ |
| Không có trạng thái; lỗi mạng, quá thời gian, 401, 429, 5xx | Lỗi tạm thời: giữ lại, gửi sau |

Cả lời gọi bị 400, 404 hay 422 thì app gửi lại từng kết quả một; kết quả nào vẫn bị như vậy thì coi là `rejected`. Chỉ tính khi thân trả lời có mã lỗi của backend: 404 từ proxy hay do sai địa chỉ là lỗi tạm thời. Chỉ lỗi tạm thời mới hoãn việc gộp và đăng xuất (ADR-1003).

Giữ kết quả để gửi lại là để chịu mạng chập chờn, không phải chế độ ngoại tuyến. Bài mới, mở khóa và chuỗi ngày chỉ theo câu trả lời của máy chủ.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Retrofit 3.0.0, OkHttp 5.5.1, kotlinx.serialization (đã chọn) | Khai báo API gọn; gửi file nhiều phần sẵn có; có máy chủ giả để test; POM chỉ cần kotlin-stdlib 2.1.21, hợp Kotlin của dự án | Thêm hai thư viện; Retrofit ít ra bản mới (3.0.0 từ 05/2025) |
| Ktor Client 3.6.3 | Thuần Kotlin, ra bản đều | POM cần kotlin-stdlib 2.3.21 và coroutines 1.11.0, kéo theo nâng bộ build; lợi ích đa nền tảng không dùng tới |
| `HttpURLConnection` tự viết | Không thêm thư viện | Tự làm gửi file, làm mới phiên, thử lại; dễ sai |
| Retrofit với Moshi 1.15.2 | Quen thuộc | Thêm bộ JSON thứ hai cạnh kotlinx.serialization |
| Mỗi feature tự gọi API | Ít module | Trái ADR-0001 khi dùng chung; lặp phần phiên và lỗi |
| Bản giả nằm trong `:core:api` | Ít module | Dữ liệu mẫu lọt vào bản production |

Nguồn: [Retrofit](https://repo1.maven.org/maven2/com/squareup/retrofit2/retrofit/maven-metadata.xml), [OkHttp](https://repo1.maven.org/maven2/com/squareup/okhttp3/okhttp/maven-metadata.xml), [Ktor](https://repo1.maven.org/maven2/io/ktor/ktor-client-core/maven-metadata.xml), [kotlinx.serialization](https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-serialization-json/maven-metadata.xml), cùng file POM của từng bản.

## Hệ quả

- **Tích cực:** app làm xong được trước backend; đổi API chỉ sửa một module; phiên bản app cũ sống được với nội dung mới.
- **Phải chấp nhận:**
  - Máy chủ hỏng thì không học được.
  - Kết quả bị máy chủ từ chối hẳn thì mất; chỉ còn dấu vết trong log.
  - Thêm thư viện là plan rủi ro cao, vì sửa `gradle/libs.versions.toml`. Chưa build thử các phiên bản trên.
  - `scripts/release.sh` của dự án mẫu chưa biết `apiBaseUrl`: cần đề xuất về dự án mẫu trước bản production đầu tiên.
  - Trang `docs/foundation.md` vẫn liệt kê tên ADR-0006, vì app không sửa ADR của dự án mẫu. Các quy tắc về R2 ở đó vẫn đúng.
- **Việc AI phải tuân thủ:** chỉ gọi API máy chủ trong `:core:api`; feature chỉ dùng interface repository và model của `:core:api`, không thấy DTO hay lớp HTTP; bản giả nằm ở `:core:api-fake`, bản production không phụ thuộc module này; không viết địa chỉ máy chủ trong feature hay module core, không tạo giá trị production; gặp dạng bài lạ hay câu đọc không được thì bỏ qua câu đó và ghi log, không dừng app, có test cho trường hợp này; `:core:api` kiểm dạng đường dẫn file khi đọc JSON, sai dạng thì xử lý như câu không đọc được, không để `AssetPath` ném lỗi, có test; mã khách do máy chủ cấp, không dùng mã thiết bị; không tự tính mở khóa, chuỗi ngày hay lịch ôn trên máy; chỉ lưu trên máy các loại dữ liệu trong bảng ở mục 1 của ADR-1001, mốc "hôm nay đã học" chỉ dùng cho nhắc học; mọi lời gọi ghi được thử lại phải có mã chống trùng; kết quả bài chỉ xóa khỏi hàng chờ khi máy chủ trả đã ghi, đã có hay từ chối hẳn cho `attemptId` đó, hoặc khi người học đồng ý bỏ (ADR-1003); từ chối hẳn thì ghi log mã lỗi rồi xóa, lỗi tạm thời thì giữ, có test cho từng nhánh; lỗi kết nối và quá thời gian báo qua `NetworkFailureReporter`, trừ đúng một trường hợp là chờ chấm phát âm quá 15 giây mà `:core:network` cho biết máy vẫn có mạng: khi đó chỉ trả lỗi cho màn câu nói, giữ bản ghi và gửi lại cùng `attemptId`, có test cho cả ba nhánh (quá giờ có mạng thì không báo, quá giờ mất mạng thì báo, không kết nối được thì báo) và test gửi lại dùng cùng `attemptId`; lỗi máy chủ đưa vào `UiState` kèm thử lại; không ghi log mã phiên, thân lời gọi hay thân câu trả lời; file tĩnh chỉ tải qua `:core:assets`, không viết code hay script ghi đè, xóa file trên R2.
