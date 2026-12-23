-- =====================================================================
-- BlueMoon Nhóm 12 – Sprint 5 – Phần 01 (bảo mật, hộ dân): AUDIT LOG
-- Chạy sau schema_sprint4.sql:  mysql -u root -p bluemoon_db < database/schema_sprint5_01_kiem_toan.sql
-- Bảng chỉ thêm mới. Trigger chặn UPDATE/DELETE để không ai sửa/xóa vết kiểm toán kể cả qua SQL của ứng dụng.
-- Không lưu mật khẩu, JWT, CCCD, số điện thoại (ứng dụng làm sạch mô tả trước khi ghi).
-- Lưu ý: tạo TRIGGER cần quyền TRIGGER (root có sẵn); nếu bật binary log cần log_bin_trust_function_creators=1 hoặc SUPER.
-- =====================================================================
USE bluemoon_db;

CREATE TABLE nhat_ky_kiem_toan (
  id                  BIGINT        NOT NULL AUTO_INCREMENT,
  thoi_diem           DATETIME(6)   NOT NULL,
  nguoi_thuc_hien_id  BIGINT        NULL COMMENT 'Người thực hiện (null nếu chưa đăng nhập)',
  ten_dang_nhap       VARCHAR(50)   NULL COMMENT 'Chụp lại tên đăng nhập lúc thao tác',
  vai_tro             VARCHAR(20)   NULL,
  loai_thao_tac       VARCHAR(50)   NOT NULL COMMENT 'TAO_HO_DAN, SUA_HO_DAN, NGUNG_HO_DAN, XOA_HO_DAN, GHI_NHAN_THU_PHI, GHI_NHAN_DONG_GOP, TRUY_CAP_BI_TU_CHOI',
  doi_tuong           VARCHAR(50)   NOT NULL COMMENT 'HO_DAN, PHIEU_THU, API',
  doi_tuong_id        BIGINT        NULL,
  ma_doi_tuong        VARCHAR(60)   NULL COMMENT 'Mã hộ, số phiếu…',
  ket_qua             VARCHAR(15)   NOT NULL,
  ma_loi              VARCHAR(60)   NULL,
  mo_ta               VARCHAR(500)  NOT NULL,
  dia_chi_ip          VARCHAR(45)   NULL,
  CONSTRAINT pk_nhat_ky_kiem_toan PRIMARY KEY (id),
  CONSTRAINT ck_nkkt_ket_qua CHECK (ket_qua IN ('THANH_CONG', 'THAT_BAI', 'TU_CHOI'))
) ENGINE=InnoDB COMMENT='Sprint 5 – audit log, chỉ thêm mới';
CREATE INDEX idx_nkkt_thoi_diem ON nhat_ky_kiem_toan(thoi_diem);
CREATE INDEX idx_nkkt_doi_tuong ON nhat_ky_kiem_toan(doi_tuong, doi_tuong_id);

DELIMITER $$
CREATE TRIGGER trg_nkkt_khong_sua BEFORE UPDATE ON nhat_ky_kiem_toan FOR EACH ROW
BEGIN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nhat ky kiem toan chi duoc them moi, khong duoc sua';
END$$
CREATE TRIGGER trg_nkkt_khong_xoa BEFORE DELETE ON nhat_ky_kiem_toan FOR EACH ROW
BEGIN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Nhat ky kiem toan khong duoc xoa';
END$$
DELIMITER ;
