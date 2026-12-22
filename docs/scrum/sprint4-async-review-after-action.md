# Sprint 4 – Asynchronous Review và After-action Notes (12/12/2026)

> Tài liệu thay thế các buổi họp Scrum theo yêu cầu của nhóm. **Không có cuộc họp nào diễn ra.** Không ghi người tham dự,
> ngày họp, biểu quyết hay chữ ký. Mọi nhận định dưới đây dựa trên bằng chứng có thật (commit, file kết quả kiểm thử).

## Các sự kiện Scrum
| Sự kiện | Trạng thái | Thay thế bằng | Bằng chứng |
|---|---|---|---|
| Sprint Planning / Planning Poker Sprint 3 | Skipped – không tổ chức họp theo yêu cầu | SP sơ bộ lấy nguyên từ Product Backlog 21/11 (8, 3, 8, 5) | 09_Product_Backlog_BlueMoon_bo_sung_20261121 |
| Buổi chốt thiết kế Sprint 3 (S3-01) | Skipped – không tổ chức họp theo yêu cầu | Decision Log D1–D25 | docs/thiet-ke/decision-log-sprint4.md |
| Sprint Review Sprint 3 | Skipped – không tổ chức họp theo yêu cầu | Asynchronous Review (mục dưới) | docs/kiem-thu/bien-ban-kiem-thu-sprint3.md, sprint4.md |
| Retrospective Sprint 3 | Skipped – không tổ chức họp theo yêu cầu | After-action Notes (mục dưới) | – |
| Planning Poker Sprint 4 | Skipped – không tổ chức họp theo yêu cầu | SP sơ bộ từ Backlog: US-010 5, US-017 5, US-018 5, US-019 3, US-020 5 = 23 | Product Backlog 21/11 |
| Sprint Review / Retrospective Sprint 4 | Skipped – không tổ chức họp theo yêu cầu | Asynchronous Review + After-action Notes | tài liệu này |

## Asynchronous Review (mỗi thành viên tự điền, không cần họp)
Cách làm: mỗi người mở `outputs/Sprint4/CodeParts/Part-0N-<tên>/README.md`, chạy lệnh kiểm thử trong đó, rồi ghi vào cột
"Ý kiến rà soát" của file `Ke_hoach_Phan_cong_Sprint_4.xlsx`. Chưa ai điền tới ngày 12/12/2026.

| Phần | Người rà soát chính | Người rà soát chéo (đề xuất) | Ý kiến | Trạng thái |
|---|---|---|---|---|
| Part-01 US-010 | Đoàn Trung Nghĩa | Nguyễn Gia Bảo | (chưa có) | Chờ rà soát |
| Part-02 US-017 | Nguyễn Gia Bảo | Đoàn Trung Nghĩa | (chưa có) | Chờ rà soát |
| Part-03 US-018/019, CSDL | Hoàng Phúc Bảo | Hoàng Việt Anh | (chưa có) | Chờ rà soát |
| Part-04 XLSX, US-020 | Hoàng Việt Anh | Hoàng Phúc Bảo | (chưa có) | Chờ rà soát |
| Part-05 menu, desktop | Hoàng Tùng Lâm | Lường Nguyễn Anh Minh | (chưa có) | Chờ rà soát |
| Part-06 sức khỏe, kiểm thử | Lường Nguyễn Anh Minh | Hoàng Tùng Lâm | (chưa có) | Chờ rà soát |

## After-action Notes (rút ra từ bằng chứng, không phải từ họp)
| # | Điều đã xảy ra | Bằng chứng | Bài học / việc làm tiếp |
|---|---|---|---|
| 1 | Số liệu Sprint 3 (JUnit 59/59, Postman 91/91, 109/109, 87/87, giao diện 24/30/34) chạy lại trên bản 0.4.0 đều đạt | docs/kiem-thu/*-tren-sprint4.txt | Giữ thứ tự chạy trên CSDL sạch; Postman S4 chỉ đọc nên chạy lặp được |
| 2 | Mốc T mặc định cắt bỏ phần lẻ giây làm thống kê bỏ sót giao dịch vừa tạo | JUnit US-018/019 lần chạy đầu: 2 ca lỗi | Mốc thời gian không làm tròn xuống; có ca kiểm thử cho giao dịch tạo cùng giây |
| 3 | Trang tra cứu hiển thị phản hồi cũ khi bấm lọc liên tiếp | Kiểm thử giao diện S4 lần đầu; commit 667e314 | Các trang lọc nên bỏ qua phản hồi cũ; nên rà các trang danh sách Sprint 1–3 |
| 4 | Bản desktop đóng gói Linux chạy được, Windows chưa thử | desktop-sprint4/ket-qua-tu-kiem-tra-ban-jpackage-linux.txt | Phải có người chạy trên Windows trước demo (R-02) |
| 5 | Tài liệu gốc (API của Nghĩa, PDF GUI của Gia Bảo) vẫn chưa sửa từ Sprint 3 | S3-04, S3-07 Chưa bắt đầu | Dùng bản cập nhật làm đầu vào; tác giả tự sửa bản gốc |
| 6 | Không có buổi họp nào, các quyết định đều ở trạng thái Proposed | decision-log-sprint4.md | Chốt bằng ý kiến viết (không họp) và hỏi GV các mục Needs Lecturer Confirmation |
