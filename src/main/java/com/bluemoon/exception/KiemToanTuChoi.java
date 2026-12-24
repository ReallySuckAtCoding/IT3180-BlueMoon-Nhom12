package com.bluemoon.exception;

import com.bluemoon.dto.PhanHoiLoi;
import com.bluemoon.model.KetQuaThaoTac;
import com.bluemoon.service.kiemtoan.KiemToanService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Sprint 5 – Audit log (Phần 01): yêu cầu GHI (POST/PUT/PATCH/DELETE) bị từ chối quyền được ghi vào nhật ký kiểm toán
 * với kết quả TU_CHOI. Phản hồi giữ đúng dạng 403 KHONG_CO_QUYEN như XuLyLoiChung. Yêu cầu đọc (GET) không ghi để tránh nhiễu.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class KiemToanTuChoi {
    private final KiemToanService kiemToan;

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<PhanHoiLoi> tuChoi(AccessDeniedException e, HttpServletRequest req) {
        if (!"GET".equalsIgnoreCase(req.getMethod()) && !"HEAD".equalsIgnoreCase(req.getMethod())) {
            String uri = req.getRequestURI();
            kiemToan.ghi("TRUY_CAP_BI_TU_CHOI", "API", null, req.getMethod() + " " + (uri.length() > 50 ? uri.substring(0, 50) : uri),
                    KetQuaThaoTac.TU_CHOI, "KHONG_CO_QUYEN", "Yêu cầu " + req.getMethod() + " " + uri + " bị từ chối vì không đủ quyền");
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(PhanHoiLoi.of("KHONG_CO_QUYEN", "Bạn không có quyền thực hiện thao tác này."));
    }
}
