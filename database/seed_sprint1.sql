-- =====================================================================
-- BlueMoon Nhóm 12 - Dữ liệu demo Sprint 1 (chạy sau schema_sprint1.sql)
-- Tất cả tài khoản demo dùng mật khẩu DEMO: BlueMoon@2026 (chỉ để chạy thử,
-- không dùng cho môi trường thật; đổi ngay sau khi cài).
-- Tên người, số điện thoại là dữ liệu giả lập.
-- =====================================================================
SET NAMES utf8mb4;
SET time_zone = '+07:00';
USE bluemoon_db;

INSERT INTO vai_tro (ma, ten, mo_ta) VALUES
 ('QUAN_TRI', 'Quản trị', 'Duyệt tài khoản, khóa, gán vai trò/quyền; có toàn bộ quyền nghiệp vụ'),
 ('THANH_VIEN_BQT', 'Thành viên BQT', 'Thao tác theo quyền nghiệp vụ được quản trị giao');

INSERT INTO quyen (ma, ten, mo_ta) VALUES
 ('HO_DAN_XEM', 'Xem hộ và căn hộ', 'Tra cứu danh sách, chi tiết hộ dân và căn hộ'),
 ('HO_DAN_SUA', 'Tạo/sửa hộ và căn hộ', 'Thêm, sửa, cập nhật diện tích, ngừng hiệu lực hộ và căn hộ');

INSERT INTO nguoi_dung (id, ten_dang_nhap, mat_khau, ho_ten, so_dien_thoai, email, vai_tro, trang_thai, nguoi_duyet_id, thoi_diem_duyet, ly_do_tu_choi) VALUES
 (1, 'admin', '$2a$10$Sfeki9sM0jlenLOurVTEje8eymsb14Kf0YdCd3cM2lg1r9a/eNTvG', 'Quản trị Demo', '0901000001', 'admin@bluemoon.test', 'QUAN_TRI', 'HOAT_DONG', NULL, NULL, NULL),
 (2, 'bqt01', '$2a$10$FB.Jgeh3J8fTyy2rqIxw7uLYbEUHJu6Tgr8R8RWC/YzFcKq7m4kO.', 'Thành viên BQT Demo', '0901000002', 'bqt01@bluemoon.test', 'THANH_VIEN_BQT', 'HOAT_DONG', '1', '2026-12-01 09:00:00', NULL),
 (3, 'xem01', '$2a$10$W.c2h9Lcg.y8ES.XFLehc.0GgnOyKUQi85XVE38Rcf0e.Gjy98HRm', 'Tài khoản Chỉ xem Demo', '0901000003', NULL, 'THANH_VIEN_BQT', 'HOAT_DONG', '1', '2026-12-01 09:05:00', NULL),
 (4, 'cho01', '$2a$10$HTWChpXP0qPR7ZKHfdzXhuooAxHu6Ut6Zb90FCbG5ApMFOzVhh81S', 'Người đăng ký Chờ duyệt', '0901000004', NULL, NULL, 'CHO_DUYET', NULL, NULL, NULL),
 (5, 'tuchoi01', '$2a$10$ctprDCLCO0sgbLI2Iwd6X.bZOjUB1r2aD3QRGQ4u4YglBBH4N6fUG', 'Người đăng ký Bị từ chối', NULL, NULL, NULL, 'TU_CHOI', '1', '2026-12-02 10:00:00', 'Không thuộc Ban quản trị'),
 (6, 'khoa01', '$2a$10$wYQAy4try25mDDi9FnMbD.OAQqE/yoQM5sforHv6r7fLuG9EqS6SW', 'Tài khoản Bị khóa', NULL, NULL, 'THANH_VIEN_BQT', 'KHOA', '1', '2026-12-01 09:10:00', NULL);

INSERT INTO nguoi_dung_quyen (nguoi_dung_id, ma_quyen) VALUES
 (2, 'HO_DAN_XEM'),
 (2, 'HO_DAN_SUA'),
 (3, 'HO_DAN_XEM'),
 (6, 'HO_DAN_XEM');

INSERT INTO can_ho (id, ma_can_ho, toa_nha, tang) VALUES
 (1, 'A-101', 'Tòa A', 1),
 (2, 'A-102', 'Tòa A', 1),
 (3, 'A-103', 'Tòa A', 1),
 (4, 'A-104', 'Tòa A', 1),
 (5, 'A-201', 'Tòa A', 2),
 (6, 'A-202', 'Tòa A', 2),
 (7, 'A-203', 'Tòa A', 2),
 (8, 'A-204', 'Tòa A', 2),
 (9, 'A-301', 'Tòa A', 3),
 (10, 'A-302', 'Tòa A', 3),
 (11, 'A-303', 'Tòa A', 3),
 (12, 'A-304', 'Tòa A', 3),
 (13, 'B-101', 'Tòa B', 1),
 (14, 'B-102', 'Tòa B', 1),
 (15, 'B-103', 'Tòa B', 1),
 (16, 'B-104', 'Tòa B', 1),
 (17, 'B-201', 'Tòa B', 2),
 (18, 'B-202', 'Tòa B', 2),
 (19, 'B-203', 'Tòa B', 2),
 (20, 'B-204', 'Tòa B', 2),
 (21, 'B-301', 'Tòa B', 3),
 (22, 'B-302', 'Tòa B', 3),
 (23, 'B-303', 'Tòa B', 3),
 (24, 'B-304', 'Tòa B', 3);

-- Diện tích ban đầu hiệu lực từ 01/01/2026; căn A-101 có thêm một phiên bản mới từ 01/12/2026 (ví dụ AC-006C)
INSERT INTO dien_tich_can_ho (can_ho_id, dien_tich, tu_ngay, den_ngay, nguoi_ghi_id) VALUES
 (1, 65.50, '2026-01-01', '2026-12-01', 1),
 (1, 66.20, '2026-12-01', NULL, 1),
 (2, 58.00, '2026-01-01', NULL, 1),
 (3, 72.50, '2026-01-01', NULL, 1),
 (4, 85.00, '2026-01-01', NULL, 1),
 (5, 66.00, '2026-01-01', NULL, 1),
 (6, 58.50, '2026-01-01', NULL, 1),
 (7, 73.00, '2026-01-01', NULL, 1),
 (8, 85.50, '2026-01-01', NULL, 1),
 (9, 66.50, '2026-01-01', NULL, 1),
 (10, 59.00, '2026-01-01', NULL, 1),
 (11, 73.50, '2026-01-01', NULL, 1),
 (12, 86.00, '2026-01-01', NULL, 1),
 (13, 65.50, '2026-01-01', NULL, 1),
 (14, 58.00, '2026-01-01', NULL, 1),
 (15, 72.50, '2026-01-01', NULL, 1),
 (16, 85.00, '2026-01-01', NULL, 1),
 (17, 66.00, '2026-01-01', NULL, 1),
 (18, 58.50, '2026-01-01', NULL, 1),
 (19, 73.00, '2026-01-01', NULL, 1),
 (20, 85.50, '2026-01-01', NULL, 1),
 (21, 66.50, '2026-01-01', NULL, 1),
 (22, 59.00, '2026-01-01', NULL, 1),
 (23, 73.50, '2026-01-01', NULL, 1),
 (24, 86.00, '2026-01-01', NULL, 1);

-- 20 hộ đang hiệu lực, 4 căn (B-301…B-304) còn trống để demo tạo hộ mới
INSERT INTO ho_dan (ma_ho, ten_chu_ho, so_dien_thoai, can_ho_id, ngay_bat_dau) VALUES
 ('HD001', 'Nguyễn Văn An', '0912000001', 1, '2026-01-01'),
 ('HD002', 'Trần Thị Bình', '0912000002', 2, '2026-01-01'),
 ('HD003', 'Lê Văn Cường', '0912000003', 3, '2026-01-01'),
 ('HD004', 'Phạm Thị Dung', '0912000004', 4, '2026-01-01'),
 ('HD005', 'Hoàng Văn Em', '0912000005', 5, '2026-01-01'),
 ('HD006', 'Vũ Thị Giang', '0912000006', 6, '2026-01-01'),
 ('HD007', 'Đặng Văn Hải', '0912000007', 7, '2026-01-01'),
 ('HD008', 'Bùi Thị Hoa', '0912000008', 8, '2026-01-01'),
 ('HD009', 'Đỗ Văn Khánh', '0912000009', 9, '2026-01-01'),
 ('HD010', 'Ngô Thị Lan', '0912000010', 10, '2026-01-01'),
 ('HD011', 'Dương Văn Long', '0912000011', 11, '2026-01-01'),
 ('HD012', 'Lý Thị Mai', '0912000012', 12, '2026-01-01'),
 ('HD013', 'Phan Văn Nam', '0912000013', 13, '2026-01-01'),
 ('HD014', 'Trịnh Thị Oanh', '0912000014', 14, '2026-01-01'),
 ('HD015', 'Đinh Văn Phúc', '0912000015', 15, '2026-01-01'),
 ('HD016', 'Mai Thị Quỳnh', '0912000016', 16, '2026-01-01'),
 ('HD017', 'Tạ Văn Sơn', '0912000017', 17, '2026-01-01'),
 ('HD018', 'Hồ Thị Thu', '0912000018', 18, '2026-01-01'),
 ('HD019', 'Chu Văn Tuấn', '0912000019', 19, '2026-01-01'),
 ('HD020', 'Lương Thị Vân', '0912000020', 20, '2026-01-01');

INSERT INTO nhat_ky_hoat_dong (nguoi_thuc_hien_id, hanh_dong, doi_tuong, doi_tuong_id, noi_dung) VALUES
 (1, 'KHOI_TAO', 'HE_THONG', NULL, 'Nạp dữ liệu demo Sprint 1');
