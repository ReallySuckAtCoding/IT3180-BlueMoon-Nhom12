package com.bluemoon.desktop;

import javafx.print.PrinterJob;
import javafx.scene.web.WebEngine;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

/**
 * Đối tượng gắn vào trang web dưới tên window.bluemoonDesktop (S4-DT-03). WebView không tự xử lý tải file và
 * window.print, nên common.js gọi hai hàm này khi chạy trong bản desktop:
 *  - luuFile(tenFile, base64): hộp Lưu file rồi ghi nội dung (XLSX báo cáo US-010/US-020);
 *  - inTrang(): hộp In của hệ điều hành rồi in trang hiện tại (phiếu thu MH-07, thông báo phí MH-04).
 * Ở chế độ tự kiểm tra, file được lưu thẳng vào thư mục kết quả, không mở hộp thoại.
 */
public class CauNoiJs {
    private final WebEngine engine;
    private final Window cuaSo;
    private final Path thuMucTuDong;
    private volatile Path fileCuoi;

    public CauNoiJs(WebEngine engine, Window cuaSo, Path thuMucTuDong) {
        this.engine = engine;
        this.cuaSo = cuaSo;
        this.thuMucTuDong = thuMucTuDong;
    }

    /** Gọi từ JavaScript. Trả true nếu đã ghi file. */
    public boolean luuFile(String tenFile, String base64) {
        String ten = tenFile == null || tenFile.isBlank() ? "bao-cao.xlsx" : tenFile.replaceAll("[\\\\/:*?\"<>|]", "_");
        Path dich;
        if (thuMucTuDong != null) {
            dich = thuMucTuDong.resolve(ten);
        } else {
            FileChooser fc = new FileChooser();
            fc.setTitle("Lưu báo cáo");
            fc.setInitialFileName(ten);
            if (ten.endsWith(".xlsx")) fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel (*.xlsx)", "*.xlsx"));
            java.io.File f = fc.showSaveDialog(cuaSo);
            if (f == null) return false;
            dich = f.toPath();
        }
        try {
            Files.write(dich, Base64.getDecoder().decode(base64));
            fileCuoi = dich;
            return true;
        } catch (IOException | IllegalArgumentException ex) {
            return false;
        }
    }

    /** Gọi từ JavaScript: in trang hiện tại bằng máy in hệ điều hành. */
    public void inTrang() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) return; // máy không có máy in
        if (thuMucTuDong != null || job.showPrintDialog(cuaSo)) {
            engine.print(job);
            job.endJob();
        }
    }

    public Path fileCuoi() { return fileCuoi; }
}
