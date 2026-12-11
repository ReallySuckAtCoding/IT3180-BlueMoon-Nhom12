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
