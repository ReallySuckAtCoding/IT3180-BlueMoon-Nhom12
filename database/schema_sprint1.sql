-- =====================================================================
-- BlueMoon Nhóm 12 - Script CSDL Sprint 1 (MySQL 8)
-- Phạm vi: BM-US-001…006 (tài khoản, phân quyền, căn hộ, hộ dân, nhật ký)
-- Task: S1-03, S1-06, S1-17, S1-26 (Hoàng Phúc Bảo phụ trách theo sheet).
-- Bản dự thảo do trợ lý AI soạn để nhóm rà soát; chạy trên CSDL trống.
-- Quy ước: bảng/cột tiếng Việt không dấu snake_case, khóa chính id,
-- created_at/updated_at mọi bảng nghiệp vụ, mọi FK ghi rõ ON DELETE.
-- =====================================================================
SET NAMES utf8mb4;
SET time_zone = '+07:00';

CREATE DATABASE IF NOT EXISTS bluemoon_db
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bluemoon_db;

-- ---------------------------------------------------------------------
-- Danh mục vai trò và quyền (một bảng dùng chung cho US-001…006, S1-21)
-- ---------------------------------------------------------------------
CREATE TABLE vai_tro (
  ma          VARCHAR(30)  NOT NULL,
  ten         VARCHAR(100) NOT NULL,
  mo_ta       VARCHAR(255) NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_vai_tro PRIMARY KEY (ma)
) ENGINE=InnoDB;

CREATE TABLE quyen (
  ma          VARCHAR(50)  NOT NULL,
  ten         VARCHAR(100) NOT NULL,
  mo_ta       VARCHAR(255) NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_quyen PRIMARY KEY (ma)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Người dùng (BM-US-001…005)
-- trang_thai: CHO_DUYET (mặc định) / HOAT_DONG / TU_CHOI / KHOA
-- token_version: tăng khi đăng xuất, đổi mật khẩu, đổi vai trò, khóa (QD-04)
-- ---------------------------------------------------------------------
CREATE TABLE nguoi_dung (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  ten_dang_nhap    VARCHAR(32)  NOT NULL,
  mat_khau         VARCHAR(100) NOT NULL COMMENT 'Giá trị băm BCrypt, không lưu bản rõ',
  ho_ten           VARCHAR(100) NOT NULL,
  so_dien_thoai    VARCHAR(15)  NULL,
  email            VARCHAR(120) NULL,
  vai_tro          VARCHAR(30)  NULL COMMENT 'NULL khi chưa được duyệt',
  trang_thai       ENUM('CHO_DUYET','HOAT_DONG','TU_CHOI','KHOA') NOT NULL DEFAULT 'CHO_DUYET',
  nguoi_duyet_id   BIGINT       NULL,
  thoi_diem_duyet  DATETIME     NULL,
  ly_do_tu_choi    VARCHAR(255) NULL,
  token_version    INT          NOT NULL DEFAULT 0,
  created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_nguoi_dung PRIMARY KEY (id),
  CONSTRAINT uq_nguoi_dung_ten_dang_nhap UNIQUE (ten_dang_nhap),
  CONSTRAINT fk_nguoi_dung_vai_tro FOREIGN KEY (vai_tro) REFERENCES vai_tro(ma)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_nguoi_dung_nguoi_duyet FOREIGN KEY (nguoi_duyet_id) REFERENCES nguoi_dung(id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_nguoi_dung_email CHECK (email IS NULL OR email LIKE '%_@_%._%'),
  CONSTRAINT ck_nguoi_dung_sdt CHECK (so_dien_thoai IS NULL OR so_dien_thoai REGEXP '^0[0-9]{9}$')
) ENGINE=InnoDB;

CREATE INDEX idx_nguoi_dung_trang_thai ON nguoi_dung(trang_thai);

CREATE TABLE nguoi_dung_quyen (
  nguoi_dung_id  BIGINT      NOT NULL,
  ma_quyen       VARCHAR(50) NOT NULL,
  created_at     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_nguoi_dung_quyen PRIMARY KEY (nguoi_dung_id, ma_quyen),
  CONSTRAINT fk_ndq_nguoi_dung FOREIGN KEY (nguoi_dung_id) REFERENCES nguoi_dung(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_ndq_quyen FOREIGN KEY (ma_quyen) REFERENCES quyen(ma)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Căn hộ và diện tích theo ngày hiệu lực (BM-US-006, QD-05, QD-07, QD-09)
-- ---------------------------------------------------------------------
CREATE TABLE can_ho (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  ma_can_ho   VARCHAR(20)  NOT NULL,
  toa_nha     VARCHAR(20)  NOT NULL,
  tang        INT          NOT NULL,
  trang_thai  ENUM('HIEU_LUC','NGUNG') NOT NULL DEFAULT 'HIEU_LUC',
  ghi_chu     VARCHAR(255) NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_can_ho PRIMARY KEY (id),
  CONSTRAINT uq_can_ho_ma_can_ho UNIQUE (ma_can_ho),
  CONSTRAINT ck_can_ho_tang CHECK (tang BETWEEN 1 AND 100)
) ENGINE=InnoDB;

-- Khoảng hiệu lực [tu_ngay, den_ngay); den_ngay NULL = đang hiệu lực
CREATE TABLE dien_tich_can_ho (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  can_ho_id     BIGINT        NOT NULL,
  dien_tich     DECIMAL(8,2)  NOT NULL,
  tu_ngay       DATE          NOT NULL,
  den_ngay      DATE          NULL,
  nguoi_ghi_id  BIGINT        NULL,
  created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_dien_tich_can_ho PRIMARY KEY (id),
  CONSTRAINT uq_dien_tich_can_ho_tu_ngay UNIQUE (can_ho_id, tu_ngay),
  CONSTRAINT fk_dtch_can_ho FOREIGN KEY (can_ho_id) REFERENCES can_ho(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_dtch_nguoi_ghi FOREIGN KEY (nguoi_ghi_id) REFERENCES nguoi_dung(id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_dien_tich_duong CHECK (dien_tich > 0),
  CONSTRAINT ck_dien_tich_khoang_ngay CHECK (den_ngay IS NULL OR den_ngay > tu_ngay)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Hộ dân (BM-US-006). Mã hộ và mã căn là hai định danh riêng (QD-05).
-- Không xóa vật lý: dùng trang_thai NGUNG + ngay_ngung (AC-006D).
-- ---------------------------------------------------------------------
CREATE TABLE ho_dan (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  ma_ho          VARCHAR(20)  NOT NULL,
  ten_chu_ho     VARCHAR(100) NOT NULL,
  so_dien_thoai  VARCHAR(15)  NULL,
  can_ho_id      BIGINT       NOT NULL,
  ngay_bat_dau   DATE         NOT NULL,
  trang_thai     ENUM('HIEU_LUC','NGUNG') NOT NULL DEFAULT 'HIEU_LUC',
  ngay_ngung     DATE         NULL,
  ly_do_ngung    VARCHAR(255) NULL,
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_ho_dan PRIMARY KEY (id),
  CONSTRAINT uq_ho_dan_ma_ho UNIQUE (ma_ho),
  CONSTRAINT fk_ho_dan_can_ho FOREIGN KEY (can_ho_id) REFERENCES can_ho(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_ho_dan_sdt CHECK (so_dien_thoai IS NULL OR so_dien_thoai REGEXP '^0[0-9]{9}$'),
  CONSTRAINT ck_ho_dan_ngay_ngung CHECK (ngay_ngung IS NULL OR ngay_ngung >= ngay_bat_dau)
) ENGINE=InnoDB;

CREATE INDEX idx_ho_dan_ma_ho ON ho_dan(ma_ho);
CREATE INDEX idx_ho_dan_can_ho_trang_thai ON ho_dan(can_ho_id, trang_thai);

-- ---------------------------------------------------------------------
-- Nhật ký hoạt động (duyệt, từ chối, đổi vai trò, khóa, thao tác hộ/căn)
-- ---------------------------------------------------------------------
CREATE TABLE nhat_ky_hoat_dong (
  id                  BIGINT       NOT NULL AUTO_INCREMENT,
  nguoi_thuc_hien_id  BIGINT       NULL,
  hanh_dong           VARCHAR(50)  NOT NULL,
  doi_tuong           VARCHAR(50)  NOT NULL,
  doi_tuong_id        BIGINT       NULL,
  noi_dung            VARCHAR(500) NOT NULL,
  thoi_gian           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_nhat_ky_hoat_dong PRIMARY KEY (id),
  CONSTRAINT fk_nkhd_nguoi_thuc_hien FOREIGN KEY (nguoi_thuc_hien_id) REFERENCES nguoi_dung(id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_nhat_ky_doi_tuong ON nhat_ky_hoat_dong(doi_tuong, doi_tuong_id);
