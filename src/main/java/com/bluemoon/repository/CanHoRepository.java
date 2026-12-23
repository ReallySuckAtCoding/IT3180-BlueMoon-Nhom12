package com.bluemoon.repository;

import com.bluemoon.model.CanHo;
import com.bluemoon.model.TrangThaiHieuLuc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CanHoRepository extends JpaRepository<CanHo, Long> {

    /** LG-10 (Sprint 5): khóa dòng căn hộ khi tạo hộ để hai yêu cầu đồng thời không cùng chen vào một căn. */
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CanHo c where c.id = :id")
    java.util.Optional<CanHo> khoa(@Param("id") Long id);

    boolean existsByMaCanHo(String maCanHo);

    long countByTrangThai(TrangThaiHieuLuc trangThai);

    @Query("""
            select c from CanHo c
            where (:trangThai is null or c.trangThai = :trangThai)
              and (:tuKhoa is null or lower(c.maCanHo) like lower(concat('%', :tuKhoa, '%'))
                   or lower(c.toaNha) like lower(concat('%', :tuKhoa, '%')))
              and (:conTrong = false or not exists (
                   select h.id from HoDan h where h.canHo = c and (h.ngayNgung is null or h.ngayNgung > current_date)))
            """)
    Page<CanHo> timKiem(@Param("trangThai") TrangThaiHieuLuc trangThai,
                        @Param("tuKhoa") String tuKhoa,
                        @Param("conTrong") boolean conTrong,
                        Pageable pageable);
}
