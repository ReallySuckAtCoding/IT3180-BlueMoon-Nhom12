package com.bluemoon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Phân bổ tiền của giao dịch về từng dòng phải thu (AC-015A). Dòng còn thiếu = phải thu – tổng phân bổ (QD-14). */
@Entity
@Table(name = "phan_bo_thu_phi")
@Getter
@Setter
@NoArgsConstructor
public class PhanBoThuPhi extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "giao_dich_id", nullable = false)
    private GiaoDichThuPhi giaoDich;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "dong_phai_thu_id", nullable = false)
    private DongPhaiThu dongPhaiThu;

    @Column(name = "so_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal soTien;
}
