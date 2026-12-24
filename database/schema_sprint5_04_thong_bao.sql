-- =====================================================================
-- BlueMoon Nhóm 12 – Sprint 5 – Phần 04 (thống kê, thông báo, Trang chủ): THÔNG BÁO TRONG ỨNG DỤNG
-- Chạy sau schema_sprint5_03_ky_thu.sql.
-- khoa_chong_trung UNIQUE: mỗi sự kiện (QUA_HAN:<bảng kê>, DOT_MOI:<đợt>) chỉ có một thông báo → không phát sinh thông báo trùng.
-- =====================================================================
USE bluemoon_db;

CREATE TABLE thong_bao_ung_dung (
  id                BIGINT        NOT NULL AUTO_INCREMENT,
  loai              VARCHAR(30)   NOT NULL COMMENT 'QUA_HAN_PHI | DOT_DONG_GOP_MOI',
  tieu_de           VARCHAR(150)  NOT NULL,
  noi_dung          VARCHAR(500)  NOT NULL,
  lien_ket          VARCHAR(200)  NULL COMMENT 'Trang mở khi bấm thông báo',
  doi_tuong         VARCHAR(30)   NOT NULL,
  doi_tuong_id      BIGINT        NULL,
  khoa_chong_trung  VARCHAR(80)   NOT NULL,
  quyen_nhan        VARCHAR(30)   NOT NULL COMMENT 'Quyền cần có để thấy; Quản trị thấy tất cả',
  thoi_diem_tao     DATETIME(6)   NOT NULL,
  CONSTRAINT pk_thong_bao_ung_dung PRIMARY KEY (id),
  CONSTRAINT uq_tbud_khoa UNIQUE (khoa_chong_trung)
) ENGINE=InnoDB;
CREATE INDEX idx_tbud_thoi_diem ON thong_bao_ung_dung(thoi_diem_tao);

CREATE TABLE thong_bao_da_doc (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  thong_bao_id    BIGINT       NOT NULL,
  nguoi_dung_id   BIGINT       NOT NULL,
  thoi_diem_doc   DATETIME(6)  NOT NULL,
  CONSTRAINT pk_thong_bao_da_doc PRIMARY KEY (id),
  CONSTRAINT uq_tbdd UNIQUE (thong_bao_id, nguoi_dung_id),
  CONSTRAINT fk_tbdd_thong_bao FOREIGN KEY (thong_bao_id) REFERENCES thong_bao_ung_dung(id) ON DELETE CASCADE,
  CONSTRAINT fk_tbdd_nguoi_dung FOREIGN KEY (nguoi_dung_id) REFERENCES nguoi_dung(id) ON DELETE CASCADE
) ENGINE=InnoDB;
