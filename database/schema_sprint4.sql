-- =====================================================================
-- BlueMoon Nhóm 12 - Migration CSDL Sprint 4 (MySQL 8), chạy SAU schema/seed Sprint 1, 2, 3
-- Phạm vi: BM-US-010 (báo cáo dân cư), 017 (tra cứu khoản thu), 018/019 (thống kê), 020 (xuất báo cáo).
-- Task: S4-CSDL-01 (Part-03, Hoàng Phúc Bảo). Bản dự thảo để nhóm rà soát.
-- Sprint 4 KHÔNG thêm bảng và KHÔNG thêm quyền mới (dự thảo D21/D22: dùng HO_DAN_XEM, KHOAN_THU_XEM).
-- Chỉ thêm chỉ mục phục vụ lọc theo thời điểm chốt T và theo khoảng ngày. Không DROP, không sửa dữ liệu.
-- Không có seed_sprint4.sql: dữ liệu demo Sprint 3 (kỳ 11/2026 hạn nộp 30/11/2026) đã đủ để demo hộ quá hạn.
-- =====================================================================
SET NAMES utf8mb4;
USE bluemoon_db;

CREATE INDEX idx_gdtp_thoi_diem_thu ON giao_dich_thu_phi(thoi_diem_thu);
CREATE INDEX idx_gddg_dot_thoi_diem ON giao_dich_dong_gop(dot_dong_gop_id, thoi_diem_nop);
CREATE INDEX idx_gddg_ho_dan ON giao_dich_dong_gop(ho_dan_id, thoi_diem_nop);
CREATE INDEX idx_bien_dong_ngay_hieu_luc ON bien_dong_nhan_khau(ngay_hieu_luc);
CREATE INDEX idx_tam_tru_tam_vang_khoang ON tam_tru_tam_vang(tu_ngay, den_ngay);
