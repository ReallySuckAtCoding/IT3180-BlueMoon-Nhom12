package com.bluemoon.repository;

import com.bluemoon.model.Quyen;
import com.bluemoon.model.ThongBaoUngDung;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface ThongBaoUngDungRepository extends JpaRepository<ThongBaoUngDung, Long> {

    boolean existsByKhoaChongTrung(String khoa);

    @Query("""
            select t from ThongBaoUngDung t
            where (:tatCa = true or t.quyenNhan in :dsQuyen)
              and (:loai is null or t.loai = :loai)
              and (:chuaDoc = false or not exists (select d.id from ThongBaoDaDoc d where d.thongBaoId = t.id and d.nguoiDungId = :nguoiDungId))
            order by t.thoiDiemTao desc, t.id desc
            """)
    Page<ThongBaoUngDung> cuaNguoiDung(@Param("tatCa") boolean tatCa, @Param("dsQuyen") Collection<Quyen> dsQuyen,
                                       @Param("loai") String loai, @Param("chuaDoc") boolean chuaDoc,
                                       @Param("nguoiDungId") Long nguoiDungId, Pageable pageable);
}
