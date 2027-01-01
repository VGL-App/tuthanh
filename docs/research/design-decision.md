# Chọn hướng thiết kế (01/01/2027)

AI chọn theo lời giao của dev: **hướng B, "Bốn thanh"**. Ảnh so: `directions/compare_light.png`, `directions/compare_dark.png`.

| Hướng | Mạnh | Yếu |
| --- | --- | --- |
| A Mực và giấy | Chữ Hán đẹp nhất, tĩnh | Nét mực nặng, ít cho thấy app dạy nghe nói; bài thi vượt khó nhận ra; phông lớn, điều khoản tên riêng |
| **B Bốn thanh** | Hợp tên app; thanh điệu thành nhận diện; màu thanh dùng lại được ở pinyin, luyện thanh, kết quả nói; bài đang học rõ nhất | Dải lộ trình chỉ đẹp với vài thứ tự thanh; màu thanh trên nền sáng nhạt; hồng thanh 4 gần đỏ báo lỗi |
| C Phòng đêm | Bản tối đẹp, bài đang học rõ | Bản sáng kém; gần với app thẻ thông thường; không gắn với thanh điệu |

Phải sửa khi dựng hệ thống:
1. Lộ trình dùng được với mọi thứ tự thanh và chặng 3 tới 12 bài: mỗi bài một mốc riêng mang hình thanh, nối bằng đường đơn giản.
2. Hình mang nghĩa trên nền sáng đạt tương phản ít nhất 3:1.
3. Thanh 4 và màu báo lỗi phân biệt được khi đứng cạnh nhau; đúng, sai luôn có icon và chữ.
4. Thanh nhẹ luôn là một chấm.
