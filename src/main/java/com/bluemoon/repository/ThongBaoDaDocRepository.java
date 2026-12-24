package com.bluemoon.repository;

import com.bluemoon.model.ThongBaoDaDoc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ThongBaoDaDocRepository extends JpaRepository<ThongBaoDaDoc, Long> {
    boolean existsByThongBaoIdAndNguoiDungId(Long thongBaoId, Long nguoiDungId);

    List<ThongBaoDaDoc> findByNguoiDungIdAndThongBaoIdIn(Long nguoiDungId, Collection<Long> thongBaoIds);
}
