# Ma trận quyền Sprint 1–3 (S1-21, S1-35, S3-05, DỰ THẢO)

> Người phụ trách theo bảng: Hoàng Việt Anh; phối hợp: Đoàn Trung Nghĩa, Nguyễn Gia Bảo. Soạn từ Ma_tran_quyen (07_User_Story) và mã nguồn hiện tại. Phần Sprint 2 (khoản thu, MH-01…10) **chưa** có vì chưa truy cập được tài liệu GUI khoản thu. Chưa được nhóm xác nhận.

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

## Bổ sung Sprint 2 (DỰ THẢO, chờ nhóm chốt ở S2-01)
Quyền mới: `KHOAN_THU_XEM` (xem biểu phí, đợt đóng góp), `KHOAN_THU_CAU_HINH` (thêm mức giá, tạo/kết thúc/xóa đợt; gán CAU_HINH thì hệ thống tự thêm XEM). Nhân khẩu, biến động, tạm trú/tạm vắng dùng lại `HO_DAN_XEM`/`HO_DAN_SUA` (chưa tách quyền riêng vì tài liệu chưa yêu cầu). `THU_TIEN` để Sprint 3. Tài khoản demo mới `phi01` = KHOAN_THU_XEM + KHOAN_THU_CAU_HINH, không có quyền hộ dân; `xem01` được thêm KHOAN_THU_XEM.

| API | Quyền cần có | admin | bqt01 | phi01 | xem01 | Ca kiểm thử |
|---|---|---|---|---|---|---|
| GET /nhan-khau, /nhan-khau/{id}, /ho-dan/{id}/nhan-khau?ngay= | HO_DAN_XEM | ✔ | ✔ | ✖ | ✔ | AC-007A, AC-008B |
| POST/PUT /nhan-khau | HO_DAN_SUA | ✔ | ✔ | ✖ | ✖ | AC-007A/B/C |
| GET /bien-dong | HO_DAN_XEM | ✔ | ✔ | ✖ | ✔ | AC-008A |
| POST /bien-dong | HO_DAN_SUA | ✔ | ✔ | ✖ | ✖ | AC-008A/C |
| GET /tam-tru-tam-vang | HO_DAN_XEM | ✔ | ✔ | ✖ | ✔ | AC-009A |
| POST /tam-tru-tam-vang, PUT /{id}/ket-thuc | HO_DAN_SUA | ✔ | ✔ | ✖ | ✖ | AC-009A/B/C |
| GET /loai-phi, /bieu-phi, /bieu-phi/{id}, /bieu-phi/xem-truoc | KHOAN_THU_XEM | ✔ | ✖ | ✔ | ✔ | AC-011A/B |
| POST /bieu-phi | KHOAN_THU_CAU_HINH | ✔ | ✖ | ✔ | ✖ | AC-011A/B/C |
| GET /dot-dong-gop, /{id} | KHOAN_THU_XEM | ✔ | ✖ | ✔ | ✔ | AC-012A |
| POST /dot-dong-gop, PUT /{id}/ket-thuc, DELETE /{id} | KHOAN_THU_CAU_HINH | ✔ | ✖ | ✔ | ✖ | AC-012A/B/C |

### Quyền theo màn hình khoản thu MH-01…MH-10 (S1-35, dự thảo)
Nguồn: tài liệu "GUI khoản thu" (Nguyễn Gia Bảo), phần 2 sơ đồ chuyển màn. Tài liệu không có cột "Quyền cần có", nên bảng dưới là đề xuất để nhóm chốt.

| Màn | Nội dung | Quyền đề xuất | Sprint |
|---|---|---|---|
| MH-01 | Cài đặt biểu phí bắt buộc | Xem: KHOAN_THU_XEM; lưu: KHOAN_THU_CAU_HINH | 2 (đã làm: danh-muc-phi.html) |
| MH-02 | Đợt đóng góp tự nguyện | Xem: KHOAN_THU_XEM; tạo/kết thúc/xóa: KHOAN_THU_CAU_HINH | 2 (đã làm: dot-dong-gop.html) |
| MH-03, MH-04 | Thiết lập & phát hành kỳ thu | Xem: KHOAN_THU_XEM; lập/phát hành: KHOAN_THU_CAU_HINH | 3 (đã làm: ky-thu.html, thong-bao-phi.html) |
| MH-05, MH-06 | Thu tiền, ghi nhận đóng góp | THU_TIEN (mới, kéo theo KHOAN_THU_XEM) | 3 (đã làm: thu-phi.html, thu-dong-gop.html) |
| MH-07 | Phiếu thu (xem/in lại) | KHOAN_THU_XEM | 3 (đã làm: phieu-thu.html) |
| MH-08 | Tra cứu công nợ | KHOAN_THU_XEM | Chưa làm: thuộc US-017, Backlog đặt Sprint 4 (NP3-02) |
| MH-09, MH-10 | Thống kê / báo cáo | Chờ chốt (có thể BAO_CAO_XEM) | 4 |

| Mục menu | Trang | Mã | Quyền |
|---|---|---|---|
| Nhân khẩu | nhan-khau.html | GUI-10 | HO_DAN_XEM (nút Thêm/Sửa: HO_DAN_SUA) |
| Biến động & hộ theo ngày | bien-dong.html | GUI-11/12 | HO_DAN_XEM (tab Ghi: HO_DAN_SUA) |
| Tạm trú / tạm vắng | tam-tru.html | GUI-13 | HO_DAN_XEM (nút Đăng ký/Kết thúc: HO_DAN_SUA) |
| Biểu phí bắt buộc | danh-muc-phi.html | MH-01 | KHOAN_THU_XEM (nút Thêm mức giá: KHOAN_THU_CAU_HINH) |
| Đợt đóng góp tự nguyện | dot-dong-gop.html | MH-02 | KHOAN_THU_XEM (nút Tạo/Kết thúc/Xóa: KHOAN_THU_CAU_HINH) |

## Bổ sung Sprint 3 (DỰ THẢO, chờ nhóm chốt D13 ở S3-01)
Quyền mới `THU_TIEN` (mapping đề xuất cho AC-005B: "Ghi nhận thu phí, đóng góp và in phiếu thu"); gán THU_TIEN thì hệ thống tự thêm KHOAN_THU_XEM. Tài khoản demo `thu01` = KHOAN_THU_XEM + THU_TIEN. Quản trị có mọi quyền.

| API | Quyền cần có | admin | phi01 | thu01 | xem01 | bqt01 | Ca kiểm thử |
|---|---|---|---|---|---|---|---|
| GET /ky-thu, /ky-thu/{thang}, /bang-ke, /bang-ke/{id} | KHOAN_THU_XEM | ✔ | ✔ | ✔ | ✔ | ✖ | AC-014C |
| POST /ky-thu/{thang}/du-thao, /phat-hanh | KHOAN_THU_CAU_HINH | ✔ | ✔ | ✖ | ✖ | ✖ | AC-013, AC-014 |
| POST /thu-phi, /dong-gop | THU_TIEN | ✔ | ✖ | ✔ | ✖ | ✖ | AC-015, AC-016 |
| GET /dot-dong-gop/{id}/ho, /phieu-thu/{soPhieu} | KHOAN_THU_XEM | ✔ | ✔ | ✔ | ✔ | ✖ | AC-016B, MH-07 |

| Mục menu | Trang | Mã | Quyền |
|---|---|---|---|
| Kỳ thu & phát hành | ky-thu.html, thong-bao-phi.html | MH-03/04 | KHOAN_THU_XEM (nút Lập/Phát hành: KHOAN_THU_CAU_HINH) |
| Thu phí bắt buộc | thu-phi.html | MH-05 | THU_TIEN |
| Ghi nhận đóng góp | thu-dong-gop.html | MH-06 | THU_TIEN |
| (từ MH-05/06) Phiếu thu | phieu-thu.html | MH-07 | KHOAN_THU_XEM |

## Bổ sung Sprint 4 (DỰ THẢO, D21–D22 Proposed)
Không thêm quyền mới. Báo cáo và thống kê dùng lại quyền xem của nhóm dữ liệu tương ứng:
| Màn hình | Trang | API | Quyền | Ghi chú |
|---|---|---|---|---|
| MH-08 Tra cứu khoản thu (US-017) | tra-cuu-khoan-thu.html | GET /tra-cuu/khoan-thu, /bao-cao/thu-phi/tra-cuu/xuat | KHOAN_THU_XEM | thu01, phi01, xem01, admin |
| MH-09 Thống kê phí bắt buộc (US-018, US-020) | thong-ke-thu-phi.html | GET /thong-ke/phi-bat-buoc, /bao-cao/thu-phi/phi-bat-buoc/xuat | KHOAN_THU_XEM | |
| MH-10 Thống kê đóng góp (US-019, US-020) | thong-ke-dong-gop.html | GET /thong-ke/dong-gop, /bao-cao/thu-phi/dong-gop/xuat | KHOAN_THU_XEM | |
| GUI-14 Báo cáo dân cư (US-010) | bao-cao-dan-cu.html | GET /bao-cao/dan-cu, /bao-cao/dan-cu/xuat | HO_DAN_XEM | bqt01, xem01, admin |
| – | – | GET /he-thong/suc-khoe | Không cần đăng nhập | Chỉ trả trạng thái, không trả dữ liệu |
Tài liệu API gốc có `REPORT_VIEW`; nếu nhóm/GV muốn tách quyền báo cáo thì thêm quyền mới và sửa 4 controller (Part-04 phối hợp).

## Bổ sung Sprint 5 (DỰ THẢO, D32–D37)
Không thêm quyền mới.
| Màn hình / API | Trang | Quyền | admin | phi01 | thu01 | xem01 | bqt01 |
|---|---|---|---|---|---|---|---|
| Thông báo trong ứng dụng, chuông trên thanh trên | thong-bao-ung-dung.html, GET/POST `/thong-bao-ung-dung…` | KHOAN_THU_XEM (Quản trị thấy tất cả) | ✔ | ✔ | ✔ | ✔ | không có thông báo |
| Thẻ tài chính Trang chủ | trang-chu.html, GET `/trang-chu/tong-quan` (trường `taiChinh`) | KHOAN_THU_XEM hoặc Quản trị | ✔ | ✔ | ✔ | ✔ | ✖ (không có trường) |
| MH-10 mở rộng | thong-ke-dong-gop.html, GET `/thong-ke/dong-gop/mh10`, `/thong-ke/dong-gop/ho/{id}` | KHOAN_THU_XEM | ✔ | ✔ | ✔ | ✔ | ✖ 403 |
| Nhật ký kiểm toán | nhat-ky-kiem-toan.html, GET `/nhat-ky-kiem-toan` | QUAN_TRI | ✔ | ✖ | ✖ | ✖ | ✖ 403 |
Vai trò "kế toán" được kiểm thử bằng thu01; cư dân chưa có tài khoản ở v1.0 (D37, GV-09).
