# Thiết kế CSDL Sprint 4 (DỰ THẢO – Hoàng Phúc Bảo rà soát, S4-DB-01)

Sprint 4 **không thêm bảng, không đổi cột**. Báo cáo và thống kê đọc dữ liệu có sẵn từ Sprint 1–3:
`ho_dan`, `can_ho`, `nhan_khau`, `cu_tru`, `bien_dong`, `tam_tru_tam_vang` (US-010); `bang_ke_thu`, `dong_phai_thu`, `giao_dich_thu_phi`,
`phan_bo_thu_phi`, `phieu_thu`, `dot_dong_gop`, `giao_dich_dong_gop` (US-017…020); nhật ký `nhat_ky_hoat_dong` (hành động `XUAT_BAO_CAO`).

`database/schema_sprint4.sql` chỉ thêm 5 chỉ mục cho truy vấn theo thời điểm chốt và khoảng ngày:
| Chỉ mục | Bảng (cột) | Dùng cho |
|---|---|---|
| idx_gdtp_thoi_diem_thu | giao_dich_thu_phi (thoi_diem_thu) | US-018: giao dịch ≤ T |
| idx_gddg_dot_thoi_diem | giao_dich_dong_gop (dot_dong_gop_id, thoi_diem_nop) | US-019: theo đợt, ≤ T |
| idx_gddg_ho_dan | giao_dich_dong_gop (ho_dan_id) | US-017: lịch sử theo hộ |
| idx_bien_dong_ngay_hieu_luc | bien_dong (ngay_hieu_luc) | US-010: biến động theo khoảng |
| idx_tam_tru_tam_vang_khoang | tam_tru_tam_vang (tu_ngay, den_ngay) | US-010: tạm trú/tạm vắng theo khoảng |

Không có `seed_sprint4.sql`: seed Sprint 3 (kỳ 11/2026 phát hành, hạn 30/11/2026, HD002 đã nộp) đủ dữ liệu quá hạn và đóng góp để kiểm thử.
Thứ tự nạp: schema/seed Sprint 1 → 2 → 3 → `schema_sprint4.sql` (7 script, đã chạy không lỗi trên MySQL 8.0.46).
