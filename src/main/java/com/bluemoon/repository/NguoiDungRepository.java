package com.bluemoon.repository;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiTaiKhoan;
import com.bluemoon.model.VaiTro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {

    Optional<NguoiDung> findByTenDangNhap(String tenDangNhap);

    boolean existsByTenDangNhap(String tenDangNhap);

    long countByVaiTroAndTrangThai(VaiTro vaiTro, TrangThaiTaiKhoan trangThai);

    long countByTrangThai(TrangThaiTaiKhoan trangThai);

    @Query("""
            select n from NguoiDung n
            where (:trangThai is null or n.trangThai = :trangThai)
              and (:tuKhoa is null or lower(n.tenDangNhap) like lower(concat('%', :tuKhoa, '%'))
                   or lower(n.hoTen) like lower(concat('%', :tuKhoa, '%')))
            """)
    Page<NguoiDung> timKiem(@Param("trangThai") TrangThaiTaiKhoan trangThai,
                            @Param("tuKhoa") String tuKhoa,
                            Pageable pageable);
}
