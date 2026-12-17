package com.bluemoon.repository;

import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.TrangThaiBangKe;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface BangKeThuRepository extends JpaRepository<BangKeThu, Long> {

    @Query("select b from BangKeThu b join fetch b.hoDan h join fetch h.canHo where b.ky = :ky order by h.maHo")
    List<BangKeThu> theoKy(@Param("ky") LocalDate ky);

    Optional<BangKeThu> findByHoDanIdAndKy(Long hoDanId, LocalDate ky);

    /** Khóa các dự thảo của kỳ khi phát hành để hai người phát hành cùng lúc không tạo hai mã. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BangKeThu b where b.ky = :ky and b.trangThai = :tt order by b.id")
    List<BangKeThu> khoaTheoKyVaTrangThai(@Param("ky") LocalDate ky, @Param("tt") TrangThaiBangKe tt);

    /** Khóa dòng bảng kê khi thu tiền: hai người thu cùng lúc thì người sau chờ rồi thấy Đã nộp (AC-015D). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BangKeThu b where b.id = :id")
    Optional<BangKeThu> khoa(@Param("id") Long id);

    @Query("""
            select b from BangKeThu b join b.hoDan h join h.canHo c
            where b.trangThai in :dsTrangThai
              and (:ky is null or b.ky = :ky)
              and (:tuKhoa is null or lower(h.maHo) like lower(concat('%', :tuKhoa, '%'))
                   or lower(c.maCanHo) like lower(concat('%', :tuKhoa, '%'))
                   or lower(h.tenChuHo) like lower(concat('%', :tuKhoa, '%'))
                   or lower(b.maBangKe) like lower(concat('%', :tuKhoa, '%')))
            """)
    Page<BangKeThu> timKiem(@Param("dsTrangThai") Collection<TrangThaiBangKe> dsTrangThai, @Param("ky") LocalDate ky,
                            @Param("tuKhoa") String tuKhoa, Pageable pageable);

    @Query("select distinct b.ky from BangKeThu b order by b.ky desc")
    List<LocalDate> cacKy();

    long countByKyAndTrangThai(LocalDate ky, TrangThaiBangKe trangThai);
}
