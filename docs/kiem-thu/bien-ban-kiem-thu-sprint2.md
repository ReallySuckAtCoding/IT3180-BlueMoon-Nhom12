# Biên bản kiểm thử Sprint 2 (S2-06, S2-10, S2-14, S2-18, S2-22, S2-24 – kết quả máy, DỰ THẢO)

> Người phụ trách tổng hợp theo bảng: Đoàn Trung Nghĩa (S2-24); phối hợp: Hoàng Phúc Bảo. Trợ lý AI chạy toàn bộ trong container ngày 11/12/2026 (JDK 21 chạy mã đích Java 17, MySQL 8.0, Chrome). Nhóm cần chạy lại trên máy mình trước khi ký.

| Bộ kiểm thử | Lệnh | Kết quả | Tệp |
|---|---|---|---|
| JUnit (H2) Sprint 1 + 2 | `mvn test` | 42 ca, 0 lỗi, 0 thất bại (24 ca Sprint 1 + 18 ca Sprint 2) | `kiem-thu/junit-sprint2/` |
| Postman Sprint 2 | newman `BlueMoon_Sprint2` | 62 request, 109/109 kiểm tra đạt | `kiem-thu/newman-ket-qua-sprint2.txt` |
| Hồi quy Postman Sprint 1 trên bản 0.2.0 | newman `BlueMoon_Sprint1` | 49 request, 87/87 kiểm tra đạt | `kiem-thu/newman-hoi-quy-sprint1-tren-sprint2.txt` |
| Luồng giao diện Sprint 2 | `node luong-giao-dien-sprint2.js` | 15/15 điểm kiểm đạt | `kiem-thu/ket-qua-luong-giao-dien-sprint2.txt` |
| Hồi quy luồng giao diện Sprint 1 | `node luong-giao-dien.js` | 17/17 điểm kiểm đạt | như trên |
| Nạp CSDL | 4 script trên MySQL trống | Không lỗi; 38 nhân khẩu, 3 biểu phí, 2 đợt | – |

## Ca theo tiêu chí chấp nhận
| AC | JUnit | Postman | Giao diện |
|---|---|---|---|
| AC-007A/B/C (thêm, ràng buộc, nhật ký trước → sau) | US007NhanKhauTest (3) | có | thêm, lỗi bắt buộc, trùng định danh |
| AC-008A/B/C (ghi biến động, hộ tại D và D-1, giao dịch nguyên tử) | US008BienDongTest (3), US008GiaoDichTest (1) | có | xem hộ tại 2 ngày, sổ biến động |
| AC-009A/B/C (đăng ký, ngày sai, không xóa) | US009TamTruTamVangTest (3) | có | danh sách |
| AC-011A/B/C (phiên bản, đơn giá, giữ giá kỳ cũ) | US011BieuPhiTest (3) | có | xem trước HALF_UP, đơn giá 0 |
| AC-012A/B/C (tạo, ngày, chặn xóa khi có giao dịch) | US012DotDongGopTest (3) | có | lỗi ngày, tạo, không có nút Xóa |
| Phân quyền Sprint 2 | US005PhanQuyenSprint2Test (2) | 403 cho xem01/phi01/bqt01 | xem01 không thấy nút ghi |

## Lỗi phát hiện và đã sửa trong lúc kiểm thử
1. Nhật ký cùng giây bị xếp sai thứ tự (Postman AC-007C trượt 1 kiểm tra) → sắp xếp thêm theo id giảm dần (`NhatKyHoatDongRepository`). Chạy lại: đạt.
2. Màn "Xem hộ tại ngày D" tràn ngang ở màn 1440px → lưới `.luoi-2` dùng `minmax(0, 1fr)`. Chạy lại cả 2 luồng giao diện: đạt.

## Chưa kiểm thử
Hiệu năng, nhiều người ghi đồng thời thật (chỉ có khóa bi quan, chưa có ca chạy song song), trình duyệt khác Chrome, màn hình di động.
