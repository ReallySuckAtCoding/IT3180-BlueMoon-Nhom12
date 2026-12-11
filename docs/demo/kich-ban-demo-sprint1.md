# Kịch bản demo Sprint 1 – 10 phút (S1-32, DỰ THẢO)

> Người phụ trách theo bảng: Hoàng Tùng Lâm; phối hợp: Lường Nguyễn Anh Minh. Trợ lý AI soạn và đã chạy thử phần lớn các bước bằng trình duyệt tự động (trừ bước Ngừng hiệu lực và xem lịch sử diện tích trên giao diện) (xem `kiem-thu/ket-qua-luong-giao-dien.txt`). Người trình bày, ngày Sprint Review: **TBD**.

## Chuẩn bị (trước giờ demo)
1. Nạp lại CSDL sạch: `DROP DATABASE bluemoon_db;` → chạy `schema_sprint1.sql`, `seed_sprint1.sql` (README).
2. `mvn spring-boot:run`, mở 2 cửa sổ trình duyệt (một cửa sổ thường, một cửa sổ ẩn danh) ở http://localhost:8080/login.html.
3. Mật khẩu demo của mọi tài khoản: xem README (chỉ là dữ liệu thử).

## Các bước
| Phút | US | Vai trò / cửa sổ | Thao tác | Kết quả mong đợi | Ảnh tham chiếu |
|---|---|---|---|---|---|
| 0–1 | US-002 | Ẩn danh | Đăng nhập `admin` với mật khẩu sai | "Tên đăng nhập hoặc mật khẩu không đúng" (không lộ tài khoản có tồn tại) | 02 |
| 1–2 | US-001 | Ẩn danh | "Gửi yêu cầu đăng ký": thử SĐT `123` → lỗi dưới trường; sửa và gửi | Thông báo chờ duyệt | 04, 20, 21 |
| 2–3 | US-001/002 | Ẩn danh | Đăng nhập bằng tài khoản vừa đăng ký | "Tài khoản đang chờ quản trị duyệt" | 03 |
| 3–4 | US-001 | Thường: `admin` | Tài khoản & phân quyền → tab Chờ duyệt → chọn yêu cầu → chọn Thành viên BQT + "Xem hộ và căn hộ" → Duyệt → xác nhận | Yêu cầu rời tab Chờ duyệt | 22–24 |
| 4–5 | US-005 | Ẩn danh | Đăng nhập tài khoản mới → menu không có "Tài khoản & phân quyền"; Hộ dân không có nút Tạo; gõ URL `phan-quyen.html` | Trang 403 | 15, 16 |
| 5–6 | US-005 | Thường: `admin` | Tab Tất cả → chọn tài khoản mới → thêm quyền "Tạo/sửa" → Lưu | Ẩn danh: thao tác tiếp theo bị đưa về đăng nhập (phiên cũ bị hủy, QD-04) | 30 |
| 6–7 | US-004 | Ẩn danh | Đăng nhập lại → Thông tin cá nhân → SĐT sai rồi đúng → Lưu | Lỗi dưới trường, sau đó lưu được | 25 |
| 7–8 | US-003 | Ẩn danh | Đổi mật khẩu: sai mật khẩu hiện tại → lỗi; nhập đúng → về đăng nhập; đăng nhập bằng mật khẩu mới | Mật khẩu cũ không dùng được | 26, 27 |
| 8–9 | US-006 | Thường: `admin` | Hộ dân → Tạo hồ sơ hộ: mã `HD001` → lỗi trùng; đổi `HD021`, chọn căn trống → Lưu → tìm `HD021` | Hộ mới xuất hiện | 28, 29 |
| 9–10 | US-006 | Thường: `admin` | Căn hộ A-101 → xem lịch sử diện tích 2 phiên bản; Hộ HD021 → Ngừng hiệu lực (xác nhận); thử xóa: không có nút Xóa | Hồ sơ vẫn tra cứu được, trạng thái Ngừng hiệu lực | 11 |
| cuối | US-002 | Ẩn danh | Đăng xuất → bấm Back | Không xem lại được trang nghiệp vụ | 31 |

## Mỗi US có ít nhất một bước
US-001 (bước 2–4) · US-002 (1, 3, cuối) · US-003 (8) · US-004 (7) · US-005 (5–6) · US-006 (9–10).

## Tag phiên bản
Repo cục bộ đã gắn tag `v0.1-sprint1` (chưa đẩy lên GitHub nào).
