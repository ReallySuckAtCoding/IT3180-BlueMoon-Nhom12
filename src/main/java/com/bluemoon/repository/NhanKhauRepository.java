package com.bluemoon.repository;

import com.bluemoon.model.NhanKhau;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface NhanKhauRepository extends JpaRepository<NhanKhau, Long> {

    boolean existsBySoDinhDanh(String soDinhDanh);

    /** Khóa hồ sơ nhân khẩu trong giao dịch ghi biến động/tạm trú để hai người ghi cùng lúc không tạo khoảng chồng. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from NhanKhau n where n.id = :id")
    Optional<NhanKhau> khoa(@Param("id") Long id);

    boolean existsBySoDinhDanhAndIdNot(String soDinhDanh, Long id);

    /**
     * LG-16 (Sprint 5): :tuKhoa phải được thoát bằng TimKiemLike.thoat (ký tự thoát '!') để % và _ tìm đúng nghĩa đen.
     * Tìm nhân khẩu theo tên/mã/định danh; lọc theo hộ và trạng thái cư trú tại ngày cho trước.
     * dangCuTru: null = tất cả, true = đang thuộc một hộ tại ngày, false = không thuộc hộ nào tại ngày.
     */
    @Query("""
            select n from NhanKhau n
            where (:tuKhoa is null or lower(n.hoTen) like lower(concat('%', :tuKhoa, '%')) escape '!'
                   or lower(n.maNhanKhau) like lower(concat('%', :tuKhoa, '%')) escape '!'
                   or n.soDinhDanh like concat('%', :tuKhoa, '%') escape '!')
              and (:hoDanId is null or exists (select c from CuTru c where c.nhanKhau = n and c.hoDan.id = :hoDanId
                     and c.tuNgay <= :ngay and (c.denNgay is null or c.denNgay > :ngay)))
              and (:dangCuTru is null
                   or (:dangCuTru = true and exists (select c from CuTru c where c.nhanKhau = n
                         and c.tuNgay <= :ngay and (c.denNgay is null or c.denNgay > :ngay)))
                   or (:dangCuTru = false and not exists (select c from CuTru c where c.nhanKhau = n
                         and c.tuNgay <= :ngay and (c.denNgay is null or c.denNgay > :ngay))))
            """)
    Page<NhanKhau> timKiem(@Param("tuKhoa") String tuKhoa, @Param("hoDanId") Long hoDanId,
                           @Param("dangCuTru") Boolean dangCuTru, @Param("ngay") LocalDate ngay, Pageable pageable);
}
