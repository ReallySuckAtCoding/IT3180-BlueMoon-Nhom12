# API Sprint 3 (S3-04, DỰ THẢO đối chiếu với tài liệu API của Đoàn Trung Nghĩa)

> Ghi lại API **đã có trong mã 0.3.0-sprint3**. Quy ước như Sprint 1–2: tiền tố `/api/v1`, JSON, lỗi `{ma_loi, thong_bao, loi_truong, thoi_diem}`, phân trang `{items, page, size, tongSo, tongTrang}`. Swagger: `/swagger-ui.html`. Chỗ lệch tài liệu API (tiếng Anh, PARTIAL, Idempotency-Key) ghi ở cuối, chờ nhóm chốt (NX3-03, NX3-04).

| Phương thức | Đường dẫn | Quyền | Mô tả | Mã lỗi chính |
|---|---|---|---|---|
| GET | /ky-thu | KHOAN_THU_XEM | Các kỳ đã có bảng kê với số dự thảo / đã phát hành / đã nộp | – |
| GET | /ky-thu/{yyyy-MM} | KHOAN_THU_XEM | Chi tiết kỳ: `trangThaiKy` (CHUA_LAP, DU_THAO, PHAT_HANH_MOT_PHAN, DA_PHAT_HANH), số hộ hiệu lực, bảng kê kèm dòng phí, `hoLoi` | 400 kỳ sai dạng |
| POST | /ky-thu/{yyyy-MM}/du-thao | KHOAN_THU_CAU_HINH | Lập / tính lại dự thảo (AC-013A…D). Trả như GET kèm `thongBao` | 400 kỳ sai/quá xa, 409 chưa có loại phí |
| POST | /ky-thu/{yyyy-MM}/phat-hanh | KHOAN_THU_CAU_HINH | Body `{hanNop}`. Phát hành mọi dự thảo hợp lệ; trả `soPhatHanh, tongTien, maBangKe[], hoBiChan[], thongBao` | 400 thiếu/sai hạn nộp, 409 `KHONG_CO_BANG_KE_HOP_LE` |
| GET | /bang-ke?thang=&trangThai=&tuKhoa=&page=&size= | KHOAN_THU_XEM | Bảng kê đã phát hành / đã nộp (MH-05). `trangThai` = DA_PHAT_HANH, DA_NOP hoặc DU_THAO | 400 trạng thái sai |
| GET | /bang-ke/{id} | KHOAN_THU_XEM | Chi tiết + dòng phí (đơn giá, diện tích, số trước/sau làm tròn, công thức), đã thu, còn thiếu, số phiếu. Dùng để in lại thông báo (AC-014C) | 404 |
| POST | /thu-phi | THU_TIEN | Body `{bangKeId, soTien, hinhThuc: TIEN_MAT|CHUYEN_KHOAN, nguoiNop?, ghiChu?, maThaoTac}`. 201 phiếu mới; 200 nếu cùng mã thao tác đã ghi | 400 `SO_TIEN_KHONG_KHOP`, 409 `BANG_KE_CHUA_PHAT_HANH`, `BANG_KE_DA_NOP`, `MA_THAO_TAC_DA_DUNG` |
| POST | /dong-gop | THU_TIEN | Body `{dotDongGopId, hoDanId, soTien, hinhThuc, nguoiNop?, ghiChu?, maThaoTac}`. 201 / 200 như trên | 400 số tiền, thiếu hộ; 409 `DOT_DA_KET_THUC`, `DOT_CHUA_BAT_DAU`, `HO_DAN_DA_NGUNG` |
| GET | /dot-dong-gop/{id}/ho?tuKhoa=&page=&size= | KHOAN_THU_XEM | Hộ hiệu lực với số lần, tổng đã đóng, `trangThai` DA_DONG_GOP / CHUA_GHI_NHAN (không có trường nợ) | 404 |
| GET | /phieu-thu/{soPhieu} | KHOAN_THU_XEM | Phiếu thu (MH-07): loại, nguồn, chi tiết, tổng, bằng chữ, người thu. Không có API sửa/xóa | 404 |

`maThaoTac`: 8–40 ký tự chữ, số, gạch nối; giao diện sinh UUID mỗi lần mở hộp thu.

## Ví dụ
```http
POST /api/v1/thu-phi
{"bangKeId": 21, "soTien": 794400, "hinhThuc": "TIEN_MAT", "nguoiNop": "Nguyễn Văn An", "maThaoTac": "5b0c…"}
→ 201 {"soPhieu": "PT-202612-00004", "maGiaoDich": "GD-202612-00002", "loai": "BAT_BUOC", "tongTien": 794400,
       "tongTienBangChu": "Bảy trăm chín mươi tư nghìn bốn trăm đồng", "chiTiet": [{"noiDung": "Phí dịch vụ chung cư tháng 12/2026", "soTien": 331000}, …], "daGhiTruoc": false}
POST /api/v1/thu-phi (số tiền 500000)
→ 400 {"ma_loi": "SO_TIEN_KHONG_KHOP", "thong_bao": "Số tiền thực nhận phải bằng đúng tổng số tiền phải thu của bảng kê (794.400 đ). Hệ thống chưa hỗ trợ thu một phần hoặc thu thừa.", "loi_truong": {"soTien": "Phải bằng đúng 794.400 đ."}}
```

## Lệch so với tài liệu API (cần nhóm chốt)
| Tài liệu API | Mã 0.3.0 | Lý do |
|---|---|---|
| PaymentController, đường dẫn tiếng Anh | `/thu-phi`, `/dong-gop`, `/phieu-thu` tiếng Việt kebab | Quy ước Sprint 1–2 |
| Trạng thái PARTIAL, `receivableIds` nhiều khoản | Không thu một phần; một bảng kê một giao dịch | QD-10 (NX3-03) |
| Header `Idempotency-Key`, 409 DUPLICATE_TX khi trùng | `maThaoTac` trong body; trùng → 200 trả kết quả cũ | AC-015C yêu cầu trả kết quả cũ |
| Quyền PAYMENT_COLLECT, FEE_CONFIG_MANAGE | THU_TIEN, KHOAN_THU_CAU_HINH | D6, D13 |
