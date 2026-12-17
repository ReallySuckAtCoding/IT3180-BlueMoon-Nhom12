package com.bluemoon.repository;

import com.bluemoon.model.BieuPhi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;

public interface BieuPhiRepository extends JpaRepository<BieuPhi, Long> {

    List<BieuPhi> findByLoaiPhiIdOrderByTuNgayDesc(Long loaiPhiId);

    /** Khóa các phiên bản cùng loại khi thêm phiên bản mới để hai người lưu cùng lúc không tạo khoảng chồng. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BieuPhi b where b.loaiPhi.id = :loaiPhiId order by b.tuNgay")
    List<BieuPhi> khoaTheoLoai(@Param("loaiPhiId") Long loaiPhiId);
}
