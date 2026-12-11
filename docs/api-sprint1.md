# Tài liệu API Sprint 1 – tài khoản, hộ dân, căn hộ (S1-25, DỰ THẢO)

> Người phụ trách theo bảng: Đoàn Trung Nghĩa; phối hợp: Lường Nguyễn Anh Minh (NX-02). Trợ lý AI soạn từ mã nguồn đang chạy; ví dụ phản hồi lấy từ lời gọi thật vào bản chạy cục bộ ngày 11/12/2026 (token cắt ngắn). **Chưa** đưa vào tài liệu API gốc của tác giả và chưa được người nhận xét kiểm tra lại.
> Đặc tả đầy đủ, có thể thử trực tiếp: Swagger `http://localhost:8080/swagger-ui.html` (sinh tự động từ mã).

Quy ước chung (lỗi, phân trang, mã HTTP): `docs/QUY_UOC.md`. Header xác thực: `Authorization: Bearer <token>`.

## 1. Xác thực (US-002)
| Phương thức | Đường dẫn | Quyền | Thân yêu cầu | Thành công | Lỗi |
|---|---|---|---|---|---|
| POST | /api/v1/auth/dang-nhap | Công khai | `{tenDangNhap, matKhau}` | 200 `{token, hetHanLuc, nguoiDung}` | 401 SAI_THONG_TIN_DANG_NHAP; 403 TAI_KHOAN_CHO_DUYET / TAI_KHOAN_BI_TU_CHOI / TAI_KHOAN_BI_KHOA |
| POST | /api/v1/auth/dang-xuat | Đã đăng nhập | – | 200 `{thong_bao}`; token cũ hết hiệu lực | 401 |

Mọi API cần đăng nhập trả **401** `CHUA_DANG_NHAP` (không token), `TOKEN_KHONG_HOP_LE` (token bị sửa/hết hạn), `PHIEN_HET_HAN` (token cũ sau đăng xuất/đổi mật khẩu/đổi quyền/khóa).

## 2. Tài khoản (US-001, US-003, US-004, US-005)
| Phương thức | Đường dẫn | Quyền | Thân | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| POST | /api/v1/tai-khoan/dang-ky | Công khai | `{tenDangNhap, hoTen, soDienThoai?, email?, matKhau, xacNhanMatKhau}` | 201, trangThai CHO_DUYET | 400 DU_LIEU_KHONG_HOP_LE / TRUONG_KHONG_DUOC_PHEP; 409 TEN_DANG_NHAP_DA_TON_TAI |
| GET | /api/v1/tai-khoan/me | Đã đăng nhập | – | 200 TaiKhoan | 401 |
| PUT | /api/v1/tai-khoan/me | Đã đăng nhập | `{hoTen, soDienThoai?, email?}` | 200 TaiKhoan | 400 (lỗi theo trường; trường lạ như vaiTro → TRUONG_KHONG_DUOC_PHEP) |
| PUT | /api/v1/tai-khoan/me/mat-khau | Đã đăng nhập | `{matKhauHienTai, matKhauMoi, xacNhanMatKhauMoi}` | 200; phiên cũ bị hủy | 400 (sai mật khẩu hiện tại, không khớp, < 12 ký tự, trùng mật khẩu cũ) |
| GET | /api/v1/tai-khoan?trangThai=&tuKhoa=&page=&size= | QUAN_TRI | – | 200 TrangKetQua | 403 KHONG_CO_QUYEN |
| PUT | /api/v1/tai-khoan/{id}/duyet | QUAN_TRI | `{vaiTro, danhSachQuyen[]}` | 200, HOAT_DONG | 409 TRANG_THAI_KHONG_HOP_LE; 400 (BQT không có quyền nào) |
| PUT | /api/v1/tai-khoan/{id}/tu-choi | QUAN_TRI | `{lyDo}` (bắt buộc) | 200, TU_CHOI | 400; 409 |
| PUT | /api/v1/tai-khoan/{id}/vai-tro | QUAN_TRI | `{vaiTro, danhSachQuyen[]}` | 200; hủy phiên tài khoản đích; ghi nhật ký | 409 KHONG_TU_DOI_QUYEN |
| PUT | /api/v1/tai-khoan/{id}/khoa · /mo-khoa | QUAN_TRI | – | 200 | 409 KHONG_TU_KHOA / TRANG_THAI_KHONG_HOP_LE |

Không có API đổi mật khẩu hoặc sửa hồ sơ của người khác (AC-003C, AC-004C).

## 3. Hộ dân (US-006)
| Phương thức | Đường dẫn | Quyền | Thân | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| GET | /api/v1/ho-dan?tuKhoa=&trangThai=&page=&size= | HO_DAN_XEM | – | 200 TrangKetQua<HoDan> | 400 size > 100 |
| GET | /api/v1/ho-dan/{id} | HO_DAN_XEM | – | 200 (kèm lịch sử diện tích, nhật ký) | 404 |
| POST | /api/v1/ho-dan | HO_DAN_SUA | `{maHo, tenChuHo, soDienThoai?, canHoId, ngayBatDau}` | 201 | 400; 409 MA_HO_DA_TON_TAI / CAN_HO_DA_CO_HO / CAN_HO_DA_NGUNG |
| PUT | /api/v1/ho-dan/{id} | HO_DAN_SUA | `{tenChuHo, soDienThoai?}` | 200 | 409 HO_DAN_DA_NGUNG |
| PUT | /api/v1/ho-dan/{id}/ngung-hieu-luc | HO_DAN_SUA | `{ngayNgung, lyDo}` | 200, trangThai NGUNG; căn được giải phóng | 409 |
| DELETE | /api/v1/ho-dan/{id} | HO_DAN_SUA | – | – | luôn 409 KHONG_XOA_VAT_LY (AC-006D) |

## 4. Căn hộ (US-006)
| Phương thức | Đường dẫn | Quyền | Thân | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| GET | /api/v1/can-ho?tuKhoa=&trangThai=&conTrong=&page=&size= | HO_DAN_XEM | – | 200 TrangKetQua<CanHo> | 400 |
| GET | /api/v1/can-ho/{id} | HO_DAN_XEM | – | 200 (lịch sử diện tích) | 404 |
| POST | /api/v1/can-ho | HO_DAN_SUA | `{maCanHo, toaNha, tang, dienTich, ngayHieuLuc, ghiChu?}` | 201 | 400 (diện tích ≤ 0); 409 MA_CAN_HO_DA_TON_TAI |
| PUT | /api/v1/can-ho/{id} | HO_DAN_SUA | `{toaNha, tang, ghiChu?}` | 200 | 409 CAN_HO_DA_NGUNG |
| POST | /api/v1/can-ho/{id}/dien-tich | HO_DAN_SUA | `{dienTich, ngayHieuLuc}` | 200; phiên bản cũ đóng tại ngayHieuLuc | 400; 409 NGAY_HIEU_LUC_KHONG_HOP_LE |
| PUT | /api/v1/can-ho/{id}/ngung-hieu-luc | HO_DAN_SUA | `{ngayNgung, lyDo}` | 200 | 409 CAN_HO_CON_HO_HIEN_HANH |

## 5. Ví dụ thật (thành công, sai dữ liệu, thiếu quyền)
**Đăng ký thành công – 201**
```json
{"id":9,"tenDangNhap":"nguyen.vd","hoTen":"Nguyễn Văn D","soDienThoai":"0911222333","email":"d@vidu.vn","vaiTro":null,"trangThai":"CHO_DUYET","tenTrangThai":"Chờ duyệt","danhSachQuyen":[], "...": "..."}
```
**Đăng ký trùng tên – 409**
```json
{"ma_loi":"TEN_DANG_NHAP_DA_TON_TAI","thong_bao":"Tên đăng nhập đã được sử dụng. Vui lòng chọn tên khác.","loi_truong":{"tenDangNhap":"Tên đăng nhập đã được sử dụng. Vui lòng chọn tên khác."},"thoi_diem":"2026-12-11T23:28:06+07:00"}
```
**Tra cứu hộ – 200**
```json
{"items":[{"id":1,"maHo":"HD001","tenChuHo":"Nguyễn Văn An","canHoId":1,"maCanHo":"A-101","toaNha":"Tòa A","dienTichHienTai":66.20,"dienTichTuNgay":"2026-12-01","ngayBatDau":"2026-01-01","trangThai":"HIEU_LUC"}],"page":0,"size":1,"tongSo":1,"tongTrang":1}
```
**Tạo hộ sai dữ liệu – 400**
```json
{"ma_loi":"DU_LIEU_KHONG_HOP_LE","thong_bao":"Dữ liệu chưa hợp lệ. Vui lòng kiểm tra các trường được đánh dấu.","loi_truong":{"tenChuHo":"Nhập họ tên chủ hộ.","soDienThoai":"Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.","maHo":"Mã hộ 2–20 ký tự: chữ không dấu, số, dấu gạch ngang."}}
```
**Tạo hộ bằng tài khoản chỉ xem – 403**
```json
{"ma_loi":"KHONG_CO_QUYEN","thong_bao":"Bạn không có quyền thực hiện thao tác này.","thoi_diem":"2026-12-11T23:28:06+07:00"}
```

## 6. Đối chiếu AC → API
| AC | API |
|---|---|
| AC-001A/B/E | POST /tai-khoan/dang-ky |
| AC-001C/F | PUT /tai-khoan/{id}/duyet, /tu-choi |
| AC-001D | POST /auth/dang-nhap (403 theo trạng thái) |
| AC-002A–C | POST /auth/dang-nhap, /auth/dang-xuat |
| AC-003A–C | PUT /tai-khoan/me/mat-khau |
| AC-004A–C | GET/PUT /tai-khoan/me |
| AC-005A–C | PUT /tai-khoan/{id}/vai-tro; @PreAuthorize trên mọi API ghi |
| AC-006A–D | /ho-dan, /can-ho (mục 3–4) |
