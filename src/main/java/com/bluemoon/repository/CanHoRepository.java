package com.bluemoon.repository;

import com.bluemoon.model.CanHo;
import com.bluemoon.model.TrangThaiHieuLuc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CanHoRepository extends JpaRepository<CanHo, Long> {

    boolean existsByMaCanHo(String maCanHo);

    long countByTrangThai(TrangThaiHieuLuc trangThai);

    @Query("""
            select c from CanHo c
            where (:trangThai is null or c.trangThai = :trangThai)
              and (:tuKhoa is null or lower(c.maCanHo) like lower(concat('%', :tuKhoa, '%'))
                   or lower(c.toaNha) like lower(concat('%', :tuKhoa, '%')))
              and (:conTrong = false or not exists (
                   select h.id from HoDan h where h.canHo = c and h.trangThai = com.bluemoon.model.TrangThaiHieuLuc.HIEU_LUC))
            """)
    Page<CanHo> timKiem(@Param("trangThai") TrangThaiHieuLuc trangThai,
                        @Param("tuKhoa") String tuKhoa,
                        @Param("conTrong") boolean conTrong,
                        Pageable pageable);
}
