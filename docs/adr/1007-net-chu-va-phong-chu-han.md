---
id: ADR-1007
title: Dữ liệu nét chữ để trên R2 mỗi chữ một file; phông chữ Hán là Noto Sans SC tập con đóng gói trong app
status: accepted             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [AI theo ADR-1008]
supersedes:
superseded_by:
---

# ADR-1007: DỮ LIỆU NÉT CHỮ VÀ PHÔNG CHỮ HÁN

**Chấp nhận:** 2027-01-01, AI ghi theo lời giao chung của dev (anh Nhật). AI xin duyệt bảy ADR, hai spec và phần backend trả thêm; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Lời này giao AI tự quyết, không phải lời duyệt riêng cho nội dung ADR này ([ADR-1008](1008-ai-tu-duyet-o-app-nay.md)).

## Bối cảnh

Dạng `write_character` cần nét và thứ tự nét. Đề xuất đã chọn Hanzi Writer Data, theo Arphic Public License: giữ tách riêng, kèm giấy phép, công bố bản đã sửa.

Mọi màn đều có chữ Hán, và đề xuất yêu cầu chữ rõ nét, chỉnh được cỡ. Cùng một mã chữ có thể vẽ khác nhau theo tiếng Trung, Nhật, Hàn; phông hệ thống thì tùy máy và ngôn ngữ của máy. Nội dung đến từ máy chủ, nên chữ mới có thể xuất hiện mà không phát hành app.

Số đo ngày 2027-01-01, từ file gốc:

| Thứ | Dung lượng |
| --- | --- |
| [hanzi-writer-data 2.0.1](https://www.npmjs.com/package/hanzi-writer-data) | 9.574 chữ, 32,2 MB, trung bình 3,4 KB mỗi chữ, có đủ 6.763 chữ của GB 2312 |
| 600 chữ bất kỳ của gói trên | 1,7 MB; nén từng file còn 0,78 MB |
| [Noto Sans SC, phông biến thiên](https://github.com/google/fonts/tree/main/ofl/notosanssc) 100-900, bản đầy đủ | 17,8 MB |
| Bản tĩnh đầy đủ tạo từ phông trên | 10,6 MB mỗi độ đậm |
| Tập con 3.755 chữ (GB 2312 bậc 1) | 1,22 MB mỗi độ đậm; nén còn 0,78 MB (700), 0,77 MB (900) |
| Tập con 6.763 chữ (cả GB 2312), Bold 700 | 2,23 MB; nén còn 1,42 MB |
| Tập con 6.763 chữ (cả GB 2312), Black 900 | 2,23 MB; nén còn 1,39 MB |
| **Hai độ đậm 700 và 900, cả GB 2312** | **4,46 MB; nén còn 2,81 MB** |
| Phông biến thiên, tập con cả GB 2312, giữ cả trục 100-900 | 3,74 MB; nén còn 2,50 MB |

Tập con đo bằng fontTools, định dạng TTF, nén gzip, kèm chữ Latin, nguyên âm pinyin có dấu và dấu câu tiếng Trung. Phông gốc có đủ 6.763 chữ.

Thiết kế dùng hai độ đậm cho chữ Hán: 900 cho `hanziDisplay`, `hanziDisplayCompact`, `hanziLarge`; 700 cho `hanziMedium`, `hanziSmall`, `hanziInline`.

## Quyết định

**1. Dữ liệu nét.**

- Mỗi chữ một file JSON trên R2, tải qua `:core:assets`. Đường dẫn có thư mục phiên bản và dùng mã Unicode của chữ, ví dụ `strokes/v1/4f60.json`, vì `AssetPath` chỉ nhận chữ Latin và số.
- Nội dung file giữ nguyên từng byte so với bản gốc. Bài có câu viết thì tải trước nét của các chữ trong bài.
- Không trộn nét vào JSON của bài, vào phông chữ hay vào code.
- Theo [giấy phép](https://raw.githubusercontent.com/chanind/hanzi-writer-data/master/ARPHICPL.TXT): `ARPHICPL.TXT` nguyên văn nằm cạnh dữ liệu trên R2 và trong màn giấy phép của app, kèm nguồn Hanzi Writer Data và Make Me a Hanzi.
- Sửa nét của một chữ thì tạo thư mục phiên bản mới, ghi trong file đã sửa là sửa gì và khi nào, và công bố cả bộ đã sửa ở một địa chỉ công khai theo cùng giấy phép.

**2. Phông chữ Hán.**

- Đóng gói hai file tĩnh Noto Sans SC Bold 700 và Black 900, tạo từ phông biến thiên. Mỗi file là tập con đủ 6.763 chữ của GB 2312 cùng mọi chữ có trong danh sách từ HSK 3.0. Đặt trong `:core:designsystem`.
- Mọi kiểu chữ Hán trỏ tới đúng 700 hoặc 900. Khai báo độ đậm không có trong phông thì hệ thống chọn bản gần nhất hay tự làm đậm, chữ sai thiết kế mà không báo lỗi; vì vậy có test kiểm.
- Chỉ dùng cho chữ Hán. Pinyin và tiếng Việt dùng Onest, phông Latin của app; Onest có đủ nguyên âm pinyin mang dấu.
- Chữ ngoài tập con thì hệ thống tự thay bằng phông của máy, và đoạn chữ Hán khai báo ngôn ngữ `zh-Hans` để chọn đúng dạng giản thể.
- Kèm giấy phép OFL trong màn giấy phép. Không đặt tên phông đã cắt có chữ "Source", vì đó là tên được giữ riêng.
- Script tạo tập con và danh sách chữ nằm trong repo, để tạo lại được.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Nét trên R2, mỗi chữ một file (đã chọn) | App không nặng thêm; chỉ tải chữ cần; giấy phép tách rõ | Thêm nhiều lượt tải nhỏ |
| Nét đóng gói trong app | Có ngay | 32 MB nếu đủ chữ; cắt bớt thì chữ mới phải chờ bản app mới |
| Phông tập con GB 2312 đóng gói (đã chọn) | Chữ giống nhau trên mọi máy và trong ảnh kiểm thử; hiện ngay; đúng hai độ đậm của thiết kế | Thêm 4,46 MB, nén còn khoảng 2,8 MB; chữ hiếm rơi về phông hệ thống |
| Một phông biến thiên tập con | Nhỏ hơn một chút (3,74 MB); mọi độ đậm | Chưa kiểm cách vẽ trên các máy và trong ảnh kiểm thử; chỉ bớt khoảng 0,3 MB sau nén |
| Chỉ một độ đậm | Bớt một nửa | Sai thiết kế, hoặc hệ thống tự làm đậm |
| Phông chỉ gồm chữ HSK 1-2 | Nhẹ nhất | Nội dung mới từ máy chủ có chữ ngoài tập, một câu lẫn hai phông |
| Phông đầy đủ | Không thiếu chữ | 10,6 MB mỗi độ đậm |
| Tải phông về từ R2 | App nhẹ | Lần mở đầu chữ đổi dạng khi phông về; thêm trạng thái lỗi |
| Phông hệ thống | Không tốn dung lượng | Khác nhau giữa các máy, có thể ra dạng chữ Nhật; không kiểm được bằng ảnh |

## Hệ quả

- **Tích cực:** chữ Hán ổn định trên mọi máy; thêm chữ viết mới không cần phát hành app.
- **Phải chấp nhận:** hai độ đậm làm app nặng thêm khoảng 2,8 MB khi tải về (ước lượng bằng gzip, chưa đo trên bản build), thêm một độ đậm nữa là thêm khoảng 1,4 MB; dữ liệu nét và phông là hai nguồn khác nhau nên dáng chữ mẫu viết không trùng hẳn chữ hiển thị; **người rành luật phải xem lại Arphic Public License trước khi phát hành**, nhất là nghĩa vụ với dữ liệu đã đổi định dạng.
- **Việc AI phải tuân thủ:** nét chữ chỉ tải qua `:core:assets` theo mã Unicode và thư mục phiên bản; không sửa nội dung file nét tại chỗ, không trộn dữ liệu nét vào JSON bài, code hay phông; sửa nét thì tạo phiên bản mới, ghi chú trong file và công bố theo cùng giấy phép; luôn giữ `ARPHICPL.TXT` nguyên văn và giấy phép OFL trong màn giấy phép; chữ Hán dùng kiểu chữ Hán của `:core:designsystem`, khai báo ngôn ngữ `zh-Hans`, không viết tên phông trong feature; phông chữ Hán có đúng hai độ đậm 700 và 900, mọi kiểu chữ Hán trỏ tới độ đậm có trong phông, không để hệ thống tự làm đậm, có test kiểm mọi kiểu; pinyin và tiếng Việt dùng phông Latin của app, không dùng phông chữ Hán; thêm độ đậm hay phông khác phải nêu dung lượng trong plan.
