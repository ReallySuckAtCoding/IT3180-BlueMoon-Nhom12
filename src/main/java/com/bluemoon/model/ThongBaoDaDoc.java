package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Sprint 5 – đánh dấu đã đọc thông báo, theo từng người dùng. */
@Entity
@Table(name = "thong_bao_da_doc", uniqueConstraints = @UniqueConstraint(name = "uq_tbdd", columnNames = {"thong_bao_id", "nguoi_dung_id"}))
@Getter
@Setter
@NoArgsConstructor
public class ThongBaoDaDoc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "thong_bao_id", nullable = false)
    private Long thongBaoId;

    @Column(name = "nguoi_dung_id", nullable = false)
    private Long nguoiDungId;

    @Column(name = "thoi_diem_doc", nullable = false)
    private LocalDateTime thoiDiemDoc;
}
