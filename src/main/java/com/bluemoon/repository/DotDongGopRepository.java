package com.bluemoon.repository;

import com.bluemoon.model.DotDongGop;
import com.bluemoon.model.TrangThaiDotDongGop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DotDongGopRepository extends JpaRepository<DotDongGop, Long> {

    @Query("select d.maDot from DotDongGop d where d.maDot like concat(:tienTo, '%')")
    List<String> maDotTheoTienTo(@Param("tienTo") String tienTo);

    @Query("""
            select d from DotDongGop d
            where (:trangThai is null or d.trangThai = :trangThai)
              and (:tuKhoa is null or lower(d.ten) like lower(concat('%', :tuKhoa, '%'))
                   or lower(d.maDot) like lower(concat('%', :tuKhoa, '%')))
            """)
    Page<DotDongGop> timKiem(@Param("trangThai") TrangThaiDotDongGop trangThai, @Param("tuKhoa") String tuKhoa,
                             Pageable pageable);

    /** LG-20 (Sprint 5): các đợt cùng tên (không phân biệt hoa thường) để kiểm tra trùng khoảng ngày. */
    @Query("select d from DotDongGop d where lower(trim(d.ten)) = lower(:ten)")
    List<DotDongGop> cungTen(@Param("ten") String tenDaChuanHoa);

    /** Khóa đợt khi ghi nhận đóng góp: tuần tự hóa với Kết thúc đợt và gửi lặp cùng mã thao tác (AC-016C, AC-016D). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DotDongGop d where d.id = :id")
    Optional<DotDongGop> khoa(@Param("id") Long id);
}
