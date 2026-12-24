# Thiết kế CSDL Sprint 5

Nạp toàn bộ từ đầu: `database/nap-csdl.sh [user]` (Linux/macOS) hoặc `database\nap-csdl.bat [user]` (Windows) – xóa `bluemoon_db` cũ rồi chạy 11 script theo thứ tự.
Mật khẩu MySQL nhập khi chạy (hoặc biến `MYSQL_PWD`), không lưu trong file. Nâng cấp CSDL Sprint 4 đang có: chạy 4 script `schema_sprint5_0*.sql` theo số thứ tự.

| Script | Phần | Thay đổi |
|---|---|---|
| `schema_sprint5_01_kiem_toan.sql` | 01 (Hoàng Việt Anh) | Bảng `nhat_ky_kiem_toan` (thời điểm, người thực hiện, tên đăng nhập, vai trò, loại thao tác, đối tượng, mã đối tượng, kết quả THANH_CONG/THAT_BAI/TU_CHOI, mã lỗi, mô tả, IP); 2 chỉ mục; trigger `trg_nkkt_khong_sua`, `trg_nkkt_khong_xoa` chặn UPDATE/DELETE. |
| `schema_sprint5_02_dot_tam_vang.sql` | 02 (Đoàn Trung Nghĩa) | `dot_dong_gop.muc_tieu DECIMAL(14,0) NULL` + CHECK > 0. Tạm trú/tạm vắng: bỏ CHECK cũ, **trừ 1 ngày** ở `den_ngay` dữ liệu cũ (giữ nguyên ý nghĩa khi đổi sang khoảng đóng), CHECK mới `den_ngay >= tu_ngay`. |
| `schema_sprint5_03_ky_thu.sql` | 03 (Lường Nguyễn Anh Minh) | `bang_ke_thu.can_ho_id` (điền từ hộ), câu SELECT liệt kê căn bị trùng kỳ (phải rỗng trước khi chạy tiếp), NOT NULL, FK sang `can_ho`, UNIQUE `uq_bang_ke_thu_can_ky (can_ho_id, ky)`. |
| `schema_sprint5_04_thong_bao.sql` | 04 (Hoàng Phúc Bảo) | Bảng `thong_bao_ung_dung` (loại, tiêu đề, nội dung, liên kết, đối tượng, `khoa_chong_trung` UNIQUE, quyền nhận) và `thong_bao_da_doc` (UNIQUE thông báo + người dùng). |

Ghi chú:
- Nhật ký kiểm toán chỉ thêm mới ở cả hai tầng: entity `@Immutable`, repository không có `delete`, trigger MySQL. Kiểm thử JUnit dọn bảng bằng H2 (không có trigger).
- `khoa_chong_trung` dạng `QUA_HAN:<id bảng kê>` hoặc `DOT_MOI:<id đợt>` bảo đảm mỗi sự kiện chỉ có 1 thông báo dù quét nhiều lần hoặc chạy nhiều tiến trình.
