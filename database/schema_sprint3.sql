-- =====================================================================
-- BlueMoon Nhóm 12 - Migration CSDL Sprint 3 (MySQL 8), chạy SAU schema/seed Sprint 1 và Sprint 2
-- Phạm vi: BM-US-013 (lập khoản phải thu theo kỳ), 014 (phát hành thông báo), 015 (thu phí bắt buộc),
--          016 (ghi nhận đóng góp tự nguyện) + quyền THU_TIEN (mapping đề xuất AC-005B, chờ nhóm chốt D13).
-- Task: S3-02  Bản dự thảo để nhóm rà soát.
-- Chỉ thêm: CREATE bảng mới, INSERT quyền mới, ALTER ADD cột (có DEFAULT) cho giao_dich_dong_gop. Không DROP.
-- Quy ước giữ nguyên: snake_case không dấu, created_at/updated_at, FK ghi rõ ON DELETE, tiền DECIMAL, VNĐ nguyên (QD-09).
-- Chứng từ (giao dịch, phân bổ, phiếu thu) không sửa/xóa (QD-12): FK đều ON DELETE RESTRICT.
-- =====================================================================
SET NAMES utf8mb4;
SET time_zone = '+07:00';
USE bluemoon_db;

UPDATE quyen SET ten = 'Xem khoản thu, kỳ thu và phiếu thu',
                 mo_ta = 'Xem biểu phí, đợt đóng góp, kỳ thu, bảng kê và phiếu thu' WHERE ma = 'KHOAN_THU_XEM';
UPDATE quyen SET ten = 'Cấu hình khoản thu và kỳ thu',
                 mo_ta = 'Cấu hình biểu phí, đợt đóng góp; lập và phát hành kỳ thu' WHERE ma = 'KHOAN_THU_CAU_HINH';
INSERT INTO quyen (ma, ten, mo_ta) VALUES
 ('THU_TIEN', 'Thu tiền', 'Ghi nhận thu phí bắt buộc, đóng góp tự nguyện và in phiếu thu (tự kèm KHOAN_THU_XEM)');

-- ---------------------------------------------------------------------
-- Bảng kê phải thu: một hộ một kỳ một bảng kê (AC-013C). ky = ngày 1 của tháng.
-- DU_THAO: được lập lại; DA_PHAT_HANH: khóa số liệu (AC-014C); DA_NOP: đã thu đủ một lần (QD-10).
-- ---------------------------------------------------------------------
CREATE TABLE bang_ke_thu (
  id                   BIGINT        NOT NULL AUTO_INCREMENT,
  ma_bang_ke           VARCHAR(40)   NULL COMMENT 'BK-yyyyMM-<mã hộ>, gán khi phát hành',
  ho_dan_id            BIGINT        NOT NULL,
  ky                   DATE          NOT NULL COMMENT 'Ngày 1 của kỳ thu (tháng)',
  trang_thai           ENUM('DU_THAO','DA_PHAT_HANH','DA_NOP') NOT NULL DEFAULT 'DU_THAO',
  dien_tich            DECIMAL(8,2)  NULL COMMENT 'Diện tích tính phí tại ngày đầu kỳ (QD-08)',
  tong_tien            DECIMAL(14,0) NOT NULL DEFAULT 0,
  han_nop              DATE          NULL,
  thoi_diem_phat_hanh  DATETIME      NULL,
  nguoi_lap_id         BIGINT        NULL,
  nguoi_phat_hanh_id   BIGINT        NULL,
  created_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_bang_ke_thu PRIMARY KEY (id),
  CONSTRAINT uq_bang_ke_thu_ma UNIQUE (ma_bang_ke),
  CONSTRAINT uq_bang_ke_thu_ho_ky UNIQUE (ho_dan_id, ky),
  CONSTRAINT fk_bkt_ho_dan FOREIGN KEY (ho_dan_id) REFERENCES ho_dan(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_bkt_nguoi_lap FOREIGN KEY (nguoi_lap_id) REFERENCES nguoi_dung(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_bkt_nguoi_phat_hanh FOREIGN KEY (nguoi_phat_hanh_id) REFERENCES nguoi_dung(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_bkt_ky_ngay_1 CHECK (DAY(ky) = 1),
  CONSTRAINT ck_bkt_tong_tien CHECK (tong_tien >= 0),
  CONSTRAINT ck_bkt_phat_hanh CHECK (trang_thai = 'DU_THAO' OR (han_nop IS NOT NULL AND ma_bang_ke IS NOT NULL))
) ENGINE=InnoDB;
CREATE INDEX idx_bang_ke_thu_ky_trang_thai ON bang_ke_thu(ky, trang_thai);

-- Dòng phải thu: snapshot đơn giá/diện tích của từng loại phí (AC-013A/D); làm tròn HALF_UP từng dòng (QD-09).
CREATE TABLE dong_phai_thu (
  id                     BIGINT        NOT NULL AUTO_INCREMENT,
  bang_ke_id             BIGINT        NOT NULL,
  loai_phi_id            BIGINT        NOT NULL,
  bieu_phi_id            BIGINT        NOT NULL,
  dien_tich              DECIMAL(8,2)  NULL,
  don_gia                DECIMAL(12,2) NOT NULL,
  so_tien_chua_lam_tron  DECIMAL(18,4) NOT NULL,
  so_tien                DECIMAL(14,0) NOT NULL,
  created_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_dong_phai_thu PRIMARY KEY (id),
  CONSTRAINT uq_dong_phai_thu_bang_ke_loai UNIQUE (bang_ke_id, loai_phi_id),
  CONSTRAINT fk_dpt_bang_ke FOREIGN KEY (bang_ke_id) REFERENCES bang_ke_thu(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_dpt_loai_phi FOREIGN KEY (loai_phi_id) REFERENCES loai_phi(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_dpt_bieu_phi FOREIGN KEY (bieu_phi_id) REFERENCES bieu_phi(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_dpt_so_tien CHECK (so_tien >= 0)
) ENGINE=InnoDB;
-- Ghi chú: ON DELETE CASCADE chỉ dùng khi lập lại bảng kê DU_THAO; bảng kê đã phát hành không bị xóa
-- (dịch vụ chỉ xóa DU_THAO, và phan_bo_thu_phi RESTRICT chặn xóa dòng đã thu).

-- Giao dịch thu phí bắt buộc: tối đa một giao dịch cho một bảng kê (QD-10, AC-015C/D);
-- ma_thao_tac UNIQUE để gửi lặp trả lại kết quả cũ (NFR-012).
CREATE TABLE giao_dich_thu_phi (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  ma_giao_dich   VARCHAR(30)   NULL COMMENT 'GD-yyyyMM-xxxxx, sinh từ id',
  bang_ke_id     BIGINT        NOT NULL,
  ho_dan_id      BIGINT        NOT NULL,
  so_tien        DECIMAL(14,0) NOT NULL,
  hinh_thuc      ENUM('TIEN_MAT','CHUYEN_KHOAN') NOT NULL,
  nguoi_nop      VARCHAR(100)  NULL,
  ghi_chu        VARCHAR(255)  NULL,
  ma_thao_tac    VARCHAR(40)   NOT NULL,
  nguoi_thu_id   BIGINT        NULL,
  thoi_diem_thu  DATETIME      NOT NULL,
  created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_giao_dich_thu_phi PRIMARY KEY (id),
  CONSTRAINT uq_gdtp_ma_giao_dich UNIQUE (ma_giao_dich),
  CONSTRAINT uq_gdtp_bang_ke UNIQUE (bang_ke_id),
  CONSTRAINT uq_gdtp_ma_thao_tac UNIQUE (ma_thao_tac),
  CONSTRAINT fk_gdtp_bang_ke FOREIGN KEY (bang_ke_id) REFERENCES bang_ke_thu(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_gdtp_ho_dan FOREIGN KEY (ho_dan_id) REFERENCES ho_dan(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_gdtp_nguoi_thu FOREIGN KEY (nguoi_thu_id) REFERENCES nguoi_dung(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_gdtp_so_tien CHECK (so_tien > 0)
) ENGINE=InnoDB;

-- Phân bổ số tiền của giao dịch vào từng dòng phải thu (để tính "đã thu/còn thiếu" theo dòng, AC-015A)
CREATE TABLE phan_bo_thu_phi (
  id                BIGINT        NOT NULL AUTO_INCREMENT,
  giao_dich_id      BIGINT        NOT NULL,
  dong_phai_thu_id  BIGINT        NOT NULL,
  so_tien           DECIMAL(14,0) NOT NULL,
  created_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_phan_bo_thu_phi PRIMARY KEY (id),
  CONSTRAINT uq_pbtp_giao_dich_dong UNIQUE (giao_dich_id, dong_phai_thu_id),
  CONSTRAINT fk_pbtp_giao_dich FOREIGN KEY (giao_dich_id) REFERENCES giao_dich_thu_phi(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_pbtp_dong FOREIGN KEY (dong_phai_thu_id) REFERENCES dong_phai_thu(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_pbtp_so_tien CHECK (so_tien >= 0)
) ENGINE=InnoDB;

-- Đóng góp tự nguyện: thêm hình thức, người nộp, ghi chú cho phiếu thu (MH-06). Dòng cũ nhận TIEN_MAT.
ALTER TABLE giao_dich_dong_gop
  ADD COLUMN hinh_thuc ENUM('TIEN_MAT','CHUYEN_KHOAN') NOT NULL DEFAULT 'TIEN_MAT' AFTER so_tien,
  ADD COLUMN nguoi_nop VARCHAR(100) NULL AFTER hinh_thuc,
  ADD COLUMN ghi_chu   VARCHAR(255) NULL AFTER nguoi_nop;

-- MySQL không cho CHECK dùng cột FK có hành động CASCADE, nên 2 FK nguồn dùng ON UPDATE RESTRICT.
-- Phiếu thu (MH-07): đúng một nguồn – giao dịch thu phí HOẶC giao dịch đóng góp. Không sửa/xóa (QD-12).
CREATE TABLE phieu_thu (
  id                     BIGINT        NOT NULL AUTO_INCREMENT,
  so_phieu               VARCHAR(30)   NULL COMMENT 'PT-yyyyMM-xxxxx, sinh từ id',
  loai                   ENUM('BAT_BUOC','TU_NGUYEN') NOT NULL,
  ho_dan_id              BIGINT        NOT NULL,
  giao_dich_thu_phi_id   BIGINT        NULL,
  giao_dich_dong_gop_id  BIGINT        NULL,
  tong_tien              DECIMAL(14,0) NOT NULL,
  hinh_thuc              ENUM('TIEN_MAT','CHUYEN_KHOAN') NOT NULL,
  nguoi_nop              VARCHAR(100)  NULL,
  ghi_chu                VARCHAR(255)  NULL,
  nguoi_thu_id           BIGINT        NULL,
  thoi_diem_lap          DATETIME      NOT NULL,
  created_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_phieu_thu PRIMARY KEY (id),
  CONSTRAINT uq_phieu_thu_so_phieu UNIQUE (so_phieu),
  CONSTRAINT uq_phieu_thu_gdtp UNIQUE (giao_dich_thu_phi_id),
  CONSTRAINT uq_phieu_thu_gddg UNIQUE (giao_dich_dong_gop_id),
  CONSTRAINT fk_pt_ho_dan FOREIGN KEY (ho_dan_id) REFERENCES ho_dan(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_pt_gdtp FOREIGN KEY (giao_dich_thu_phi_id) REFERENCES giao_dich_thu_phi(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_pt_gddg FOREIGN KEY (giao_dich_dong_gop_id) REFERENCES giao_dich_dong_gop(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_pt_nguoi_thu FOREIGN KEY (nguoi_thu_id) REFERENCES nguoi_dung(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_pt_mot_nguon CHECK ((loai = 'BAT_BUOC' AND giao_dich_thu_phi_id IS NOT NULL AND giao_dich_dong_gop_id IS NULL)
                                 OR (loai = 'TU_NGUYEN' AND giao_dich_dong_gop_id IS NOT NULL AND giao_dich_thu_phi_id IS NULL)),
  CONSTRAINT ck_pt_tong_tien CHECK (tong_tien > 0)
) ENGINE=InnoDB;
CREATE INDEX idx_phieu_thu_ho_dan ON phieu_thu(ho_dan_id);
