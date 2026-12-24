package com.bluemoon.repository;

import com.bluemoon.model.LoaiTamTruTamVang;
import com.bluemoon.model.TamTruTamVang;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TamTruTamVangRepository extends JpaRepository<TamTruTamVang, Long> {

    List<TamTruTamVang> findByNhanKhauIdOrderByTuNgayDesc(Long nhanKhauId);

    @Query("""
            select t from TamTruTamVang t join t.nhanKhau n
            where (:loai is null or t.loai = :loai)
              and (:nhanKhauId is null or n.id = :nhanKhauId)
              and (:tuKhoa is null or lower(n.hoTen) like lower(concat('%', :tuKhoa, '%'))
                   or lower(n.maNhanKhau) like lower(concat('%', :tuKhoa, '%'))
                   or lower(t.hoDan.maHo) like lower(concat('%', :tuKhoa, '%')))
              and (:ngay is null or (t.tuNgay <= :ngay and (t.denNgay is null or t.denNgay >= :ngay)))
            """)
    Page<TamTruTamVang> timKiem(@Param("loai") LoaiTamTruTamVang loai, @Param("nhanKhauId") Long nhanKhauId,
                                @Param("tuKhoa") String tuKhoa, @Param("ngay") LocalDate ngay, Pageable pageable);
}
