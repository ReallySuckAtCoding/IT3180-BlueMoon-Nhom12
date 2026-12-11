# Bổ sung GUI Sprint 1 – Đăng ký, Chờ duyệt, Hộ dân/Căn hộ (S1-05, S1-25B, DỰ THẢO)

> Người phụ trách theo bảng: Hoàng Tùng Lâm (S1-05: phối hợp Nguyễn Gia Bảo, Hoàng Việt Anh; S1-25B: phối hợp Đoàn Trung Nghĩa). Trợ lý AI soạn để tác giả đưa vào tài liệu GUI gốc. "Mockup" ở đây là **ảnh chụp giao diện đã chạy thật** trong `docs/demo/anh/` (không vẽ riêng). Chưa có xác nhận của người phối hợp.

## 1. Sơ đồ trạng thái tài khoản (S1-05)
```mermaid
stateDiagram-v2
  [*] --> CHO_DUYET: Gửi đăng ký (GUI-02)
  CHO_DUYET --> HOAT_DONG: Quản trị duyệt, chọn vai trò + quyền (GUI-03)
  CHO_DUYET --> TU_CHOI: Quản trị từ chối, bắt buộc lý do (GUI-03)
  HOAT_DONG --> KHOA: Quản trị khóa (hủy phiên)
  KHOA --> HOAT_DONG: Quản trị mở khóa
  note right of CHO_DUYET: Đăng nhập → 403 "đang chờ duyệt"
  note right of TU_CHOI: Đăng nhập → 403 kèm lý do
```

## 2. AC-001 → màn hình / thông báo
| AC | Màn hình | Thông báo / hành vi | Ảnh |
|---|---|---|---|
| AC-001A | dang-ky.html (GUI-02) | "Đã gửi yêu cầu… Vui lòng chờ quản trị duyệt." | 21-gd-dang-ky-thanh-cong.png |
| AC-001B | dang-ky.html | Lỗi dưới trường (trùng tên, thiếu trường, SĐT sai) | 04-dang-ky-loi-truong.png, 20-gd-dang-ky-trung-ten.png |
| AC-001C | phan-quyen.html, tab Chờ duyệt → Duyệt | Chọn vai trò + quyền, hộp xác nhận | 07, 22–24 |
| AC-001D | login.html | "Tài khoản đang chờ duyệt…" | 03-dang-nhap-cho-duyet.png |
| AC-001E | Không có nút duyệt với người không phải quản trị; URL trực tiếp → 403.html | 16-khong-co-quyen-403.png |
| AC-001F | phan-quyen.html → Từ chối | Bắt buộc nhập lý do; login hiển thị lý do | – |

## 3. GUI-07 cho mô hình hộ – căn hộ tách mã (S1-25B)
| Điểm sửa | Cách làm trên ho-dan.html / can-ho.html | Trường API (S1-25) |
|---|---|---|
| Chọn căn hộ khi tạo hộ | Ô chọn chỉ liệt kê căn còn trống (`conTrong=true`), hiện số căn trống | `canHoId` |
| Diện tích > 0 có ngày hiệu lực | Ở can-ho.html: "Cập nhật diện tích" gồm diện tích + ngày hiệu lực; bảng lịch sử phiên bản | `dienTich`, `ngayHieuLuc` |
| Ngừng hiệu lực thay cho Xóa | Nút "Ngừng hiệu lực" có hộp xác nhận, bắt buộc ngày + lý do; không có nút Xóa | `ngayNgung`, `lyDo` |
| Trạng thái tải / rỗng / lỗi | Dòng "Đang tải…", "Không có hồ sơ theo bộ lọc.", "Chưa tải được dữ liệu…" kèm nút Thử lại | – |
| Ẩn nút theo quyền | Tài khoản chỉ có HO_DAN_XEM không thấy nút Tạo/Sửa/Ngừng | – |
Ảnh: `09-ho-dan-danh-sach.png`, `10-ho-dan-them-moi.png`, `11-can-ho-danh-sach.png`, `15-ho-dan-chi-xem.png`.

| AC-006 | Màn hình / thông báo |
|---|---|
| A | Tạo hộ → toast thành công, hộ mới xuất hiện khi tìm theo mã |
| B | Trùng mã hộ / căn đã có hộ → lỗi dưới trường "Mã hộ" / "Căn hộ" |
| C | Cập nhật diện tích → thêm dòng lịch sử; ngày không hợp lệ → lỗi dưới trường |
| D | Không có nút Xóa; Ngừng hiệu lực → trạng thái "Ngừng hiệu lực", vẫn xem được nhật ký |
