# Biên bản kiểm thử Sprint 3 (S3-11, S3-14, S3-17, S3-20, S3-22 – kết quả chạy tự động)

> Người phụ trách tổng hợp theo bảng: Lường Nguyễn Anh Minh (S3-22). Chạy toàn bộ trên máy Linux ngày 12/12/2026 (giờ Việt Nam): JDK 21 chạy mã đích Java 17, MySQL 8.0.46, Chrome + playwright-core, newman 6. Nhóm cần chạy lại trên máy mình trước khi ký. Chưa thành viên nào xác nhận.

| Bộ kiểm thử | Lệnh | Kết quả | Tệp |
|---|---|---|---|
| JUnit (H2) Sprint 1 + 2 + 3 | `mvn -B test` | 59 ca, 0 lỗi, 0 thất bại (42 ca cũ + 17 ca Sprint 3). Lần chạy đầu 2 lỗi do mã kiểm thử đọc quan hệ lazy ngoài giao dịch; đã sửa ca kiểm thử, chạy lại đạt | `kiem-thu/junit-sprint3/` |
| Nạp CSDL | 6 script trên MySQL trống | Không lỗi (lần đầu `schema_sprint3.sql` lỗi 3823 CHECK trên cột FK CASCADE; đã đổi 2 FK phiếu thu sang ON UPDATE RESTRICT) | `kiem-thu/nap-csdl-6-script.txt` |
| Luồng giao diện Sprint 3 | `node luong-giao-dien-sprint3.js docs/demo/anh` | 24/24 điểm kiểm đạt, ảnh 60–74 | `kiem-thu/ket-qua-luong-giao-dien-sprint3.txt` |
| Postman Sprint 3 | newman `BlueMoon_Sprint3` | 47 request, 91/91 kiểm tra đạt | `kiem-thu/newman-ket-qua-sprint3.txt` |
| Hồi quy Postman Sprint 2 | newman `BlueMoon_Sprint2` | 62 request, 109/109 đạt | `kiem-thu/newman-hoi-quy-sprint2-tren-sprint3.txt` |
| Hồi quy Postman Sprint 1 | newman `BlueMoon_Sprint1` | 49 request, 87/87 đạt | `kiem-thu/newman-hoi-quy-sprint1-tren-sprint3.txt` |
| Hồi quy giao diện Sprint 2 | `node luong-giao-dien-sprint2.js` | 30/30 dòng "Đạt" | `kiem-thu/ket-qua-hoi-quy-giao-dien-sprint2.txt` |
| Hồi quy giao diện Sprint 1 | `node luong-giao-dien.js` | 34/34 dòng "Đạt" | `kiem-thu/ket-qua-hoi-quy-giao-dien-sprint1.txt` |

Thứ tự chạy chính thức (một CSDL sạch): nạp 6 script → giao diện S3 → Postman S3 → S2 → S1 → giao diện S2 → S1. Giao diện S3 phải chạy trước Postman S1 vì Postman S1 tạo hộ mới có hiệu lực ngày 1 của kỳ 12/2026 (đã thấy ở lần chạy thử: 5 điểm kiểm lệch số hộ; đã sửa ca kiểm thử để tìm theo HD001 và đọc số dự thảo trên màn hình, rồi chạy lại toàn bộ trên CSDL sạch).

## Ca theo tiêu chí chấp nhận
| AC | JUnit | Postman | Giao diện |
|---|---|---|---|
| AC-013A (80 m², 5.000/7.000 → 960.000) | US013 ac013a | HD001 kỳ 01/2027 dùng giá 5.500 → 827.500 | chi tiết công thức HD001 |
| AC-013B (hộ thiếu dữ liệu bị chặn riêng) | ac013b | HD030 vào hoLoi | tab Hộ lỗi dữ liệu |
| AC-013C (chạy lại không trùng) | ac013c | lập lại 2 lần, cùng id | – |
| AC-013D (80,25 × 5.001 → 401.330) | ac013d | – | – |
| AC-014A/B/C (phát hành, thiếu hạn nộp, in lại giữ mã) | US014 (3) | có | thiếu hạn nộp, phát hành 20, in thông báo |
| AC-015A/B/C (thu đủ, sai số tiền, gửi lặp) | US015 (3) | có | sai số tiền, thu đúng, phiếu thu |
| AC-015D (hai yêu cầu đồng thời) | ac015d: 2 luồng → [201, 409], 1 giao dịch | – | – |
| AC-015E (lỗi giữa chừng → không ghi gì) | US015KhoiPhucGiaoDichTest | – | – |
| AC-016A/B/C/D | US016 (4) | có | chưa ghi nhận, số 0, ghi nhận, phiếu, đợt đã kết thúc |
| Quyền THU_TIEN (mapping đề xuất) | US005PhanQuyenSprint3Test | 403 cho phi01/thu01/xem01/bqt01 đúng chỗ | phi01 mở thu-phi.html → 403 |

## Chưa kiểm thử
Hiệu năng; đồng thời trên MySQL thật (ca AC-015D chạy trên H2); trình duyệt khác Chrome; in giấy thật (chỉ kiểm CSS in, chưa in ra máy in); màn hình di động.
