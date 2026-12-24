# Rủi ro còn lại và câu hỏi cho giảng viên (Sprint 4, 12/12/2026)

> Không có câu trả lời nào của giảng viên được ghi nhận tới ngày này. Mọi mục để trạng thái **Needs Lecturer Confirmation**
> hoặc **Proposed**. Người gửi câu hỏi đề xuất: Hoàng Việt Anh (đã phụ trách NP3-03 ở Sprint 3).

## Câu hỏi cho giảng viên
| Mã | Câu hỏi | Vì sao cần hỏi | Phương án nhóm đang dùng | Trạng thái |
|---|---|---|---|---|
| GV-01 | Bản đóng gói Java (JavaFX) hiển thị giao diện HTML qua WebView, backend Spring Boot chạy cục bộ, MySQL: có được coi là "ứng dụng desktop Java + MySQL" theo đề bài không? | Đề bài ghi desktop; Backlog QD-01 chọn Web và ghi "không coi là GV duyệt" | Giữ web + thêm vỏ desktop (D24) | Needs Lecturer Confirmation |
| GV-02 | Nếu không chấp nhận WebView, nhóm có phải viết lại giao diện bằng JavaFX/Swing thuần không, và hạn chót? | Ảnh hưởng toàn bộ phạm vi còn lại | Chưa làm | Needs Lecturer Confirmation |
| GV-03 | Báo cáo có bắt buộc mẫu hành chính riêng hoặc PDF không, hay XLSX ghi rõ bộ lọc và thời điểm chốt là đủ? | QD-13 chỉ cam kết XLSX | Chỉ XLSX (D25) | Needs Lecturer Confirmation |
| GV-04 | Thu phí bắt buộc chỉ thu đủ một lần (không thu một phần) có phù hợp đề bài không? | Tài liệu API của nhóm có PARTIAL, bài mẫu Nhóm 13 cho thu nhiều lần | Thu đủ một lần (D17, QD-10) | Needs Lecturer Confirmation |
| GV-05 | Có quy định số Sprint, Definition of Done, mẫu bảng phân công/biên bản bắt buộc không? | Thư mục GV "Nhóm 12" trên Drive chỉ có thư mục con rỗng | Theo mẫu sheet Sprint 0 của nhóm | Needs Lecturer Confirmation |
| GV-06 | Nhóm không tổ chức Planning Poker, Sprint Review, Retrospective dạng họp; thay bằng Decision Log và After-action Notes có bằng chứng. Cách này có được chấp nhận khi chấm quy trình Scrum không? | Theo yêu cầu của nhóm; tránh hồ sơ họp không có thật | Skipped – không tổ chức họp theo yêu cầu | Needs Lecturer Confirmation |
| GV-08 | Hệ thống có bắt buộc chức năng hủy/hoàn tác khoản thu (kèm lý do, người duyệt) không? Hiện phiếu thu không sửa/xóa (QD-10). | Yêu cầu Sprint 5 có "ai hủy/hoàn tác khoản thu" trong nhật ký | Chưa có chức năng; nhật ký sẵn sàng (D34) | Needs Lecturer Confirmation |
| GV-09 | Có cần vai trò "kế toán" riêng và tài khoản cho cư dân không? | Kiểm thử Sprint 5 yêu cầu quyền admin, BQT, kế toán, cư dân | Kế toán ≈ thu01; cư dân chưa có tài khoản (D37) | Needs Lecturer Confirmation |
| GV-10 | Thông báo trong ứng dụng (chưa email/SMS) có đủ cho yêu cầu nhắc phí quá hạn không? | Yêu cầu Sprint 5 | Thông báo trong ứng dụng (D32) | Needs Lecturer Confirmation |

## Rủi ro
| Mã | Rủi ro | Mức | Ảnh hưởng | Cách giảm | Người theo dõi | Trạng thái |
|---|---|---|---|---|---|---|
| R-01 | GV không chấp nhận vỏ WebView là desktop | Cao | Phải viết lại giao diện | Hỏi GV-01 sớm; backend và nghiệp vụ không đổi nên phần lớn mã dùng lại được | Hoàng Việt Anh | Mở |
| R-02 | Bản Windows (.exe/.msi) chưa được chạy thử lần nào | Cao | Demo trên máy Windows có thể lỗi (JavaFX bản -win, đường dẫn, WiX) | S4-DT-05: Lâm chạy `dong-goi-windows.bat app-image` trên máy Windows, ghi kết quả | Hoàng Tùng Lâm | Mở |
| R-04 | Quyết định D1–D25 chưa ai xác nhận | Trung bình | Phải sửa mã nếu nhóm/GV chọn khác | Ghi ý kiến không cần họp vào tab Rủi ro và quyết định | Lường Nguyễn Anh Minh | Mở |
| R-05 | Tài liệu API gốc (Nghĩa) và PDF GUI gốc (Gia Bảo) trên Drive chưa sửa | Trung bình | Tài liệu lệch mã | Dùng api-sprint4.md và PDF GUI cập nhật làm đầu vào | Đoàn Trung Nghĩa, Nguyễn Gia Bảo | Mở |
| R-06 | Kiểm thử mới chạy trên một máy Linux (Xvfb) | Trung bình | Khác môi trường máy nhóm | Mỗi người chạy lại `mvn test` và newman trên máy mình | Lường Nguyễn Anh Minh | Mở |
| R-07 | Múi giờ máy chạy khác Asia/Ho_Chi_Minh làm lệch quá hạn | Thấp | Sai số ngày quá hạn | Script chạy và vỏ desktop đặt `-Duser.timezone=Asia/Ho_Chi_Minh` | Hoàng Phúc Bảo | Đã giảm |
| R-08 | Người dùng cuối không có MySQL | Trung bình | App desktop báo lỗi cấu hình | Hướng dẫn cài MySQL + nạp 7 script trong README; thông báo lỗi rõ ràng | Hoàng Tùng Lâm | Mở |
| R-09 | AC-010D mới làm một phần (chưa mở được trang thành viên/lịch sử từ báo cáo) | Thấp | Thiếu một ý AC | Thêm liên kết sang ho-dan/nhan-khau ở Sprint sau | Đoàn Trung Nghĩa | Mở |
| R-10 | Chưa có buổi demo thật Sprint 3, 4 | Trung bình | Chưa ai luyện demo | Dùng kịch bản demo Sprint 4, mỗi người tự chạy | Nguyễn Gia Bảo | Mở |
| R-11 | Khóa JWT không đặt sẵn → mỗi lần khởi động lại backend mọi người phải đăng nhập lại | Thấp | Phiền khi demo | Đặt `BLUEMOON_JWT_SECRET` ≥ 32 ký tự (bản desktop tự lưu khóa) | Hoàng Việt Anh | Mở |
| R-12 | Migration Sprint 5 trừ 1 ngày ở `den_ngay` tạm trú/tạm vắng và thêm UNIQUE (căn, kỳ) | Trung bình | CSDL có dữ liệu trùng thì script dừng | Chạy câu SELECT kiểm tra trong `schema_sprint5_03_ky_thu.sql` trước, sửa dữ liệu trùng rồi chạy tiếp | Lường Nguyễn Anh Minh | Mở |
