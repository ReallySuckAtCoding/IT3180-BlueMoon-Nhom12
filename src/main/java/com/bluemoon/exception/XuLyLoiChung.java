package com.bluemoon.exception;

import com.bluemoon.dto.PhanHoiLoi;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/** Xử lý lỗi chung: mọi lỗi API trả về {ma_loi, thong_bao} với mã HTTP 400/401/403/404/409. */
@Slf4j
@RestControllerAdvice
public class XuLyLoiChung {

    @ExceptionHandler(LoiNghiepVu.class)
    public ResponseEntity<PhanHoiLoi> loiNghiepVu(LoiNghiepVu e) {
        return ResponseEntity.status(e.getTrangThaiHttp())
                .body(PhanHoiLoi.of(e.getMaLoi(), e.getMessage(), e.getLoiTruong()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<PhanHoiLoi> duLieuKhongHopLe(MethodArgumentNotValidException e) {
        Map<String, String> loiTruong = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> loiTruong.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(PhanHoiLoi.of("DU_LIEU_KHONG_HOP_LE",
                "Dữ liệu chưa hợp lệ. Vui lòng kiểm tra các trường được đánh dấu.", loiTruong));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<PhanHoiLoi> thamSoKhongHopLe(ConstraintViolationException e) {
        return ResponseEntity.badRequest().body(PhanHoiLoi.of("DU_LIEU_KHONG_HOP_LE", e.getMessage()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<PhanHoiLoi> khongDocDuoc(HttpMessageNotReadableException e) {
        if (e.getCause() instanceof UnrecognizedPropertyException u) {
            String truong = u.getPropertyName();
            return ResponseEntity.badRequest().body(PhanHoiLoi.of("TRUONG_KHONG_DUOC_PHEP",
                    "Yêu cầu chứa trường không được phép thay đổi: " + truong + ".",
                    Map.of(truong, "Trường này không được phép gửi trong yêu cầu.")));
        }
        return ResponseEntity.badRequest().body(PhanHoiLoi.of("DU_LIEU_KHONG_HOP_LE",
                "Không đọc được dữ liệu gửi lên. Kiểm tra định dạng JSON, ngày (yyyy-MM-dd) và số."));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<PhanHoiLoi> saiKieuThamSo(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(PhanHoiLoi.of("DU_LIEU_KHONG_HOP_LE",
                "Tham số " + e.getName() + " không hợp lệ."));
    }

    /** LG-18 (Sprint 5): thiếu tham số bắt buộc trên URL → 400 kèm tên tham số, không còn rơi vào lỗi hệ thống 500. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<PhanHoiLoi> thieuThamSo(MissingServletRequestParameterException e) {
        String ten = e.getParameterName();
        return ResponseEntity.badRequest().body(PhanHoiLoi.of("THIEU_THAM_SO",
                "Thiếu tham số bắt buộc: " + ten + ".", Map.of(ten, "Tham số này là bắt buộc.")));
    }

    /** LG-18: thiếu header bắt buộc (nếu API khai báo) → 400. */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<PhanHoiLoi> thieuHeader(MissingRequestHeaderException e) {
        return ResponseEntity.badRequest().body(PhanHoiLoi.of("THIEU_THAM_SO",
                "Thiếu thông tin bắt buộc trong yêu cầu: " + e.getHeaderName() + "."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<PhanHoiLoi> khongCoQuyen(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(PhanHoiLoi.of("KHONG_CO_QUYEN", "Bạn không có quyền thực hiện thao tác này."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<PhanHoiLoi> viPhamRangBuoc(DataIntegrityViolationException e) {
        log.warn("Vi phạm ràng buộc CSDL: {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(PhanHoiLoi.of("XUNG_DOT_DU_LIEU",
                "Dữ liệu trùng hoặc vi phạm ràng buộc. Vui lòng kiểm tra lại."));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<PhanHoiLoi> saiPhuongThuc(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(PhanHoiLoi.of("PHUONG_THUC_KHONG_HO_TRO", "Phương thức không được hỗ trợ."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<PhanHoiLoi> khongCoDuongDan(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(PhanHoiLoi.of("KHONG_TIM_THAY", "Không tìm thấy đường dẫn yêu cầu."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<PhanHoiLoi> loiKhac(Exception e) {
        log.error("Lỗi không mong đợi", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(PhanHoiLoi.of("LOI_HE_THONG", "Đã xảy ra lỗi hệ thống. Vui lòng thử lại."));
    }
}
