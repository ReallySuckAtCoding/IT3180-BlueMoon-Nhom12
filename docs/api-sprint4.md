# API Sprint 4 (DỰ THẢO đối chiếu với tài liệu API của Đoàn Trung Nghĩa)

> Ghi lại API **đã có trong mã 0.4.0-sprint4**, kiểm chứng bằng JUnit 78/78 và Postman `BlueMoon_Sprint4` 92/92 (12/12/2026).
> Quy ước như Sprint 1–3: tiền tố `/api/v1`, JSON, lỗi `{ma_loi, thong_bao, loi_truong, thoi_diem}`, phân trang `{items, page, size, tongSo, tongTrang}`.
> Trạng thái: **Proposed** – chờ Đoàn Trung Nghĩa đưa vào tài liệu API gốc (S4-TL-01). Quyền theo D21, D22 (Proposed).

## Hệ thống
| Phương thức | Đường dẫn | Quyền | Mô tả | Mã lỗi |
|---|---|---|---|---|
| GET | /he-thong/suc-khoe | Không cần đăng nhập | `{trangThai: UP, csdl: OK, phienBan, thoiDiem}`. Vỏ desktop gọi trước khi mở giao diện | 503 `CSDL_KHONG_KET_NOI` (`trangThai: DOWN`) |

## US-017 Tra cứu khoản thu và lịch sử (MH-08)
| Phương thức | Đường dẫn | Quyền | Mô tả | Mã lỗi |
|---|---|---|---|---|
| GET | /tra-cuu/khoan-thu?tuKhoa=&hoDanId=&loai=&thang=&dotId=&loaiPhiId=&page=&size= | KHOAN_THU_XEM | Dòng `loai` = BAT_BUOC (bảng kê đã phát hành/đã nộp) hoặc TU_NGUYEN (giao dịch đóng góp). Lọc `thang`/`loaiPhiId` → chỉ bắt buộc; lọc `dotId` → chỉ tự nguyện (AC-017A). Tự nguyện có `phaiThu = conThieu = null` (không nợ). Kèm `tongPhaiThu, tongDaThu, tongConThieu, tongTuNguyen, boLoc`; rỗng → `thongBao` (AC-017B). `soPhieu` là số phiếu gốc, in lại qua `/phieu-thu/{soPhieu}` (AC-017C) | 400 kỳ/loại/phân trang sai |

## US-018 Thống kê phí bắt buộc (MH-09)
| Phương thức | Đường dẫn | Quyền | Mô tả | Mã lỗi |
|---|---|---|---|---|
| GET | /thong-ke/phi-bat-buoc?thang=yyyy-MM&ngayChot=yyyy-MM-dd | KHOAN_THU_XEM | Chỉ bảng kê đã phát hành trước T và giao dịch có thời điểm thu ≤ T (AC-018A). T = 23:59:59 ngày chốt; bỏ trống = hiện tại (D23). Trả `phaiThu, daThu, conThieu, tyLeTheoTien` (2 số lẻ, HALF_UP), `ghiChuTyLe`, `soHoPhatHanh/DaNop/ChuaNop/QuaHan`, `theoLoaiPhi[]`, `hoQuaHan[]` (quá hạn từ ngày D+1, `soNgayQuaHan`, AC-018B), `chiTiet[]`. Phải thu = 0 → `tyLeTheoTien = null`, "Không áp dụng" (AC-018C) | 400 thiếu/sai kỳ, sai ngày chốt |

## US-019 Thống kê đóng góp tự nguyện (MH-10)
| Phương thức | Đường dẫn | Quyền | Mô tả | Mã lỗi |
|---|---|---|---|---|
| GET | /thong-ke/dong-gop?dotId=&ngayChot= | KHOAN_THU_XEM | Tổng thực nhận đến T (AC-019A), `soHoThamGia` đếm hộ không trùng (AC-019B), `soHoXet` = hộ hiệu lực tại T làm mẫu số, `tyLeThamGia`, `ghiChuMauSo` nói rõ mẫu số và "không bị tính nợ" (AC-019C). Không có trường nợ/còn thiếu. `theoDot[]`, `hoThamGia[]` | 400 ngày sai, 404 đợt |

## US-020 Xuất báo cáo thu phí (XLSX)
| Phương thức | Đường dẫn | Quyền | Mô tả | Mã lỗi |
|---|---|---|---|---|
| GET | /bao-cao/thu-phi/phi-bat-buoc/xuat?thang=&ngayChot= | KHOAN_THU_XEM | File XLSX cùng số liệu MH-09 | như MH-09 |
| GET | /bao-cao/thu-phi/dong-gop/xuat?dotId=&ngayChot= | KHOAN_THU_XEM | File XLSX cùng số liệu MH-10 | như MH-10 |
| GET | /bao-cao/thu-phi/tra-cuu/xuat?(bộ lọc MH-08) | KHOAN_THU_XEM | File XLSX kết quả tra cứu (không phân trang) | như MH-08 |

Mọi file: `Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`, `Content-Disposition` tên UTF-8
(`bao-cao-<loại>-yyyyMMdd-HHmmss.xlsx`), `Cache-Control: no-store`. Đầu file ghi tiêu đề, **bộ lọc**, **thời điểm chốt T**, thời điểm xuất,
người xuất (AC-020A); phần rỗng ghi "Không có dữ liệu" (AC-020B); không đủ quyền → 403 JSON, **không có file** (AC-020C).
Mỗi lần xuất ghi nhật ký `XUAT_BAO_CAO` (đối tượng `BAO_CAO_THU_PHI`). PDF không làm (QD-13, D25).

## US-010 Báo cáo dân cư (GUI-14)
| Phương thức | Đường dẫn | Quyền | Mô tả | Mã lỗi |
|---|---|---|---|---|
| GET | /bao-cao/dan-cu?loai=&ngay=&tuNgay=&denNgay=&tuKhoa= | HO_DAN_XEM | `loai` = HO, NHAN_KHAU (tại mốc `ngay`, mặc định hôm nay) hoặc BIEN_DONG, TAM_TRU_TAM_VANG (khoảng [tuNgay, denNgay] tính cả hai đầu, mặc định ngày 1 tháng này → hôm nay). `tuKhoa` tìm theo mã hộ, căn hộ, tên, mã nhân khẩu (AC-010D). Trả `{tieuDe, boLoc, phan[{tieuDe, cot[], dong[], dongTong}]}`; rỗng → `dong = []` (AC-010B). Không xuất số định danh (CCCD) | 400 loại sai, ngày sai, khoảng ngược |
| GET | /bao-cao/dan-cu/xuat?(như trên) | HO_DAN_XEM | XLSX cùng dữ liệu, ghi điều kiện lọc (AC-010A); nhật ký `XUAT_BAO_CAO` / `BAO_CAO_DAN_CU`; không quyền → 403, không có file (AC-010C) | như trên |

## Lệch so với tài liệu API gốc (cần nhóm chốt, S4-TL-01)
| Tài liệu API (Nghĩa) | Mã 0.4.0 | Lý do / trạng thái |
|---|---|---|
| Quyền `REPORT_VIEW` cho báo cáo | Dùng lại `KHOAN_THU_XEM` (thu phí) và `HO_DAN_XEM` (dân cư) | D21, D22 – Proposed; tách quyền báo cáo nếu GV/nhóm yêu cầu |
| Đường dẫn tiếng Anh (`/reports/...`) | Tiếng Việt kebab | D12 (quy ước Sprint 1) |
| Xuất PDF/Excel | Chỉ XLSX | QD-13, D25 |
| Không có điểm sức khỏe | `/he-thong/suc-khoe` | Cần cho vỏ desktop (D24) |
