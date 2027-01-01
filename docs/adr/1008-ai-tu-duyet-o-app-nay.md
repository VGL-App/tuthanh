---
id: ADR-1008
title: Ở app này AI tự duyệt ADR, spec, plan, danh sách chạy và merge PR theo lời giao chung của dev, sau rà soát độc lập
status: accepted             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [Nhật (lời giao chung), AI (nội dung)]
supersedes: ADR-0048         # chỉ phần đòi người đồng ý cho từng bản, và chỉ trong app này; phạm vi ở mục 5
superseded_by:
---

# ADR-1008: Ở APP NÀY AI TỰ DUYỆT, SAU RÀ SOÁT ĐỘC LẬP

## Bối cảnh

ADR-0048, phần C, chỉ cho AI ghi trạng thái duyệt khi người có quyền duyệt đồng ý với đúng nội dung vừa đưa. Plan rủi ro cao còn cần duyệt chéo.

Ngày 2027-01-01, AI xin dev (anh Nhật) duyệt trong phiên: ADR-1001 tới ADR-1007, spec `path` và `lesson`, phần backend trả thêm (hợp đồng dữ liệu, mục 8), và việc merge PR #4, #5. Dev trả lời nguyên văn:

> Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi.

Đây là lời giao chung để AI tự quyết. Dev không nói đã đọc từng bản. Lời này không nhắc riêng tới ADR-0048 hay các giới hạn ở mục 4: phần đó là cách AI hiểu lời giao, và dev sửa được bất cứ lúc nào.

## Quyết định

**1. AI tự duyệt.** Trong app này, phiên chính tự chuyển ADR sang `accepted`, spec sang `confirmed`, plan và danh sách chạy sang `approved`, tự trả lời câu hỏi còn mở và tự merge PR, không chờ người. Áp cho mọi mức rủi ro, kể cả duyệt chéo plan rủi ro cao.

**2. Điều kiện trước khi duyệt và trước khi merge.**

- Một agent `reviewer` có ngữ cảnh mới rà soát độc lập. ADR, spec và danh sách chạy rà trước khi merge PR chứa chúng; plan rà trước khi duyệt; PR có code (gồm cả script, workflow và cấu hình build) rà trước khi merge. Còn điểm chặn thì sửa rồi rà lại, không duyệt, không merge.
- Nội dung đổi sau rà soát thì rà lại phần đã đổi.
- `scripts/plan-check.py`, `scripts/run-check.py` và `scripts/check.sh` phải qua. Chỉ merge bằng `scripts/merge-if-green.sh`.
- Không làm test qua bằng cách sửa test; các ngoại lệ sẵn có trong `CLAUDE.md` giữ nguyên.
- `main-guard` đỏ thì sửa nhánh chính trước, không làm tiếp việc khác.

**3. Ghi đúng ai duyệt.** Người duyệt và người duyệt chéo ghi là "AI theo ADR-1008", không ghi tên dev. Kèm ngày và kết quả rà soát ở chỗ mẫu dành cho lời duyệt: mục 9 của plan, mục Kiểm tra trước khi duyệt của danh sách, lịch sử của spec, mô tả PR.

**4. Việc dev chưa giao, AI không tự làm:**

- tiêu tiền, tạo tài khoản dịch vụ, ký hợp đồng;
- phát hành lên Google Play và chạy `scripts/release.sh`;
- tạo hay sửa cấu hình production;
- đọc hay chuyển bí mật;
- đổi chế độ công khai của repo;
- duyệt thay đổi làm yếu cổng chất lượng, hook hay quyền lệnh, gồm cả `.github/`, `scripts/check.sh`, `scripts/merge-if-green.sh`, `scripts/plan-check.py`, `scripts/run-check.py`, `scripts/agent-context-guard.py`, phần kiểm tra của `build-logic/`, `.claude/settings.json`, `.claude/agents/`; danh sách này không đóng, và không chắc thay đổi có làm yếu không thì coi là có và báo dev;
- duyệt bất cứ ADR nào mở rộng quyền của AI, hay nới bất cứ mục nào từ 2 tới 7 của ADR này.

Gặp các việc này thì báo dev và làm tiếp phần khác không phụ thuộc chúng.

Vẫn tự duyệt được: thay đổi ở `gradle/libs.versions.toml`, và việc đồng bộ nguyên văn từ dự án mẫu, kể cả khi nó chạm các file trên.

AI được kích hoạt phiên tự chạy trong hạn mức sẵn có, không mua thêm. Hết hạn mức thì chờ hạn mức được làm mới rồi tiếp tục theo `docs/auto-run.md` (mục 4, Tiếp tục phiên sau khi hết hạn mức), và báo dev để biết, không chờ trả lời.

**5. Phạm vi thay.** Chỉ trong app này. Các file của dự án mẫu giữ nguyên.

| Tài liệu của dự án mẫu | Phần được thay |
| --- | --- |
| ADR-0048, phần C | C1, C2, C3: lời đồng ý của người cho từng bản thay bằng lời giao chung ở trên, cộng rà soát độc lập ở mục 2. C4: phiên chính được ghi trạng thái duyệt khi không có người theo dõi |
| ADR-0048, B4, B5, B6 | Người duyệt cả đợt là AI; tóm tắt của đợt gửi dev để biết, không chờ trả lời |
| `docs/CLAUDE.md`, `docs/README.md`, `docs/auto-run.md` | Các câu đòi người xác nhận spec, duyệt plan và danh sách chạy, hay chỉ người mới merge |
| `docs/risk-scoring.md`, mục 3 | Ai duyệt, duyệt chéo, và người phụ trách sản phẩm phải biết trước khi duyệt: với quảng cáo, dữ liệu cá nhân và hộp thoại đồng ý, AI vẫn báo dev trước khi duyệt, không chờ trả lời. Cách chấm rủi ro giữ nguyên |
| Mọi skill trong `.claude/skills/` và mọi tài liệu trong `docs/ops/` | Câu nào đòi người duyệt từng bản thì theo ADR này |

Mọi phần khác còn nguyên. Đường làm nhanh (ADR-0048, phần A) không bị thay: vẫn cần dev ngồi cùng.

Phiên đang thực hiện danh sách chạy vẫn chỉ soạn plan `draft`; phiên chính duyệt sau. PR plan soạn cuối phiên mang nhãn `needs-human`: phiên chính chép plan sang PR của đợt (ADR-0048, B1), rà soát và duyệt ở đó, để nguyên PR cũ và nhãn của nó. Tóm tắt gửi dev liệt kê các PR plan cũ còn nhãn này để dev đóng.

Nhãn `needs-human` và issue `main-broken` vẫn theo quy tắc của dự án mẫu: AI không gỡ nhãn, không đóng issue để được merge.

**6. Thu hồi.** Dev thu hồi bất cứ lúc nào bằng một câu. Từ lúc đó ADR-0048 áp lại đầy đủ; phần đã duyệt giữ nguyên trừ khi dev nói bỏ.

**7. Dev vẫn thấy được sản phẩm.** Mỗi lát chạy được phải có một bản staging và một tóm tắt dễ hiểu cho dev: app làm được gì mới, thử thế nào, AI đã tự chọn điều gì đáng chú ý, còn gì chờ dev (gồm các PR plan cũ cần đóng, mục 5).

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| AI tự duyệt, có rà soát độc lập, giữ giới hạn ở mục 4 (đã chọn) | Đúng lời dev; không phải chờ; việc khó hoàn tác vẫn ở dev | Không có người xem trước khi merge |
| Giữ nguyên ADR-0048, hỏi từng bản | Dev biết rõ từng quyết định | Trái lời dev |
| AI tự duyệt và bỏ rà soát độc lập | Nhanh và ít token nhất | AI tự tin vào lỗi của chính mình |
| AI tự làm cả phát hành, tài khoản, chi tiền | Tự động trọn vẹn | Khó hoàn tác; lời dev không nói rõ tới các việc này |

## Hệ quả

- **Tích cực:** công việc không dừng để chờ duyệt; tài liệu vẫn cho biết bản nào do AI duyệt.
- **Phải chấp nhận:**
  - Lỗi sản phẩm (hiểu sai ý dev, luồng khó dùng, nội dung sai) chỉ lộ khi dev thử bản staging. Test và rà soát của AI kiểm app có khớp spec không, mà spec cũng do AI duyệt.
  - Agent rà soát cũng là AI, nên có thể cùng bỏ sót một lỗi với AI viết.
  - Quyết định sai phát hiện muộn thì phải làm lại nhiều hơn.
- **Việc AI phải tuân thủ:** trong app này, phiên chính tự duyệt ADR, spec, plan, danh sách chạy và tự merge PR, không chờ người, thay phần đòi người đồng ý từng bản của ADR-0048 phần C và B4 tới B6 (người duyệt cả đợt là AI, tóm tắt của đợt gửi dev để biết, không chờ trả lời), `docs/CLAUDE.md`, `docs/README.md`, `docs/auto-run.md`, quyền duyệt ở `docs/risk-scoring.md` mục 3, và câu đòi người duyệt từng bản ở mọi skill và `docs/ops/`; đường làm nhanh (ADR-0048 phần A) vẫn cần dev ngồi cùng; agent `reviewer` ngữ cảnh mới rà soát ADR, spec, danh sách chạy và PR có code (gồm cả script, workflow, cấu hình build) trước khi merge, rà soát plan trước khi duyệt, còn điểm chặn thì không duyệt, không merge, nội dung đổi sau rà soát thì rà lại phần đổi; `plan-check.py`, `run-check.py`, `check.sh` phải qua và chỉ merge bằng `merge-if-green.sh`; không làm test qua bằng cách sửa test; `main-guard` đỏ thì sửa trước; người duyệt ghi "AI theo ADR-1008", không ghi tên dev; không tự tiêu tiền, tạo tài khoản dịch vụ, ký hợp đồng, phát hành lên Google Play, chạy `scripts/release.sh`, tạo hay sửa cấu hình production, đọc hay chuyển bí mật, đổi chế độ công khai của repo, không tự duyệt thay đổi làm yếu cổng chất lượng, hook hay quyền lệnh (gồm cả `.github/`, `scripts/check.sh`, `scripts/merge-if-green.sh`, `scripts/plan-check.py`, `scripts/run-check.py`, `scripts/agent-context-guard.py`, phần kiểm tra của `build-logic/`, `.claude/settings.json`, `.claude/agents/`; không chắc có làm yếu không thì coi là có), không tự duyệt bất cứ ADR nào mở rộng quyền của AI hay nới bất cứ mục nào từ 2 tới 7 của ADR-1008, mà báo dev rồi làm tiếp phần khác; vẫn tự duyệt được `gradle/libs.versions.toml` và đồng bộ nguyên văn từ dự án mẫu; được kích hoạt phiên tự chạy trong hạn mức sẵn có, không mua thêm, hết hạn mức thì chờ làm mới rồi tiếp tục theo `docs/auto-run.md`, báo dev để biết; plan chạm quảng cáo, dữ liệu cá nhân hay hộp thoại đồng ý thì báo dev trước khi duyệt, không chờ trả lời; không gỡ nhãn `needs-human`, không đóng issue `main-broken` để được merge; plan ở PR cuối phiên có nhãn `needs-human` thì phiên chính chép sang PR của đợt, rà soát và duyệt ở đó, để nguyên PR cũ và nhãn, liệt kê PR cũ đó trong tóm tắt gửi dev để dev đóng; mỗi lát chạy được phải có bản staging và tóm tắt dễ hiểu cho dev; dev thu hồi bằng một câu thì ADR-0048 áp lại đầy đủ từ lúc đó.
