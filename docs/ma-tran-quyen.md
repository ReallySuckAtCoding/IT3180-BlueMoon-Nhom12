# Ma trận quyền Sprint 1 (S1-21, DỰ THẢO)

> Người phụ trách theo bảng: Hoàng Việt Anh; phối hợp: Đoàn Trung Nghĩa, Nguyễn Gia Bảo. Trợ lý AI soạn từ Ma_tran_quyen (07_User_Story) và mã nguồn hiện tại. Phần Sprint 2 (khoản thu, MH-01…10) **chưa** có vì chưa truy cập được tài liệu GUI khoản thu. Chưa được nhóm xác nhận.

Ký hiệu: ✔ được phép · ✖ bị chặn (API trả 403, menu/nút bị ẩn) · — không áp dụng.
"Đã đăng nhập" = mọi tài khoản HOAT_DONG có token hợp lệ.

## Theo API
| API | Quyền cần có | Quản trị | BQT Xem+Sửa (bqt01) | BQT chỉ Xem (xem01) | Chưa đăng nhập | Ca kiểm thử |
|---|---|---|---|---|---|---|
| POST /api/v1/auth/dang-nhap | Công khai | ✔ | ✔ | ✔ | ✔ | AC-002A/B |
| POST /api/v1/auth/dang-xuat | Đã đăng nhập | ✔ | ✔ | ✔ | 401 | AC-002C |
| POST /api/v1/tai-khoan/dang-ky | Công khai | ✔ | ✔ | ✔ | ✔ | AC-001A/B/E |
| GET/PUT /api/v1/tai-khoan/me | Đã đăng nhập (chỉ bản thân) | ✔ | ✔ | ✔ | 401 | AC-004A/C |
| PUT /api/v1/tai-khoan/me/mat-khau | Đã đăng nhập (chỉ bản thân) | ✔ | ✔ | ✔ | 401 | AC-003A/C |
| GET /api/v1/tai-khoan, /{id} | QUAN_TRI | ✔ | ✖ | ✖ | 401 | AC-005B |
| PUT /api/v1/tai-khoan/{id}/duyet, /tu-choi | QUAN_TRI | ✔ | ✖ | ✖ | 401 | AC-001C/E/F |
| PUT /api/v1/tai-khoan/{id}/vai-tro | QUAN_TRI (không tự đổi) | ✔ | ✖ | ✖ | 401 | AC-005A |
| PUT /api/v1/tai-khoan/{id}/khoa, /mo-khoa | QUAN_TRI (không tự khóa) | ✔ | ✖ | ✖ | 401 | QD-04 |
| GET /api/v1/danh-muc/phan-quyen | Đã đăng nhập (chỉ trả tên vai trò/quyền, không có dữ liệu cá nhân) | ✔ | ✔ | ✔ | 401 | – |
| GET /api/v1/trang-chu/tong-quan | Đã đăng nhập (số liệu lọc theo quyền) | ✔ | ✔ | ✔ | 401 | – |
| GET /api/v1/ho-dan, /{id} | HO_DAN_XEM | ✔ | ✔ | ✔ | 401 | AC-005A, AC-006A |
| POST/PUT /api/v1/ho-dan, /{id}/ngung-hieu-luc | HO_DAN_SUA | ✔ | ✔ | ✖ | 401 | AC-005C, AC-006 |
| DELETE /api/v1/ho-dan/{id} | HO_DAN_SUA → luôn 409 KHONG_XOA_VAT_LY | 409 | 409 | ✖ | 401 | AC-006D |
| GET /api/v1/can-ho, /{id} | HO_DAN_XEM | ✔ | ✔ | ✔ | 401 | AC-006 |
| POST/PUT /api/v1/can-ho, /{id}/dien-tich, /{id}/ngung-hieu-luc | HO_DAN_SUA | ✔ | ✔ | ✖ | 401 | AC-006C |

Tài khoản CHO_DUYET / TU_CHOI / KHOA không nhận được token (403 khi đăng nhập), nên không gọi được API nào ngoài công khai (AC-001D).

## Theo menu / màn hình
| Mục menu | Trang | Mã GUI | Quyền cần có |
|---|---|---|---|
| Trang chủ | trang-chu.html | GUI-00 | Đã đăng nhập |
| Hộ dân | ho-dan.html | GUI-07/08/09 | HO_DAN_XEM (nút Tạo/Sửa/Ngừng: HO_DAN_SUA) |
| Căn hộ | can-ho.html | GUI-07 (bổ sung) | HO_DAN_XEM (nút ghi: HO_DAN_SUA) |
| Tài khoản & phân quyền | phan-quyen.html | GUI-03/06 | QUAN_TRI |
| Thông tin cá nhân | ho-so.html | GUI-04 | Đã đăng nhập |
| Đổi mật khẩu | doi-mat-khau.html | GUI-05 | Đã đăng nhập |
| Đăng nhập / Đăng ký | login.html / dang-ky.html | GUI-01/02 | Công khai |
Gõ thẳng URL trang không đủ quyền → chuyển tới 403.html (đã chụp ảnh `demo/anh/16-khong-co-quyen-403.png`).
