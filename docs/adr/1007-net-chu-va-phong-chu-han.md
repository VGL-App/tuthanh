---
id: ADR-1007
title: Dữ liệu nét chữ để trên R2 mỗi chữ một file; phông chữ Hán là Noto Sans SC tập con đóng gói trong app
status: proposed             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [Nhật]
supersedes:
superseded_by:
---

# ADR-1007: DỮ LIỆU NÉT CHỮ VÀ PHÔNG CHỮ HÁN

## Bối cảnh

Dạng `write_character` cần nét và thứ tự nét. Đề xuất đã chọn Hanzi Writer Data, theo Arphic Public License: giữ tách riêng, kèm giấy phép, công bố bản đã sửa.

Mọi màn đều có chữ Hán, và đề xuất yêu cầu chữ rõ nét, chỉnh được cỡ. Cùng một mã chữ có thể vẽ khác nhau theo tiếng Trung, Nhật, Hàn; phông hệ thống thì tùy máy và ngôn ngữ của máy. Nội dung đến từ máy chủ, nên chữ mới có thể xuất hiện mà không phát hành app.

Số đo ngày 2027-01-01, từ file gốc:

| Thứ | Dung lượng |
| --- | --- |
| [hanzi-writer-data 2.0.1](https://www.npmjs.com/package/hanzi-writer-data) | 9.574 chữ, 32,2 MB, trung bình 3,4 KB mỗi chữ, có đủ 6.763 chữ của GB 2312 |
| 600 chữ bất kỳ của gói trên | 1,7 MB; nén từng file còn 0,78 MB |
| [Noto Sans SC Regular](https://github.com/notofonts/noto-cjk/tree/main/Sans/SubsetOTF/SC), bản đầy đủ | 8,3 MB mỗi độ đậm |
| [Noto Sans SC, phông biến thiên](https://github.com/google/fonts/tree/main/ofl/notosanssc) | 17,8 MB |
| Regular, tập con 600 chữ | 0,18 MB |
| Regular, tập con 3.755 chữ (GB 2312 bậc 1) | 0,95 MB |
| Regular, tập con 6.763 chữ (cả GB 2312) | 1,77 MB; nén còn 1,54 MB |

Tập con đo bằng fontTools, kèm chữ Latin, nguyên âm pinyin có dấu và dấu câu tiếng Trung.

## Quyết định

**1. Dữ liệu nét.**

- Mỗi chữ một file JSON trên R2, tải qua `:core:assets`. Đường dẫn có thư mục phiên bản và dùng mã Unicode của chữ, ví dụ `strokes/v1/4f60.json`, vì `AssetPath` chỉ nhận chữ Latin và số.
- Nội dung file giữ nguyên từng byte so với bản gốc. Bài có câu viết thì tải trước nét của các chữ trong bài.
- Không trộn nét vào JSON của bài, vào phông chữ hay vào code.
- Theo [giấy phép](https://raw.githubusercontent.com/chanind/hanzi-writer-data/master/ARPHICPL.TXT): `ARPHICPL.TXT` nguyên văn nằm cạnh dữ liệu trên R2 và trong màn giấy phép của app, kèm nguồn Hanzi Writer Data và Make Me a Hanzi.
- Sửa nét của một chữ thì tạo thư mục phiên bản mới, ghi trong file đã sửa là sửa gì và khi nào, và công bố cả bộ đã sửa ở một địa chỉ công khai theo cùng giấy phép.

**2. Phông chữ Hán.**

- Đóng gói Noto Sans SC Regular, tập con đủ 6.763 chữ của GB 2312 cùng mọi chữ có trong danh sách từ HSK 3.0. Một độ đậm. Đặt trong `:core:designsystem`.
- Chỉ dùng cho chữ Hán. Pinyin và tiếng Việt dùng Inter đã có; file Inter của dự án có đủ nguyên âm pinyin mang dấu.
- Chữ ngoài tập con thì hệ thống tự thay bằng phông của máy, và đoạn chữ Hán khai báo ngôn ngữ `zh-Hans` để chọn đúng dạng giản thể.
- Kèm giấy phép OFL trong màn giấy phép. Không đặt tên phông đã cắt có chữ "Source", vì đó là tên được giữ riêng.
- Script tạo tập con và danh sách chữ nằm trong repo, để tạo lại được.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Nét trên R2, mỗi chữ một file (đã chọn) | App không nặng thêm; chỉ tải chữ cần; giấy phép tách rõ | Thêm nhiều lượt tải nhỏ |
| Nét đóng gói trong app | Có ngay | 32 MB nếu đủ chữ; cắt bớt thì chữ mới phải chờ bản app mới |
| Phông tập con GB 2312 đóng gói (đã chọn) | Chữ giống nhau trên mọi máy và trong ảnh kiểm thử; hiện ngay; chỉ 1,8 MB | Chữ hiếm rơi về phông hệ thống |
| Phông chỉ gồm chữ HSK 1-2 | Nhẹ nhất | Nội dung mới từ máy chủ có chữ ngoài tập, một câu lẫn hai phông |
| Phông đầy đủ | Không thiếu chữ | 8,3 MB mỗi độ đậm |
| Tải phông về từ R2 | App nhẹ | Lần mở đầu chữ đổi dạng khi phông về; thêm trạng thái lỗi |
| Phông hệ thống | Không tốn dung lượng | Khác nhau giữa các máy, có thể ra dạng chữ Nhật; không kiểm được bằng ảnh |

## Hệ quả

- **Tích cực:** chữ Hán ổn định trên mọi máy; thêm chữ viết mới không cần phát hành app.
- **Phải chấp nhận:** chữ Hán chỉ có một độ đậm, thêm độ đậm là thêm khoảng 1,8 MB; dữ liệu nét và phông là hai nguồn khác nhau nên dáng chữ mẫu viết không trùng hẳn chữ hiển thị; **người rành luật phải xem lại Arphic Public License trước khi phát hành**, nhất là nghĩa vụ với dữ liệu đã đổi định dạng.
- **Việc AI phải tuân thủ:** nét chữ chỉ tải qua `:core:assets` theo mã Unicode và thư mục phiên bản; không sửa nội dung file nét tại chỗ, không trộn dữ liệu nét vào JSON bài, code hay phông; sửa nét thì tạo phiên bản mới, ghi chú trong file và công bố theo cùng giấy phép; luôn giữ `ARPHICPL.TXT` nguyên văn và giấy phép OFL trong màn giấy phép; chữ Hán dùng kiểu chữ Hán của `:core:designsystem`, khai báo ngôn ngữ `zh-Hans`, không viết tên phông trong feature; không để hệ thống tự làm đậm chữ Hán; thêm độ đậm hay phông khác phải nêu dung lượng trong plan.
