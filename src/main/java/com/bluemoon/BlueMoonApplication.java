package com.bluemoon;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BlueMoonApplication {
    public static void main(String[] args) {
        // Thời điểm lưu (created_at, thoi_diem_duyet…) theo giờ Việt Nam, khớp serverTimezone của JDBC.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
        SpringApplication.run(BlueMoonApplication.class, args);
    }
}
