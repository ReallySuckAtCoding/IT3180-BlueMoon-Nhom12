-- =====================================================================
-- BlueMoon Nhóm 12 - Migration CSDL Sprint 2 (MySQL 8), chạy SAU schema_sprint1.sql + seed_sprint1.sql
-- Phạm vi: BM-US-007 (nhân khẩu), 008 (biến động, cư trú theo khoảng), 009 (tạm trú/tạm vắng),
--          011 (loại phí, biểu phí theo ngày hiệu lực), 012 (đợt đóng góp tự nguyện).
-- Task: S2-02 (Hoàng Phúc Bảo phụ trách theo sheet). Bản dự thảo để nhóm rà soát.
-- Chỉ CREATE bảng mới + INSERT quyền mới: không ALTER/DROP bảng Sprint 1, không mất dữ liệu demo.
-- Quy ước giữ nguyên Sprint 1: snake_case không dấu, id, created_at/updated_at, FK ghi rõ ON DELETE,
-- khoảng hiệu lực [tu_ngay, den_ngay) với den_ngay NULL = còn hiệu lực (QD-07), tiền DECIMAL (QD-09).
-- =====================================================================
SET NAMES utf8mb4;
SET time_zone = '+07:00';
USE bluemoon_db;

-- ---------------------------------------------------------------------
-- Quyền mới cho khoản thu (US-011, US-012). HO_DAN_XEM/HO_DAN_SUA dùng tiếp cho nhân khẩu và cư trú
-- (Ma_tran_quyen: "Hộ nhân khẩu và cư trú" – tách quyền xem/sửa).
-- ---------------------------------------------------------------------
UPDATE quyen SET ten = 'Xem hộ, căn hộ, nhân khẩu và cư trú',
                 mo_ta = 'Tra cứu hộ, căn hộ, nhân khẩu, biến động, tạm trú/tạm vắng' WHERE ma = 'HO_DAN_XEM';
UPDATE quyen SET ten = 'Tạo/sửa hộ, căn hộ, nhân khẩu và cư trú',
                 mo_ta = 'Thêm/sửa hộ, căn hộ, nhân khẩu; ghi biến động, tạm trú/tạm vắng' WHERE ma = 'HO_DAN_SUA';
INSERT INTO quyen (ma, ten, mo_ta) VALUES
 ('KHOAN_THU_XEM', 'Xem biểu phí và đợt đóng góp', 'Xem loại phí, phiên bản biểu phí, đợt đóng góp tự nguyện'),
 ('KHOAN_THU_CAU_HINH', 'Cấu hình biểu phí và đợt đóng góp', 'Thêm phiên bản biểu phí; tạo, kết thúc, xóa đợt đóng góp');

-- ---------------------------------------------------------------------
-- Nhân khẩu (BM-US-007, QD-06). Liên kết hộ nằm ở cu_tru để không mất lịch sử khi sửa hồ sơ (AC-007C).
-- so_dinh_danh (CCCD) tùy chọn – không ép trẻ em có CCCD – nhưng không trùng khi có (AC-007B).
-- ---------------------------------------------------------------------
CREATE TABLE nhan_khau (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  ma_nhan_khau   VARCHAR(20)  NULL COMMENT 'NKxxxxx, sinh từ id ngay sau khi lưu',
  ho_ten         VARCHAR(100) NOT NULL,
  ngay_sinh      DATE         NOT NULL,
  gioi_tinh      ENUM('NAM','NU','KHAC') NOT NULL,
  so_dinh_danh   VARCHAR(12)  NULL,
  nghe_nghiep    VARCHAR(100) NULL,
  ngay_ghi_nhan  DATE         NOT NULL,
  ghi_chu        VARCHAR(255) NULL,
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_nhan_khau PRIMARY KEY (id),
  CONSTRAINT uq_nhan_khau_ma_nhan_khau UNIQUE (ma_nhan_khau),
  CONSTRAINT uq_nhan_khau_so_dinh_danh UNIQUE (so_dinh_danh),
  CONSTRAINT ck_nhan_khau_dinh_danh CHECK (so_dinh_danh IS NULL OR so_dinh_danh REGEXP '^[0-9]{12}$'),
  CONSTRAINT ck_nhan_khau_ngay_sinh CHECK (ngay_sinh <= ngay_ghi_nhan)
) ENGINE=InnoDB;

CREATE INDEX idx_nhan_khau_ho_ten ON nhan_khau(ho_ten);

-- ---------------------------------------------------------------------
-- Cư trú người–hộ theo khoảng [tu_ngay, den_ngay) (BM-US-008, QD-07).
-- Chuyển đi từ D: den_ngay = D. Không ghi đè: khoảng mới là dòng mới.
-- ---------------------------------------------------------------------
CREATE TABLE cu_tru (
  id            BIGINT      NOT NULL AUTO_INCREMENT,
  nhan_khau_id  BIGINT      NOT NULL,
  ho_dan_id     BIGINT      NOT NULL,
  quan_he       ENUM('CHU_HO','VO_CHONG','CON','CHA_ME','ANH_CHI_EM','ONG_BA','CHAU','KHAC') NOT NULL,
  tu_ngay       DATE        NOT NULL,
  den_ngay      DATE        NULL,
  created_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_cu_tru PRIMARY KEY (id),
  CONSTRAINT fk_cu_tru_nhan_khau FOREIGN KEY (nhan_khau_id) REFERENCES nhan_khau(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_cu_tru_ho_dan FOREIGN KEY (ho_dan_id) REFERENCES ho_dan(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_cu_tru_khoang_ngay CHECK (den_ngay IS NULL OR den_ngay > tu_ngay)
) ENGINE=InnoDB;

CREATE INDEX idx_cu_tru_ho_dan_tu_ngay ON cu_tru(ho_dan_id, tu_ngay);
CREATE INDEX idx_cu_tru_nhan_khau_tu_ngay ON cu_tru(nhan_khau_id, tu_ngay);

-- ---------------------------------------------------------------------
-- Sổ biến động nhân khẩu (BM-US-008): chỉ thêm, không sửa/xóa
-- ---------------------------------------------------------------------
CREATE TABLE bien_dong_nhan_khau (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  nhan_khau_id   BIGINT       NOT NULL,
  loai           ENUM('GHI_NHAN_BAN_DAU','CHUYEN_DEN','CHUYEN_DI','DOI_QUAN_HE') NOT NULL,
  ngay_hieu_luc  DATE         NOT NULL,
  ho_cu_id       BIGINT       NULL,
  ho_moi_id      BIGINT       NULL,
  quan_he_cu     ENUM('CHU_HO','VO_CHONG','CON','CHA_ME','ANH_CHI_EM','ONG_BA','CHAU','KHAC') NULL,
  quan_he_moi    ENUM('CHU_HO','VO_CHONG','CON','CHA_ME','ANH_CHI_EM','ONG_BA','CHAU','KHAC') NULL,
  ly_do          VARCHAR(255) NULL,
  nguoi_ghi_id   BIGINT       NULL,
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_bien_dong_nhan_khau PRIMARY KEY (id),
  CONSTRAINT fk_bdnk_nhan_khau FOREIGN KEY (nhan_khau_id) REFERENCES nhan_khau(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_bdnk_ho_cu FOREIGN KEY (ho_cu_id) REFERENCES ho_dan(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_bdnk_ho_moi FOREIGN KEY (ho_moi_id) REFERENCES ho_dan(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_bdnk_nguoi_ghi FOREIGN KEY (nguoi_ghi_id) REFERENCES nguoi_dung(id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_bien_dong_nhan_khau_ngay ON bien_dong_nhan_khau(nhan_khau_id, ngay_hieu_luc);

-- ---------------------------------------------------------------------
-- Tạm trú / tạm vắng theo khoảng [tu_ngay, den_ngay) (BM-US-009). Không xóa, chỉ kết thúc.
-- ---------------------------------------------------------------------
CREATE TABLE tam_tru_tam_vang (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  nhan_khau_id  BIGINT       NOT NULL,
  ho_dan_id     BIGINT       NOT NULL COMMENT 'Hộ của nhân khẩu tại ngày bắt đầu',
  loai          ENUM('TAM_TRU','TAM_VANG') NOT NULL,
  tu_ngay       DATE         NOT NULL,
  den_ngay      DATE         NULL,
  dia_chi       VARCHAR(255) NOT NULL COMMENT 'Tạm trú: nơi thường trú gốc; tạm vắng: nơi đến',
  ly_do         VARCHAR(255) NOT NULL,
  nguoi_ghi_id  BIGINT       NULL,
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_tam_tru_tam_vang PRIMARY KEY (id),
  CONSTRAINT fk_ttv_nhan_khau FOREIGN KEY (nhan_khau_id) REFERENCES nhan_khau(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_ttv_ho_dan FOREIGN KEY (ho_dan_id) REFERENCES ho_dan(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_ttv_nguoi_ghi FOREIGN KEY (nguoi_ghi_id) REFERENCES nguoi_dung(id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_ttv_khoang_ngay CHECK (den_ngay IS NULL OR den_ngay > tu_ngay)
) ENGINE=InnoDB;

CREATE INDEX idx_tam_tru_tam_vang_nhan_khau ON tam_tru_tam_vang(nhan_khau_id, tu_ngay);
CREATE INDEX idx_tam_tru_tam_vang_loai ON tam_tru_tam_vang(loai);

-- ---------------------------------------------------------------------
-- Loại phí bắt buộc và biểu phí theo ngày hiệu lực (BM-US-011, MH-01, QD-08, QD-09)
-- Đổi giá = thêm phiên bản mới; phiên bản cũ chỉ được đóng den_ngay (AC-011C).
-- ---------------------------------------------------------------------
CREATE TABLE loai_phi (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  ma          VARCHAR(30)  NOT NULL,
  ten         VARCHAR(100) NOT NULL,
  cach_tinh   ENUM('THEO_M2','THEO_HO') NOT NULL,
  mo_ta       VARCHAR(255) NULL,
  created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_loai_phi PRIMARY KEY (id),
  CONSTRAINT uq_loai_phi_ma UNIQUE (ma)
) ENGINE=InnoDB;

CREATE TABLE bieu_phi (
  id            BIGINT         NOT NULL AUTO_INCREMENT,
  loai_phi_id   BIGINT         NOT NULL,
  don_gia       DECIMAL(12,2)  NOT NULL COMMENT 'VNĐ/m²/tháng hoặc VNĐ/hộ/tháng theo loai_phi.cach_tinh',
  tu_ngay       DATE           NOT NULL,
  den_ngay      DATE           NULL COMMENT 'Không gồm ngày này; NULL = áp dụng đến khi có phiên bản mới',
  ghi_chu       VARCHAR(255)   NULL,
  nguoi_tao_id  BIGINT         NULL,
  created_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_bieu_phi PRIMARY KEY (id),
  CONSTRAINT uq_bieu_phi_loai_tu_ngay UNIQUE (loai_phi_id, tu_ngay),
  CONSTRAINT fk_bieu_phi_loai_phi FOREIGN KEY (loai_phi_id) REFERENCES loai_phi(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_bieu_phi_nguoi_tao FOREIGN KEY (nguoi_tao_id) REFERENCES nguoi_dung(id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_bieu_phi_don_gia CHECK (don_gia > 0),
  CONSTRAINT ck_bieu_phi_khoang_ngay CHECK (den_ngay IS NULL OR den_ngay > tu_ngay)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Đợt đóng góp tự nguyện (BM-US-012, MH-02, QD-11). Không có cột/bảng nợ nào gắn với đợt (AC-012B).
-- ---------------------------------------------------------------------
CREATE TABLE dot_dong_gop (
  id                     BIGINT        NOT NULL AUTO_INCREMENT,
  ma_dot                 VARCHAR(20)   NULL COMMENT 'DOT-yyyy-nn, hệ thống sinh ngay sau khi lưu',
  ten                    VARCHAR(150)  NOT NULL,
  muc_dich               VARCHAR(1000) NOT NULL,
  tu_ngay                DATE          NOT NULL,
  den_ngay               DATE          NOT NULL COMMENT 'Ngày kết thúc dự kiến, tính cả ngày này',
  trang_thai             ENUM('DANG_MO','DA_KET_THUC') NOT NULL DEFAULT 'DANG_MO',
  ngay_ket_thuc_thuc_te  DATE          NULL,
  nguoi_tao_id           BIGINT        NULL,
  created_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_dot_dong_gop PRIMARY KEY (id),
  CONSTRAINT uq_dot_dong_gop_ma_dot UNIQUE (ma_dot),
  CONSTRAINT fk_ddg_nguoi_tao FOREIGN KEY (nguoi_tao_id) REFERENCES nguoi_dung(id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_ddg_khoang_ngay CHECK (den_ngay >= tu_ngay)
) ENGINE=InnoDB;

CREATE INDEX idx_dot_dong_gop_trang_thai ON dot_dong_gop(trang_thai);

-- Giao dịch đóng góp: Sprint 2 chỉ tạo bảng để chặn xóa đợt đã có giao dịch (AC-012C).
-- API ghi nhận (MH-06, BM-US-016) và phiếu thu thuộc Sprint 3.
CREATE TABLE giao_dich_dong_gop (
  id               BIGINT         NOT NULL AUTO_INCREMENT,
  dot_dong_gop_id  BIGINT         NOT NULL,
  ho_dan_id        BIGINT         NOT NULL,
  so_tien          DECIMAL(14,0)  NOT NULL,
  thoi_diem_nop    DATETIME       NOT NULL,
  ma_thao_tac      VARCHAR(40)    NOT NULL COMMENT 'Chống gửi lặp (AC-016C)',
  nguoi_thu_id     BIGINT         NULL,
  created_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_giao_dich_dong_gop PRIMARY KEY (id),
  CONSTRAINT uq_giao_dich_dong_gop_ma_thao_tac UNIQUE (ma_thao_tac),
  CONSTRAINT fk_gddg_dot FOREIGN KEY (dot_dong_gop_id) REFERENCES dot_dong_gop(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_gddg_ho_dan FOREIGN KEY (ho_dan_id) REFERENCES ho_dan(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_gddg_nguoi_thu FOREIGN KEY (nguoi_thu_id) REFERENCES nguoi_dung(id)
    ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT ck_gddg_so_tien CHECK (so_tien > 0)
) ENGINE=InnoDB;

CREATE INDEX idx_giao_dich_dong_gop_dot ON giao_dich_dong_gop(dot_dong_gop_id);
