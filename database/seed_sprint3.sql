-- =====================================================================
-- BlueMoon Nhóm 12 - Dữ liệu demo Sprint 3 (chạy sau schema_sprint3.sql)
-- Toàn bộ là dữ liệu GIẢ LẬP để demo. Hạn nộp 30/11/2026 của kỳ 11/2026 chỉ là giá trị demo, không phải quy định.
-- Giả định chạy ngay sau seed Sprint 1–2: hộ HD001…HD020 có id 1…20; loại phí 1 (5.000 đ/m²), 2 (7.000 đ/m²).
-- =====================================================================
SET NAMES utf8mb4;
SET time_zone = '+07:00';
USE bluemoon_db;

-- Tài khoản thu tiền (chỉ KHOAN_THU_XEM + THU_TIEN): demo ẩn nút lập/phát hành kỳ thu, hiện nút thu tiền
INSERT INTO nguoi_dung (ten_dang_nhap, mat_khau, ho_ten, so_dien_thoai, email, vai_tro, trang_thai, nguoi_duyet_id, thoi_diem_duyet) VALUES
 ('thu01', (SELECT h FROM (SELECT mat_khau AS h FROM nguoi_dung WHERE ten_dang_nhap = 'bqt01') x), 'Thu ngân Demo', '0901000008', NULL, 'THANH_VIEN_BQT', 'HOAT_DONG', 1, '2026-12-01 09:20:00');
INSERT INTO nguoi_dung_quyen (nguoi_dung_id, ma_quyen)
 SELECT id, q.ma FROM nguoi_dung JOIN (SELECT 'KHOAN_THU_XEM' AS ma UNION ALL SELECT 'THU_TIEN') q
 WHERE ten_dang_nhap = 'thu01';

-- Căn C-101 chưa có diện tích tính phí + hộ HD030 từ 01/12/2026: lập kỳ 12/2026 sẽ đưa hộ này vào danh sách lỗi (AC-013B)
INSERT INTO can_ho (id, ma_can_ho, toa_nha, tang) VALUES (25, 'C-101', 'Tòa C', 1);
INSERT INTO ho_dan (ma_ho, ten_chu_ho, so_dien_thoai, can_ho_id, ngay_bat_dau) VALUES
 ('HD030', 'Kiều Văn Xuân', '0912000021', 25, '2026-12-01');

-- Kỳ 11/2026 đã phát hành cho 20 hộ (diện tích tại 01/11/2026, đơn giá 5.000 và 7.000; HALF_UP từng dòng)
INSERT INTO bang_ke_thu (id, ma_bang_ke, ho_dan_id, ky, trang_thai, dien_tich, tong_tien, han_nop, thoi_diem_phat_hanh, nguoi_lap_id, nguoi_phat_hanh_id)
SELECT h.id, CONCAT('BK-202611-', h.ma_ho), h.id, '2026-11-01', 'DA_PHAT_HANH', d.dien_tich,
       ROUND(d.dien_tich * 5000, 0) + ROUND(d.dien_tich * 7000, 0), '2026-11-30', '2026-11-01 09:00:00', 1, 1
FROM ho_dan h
JOIN dien_tich_can_ho d ON d.can_ho_id = h.can_ho_id AND d.tu_ngay <= '2026-11-01' AND (d.den_ngay IS NULL OR d.den_ngay > '2026-11-01')
WHERE h.id BETWEEN 1 AND 20;

INSERT INTO dong_phai_thu (bang_ke_id, loai_phi_id, bieu_phi_id, dien_tich, don_gia, so_tien_chua_lam_tron, so_tien)
SELECT b.id, bp.loai_phi_id, bp.id, b.dien_tich, bp.don_gia, b.dien_tich * bp.don_gia, ROUND(b.dien_tich * bp.don_gia, 0)
FROM bang_ke_thu b
JOIN bieu_phi bp ON bp.tu_ngay <= b.ky AND (bp.den_ngay IS NULL OR bp.den_ngay > b.ky)
WHERE b.ky = '2026-11-01'
ORDER BY b.id, bp.loai_phi_id;

-- HD002 (58 m²: 290.000 + 406.000 = 696.000 đ) đã nộp đủ ngày 15/11/2026 – có giao dịch, phân bổ, phiếu thu
INSERT INTO giao_dich_thu_phi (id, ma_giao_dich, bang_ke_id, ho_dan_id, so_tien, hinh_thuc, nguoi_nop, ghi_chu, ma_thao_tac, nguoi_thu_id, thoi_diem_thu)
SELECT 1, 'GD-202611-00001', b.id, b.ho_dan_id, b.tong_tien, 'TIEN_MAT', 'Trần Thị Bình', 'Dữ liệu demo Sprint 3', 'DEMO-THU-20261115-001',
       (SELECT id FROM nguoi_dung WHERE ten_dang_nhap = 'thu01'), '2026-11-15 10:05:00'
FROM bang_ke_thu b WHERE b.ma_bang_ke = 'BK-202611-HD002';
INSERT INTO phan_bo_thu_phi (giao_dich_id, dong_phai_thu_id, so_tien)
SELECT 1, d.id, d.so_tien FROM dong_phai_thu d JOIN bang_ke_thu b ON b.id = d.bang_ke_id WHERE b.ma_bang_ke = 'BK-202611-HD002' ORDER BY d.id;
UPDATE bang_ke_thu SET trang_thai = 'DA_NOP' WHERE ma_bang_ke = 'BK-202611-HD002';

-- Phiếu thu: 1 phiếu bắt buộc (HD002) + phiếu cho 2 giao dịch đóng góp demo của Sprint 2 (đợt DOT-2026-01)
INSERT INTO phieu_thu (id, so_phieu, loai, ho_dan_id, giao_dich_thu_phi_id, giao_dich_dong_gop_id, tong_tien, hinh_thuc, nguoi_nop, ghi_chu, nguoi_thu_id, thoi_diem_lap)
SELECT 1, 'PT-202611-00001', 'BAT_BUOC', g.ho_dan_id, g.id, NULL, g.so_tien, g.hinh_thuc, g.nguoi_nop, g.ghi_chu, g.nguoi_thu_id, g.thoi_diem_thu
FROM giao_dich_thu_phi g WHERE g.id = 1;
INSERT INTO phieu_thu (id, so_phieu, loai, ho_dan_id, giao_dich_thu_phi_id, giao_dich_dong_gop_id, tong_tien, hinh_thuc, nguoi_nop, ghi_chu, nguoi_thu_id, thoi_diem_lap)
SELECT 1 + ROW_NUMBER() OVER (ORDER BY g.id),
       CONCAT('PT-', DATE_FORMAT(g.thoi_diem_nop, '%Y%m'), '-', LPAD(1 + ROW_NUMBER() OVER (ORDER BY g.id), 5, '0')),
       'TU_NGUYEN', g.ho_dan_id, NULL, g.id, g.so_tien, g.hinh_thuc, NULL, 'Phiếu lập bổ sung cho giao dịch demo Sprint 2', g.nguoi_thu_id, g.thoi_diem_nop
FROM giao_dich_dong_gop g ORDER BY g.id;

INSERT INTO nhat_ky_hoat_dong (nguoi_thuc_hien_id, hanh_dong, doi_tuong, doi_tuong_id, noi_dung) VALUES
 (1, 'KHOI_TAO', 'HE_THONG', NULL, 'Nạp dữ liệu demo Sprint 3');
