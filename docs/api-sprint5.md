# API Sprint 5 (bản 0.5.0-sprint5)

Quy ước giữ nguyên `docs/QUY_UOC.md`: tiền tố `/api/v1`, lỗi `{ma_loi, thong_bao, loi_truong, thoi_diem}`, phân trang `{items, page, size, tongSo, tongTrang}`.
Ngày trong `thong_bao` luôn dạng **dd/MM/yyyy** (LG-12); tham số ngày trên URL vẫn là ISO `yyyy-MM-dd`.

## 1. API mới

| Phương thức | Đường dẫn | Quyền | Mô tả |
|---|---|---|---|
| GET | `/thong-bao-ung-dung?loai=&chiChuaDoc=&page=&size=` | đã đăng nhập (chỉ thấy thông báo theo quyền) | Danh sách thông báo trong ứng dụng, kèm `soChuaDoc`. `loai`: `QUA_HAN_PHI`, `DOT_DONG_GOP_MOI`. Mỗi mục có `conHieuLuc` (quá hạn đã nộp → false). |
| POST | `/thong-bao-ung-dung/{id}/da-doc` | như trên | Đánh dấu đã đọc cho người đang đăng nhập (gọi lại không lỗi). |
| POST | `/thong-bao-ung-dung/da-doc-tat-ca` | như trên | Đánh dấu tất cả đã đọc. |
| GET | `/thong-ke/dong-gop/mh10?dotId=&tuNgay=&denNgay=&toaNha=&tang=` | KHOAN_THU_XEM | MH-10 mở rộng: `tongMucTieu`, `tongThucNhan`, `phanTramHoanThanh`, `theoDot[]`, `kieuBieuDo` (`THEO_NGAY` khi chọn đợt, `SO_SANH_DOT` khi không), `theoNgay[]` (kèm `luyKe`), `hoThamGia[]`, `hoChuaDongGop[]` (mỗi hộ có `ghiChu` "Không phải nợ – đóng góp là tự nguyện"), `rong`, `thongBaoRong`, `danhSachToaNha`, `danhSachTang` (theo tòa đang chọn). |
| GET | `/thong-ke/dong-gop/ho/{hoDanId}?dotId=` | KHOAN_THU_XEM | Chi tiết giao dịch đóng góp của một hộ, kèm `soPhieu` để in lại biên nhận (`phieu-thu.html?so=`). |
| GET | `/nhat-ky-kiem-toan?loai=&doiTuong=&ketQua=&tenDangNhap=&tuNgay=&denNgay=&page=&size=` | QUAN_TRI | Nhật ký kiểm toán, mới nhất trước. Không có POST/PUT/DELETE (PUT → 405). |

## 2. API thay đổi

| API | Thay đổi | Mã lỗi |
|---|---|---|
| POST `/ho-dan` | LG-10: chặn hộ mới chồng thời gian với hộ khác cùng căn | 409 `CAN_HO_DA_CO_HO`, 409 `HO_CHONG_LAN_THOI_GIAN` (thông báo nêu ngày dd/MM/yyyy) |
| PUT `/ho-dan/{id}`, `/ho-dan/{id}/ngung-hieu-luc`, DELETE `/ho-dan/{id}` | Ghi nhật ký kiểm toán (thành công, thất bại, bị từ chối) | không đổi |
| GET `/can-ho?conTrong=true` | Căn trống = không có hộ cư trú hôm nay (hộ ngừng ở ngày tương lai vẫn tính là đang ở) | – |
| GET `/nhan-khau?tuKhoa=`, `/tra-cuu/khoan-thu?tuKhoa=` | LG-16, LG-25: `%`, `_`, `!` được tìm đúng ký tự, không còn là ký tự đại diện | – |
| GET `/bieu-phi/xem-truoc` và mọi API thiếu tham số bắt buộc | LG-18: trả 400 thay vì 500 | 400 `THIEU_THAM_SO`, `loi_truong.<tên tham số>` |
| POST `/dot-dong-gop` | Thêm `mucTieu` (tùy chọn, số nguyên > 0). LG-19: `denNgay` ≥ hôm nay, `tuNgay` ≥ hôm nay − 30 ngày. LG-20: chặn đợt trùng tên (chuẩn hóa) có khoảng ngày giao nhau. Tạo đợt thành công sinh thông báo `DOT_DONG_GOP_MOI`. | 400 `DU_LIEU_KHONG_HOP_LE` (`loi_truong.tuNgay/denNgay`), 409 `DOT_DONG_GOP_TRUNG` |
| GET `/dot-dong-gop`, `/dot-dong-gop/{id}` | DTO thêm `mucTieu` | – |
| POST `/tam-tru-tam-vang` | LG-21: khoảng **[tuNgay, denNgay] tính cả ngày cuối**; `tuNgay = denNgay` là 1 ngày | 400 khi `denNgay < tuNgay`, 409 khi chồng |
| GET `/tam-tru-tam-vang?hieuLucNgay=` | Bản ghi có hiệu lực cả ở ngày `denNgay` | – |
| POST `/ky-thu/{thang}/du-thao`, `/phat-hanh` | LG-22: một căn một bảng kê mỗi kỳ; căn có ≥ 2 hộ tại ngày 1 → cả hai vào `hoLoi`/`hoBiChan` | – |
| POST `/thu-phi`, `/dong-gop` | Ghi nhật ký `GHI_NHAN_THU_PHI` / `GHI_NHAN_DONG_GOP` kèm số phiếu | không đổi |
| GET `/trang-chu/tong-quan` | Thêm `taiChinh` (chỉ khi có KHOAN_THU_XEM hoặc Quản trị): `kyHienTai`, `laThangHienTai`, `phaiThu`, `daThu`, `conThieu`, `tyLeDaThu`, `soHoQuaHan` (mọi kỳ), `tienQuaHan`, `dotDangMo[]`, `ghiChu`. `soCanHoTrong` tính theo hộ cư trú hôm nay. | – |
| POST `/auth/dang-nhap` | Sai 5 lần liên tiếp cùng một tên đăng nhập → chặn 5 phút, kể cả khi nhập đúng | 429 `DANG_NHAP_SAI_QUA_NHIEU` |
| Mọi API ghi bị từ chối quyền | Ghi `TRUY_CAP_BI_TU_CHOI` vào nhật ký; phản hồi giữ nguyên 403 `KHONG_CO_QUYEN` | 403 |

## 3. Cấu hình
`BLUEMOON_JWT_SECRET` không còn giá trị mặc định (LG-01). Bỏ trống → khóa ngẫu nhiên mỗi lần khởi động (phải đăng nhập lại sau khi khởi động lại);
khóa < 32 byte hoặc trùng khóa mặc định cũ → app không khởi động.

## 4. Kiểm thử
Postman `postman/BlueMoon_Sprint5.postman_collection.json` (sinh bằng `postman/tao_postman_s5.py`): 78 request, 138 kiểm tra.
