# Tài liệu API Sprint 2 – nhân khẩu, biến động, tạm trú/tạm vắng, biểu phí, đợt đóng góp (S2-28, DỰ THẢO)

> Người phụ trách theo bảng: Đoàn Trung Nghĩa; phối hợp: Hoàng Việt Anh. Trợ lý AI soạn từ mã nguồn bản 0.2.0-sprint2; mọi đường dẫn đã được gọi thật bằng collection `postman/BlueMoon_Sprint2.postman_collection.json` ngày 11/12/2026 (62 request, 109 kiểm tra đạt). Chưa được người phụ trách rà soát, chưa gộp vào tài liệu API gốc.
> Swagger: `http://localhost:8080/swagger-ui.html`. Quy ước lỗi, phân trang: `docs/QUY_UOC.md` (giữ nguyên từ Sprint 1).

Quy ước ngày: khoảng cư trú, tạm trú/tạm vắng và biểu phí là **[tuNgay, denNgay)**, `denNgay = null` là còn hiệu lực (QD-07). Riêng đợt đóng góp `denNgay` **tính cả ngày đó** (theo MH-02). Tiền: DECIMAL, làm tròn HALF_UP đến đồng (QD-09).

## 1. Nhân khẩu (US-007, GUI-10)
| PT | Đường dẫn | Quyền | Thân / tham số | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| GET | /api/v1/nhan-khau?tuKhoa=&hoDanId=&dangCuTru=&page=&size= | HO_DAN_XEM | tuKhoa khớp họ tên, mã NK, số định danh | 200 TrangKetQua<NhanKhau> | 400 size ngoài 1..100 |
| GET | /api/v1/nhan-khau/{id} | HO_DAN_XEM | – | 200 NhanKhau + lịch sử cư trú + nhật ký sửa | 404 |
| POST | /api/v1/nhan-khau | HO_DAN_SUA | `{hoDanId, quanHe, hoTen, ngaySinh, gioiTinh, soDinhDanh?, ngheNghiep?, ghiChu?, ngayGhiNhan}` | 201; sinh mã NKxxxxx, khoảng cư trú và biến động GHI_NHAN_BAN_DAU | 400 trường; 409 DINH_DANH_DA_TON_TAI, QUAN_HE_XUNG_DOT (đã có chủ hộ), HO_DAN_DA_NGUNG |
| PUT | /api/v1/nhan-khau/{id} | HO_DAN_SUA | `{hoTen, ngaySinh, gioiTinh, soDinhDanh?, ngheNghiep?, ghiChu?}` (không đổi hộ ở đây) | 200; nhật ký ghi "trước → sau" (AC-007C) | 409 DINH_DANH_DA_TON_TAI |
| GET | /api/v1/ho-dan/{id}/nhan-khau?ngay=yyyy-MM-dd | HO_DAN_XEM | ngay mặc định hôm nay | 200 `{hoDanId, maHo, ngay, thanhVien[]}` | 404 |

Giá trị: `gioiTinh` NAM/NU/KHAC; `quanHe` CHU_HO/VO_CHONG/CON/CHA_ME/ANH_CHI_EM/ONG_BA/CHAU/KHAC. Một hộ tại một thời điểm có tối đa 1 CHU_HO.

## 2. Biến động nhân khẩu (US-008, GUI-11/12)
| PT | Đường dẫn | Quyền | Thân / tham số | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| GET | /api/v1/bien-dong?nhanKhauId=&hoDanId=&page=&size= | HO_DAN_XEM | – | 200 TrangKetQua<BienDong> | – |
| POST | /api/v1/bien-dong | HO_DAN_SUA | `{nhanKhauId, loai, ngayHieuLuc, hoDanMoiId?, quanHeMoi?, lyDo}` | 201 | 400; 409 KHOANG_CU_TRU_XUNG_DOT, QUAN_HE_XUNG_DOT, HO_DAN_DA_NGUNG |

`loai`: CHUYEN_DI (đóng khoảng cư trú đang mở tại D; bị chặn nếu còn tạm trú/tạm vắng kéo qua D), CHUYEN_DEN (cần hoDanMoiId, quanHeMoi; người đang thuộc một hộ phải được ghi CHUYEN_DI trước, ngày D không được trước lần kết thúc cư trú gần nhất hoặc trước ngày bắt đầu của hộ), DOI_QUAN_HE (đóng tại D, mở lại cùng hộ với quanHeMoi). D không được trước ngày sinh. Ghi trong **một giao dịch**: lỗi giữa chừng thì không lưu gì (AC-008C, ca `US008GiaoDichTest`). Ngày D thuộc hộ mới, D-1 thuộc hộ cũ (AC-008B).

## 3. Tạm trú / tạm vắng (US-009, GUI-13)
| PT | Đường dẫn | Quyền | Thân / tham số | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| GET | /api/v1/tam-tru-tam-vang?loai=&tuKhoa=&nhanKhauId=&hieuLucNgay=&page=&size= | HO_DAN_XEM | – | 200 TrangKetQua | – |
| POST | /api/v1/tam-tru-tam-vang | HO_DAN_SUA | `{nhanKhauId, loai, tuNgay, denNgay?, diaChi, lyDo?}` | 201 | 400 NGAY_KET_THUC_KHONG_HOP_LE; 400 khi tại tuNgay người đó không thuộc hộ nào; 409 KHOANG_CU_TRU_XUNG_DOT (chồng thời gian với bản ghi khác của cùng nhân khẩu) |
| PUT | /api/v1/tam-tru-tam-vang/{id}/ket-thuc | HO_DAN_SUA | `{denNgay}` (đặt hoặc đổi ngày kết thúc, ghi nhật ký trước → sau) | 200 | 400 NGAY_KET_THUC_KHONG_HOP_LE; 409 KHOANG_CU_TRU_XUNG_DOT |

Không có API xóa: bản ghi chỉ được kết thúc để giữ lịch sử (AC-009C).

## 4. Biểu phí bắt buộc (US-011, MH-01)
| PT | Đường dẫn | Quyền | Thân / tham số | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| GET | /api/v1/loai-phi?ngay= | KHOAN_THU_XEM | – | 200 2 loại cố định (PHI_DICH_VU, PHI_QUAN_LY, THEO_M2) kèm đơn giá đang áp dụng tại ngày | – |
| GET | /api/v1/bieu-phi?loaiPhiId=&ngay= | KHOAN_THU_XEM | – | 200 danh sách phiên bản | – |
| GET | /api/v1/bieu-phi/{id} | KHOAN_THU_XEM | – | 200 | 404 |
| GET | /api/v1/bieu-phi/xem-truoc?loaiPhiId=&dienTich=&ngay= | KHOAN_THU_XEM | – | 200 `{donGia, dienTich, soTien, congThuc}` (HALF_UP) | 404 CHUA_CO_BIEU_PHI |
| POST | /api/v1/bieu-phi | KHOAN_THU_CAU_HINH | `{loaiPhiId, donGia, tuNgay, denNgay?, ghiChu?}` | 201 | 400 (đơn giá ≤ 0, ngày không phải mùng 1, tuNgay trước tháng hiện tại, denNgay ≤ tuNgay); 409 BIEU_PHI_CHONG_GIAI_DOAN |

Mỗi lần đổi giá là **một phiên bản mới**, không sửa phiên bản cũ (AC-011C). Nếu loại phí đang có phiên bản mở (denNgay null) bắt đầu trước tuNgay, phiên bản đó tự đóng tại tuNgay.

## 5. Đợt đóng góp tự nguyện (US-012, MH-02)
| PT | Đường dẫn | Quyền | Thân / tham số | Thành công | Lỗi chính |
|---|---|---|---|---|---|
| GET | /api/v1/dot-dong-gop?trangThai=&tuKhoa=&page=&size= | KHOAN_THU_XEM | – | 200; mỗi đợt có trangThai, trangThaiHienThi (CHUA_BAT_DAU/DANG_MO/QUA_HAN/DA_KET_THUC), soGiaoDich, tongDaNhan, soHoThamGia, duocXoa | – |
| GET | /api/v1/dot-dong-gop/{id} | KHOAN_THU_XEM | – | 200 | 404 |
| POST | /api/v1/dot-dong-gop | KHOAN_THU_CAU_HINH | `{ten (≤150), mucDich, tuNgay, denNgay?}` | 201; mã DOT-yyyy-nn tự sinh | 400 trường |
| PUT | /api/v1/dot-dong-gop/{id}/ket-thuc | KHOAN_THU_CAU_HINH | – | 200 DA_KET_THUC | 409 DOT_DA_KET_THUC |
| DELETE | /api/v1/dot-dong-gop/{id} | KHOAN_THU_CAU_HINH | – | 204 (chỉ khi chưa có giao dịch) | 409 DOT_DA_CO_GIAO_DICH (AC-012C) |

Bảng `giao_dich_dong_gop` đã có để chặn xóa đợt; API ghi nhận đóng góp (MH-06) thuộc Sprint 3.
