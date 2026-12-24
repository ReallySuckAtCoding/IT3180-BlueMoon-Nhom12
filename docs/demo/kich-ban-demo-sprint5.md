# Kịch bản demo Sprint 5 (≈ 15 phút)

Chuẩn bị: `./database/nap-csdl.sh root`, đặt `BLUEMOON_JWT_SECRET`, chạy `mvn spring-boot:run`, mở http://localhost:8080.
Mật khẩu demo chung `BlueMoon@2026` (dữ liệu thử). Ảnh tham chiếu: `docs/demo/anh-sprint5/`.

| # | Người trình bày (đề xuất) | Thao tác | Điều cần thấy |
|---|---|---|---|
| 1 | Hoàng Tùng Lâm | Mở trang đăng nhập, đi qua Hộ dân và Kỳ thu | Giao diện mới: màu trầm, bảng gọn, menu trái có vạch đánh dấu trang đang mở; so với ảnh `200-…`, `201-…` |
| 2 | Hoàng Phúc Bảo | Đăng nhập admin → Trang chủ | Thẻ Đã thu, Còn thiếu (kỳ 11/2026), Hộ quá hạn (mọi kỳ), Đợt đang mở; chuông có số chưa đọc |
| 3 | Hoàng Phúc Bảo | Bấm chuông → trang Thông báo | Thông báo quá hạn từng hộ (không trùng), đánh dấu đã đọc, số trên chuông giảm |
| 4 | Đoàn Trung Nghĩa | Đăng nhập phi01 → Đợt đóng góp → tạo đợt có mục tiêu 5.000.000 đ | Tạo được, hiện mục tiêu; tạo lại cùng tên (chữ hoa) → báo trùng (LG-20); ngày kết thúc năm 2000 → báo lỗi (LG-19) |
| 5 | Đoàn Trung Nghĩa | bqt01 → Tạm trú/tạm vắng → ghi tạm vắng từ = đến | Ghi được 1 ngày (LG-21); lọc hiệu lực đúng ngày đó thấy bản ghi |
| 6 | Hoàng Việt Anh | bqt01 → Hộ dân: ngừng một hộ từ ngày tương lai, tạo hộ mới cùng căn bắt đầu trước ngày đó | Báo "chồng thời gian", ngày dạng dd/MM/yyyy (LG-10, LG-12) |
| 7 | Lường Nguyễn Anh Minh | Nhân khẩu: tìm `%` và `_`; Tra cứu khoản thu: tìm `%` | Không trả toàn bộ danh sách (LG-16, LG-25) |
| 8 | Nguyễn Gia Bảo | thu01 → Ghi nhận đóng góp cho đợt vừa tạo → Thống kê đóng góp | Thẻ mục tiêu, thực nhận, % hoàn thành; biểu đồ theo ngày có vạch mục tiêu; hộ chưa đóng góp ghi "Không phải nợ" |
| 9 | Nguyễn Gia Bảo | Bấm hộ vừa đóng → In biên nhận; lọc tòa/tầng, khoảng ngày không có giao dịch; bỏ chọn đợt | Hộp thoại giao dịch, mở phiếu thu; trạng thái rỗng thân thiện; biểu đồ so sánh các đợt |
| 10 | Hoàng Việt Anh | admin → Nhật ký kiểm toán, lọc "Ghi nhận đóng góp" và kết quả "Bị từ chối" | Thấy thu01 + số phiếu + thời điểm; lần bị từ chối; không có nút sửa/xóa, không có mật khẩu/JWT |
| 11 | Hoàng Việt Anh | (Tùy chọn) nêu LG-01 | Không còn khóa JWT mặc định; app từ chối khởi động với khóa cũ |

