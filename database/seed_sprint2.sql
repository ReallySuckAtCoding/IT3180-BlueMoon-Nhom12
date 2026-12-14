-- =====================================================================
-- BlueMoon Nhóm 12 - Dữ liệu demo Sprint 2 (chạy sau schema_sprint2.sql)
-- Tên người, CCCD, đơn giá, đợt đóng góp là dữ liệu GIẢ LẬP để demo; đơn giá vận hành thật cần BQT xác nhận (AC-011C).
-- Tài khoản demo mới dùng cùng mật khẩu DEMO của Sprint 1: BlueMoon@2026 (đổi ngay khi cài thật).
-- =====================================================================
SET NAMES utf8mb4;
SET time_zone = '+07:00';
USE bluemoon_db;

-- Tài khoản phụ trách phí (chỉ quyền khoản thu, không có quyền hộ dân) để demo menu theo quyền (S1-35, AC-005B)
INSERT INTO nguoi_dung (ten_dang_nhap, mat_khau, ho_ten, so_dien_thoai, email, vai_tro, trang_thai, nguoi_duyet_id, thoi_diem_duyet) VALUES
 ('phi01', (SELECT h FROM (SELECT mat_khau AS h FROM nguoi_dung WHERE ten_dang_nhap = 'bqt01') x), 'Phụ trách phí Demo', '0901000007', NULL, 'THANH_VIEN_BQT', 'HOAT_DONG', 1, '2026-12-01 09:15:00');
INSERT INTO nguoi_dung_quyen (nguoi_dung_id, ma_quyen)
 SELECT id, q.ma FROM nguoi_dung JOIN (SELECT 'KHOAN_THU_XEM' AS ma UNION ALL SELECT 'KHOAN_THU_CAU_HINH') q
 WHERE ten_dang_nhap = 'phi01';
-- Tài khoản chỉ xem (xem01) được xem thêm biểu phí, đợt đóng góp; vẫn không có quyền cấu hình
INSERT INTO nguoi_dung_quyen (nguoi_dung_id, ma_quyen) SELECT id, 'KHOAN_THU_XEM' FROM nguoi_dung WHERE ten_dang_nhap = 'xem01';

-- Giả định chạy ngay sau seed_sprint1.sql: hộ HD001…HD012 có id 1…12 (theo thứ tự chèn của seed Sprint 1)
-- Nhân khẩu của 12 hộ đầu (HD001…HD012); trẻ em không có CCCD (QD-06)
INSERT INTO nhan_khau (id, ma_nhan_khau, ho_ten, ngay_sinh, gioi_tinh, so_dinh_danh, nghe_nghiep, ngay_ghi_nhan) VALUES
 (1, 'NK00001', 'Nguyễn Văn An', '1965-01-10', 'NAM', '001265000001', 'Công chức', '2026-01-01'),
 (2, 'NK00002', 'Trần Thị Linh', '1967-02-01', 'NU', '036267000002', 'Giáo viên', '2026-01-01'),
 (3, 'NK00003', 'Nguyễn Thị Thảo', '2010-01-15', 'NU', NULL, 'Học sinh', '2026-01-01'),
 (4, 'NK00004', 'Nguyễn Văn Tùng', '2019-03-20', 'NAM', NULL, NULL, '2026-01-01'),
 (5, 'NK00005', 'Trần Thị Bình', '1966-02-11', 'NU', '001066000003', 'Kinh doanh', '2026-01-01'),
 (6, 'NK00006', 'Nguyễn Văn Quang', '1968-03-02', 'NAM', '036268000004', 'Giáo viên', '2026-01-01'),
 (7, 'NK00007', 'Trần Văn Khoa', '2011-02-15', 'NAM', NULL, 'Học sinh', '2026-01-01'),
 (8, 'NK00008', 'Trần Thị My', '2020-04-20', 'NU', NULL, NULL, '2026-01-01'),
 (9, 'NK00009', 'Lê Văn Cường', '1967-03-12', 'NAM', '001267000005', 'Công chức', '2026-01-01'),
 (10, 'NK00010', 'Trần Thị Hà', '1969-04-03', 'NU', '036069000006', 'Giáo viên', '2026-01-01'),
 (11, 'NK00011', 'Lê Thị Yến', '2012-03-15', 'NU', NULL, 'Học sinh', '2026-01-01'),
 (12, 'NK00012', 'Lê Văn Phong', '2021-05-20', 'NAM', NULL, NULL, '2026-01-01'),
 (13, 'NK00013', 'Phạm Thị Dung', '1968-04-13', 'NU', '001268000007', 'Kinh doanh', '2026-01-01'),
 (14, 'NK00014', 'Nguyễn Văn Huy', '1970-05-04', 'NAM', '036270000008', 'Giáo viên', '2026-01-01'),
 (15, 'NK00015', 'Phạm Văn Bảo', '2013-04-15', 'NAM', NULL, 'Học sinh', '2026-01-01'),
 (16, 'NK00016', 'Phạm Thị Linh', '2022-06-20', 'NU', NULL, NULL, '2026-01-01'),
 (17, 'NK00017', 'Hoàng Văn Em', '1969-05-14', 'NAM', '001069000009', 'Công chức', '2026-01-01'),
 (18, 'NK00018', 'Trần Thị Trang', '1971-06-05', 'NU', '036271000010', 'Giáo viên', '2026-01-01'),
 (19, 'NK00019', 'Hoàng Thị Chi', '2014-05-15', 'NU', NULL, 'Học sinh', '2026-01-01'),
 (20, 'NK00020', 'Vũ Thị Giang', '1970-06-15', 'NU', '001270000011', 'Kinh doanh', '2026-01-01'),
 (21, 'NK00021', 'Nguyễn Văn Tùng', '1972-07-06', 'NAM', '036072000012', 'Giáo viên', '2026-01-01'),
 (22, 'NK00022', 'Vũ Văn Minh', '2015-06-15', 'NAM', NULL, 'Học sinh', '2026-01-01'),
 (23, 'NK00023', 'Đặng Văn Hải', '1971-07-16', 'NAM', '001271000013', 'Công chức', '2026-01-01'),
 (24, 'NK00024', 'Trần Thị My', '1973-08-07', 'NU', '036273000014', 'Giáo viên', '2026-01-01'),
 (25, 'NK00025', 'Đặng Thị Ngọc', '2016-07-15', 'NU', NULL, 'Học sinh', '2026-01-01'),
 (26, 'NK00026', 'Bùi Thị Hoa', '1972-08-17', 'NU', '001072000015', 'Kinh doanh', '2026-01-01'),
 (27, 'NK00027', 'Nguyễn Văn Phong', '1974-02-08', 'NAM', '036274000016', 'Giáo viên', '2026-01-01'),
 (28, 'NK00028', 'Bùi Văn Đức', '2017-08-15', 'NAM', NULL, 'Học sinh', '2026-01-01'),
 (29, 'NK00029', 'Đỗ Văn Khánh', '1973-09-18', 'NAM', '001273000017', 'Công chức', '2026-01-01'),
 (30, 'NK00030', 'Trần Thị Linh', '1975-03-01', 'NU', '036075000018', 'Giáo viên', '2026-01-01'),
 (31, 'NK00031', 'Đỗ Thị Thảo', '2010-09-15', 'NU', NULL, 'Học sinh', '2026-01-01'),
 (32, 'NK00032', 'Ngô Thị Lan', '1974-01-10', 'NU', '001274000019', 'Kinh doanh', '2026-01-01'),
 (33, 'NK00033', 'Nguyễn Văn Quang', '1976-04-02', 'NAM', '036276000020', 'Giáo viên', '2026-01-01'),
 (34, 'NK00034', 'Ngô Văn Khoa', '2011-01-15', 'NAM', NULL, 'Học sinh', '2026-01-01'),
 (35, 'NK00035', 'Dương Văn Long', '1975-02-11', 'NAM', '001075000021', 'Công chức', '2026-01-01'),
 (36, 'NK00036', 'Trần Thị Hà', '1977-05-03', 'NU', '036277000022', 'Giáo viên', '2026-01-01'),
 (37, 'NK00037', 'Lý Thị Mai', '1976-03-12', 'NU', '001276000023', 'Kinh doanh', '2026-01-01'),
 (38, 'NK00038', 'Nguyễn Văn Huy', '1978-06-04', 'NAM', '036078000024', 'Giáo viên', '2026-01-01');

-- Cư trú theo khoảng [tu_ngay, den_ngay). Ví dụ AC-008A/C: một người con HD001 chuyển đi từ 01/11/2026;
-- một người con HD002 chuyển sang HD003 từ 15/10/2026 (quan hệ Khác).
INSERT INTO cu_tru (nhan_khau_id, ho_dan_id, quan_he, tu_ngay, den_ngay) VALUES
 (1, 1, 'CHU_HO', '2026-01-01', NULL),
 (2, 1, 'VO_CHONG', '2026-01-01', NULL),
 (3, 1, 'CON', '2026-01-01', '2026-11-01'),
 (4, 1, 'CON', '2026-01-01', NULL),
 (5, 2, 'CHU_HO', '2026-01-01', NULL),
 (6, 2, 'VO_CHONG', '2026-01-01', NULL),
 (7, 2, 'CON', '2026-01-01', '2026-10-15'),
 (8, 2, 'CON', '2026-01-01', NULL),
 (9, 3, 'CHU_HO', '2026-01-01', NULL),
 (10, 3, 'VO_CHONG', '2026-01-01', NULL),
 (11, 3, 'CON', '2026-01-01', NULL),
 (12, 3, 'CON', '2026-01-01', NULL),
 (13, 4, 'CHU_HO', '2026-01-01', NULL),
 (14, 4, 'VO_CHONG', '2026-01-01', NULL),
 (15, 4, 'CON', '2026-01-01', NULL),
 (16, 4, 'CON', '2026-01-01', NULL),
 (17, 5, 'CHU_HO', '2026-01-01', NULL),
 (18, 5, 'VO_CHONG', '2026-01-01', NULL),
 (19, 5, 'CON', '2026-01-01', NULL),
 (20, 6, 'CHU_HO', '2026-01-01', NULL),
 (21, 6, 'VO_CHONG', '2026-01-01', NULL),
 (22, 6, 'CON', '2026-01-01', NULL),
 (23, 7, 'CHU_HO', '2026-01-01', NULL),
 (24, 7, 'VO_CHONG', '2026-01-01', NULL),
 (25, 7, 'CON', '2026-01-01', NULL),
 (26, 8, 'CHU_HO', '2026-01-01', NULL),
 (27, 8, 'VO_CHONG', '2026-01-01', NULL),
 (28, 8, 'CON', '2026-01-01', NULL),
 (29, 9, 'CHU_HO', '2026-01-01', NULL),
 (30, 9, 'VO_CHONG', '2026-01-01', NULL),
 (31, 9, 'CON', '2026-01-01', NULL),
 (32, 10, 'CHU_HO', '2026-01-01', NULL),
 (33, 10, 'VO_CHONG', '2026-01-01', NULL),
 (34, 10, 'CON', '2026-01-01', NULL),
 (35, 11, 'CHU_HO', '2026-01-01', NULL),
 (36, 11, 'VO_CHONG', '2026-01-01', NULL),
 (37, 12, 'CHU_HO', '2026-01-01', NULL),
 (38, 12, 'VO_CHONG', '2026-01-01', NULL),
 (7, 3, 'KHAC', '2026-10-15', NULL);

INSERT INTO bien_dong_nhan_khau (nhan_khau_id, loai, ngay_hieu_luc, ho_cu_id, ho_moi_id, quan_he_cu, quan_he_moi, ly_do, nguoi_ghi_id) VALUES
 (1, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 1, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (2, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 1, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (3, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 1, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (4, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 1, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (5, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 2, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (6, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 2, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (7, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 2, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (8, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 2, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (9, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 3, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (10, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 3, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (11, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 3, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (12, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 3, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (13, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 4, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (14, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 4, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (15, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 4, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (16, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 4, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (17, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 5, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (18, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 5, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (19, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 5, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (20, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 6, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (21, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 6, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (22, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 6, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (23, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 7, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (24, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 7, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (25, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 7, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (26, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 8, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (27, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 8, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (28, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 8, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (29, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 9, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (30, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 9, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (31, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 9, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (32, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 10, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (33, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 10, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (34, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 10, NULL, 'CON', 'Nạp dữ liệu demo Sprint 2', 1),
 (35, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 11, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (36, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 11, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (37, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 12, NULL, 'CHU_HO', 'Nạp dữ liệu demo Sprint 2', 1),
 (38, 'GHI_NHAN_BAN_DAU', '2026-01-01', NULL, 12, NULL, 'VO_CHONG', 'Nạp dữ liệu demo Sprint 2', 1),
 (3, 'CHUYEN_DI', '2026-11-01', 1, NULL, 'CON', NULL, 'Chuyển đi học xa, cắt khẩu (dữ liệu demo)', 1),
 (7, 'CHUYEN_DI', '2026-10-15', 2, NULL, 'CON', NULL, 'Chuyển sang ở cùng họ hàng (dữ liệu demo)', 1),
 (7, 'CHUYEN_DEN', '2026-10-15', NULL, 3, NULL, 'KHAC', 'Chuyển đến từ hộ HD002 (dữ liệu demo)', 1);

-- Tạm vắng đã kết thúc (AC-009C), tạm vắng đang hiệu lực chưa có ngày kết thúc, tạm trú có thời hạn
INSERT INTO tam_tru_tam_vang (nhan_khau_id, ho_dan_id, loai, tu_ngay, den_ngay, dia_chi, ly_do, nguoi_ghi_id) VALUES
 (14, 4, 'TAM_VANG', '2026-06-01', '2026-09-01', 'TP. Hồ Chí Minh', 'Công tác dài ngày (dữ liệu demo)', 1),
 (17, 5, 'TAM_VANG', '2026-11-15', NULL, 'Đà Nẵng', 'Chăm người thân ốm (dữ liệu demo)', 1),
 (21, 6, 'TAM_TRU', '2026-12-01', '2027-06-01', 'Thường trú gốc: Nam Định', 'Ở cùng gia đình (dữ liệu demo)', 1);

-- Loại phí bắt buộc (MH-01: 2 loại độc lập) và biểu phí. Phí dịch vụ có 2 phiên bản để demo AC-011C.
INSERT INTO loai_phi (id, ma, ten, cach_tinh, mo_ta) VALUES
 (1, 'PHI_DICH_VU', 'Phí dịch vụ chung cư', 'THEO_M2', 'VNĐ/m²/tháng theo diện tích tính phí'),
 (2, 'PHI_QUAN_LY', 'Phí quản lý vận hành', 'THEO_M2', 'VNĐ/m²/tháng theo diện tích tính phí');
INSERT INTO bieu_phi (loai_phi_id, don_gia, tu_ngay, den_ngay, ghi_chu, nguoi_tao_id) VALUES
 (1, 5000.00, '2026-01-01', '2027-01-01', 'Giá demo năm 2026', 1),
 (1, 5500.00, '2027-01-01', NULL, 'Giá demo từ 2027 (kỳ trước giữ 5.000)', 1),
 (2, 7000.00, '2026-01-01', NULL, 'Giá demo', 1);

-- Đợt đóng góp: một đợt đã kết thúc có 2 giao dịch (demo chặn xóa AC-012C), một đợt đang mở chưa có giao dịch.
-- Giao dịch ở đây nạp trực tiếp làm dữ liệu demo; API ghi nhận đóng góp thuộc Sprint 3 (BM-US-016).
INSERT INTO dot_dong_gop (id, ma_dot, ten, muc_dich, tu_ngay, den_ngay, trang_thai, ngay_ket_thuc_thuc_te, nguoi_tao_id) VALUES
 (1, 'DOT-2026-01', 'Quỹ Khuyến học & Vui Tết Trung thu 2026', 'Mua quà Trung thu và phần thưởng học sinh giỏi cho trẻ em trong chung cư', '2026-10-01', '2026-10-20', 'DA_KET_THUC', '2026-10-21', 1),
 (2, 'DOT-2026-02', 'Ủng hộ đồng bào vùng lũ cuối năm 2026', 'Quyên góp gửi Mặt trận Tổ quốc phường hỗ trợ đồng bào vùng lũ', '2026-12-01', '2026-12-31', 'DANG_MO', NULL, 1);
INSERT INTO giao_dich_dong_gop (dot_dong_gop_id, ho_dan_id, so_tien, thoi_diem_nop, ma_thao_tac, nguoi_thu_id) VALUES
 (1, 1, 100000, '2026-10-16 14:15:00', 'DEMO-20261016-001', 1),
 (1, 3, 200000, '2026-10-18 09:30:00', 'DEMO-20261018-001', 1);

INSERT INTO nhat_ky_hoat_dong (nguoi_thuc_hien_id, hanh_dong, doi_tuong, doi_tuong_id, noi_dung) VALUES
 (1, 'KHOI_TAO', 'HE_THONG', NULL, 'Nạp dữ liệu demo Sprint 2');
