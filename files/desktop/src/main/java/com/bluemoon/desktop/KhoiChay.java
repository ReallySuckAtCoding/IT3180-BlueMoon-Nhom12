package com.bluemoon.desktop;

/**
 * Điểm vào của bản desktop. Lớp này KHÔNG kế thừa javafx.application.Application để chạy được khi JavaFX nằm trên
 * classpath (java -jar, jpackage) mà không cần --module-path.
 * Tham số: --tu-kiem-tra[=thư mục kết quả]  chạy tự kiểm tra các luồng chính rồi tự đóng (dùng cho CI/biên bản).
 */
public final class KhoiChay {
    private KhoiChay() {
    }

    public static void main(String[] args) {
        System.setProperty("file.encoding", "UTF-8");
        javafx.application.Application.launch(UngDungDesktop.class, args);
    }
}
