# Quy ước chung Sprint 1 – BlueMoon Nhóm 12 (S1-01, DỰ THẢO)

> **Trạng thái: dự thảo chờ nhóm xác nhận.** Người phụ trách theo bảng: Hoàng Việt Anh; phối hợp: Lường Nguyễn Anh Minh, Đoàn Trung Nghĩa, Hoàng Phúc Bảo.
> Bản này do trợ lý AI soạn từ: bảng quy ước trong *Kế hoạch lặp Sprint*, nhiệm vụ S1-01 trong bảng "Phân công sprint 1", Ma_tran_quyen (07_User_Story), tài liệu API (Đoàn Trung Nghĩa) và GUI (Hoàng Tùng Lâm). Chưa có ai trong nhóm xác nhận. Tiêu chí hoàn thành S1-01 ("được 6 người xác nhận") **chưa đạt**.

## 1. Mã nguồn
| Mục | Quy ước | Ví dụ |
|---|---|---|
| Gói gốc | `com.bluemoon` | |
| Gói theo tầng | `config`, `controller`, `dto`, `exception`, `model`, `repository`, `security`, `service` | |
| Tên lớp, trường | Tiếng Việt không dấu, PascalCase / camelCase | `NguoiDung`, `HoDan`, `tenDangNhap` |
| Entity | Thừa kế `BaseEntity` (id, createdAt, updatedAt) | |
| Enum | UPPER_SNAKE tiếng Việt không dấu | `CHO_DUYET`, `HO_DAN_XEM` |
| Bảng/cột CSDL | snake_case tiếng Việt không dấu | `nguoi_dung.ten_dang_nhap` |

## 2. API
- Tiền tố `/api/v1/`, tài nguyên kebab-case tiếng Việt: `/tai-khoan`, `/ho-dan`, `/can-ho`, `/auth/dang-nhap`.
- Thao tác trạng thái dùng `PUT /{id}/<hành-động>`: `/duyet`, `/tu-choi`, `/vai-tro`, `/khoa`, `/ngung-hieu-luc`.
- JSON thân: camelCase. Trả trực tiếp đối tượng (không bọc `ApiResponse`).
- Lỗi luôn có dạng: `{ "ma_loi": "...", "thong_bao": "...", "loi_truong": { "<trường>": "<thông báo>" }, "thoi_diem": "..." }`.
- Mã HTTP: 400 dữ liệu sai · 401 chưa đăng nhập/phiên hết hạn · 403 không có quyền hoặc tài khoản không hoạt động · 404 không tìm thấy · 409 xung đột nghiệp vụ (trùng mã, trạng thái không hợp lệ, cấm xóa).
- Phân trang: `?page=0&size=20` (size 1–100) → `{ items, page, size, tongSo, tongTrang }`.
- Trường lạ trong request bị từ chối (400 `TRUONG_KHONG_DUOC_PHEP`) để chặn leo thang quyền (AC-001E, AC-004C).

## 3. Vai trò – quyền (một bảng dùng chung US-001…006)
| Mã | Loại | Ý nghĩa |
|---|---|---|
| `QUAN_TRI` | Vai trò | Quản trị hệ thống; có mọi quyền nghiệp vụ |
| `THANH_VIEN_BQT` | Vai trò | Thành viên Ban quản trị; chỉ có quyền được cấp |
| `HO_DAN_XEM` | Quyền | Xem hộ dân, căn hộ |
| `HO_DAN_SUA` | Quyền | Thêm/sửa/ngừng hiệu lực hộ, căn (bao hàm Xem) |
Chi tiết theo API và menu: `docs/ma-tran-quyen.md`. Quyền khoản thu (Sprint 2+) chưa đưa vào.

## 4. Phiên và bảo mật
- JWT ký HS256, sống 15 phút (cấu hình `bluemoon.jwt.thoi-han-phut`), chứa `sub`, `tdn`, `vaiTro`, `quyen`, `ver`.
- `token_version` trên `nguoi_dung` tăng khi đăng xuất, đổi mật khẩu, đổi vai trò, khóa → mọi token cũ bị 401 `PHIEN_HET_HAN` (QD-04).
- Mật khẩu BCrypt; độ dài tối thiểu 12 (QD-03, **còn là đề xuất**, cấu hình `bluemoon.mat-khau.do-dai-toi-thieu`).

## 5. Giao diện
Theo quy ước GUI của Hoàng Tùng Lâm: màu nền #F3F6FB, menu #172943, chính #3155BD, thành công #147653, lỗi #AD2C28; menu trái 240px, thanh trên 56px; lỗi hiện dưới trường; hành động phá hủy có hộp xác nhận.

## 6. Điểm lệch đã chốt tạm (cần nhóm xác nhận)
| Chủ đề | Tài liệu API (Nghĩa) | Bảng S1-01 / bản code này |
|---|---|---|
| Đường dẫn | Tiếng Anh `/api/users`, `/api/households` | Tiếng Việt `/api/v1/tai-khoan`, `/api/v1/ho-dan` |
| Bọc phản hồi | `ApiResponse{success,data,message}` | Trả trực tiếp; lỗi `{ma_loi, thong_bao}` |
| Vai trò | `ROLE_ADMIN`, `ROLE_BQT` | `QUAN_TRI`, `THANH_VIEN_BQT` |
| Quyền | `USER_MANAGE`, `HOUSEHOLD_*`… | `HO_DAN_XEM`, `HO_DAN_SUA` (quản lý tài khoản = vai trò QUAN_TRI) |
| Mật khẩu | 8–64, có độ phức tạp | ≥ 12 ký tự (QD-03 đề xuất) |
