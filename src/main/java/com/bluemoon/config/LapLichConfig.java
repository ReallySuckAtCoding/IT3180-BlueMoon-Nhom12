package com.bluemoon.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Sprint 5 – bật lịch chạy định kỳ (quét thông báo quá hạn phí lúc 00:05 hằng ngày). */
@Configuration
@EnableScheduling
public class LapLichConfig {
}
