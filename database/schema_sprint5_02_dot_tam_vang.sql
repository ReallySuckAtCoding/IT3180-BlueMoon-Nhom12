-- =====================================================================
-- BlueMoon Nhóm 12 – Sprint 5 – Phần 02 (biểu phí, đợt đóng góp, tạm vắng)
-- Chạy sau schema_sprint5_01_kiem_toan.sql. CHỈ CHẠY MỘT LẦN (bước 2 trừ 1 ngày dữ liệu cũ).
-- 1) MH-10: mục tiêu tiền của đợt đóng góp (không bắt buộc, không sinh nợ).
-- 2) LG-21 (đề xuất D28): khoảng tạm trú/tạm vắng đổi từ [từ, đến) sang [từ, đến] tính cả ngày kết thúc để ghi được
--    tạm vắng đúng 1 ngày (từ = đến). Dữ liệu cũ được trừ 1 ngày ở den_ngay để GIỮ NGUYÊN ý nghĩa
--    (bản ghi cũ "đến 20/12" nghĩa là còn hiệu lực tới hết 19/12).
-- =====================================================================
USE bluemoon_db;

ALTER TABLE dot_dong_gop ADD COLUMN muc_tieu DECIMAL(14,0) NULL COMMENT 'Sprint 5 MH-10: mục tiêu tiền (đồng), không bắt buộc' AFTER den_ngay;
ALTER TABLE dot_dong_gop ADD CONSTRAINT ck_ddg_muc_tieu CHECK (muc_tieu IS NULL OR muc_tieu > 0);

ALTER TABLE tam_tru_tam_vang DROP CHECK ck_ttv_khoang_ngay;
UPDATE tam_tru_tam_vang SET den_ngay = DATE_SUB(den_ngay, INTERVAL 1 DAY) WHERE den_ngay IS NOT NULL;
ALTER TABLE tam_tru_tam_vang ADD CONSTRAINT ck_ttv_khoang_ngay CHECK (den_ngay IS NULL OR den_ngay >= tu_ngay);
