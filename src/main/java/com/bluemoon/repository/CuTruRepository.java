package com.bluemoon.repository;

import com.bluemoon.model.CuTru;
import com.bluemoon.model.QuanHeChuHo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CuTruRepository extends JpaRepository<CuTru, Long> {

    List<CuTru> findByNhanKhauIdOrderByTuNgayAsc(Long nhanKhauId);

    /** Thành viên hộ tại ngày D: tuNgay ≤ D < denNgay (AC-008C). */
    @Query("""
            select c from CuTru c join fetch c.nhanKhau n
            where c.hoDan.id = :hoDanId and c.tuNgay <= :ngay and (c.denNgay is null or c.denNgay > :ngay)
            order by case when c.quanHe = com.bluemoon.model.QuanHeChuHo.CHU_HO then 0 else 1 end, n.ngaySinh
            """)
    List<CuTru> thanhVienTai(@Param("hoDanId") Long hoDanId, @Param("ngay") LocalDate ngay);

    /** Các bản ghi cùng hộ, cùng quan hệ, chồng lên khoảng [tu, den) – dùng chặn hai chủ hộ cùng lúc. */
    @Query("""
            select c from CuTru c
            where c.hoDan.id = :hoDanId and c.quanHe = :quanHe and c.nhanKhau.id <> :nhanKhauId
              and (c.denNgay is null or c.denNgay > :tu)
            """)
    List<CuTru> cungQuanHeTuNgay(@Param("hoDanId") Long hoDanId, @Param("quanHe") QuanHeChuHo quanHe,
                                 @Param("nhanKhauId") Long nhanKhauId, @Param("tu") LocalDate tu);

    long countByHoDanIdAndDenNgayIsNull(Long hoDanId);
}
