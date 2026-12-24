# Kết quả kiểm thử Sprint 5 (bản 0.5.0-sprint5)

> Người phụ trách tổng hợp theo phân công Sprint 5: Hoàng Tùng Lâm (Phần 06 – tích hợp, hồi quy). Chạy lại toàn bộ ngày 23/12/2026 (giờ Việt Nam) sau khi làm lại giao diện; mục 1 chạy ngày 18/12/2026
> trên máy Linux: JDK 21 (mã đích Java 17), MySQL 8, Chrome + playwright-core, newman 6.
> Đây là kết quả chạy tự động, không phải biên bản họp; không có chữ ký. Lần chạy lại ngày 25/12/2026: xem mục 6.
> File gốc trong `docs/kiem-thu/sprint5/`, ảnh trong `docs/demo/anh-sprint5/`.

## 1. Mốc trước khi sửa
| Hạng mục | Kết quả |
|---|---|
| JUnit trên bản 0.4.0 (tag v0.4-sprint4-nhap) trước khi đổi mã | 78/78 đạt |
| Tái hiện lỗi trên bản 0.4.0 chạy thật (MySQL nạp 7 script, không đặt khóa JWT) bằng chính các ca LG của Postman S5 | 28 kiểm tra **không đạt** ở đúng 9 mã lỗi LG-01, 10, 12, 16, 18, 19, 20, 21, 25 (`14-tai-hien-v04-tom-tat.txt`) |
| Tái hiện LG-22 trên 0.4.0 | Lập dự thảo kỳ 01/2027 sau khi tạo hộ chồng lấn: 3 căn có 2 bảng kê cùng kỳ; bản 0.5.0 cùng thao tác: không căn nào trùng (`15-tai-hien-LG22-v04.txt`) |

Ví dụ tái hiện LG-01 trên 0.4.0: token tự ký bằng khóa mặc định công khai trong repo được trả **200** ở `/api/v1/tai-khoan` (danh sách tài khoản, chỉ Quản trị); bản 0.5.0 trả 401.

## 2. Kết quả bản 0.5.0 (CSDL nạp lại bằng `nap-csdl.sh`, 11 script)
| Bộ kiểm thử | Phạm vi | Kết quả | File |
|---|---|---|---|
| JUnit (H2) | 78 ca cũ (4 ca được chỉnh: US009, US012, US016 theo quy tắc mới; US011 theo định dạng ngày dd/MM/yyyy) + 22 ca Sprint 5 | **100/100** đạt | `12-junit-tom-tat.txt`, `junit/` |
| Giao diện S3 → Postman S3 → S2 → S1 → giao diện S2 → S1 → Postman S4 → giao diện S4 | hồi quy Sprint 1–4 | **24/24, 91/91, 109/109, 87/87, 30/30, 34/34, 92/92, 20/20** | `01`…`08` |
| Postman `BlueMoon_Sprint5` | 10 mã lỗi, thông báo không trùng, MH-10, Trang chủ đối chiếu MH-09, phân quyền admin/bqt01/xem01/phi01/thu01, nhật ký kiểm toán (không lộ JWT/mật khẩu/SĐT, không sửa/xóa được) | 78 request, **138/138** | `09-postman-s5.txt` |
| Giao diện `luong-giao-dien-sprint5.js` | Trang chủ, chuông, đợt có mục tiêu, LG-19/20 trên form, tạm vắng 1 ngày, MH-10 (thẻ, biểu đồ, chi tiết hộ, trạng thái rỗng, so sánh đợt, lọc tòa/tầng, in), nhật ký, 403; **không có lỗi console/JS**; 20 trang không hiện emoji hay mã yêu cầu nội bộ, không tràn ngang ở 390 px | **34/34** | `10-ui-s5.txt` |

## 3. Đối chiếu tiêu chí kiểm thử cuối của Sprint 5
| Tiêu chí | Bằng chứng | Kết quả |
|---|---|---|
| JUnit | 100/100 | Đạt |
| Postman S1–4 | 87/109/91/92 | Đạt |
| Postman S5 | 138/138 | Đạt |
| Quyền admin, BQT, kế toán, cư dân | Postman S5 + UI S5 (thu01 = kế toán). Cư dân chưa có tài khoản ở v1.0 | Đạt phần có vai trò; cư dân: GV-09 |
| Không lỗi console mới | UI S5 bắt `console.error` và lỗi JS trên mọi trang đi qua | Đạt |
| Không phá thu tiền | Postman S3/S5 thu phí, gửi lặp | Đạt |
| Không thông báo phí trùng | Postman S5 (khóa chống trùng, xem 2 lần), JUnit | Đạt |
| Không tạo được hộ chồng lấn | LG-10 Postman/JUnit | Đạt |
| Tìm `%`, `_` đúng | LG-16/25 | Đạt |
| Thiếu tham số trả 400 | LG-18 | Đạt |
| Ngày đúng định dạng | LG-12: JUnit 2 ca; sau hồi quy, 0 dòng nhật ký trong CSDL còn ngày dạng yyyy-MM-dd | Đạt |
| Giao diện mới | UI S5 (2 điểm kiểm trên 20 trang), ảnh trước/sau `200-…`, `201-…` | Đạt |
| Đợt trùng bị chặn | LG-20 API + form | Đạt |
| Tạm vắng 1 ngày | LG-21 API + form | Đạt |
| MH-10 lọc/biểu đồ/mục tiêu/chi tiết | Postman + UI S5 | Đạt |
| Trang chủ đúng số liệu tài chính | đối chiếu MH-09 (đã thu, còn thiếu) và hợp các hộ quá hạn mọi kỳ | Đạt |
| Audit đúng người và thời điểm | Postman + UI S5, JUnit | Đạt |

## 4. Lỗi phát hiện và sửa trong lúc kiểm thử Sprint 5
- Trang chủ: số hộ quá hạn tính mọi kỳ nhưng nhãn ghi như của kỳ hiện tại → đổi nhãn "(mọi kỳ)" và ghi chú; kiểm thử đối chiếu lại theo D35.
- MH-10: danh sách tầng không đi theo tòa đã chọn → lọc theo tòa; hộp thoại chi tiết hộ bị cắt cột "Biên nhận" → nới rộng.

- LG-12 lúc đầu chỉ sửa ở hộ, căn hộ, đợt và tạm vắng. Rà lại ngày 23/12 thấy còn ngày dạng yyyy-MM-dd ở thông báo và nhật ký của biểu phí, biến động, nhân khẩu, kỳ thu, ghi nhận đóng góp và ghi chú thống kê → chuyển hết sang `DinhDang`, thêm ca `lg12_ngayTrongThongBaoKhac`.
- Màn hình 390 px: 7 trang có bảng bị tràn ngang → cho vùng bảng cuộn riêng.

Phần cửa sổ desktop không còn thuộc Sprint 5; thư mục `desktop/` giữ nguyên bản Sprint 4 và không chạy lại tự kiểm tra ở Sprint 5.

## 5. Thứ tự chạy lại
`./database/nap-csdl.sh` → chạy app → giao diện S3 → Postman S3 → S2 → S1 → giao diện S2 → S1 → Postman S4 → giao diện S4 → Postman S5 → giao diện S5.

## 6. Chạy lại ngày 25/12/2026
Trước khi sửa, JUnit của `main` (8ea6c92) chạy trên Windows, JDK 17: **100/100** đạt. Chạy thử tay phát hiện 4 lỗi:

| Lỗi | Cách sửa | Kiểm tra lại |
|---|---|---|
| Nút "In biên nhận" ở MH-10 mở phiếu trống (link dùng `soPhieu`, trang đọc `so`) | Sửa link thành `phieu-thu.html?so=` | Bấm từ MH-10 mở đúng phiếu |
| Bảng Tạm trú/tạm vắng ghi "Đến (không gồm)", trái với LG-21 | Đổi nhãn thành "Đến hết ngày" | Xem trên trang |
| 5 yêu cầu cùng mã thao tác gửi đồng thời: 1 yêu cầu ghi được, 4 yêu cầu báo 409 | Giao dịch thu phí và đóng góp dùng READ_COMMITTED | 8 yêu cầu đồng thời × 6 lượt: mỗi lượt đúng 1 phiếu (201), 7 yêu cầu nhận lại phiếu đó (200) |
| Không giới hạn số lần đăng nhập sai | Sai 5 lần liên tiếp → 429 trong 5 phút | S5GioiHanDangNhapTest (2 ca) và thử trên giao diện |

Sau khi sửa (Linux, MySQL 8 nạp lại 11 script): JUnit **102/102**; giao diện S3, S2, S1, S4, S5 **24, 30, 34, 20, 34** đều đạt;
Postman S3, S2, S1, S4, S5 **91, 109, 87, 92, 138** đều đạt.
