package com.bluemoon.repository;

import com.bluemoon.model.KetQuaThaoTac;
import com.bluemoon.model.NhatKyKiemToan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Sprint 5 – audit log. Kế thừa Repository (không phải JpaRepository) nên KHÔNG có save-để-sửa, delete, deleteAll:
 * mã nguồn không có đường nào sửa hoặc xóa bản ghi kiểm toán.
 */
public interface NhatKyKiemToanRepository extends Repository<NhatKyKiemToan, Long> {

    NhatKyKiemToan save(NhatKyKiemToan nk);

    long count();

    List<NhatKyKiemToan> findByDoiTuongAndDoiTuongIdOrderByIdDesc(String doiTuong, Long doiTuongId);

    @Query("""
            select n from NhatKyKiemToan n
            where (:loai is null or n.loaiThaoTac = :loai)
              and (:doiTuong is null or n.doiTuong = :doiTuong)
              and (:ketQua is null or n.ketQua = :ketQua)
              and (:tenDangNhap is null or n.tenDangNhap = :tenDangNhap)
              and (:tu is null or n.thoiDiem >= :tu)
              and (:den is null or n.thoiDiem < :den)
            order by n.id desc
            """)
    Page<NhatKyKiemToan> timKiem(@Param("loai") String loai, @Param("doiTuong") String doiTuong,
                                 @Param("ketQua") KetQuaThaoTac ketQua, @Param("tenDangNhap") String tenDangNhap,
                                 @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den, Pageable pageable);
}
