# Kịch bản demo Sprint 2 (S2-25, DỰ THẢO, ~10 phút)

> Người phụ trách theo bảng: Nguyễn Gia Bảo; phối hợp: Hoàng Tùng Lâm. Bước 1–4, 7–9, 11 và phần xem của bước 5 đã chạy tự động bằng `kiem-thu-giao-dien/luong-giao-dien-sprint2.js` (ảnh 40–52 trong `demo/anh`). Thao tác ghi ở bước 5, 6, 10 mới được kiểm bằng API (Postman), **chưa** chạy qua giao diện: người demo nên tập trước. Chuẩn bị: nạp 4 script CSDL theo README, mật khẩu demo `BlueMoon@2026`.

| Bước | Tài khoản | Thao tác | Kết quả mong đợi | Ảnh |
|---|---|---|---|---|
| 1 | admin | Mở Nhân khẩu, lọc theo HD001 | Danh sách thành viên kèm mã NK, quan hệ | 40 |
| 2 | admin | + Thêm nhân khẩu, bấm Lưu khi để trống | Lỗi dưới từng trường bắt buộc | 41 |
| 3 | admin | Nhập đủ, lưu; rồi thêm người khác cùng số định danh | Lưu thành công; lần 2 báo trùng định danh | 42, 43 |
| 4 | admin | Biến động → Xem hộ tại ngày D: HD001, 01/10/2026 và 15/11/2026 | Ngày 1 có 4 người (có NK00003), ngày 2 còn 3 | 44 |
| 5 | admin | Tab Ghi biến động: chọn một người, Chuyển đi từ hôm nay, xác nhận | Ghi thành công, sổ biến động có dòng mới | 45 |
| 6 | admin | Tạm trú / tạm vắng: xem 3 bản ghi seed, bấm Kết thúc một bản ghi đang mở | Ngày kết thúc được đặt, lịch sử giữ nguyên | 46 |
| 7 | phi01 hoặc admin | Biểu phí bắt buộc: + Thêm mức giá, đơn giá 7500,5, xem trước 80,55 m² | Hiện 604.165 đ/tháng (HALF_UP) | 47, 48 |
| 8 | phi01 | Nhập đơn giá 0, lưu | "Đơn giá phải là số lớn hơn 0." | 49 |
| 9 | phi01 | Đợt đóng góp: tạo đợt với ngày kết thúc trước ngày bắt đầu, rồi sửa đúng | Báo lỗi; sau đó tạo DOT-2026-03 | 50, 51 |
| 10 | phi01 | DOT-2026-01 (có giao dịch) không có nút Xóa; Kết thúc DOT-2026-02 | Chỉ kết thúc được; trạng thái Đã kết thúc | – |
| 11 | xem01 | Mở Nhân khẩu và Biểu phí | Xem được, không có nút thêm/sửa | 52 |

Lưu ý khi demo: US-010 không có trong bản này (ngoài phạm vi). Thu tiền, ghi nhận đóng góp (MH-03…07) là Sprint 3. Tag `v0.2-sprint2` chỉ tạo được sau khi nhóm duyệt và đẩy mã lên repo nhóm.
