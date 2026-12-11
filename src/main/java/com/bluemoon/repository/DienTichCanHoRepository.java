package com.bluemoon.repository;

import com.bluemoon.model.DienTichCanHo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DienTichCanHoRepository extends JpaRepository<DienTichCanHo, Long> {

    List<DienTichCanHo> findByCanHoIdOrderByTuNgayDesc(Long canHoId);

    Optional<DienTichCanHo> findFirstByCanHoIdAndDenNgayIsNull(Long canHoId);
}
