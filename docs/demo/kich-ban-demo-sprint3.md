# Kịch bản demo Sprint 3 (S3-23, DỰ THẢO, ~10 phút)

> Người phụ trách theo bảng: Đoàn Trung Nghĩa. Mọi bước dưới đây đã chạy tự động bằng `kiem-thu-giao-dien/luong-giao-dien-sprint3.js` trên CSDL vừa nạp 6 script (ảnh 60–74 trong `demo/anh`). Mật khẩu demo `BlueMoon@2026`. Hạn nộp 31/12/2026 là giá trị chọn khi demo, không phải quy định.

| Bước | Tài khoản | Thao tác | Kết quả mong đợi | Ảnh |
|---|---|---|---|---|
| 1 | phi01 | Kỳ thu & phát hành, chọn 12/2026 | Trạng thái "Chưa lập"; kỳ 11/2026 đã có sẵn | 60 |
| 2 | phi01 | Lập / cập nhật bảng kê dự thảo | "Đã lập xong bảng kê dự thảo cho kỳ 12/2026. Phát hiện 1 hộ thiếu dữ liệu…", 20 dự thảo | 61 |
| 3 | phi01 | Chi tiết HD001 | 66,2 m² × 5.000 = 331.000; × 7.000 = 463.400; tổng 794.400 | 62 |
| 4 | phi01 | Tab Hộ lỗi dữ liệu | HD030, căn C-101 thiếu diện tích | 63 |
| 5 | phi01 | Phát hành, để trống hạn nộp; rồi chọn 31/12/2026 | Báo lỗi; sau đó "Đã phát hành thành công 20 thông báo…" | 64, 65 |
| 6 | phi01 | Xem / in thông báo HD001 | Mã BK-202612-HD001, hạn nộp, 794.400 đ | 66 |
| 7 | thu01 | Thu phí bắt buộc, tìm HD001, Thu tiền, nhập 500.000 | "Số tiền thực nhận phải bằng đúng … (794.400 đ)…" | 67, 68 |
| 8 | thu01 | Nhập 794.400, Tiền mặt, xác nhận | Mở phiếu PT-202612-…, có số tiền bằng chữ, chân phiếu "Chứng từ điện tử đã khóa chỉnh sửa…" | 69 |
| 9 | thu01 | Lọc Đã nộp | HD001 có nút Xem phiếu | 70 |
| 10 | thu01 | Ghi nhận đóng góp, đợt DOT-2026-02; nhập 0 rồi 150.000 | Báo lỗi; sau đó lập phiếu tự nguyện | 71–73 |
| 11 | thu01 | Chọn đợt DOT-2026-01 (đã kết thúc) | "Đợt vận động này đã kết thúc…", không có nút Ghi nhận | 74 |
| 12 | phi01 | Gõ thẳng thu-phi.html | Trang 403 (không có THU_TIEN) | – |

Lưu ý khi demo: US-010 và US-017 (tra cứu công nợ MH-08) không có trong bản này (Backlog: Sprint 4). Thu một phần không được hỗ trợ theo QD-10. Demo chạy được một lần cho kỳ 12/2026; muốn demo lại cần nạp lại CSDL.
