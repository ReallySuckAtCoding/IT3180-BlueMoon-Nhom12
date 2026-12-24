package com.bluemoon.repository;

import com.bluemoon.model.HoDan;
import com.bluemoon.model.TrangThaiHieuLuc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HoDanRepository extends JpaRepository<HoDan, Long> {

    boolean existsByMaHo(String maHo);

    long countByTrangThai(TrangThaiHieuLuc trangThai);

    Optional<HoDan> findFirstByCanHoIdAndTrangThai(Long canHoId, TrangThaiHieuLuc trangThai);

    List<HoDan> findByCanHoIdOrderByNgayBatDauDesc(Long canHoId);

    /**
     * LG-10 (Sprint 5): hộ thực sự cư trú ở căn tại một ngày, theo khoảng [ngayBatDau, ngayNgung).
     * Khác trạng thái HIEU_LUC: hộ ngừng với ngày tương lai vẫn đang cư trú tới hết ngày trước ngày ngừng.
     */
    @Query("select h from HoDan h where h.canHo.id = :canHoId and h.ngayBatDau <= :ngay and (h.ngayNgung is null or h.ngayNgung > :ngay) order by h.ngayBatDau desc")
    List<HoDan> cuTruTai(@Param("canHoId") Long canHoId, @Param("ngay") java.time.LocalDate ngay);

    /** Số căn có ít nhất một hộ cư trú tại ngày (dùng cho số căn trống trên Trang chủ). */
    @Query("select count(distinct h.canHo.id) from HoDan h where h.canHo.trangThai = com.bluemoon.model.TrangThaiHieuLuc.HIEU_LUC and h.ngayBatDau <= :ngay and (h.ngayNgung is null or h.ngayNgung > :ngay)")
    long demCanCoHoCuTruTai(@Param("ngay") java.time.LocalDate ngay);

    @Query("""
            select h from HoDan h join h.canHo c
            where (:trangThai is null or h.trangThai = :trangThai)
              and (:tuKhoa is null or lower(h.maHo) like lower(concat('%', :tuKhoa, '%'))
                   or lower(c.maCanHo) like lower(concat('%', :tuKhoa, '%'))
                   or lower(h.tenChuHo) like lower(concat('%', :tuKhoa, '%')))
            """)
    Page<HoDan> timKiem(@Param("trangThai") TrangThaiHieuLuc trangThai,
                        @Param("tuKhoa") String tuKhoa,
                        Pageable pageable);
}
