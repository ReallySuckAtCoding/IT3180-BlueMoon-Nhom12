package com.bluemoon.repository;

import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.TrangThaiBangKe;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Sprint 5 – Phần 04: truy vấn chỉ đọc bảng kê cho Trang chủ và thông báo quá hạn.
 * Tách khỏi BangKeThuRepository (thuộc phần kỳ thu) để không sửa chung một file.
 */
public interface ThongKeBangKeRepository extends Repository<BangKeThu, Long> {

    /** Bảng kê đã phát hành, chưa nộp, hạn nộp trước ngày cho trước (quá hạn từ hạn nộp + 1 ngày, D16). */
    @Query("select b from BangKeThu b join fetch b.hoDan h join fetch h.canHo where b.trangThai = :tt and b.hanNop < :ngay order by b.hanNop, h.maHo")
    List<BangKeThu> quaHan(@Param("tt") TrangThaiBangKe daPhatHanh, @Param("ngay") LocalDate ngay);

    @Query("select max(b.ky) from BangKeThu b where b.trangThai <> com.bluemoon.model.TrangThaiBangKe.DU_THAO and b.ky <= :ky")
    LocalDate kyPhatHanhGanNhat(@Param("ky") LocalDate ky);
}
