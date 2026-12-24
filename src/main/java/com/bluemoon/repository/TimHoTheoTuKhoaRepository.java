package com.bluemoon.repository;

import com.bluemoon.model.HoDan;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Sprint 5 – LG-25: tìm hộ theo từ khóa cho Tra cứu khoản thu (MH-08), từ khóa đã thoát bằng {@link TimKiemLike#thoat}.
 * Tách riêng khỏi HoDanRepository (thuộc phần hộ dân) để không sửa màn hình Hộ dân – lỗi tìm % ở đó là LG-13,
 * ngoài phạm vi Sprint 5. Sprint sau có thể cho HoDanRepository dùng chung câu truy vấn này.
 */
public interface TimHoTheoTuKhoaRepository extends Repository<HoDan, Long> {

    @Query("""
            select h from HoDan h join h.canHo c
            where lower(h.maHo) like lower(concat('%', :tuKhoa, '%')) escape '!'
               or lower(c.maCanHo) like lower(concat('%', :tuKhoa, '%')) escape '!'
               or lower(h.tenChuHo) like lower(concat('%', :tuKhoa, '%')) escape '!'
            """)
    List<HoDan> tim(@Param("tuKhoa") String tuKhoaDaThoat);
}
