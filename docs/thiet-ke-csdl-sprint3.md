# Thiết kế CSDL Sprint 3 (S3-03, DỰ THẢO)

> Mô tả `database/schema_sprint3.sql` đã chạy được trên MySQL 8.0.46 sau 4 script Sprint 1–2. Chưa có SDD 2.2.1 của nhóm để đối chiếu (không tìm thấy trên Drive).

```mermaid
erDiagram
  ho_dan ||--o{ bang_ke_thu : "1 kỳ 1 bảng kê"
  bang_ke_thu ||--|{ dong_phai_thu : "mỗi loại phí 1 dòng"
  loai_phi ||--o{ dong_phai_thu : ""
  bieu_phi ||--o{ dong_phai_thu : "snapshot đơn giá"
  bang_ke_thu ||--o| giao_dich_thu_phi : "tối đa 1 (QD-10)"
  giao_dich_thu_phi ||--|{ phan_bo_thu_phi : ""
  dong_phai_thu ||--o{ phan_bo_thu_phi : ""
  giao_dich_thu_phi ||--o| phieu_thu : ""
  giao_dich_dong_gop ||--o| phieu_thu : ""
  dot_dong_gop ||--o{ giao_dich_dong_gop : ""
```

| Bảng | Khóa / ràng buộc chính | Ghi chú |
|---|---|---|
| bang_ke_thu | UNIQUE(ho_dan_id, ky), UNIQUE(ma_bang_ke); CHECK ngày 1, tong_tien ≥ 0, đã phát hành phải có hạn nộp và mã | trạng thái DU_THAO / DA_PHAT_HANH / DA_NOP |
| dong_phai_thu | UNIQUE(bang_ke_id, loai_phi_id); FK bieu_phi RESTRICT | lưu diện tích, đơn giá, số trước làm tròn DECIMAL(18,4), số tiền DECIMAL(14,0) |
| giao_dich_thu_phi | UNIQUE(bang_ke_id), UNIQUE(ma_thao_tac), UNIQUE(ma_giao_dich); CHECK so_tien > 0 | chống thu hai lần ở mức CSDL (AC-015D) |
| phan_bo_thu_phi | UNIQUE(giao_dich_id, dong_phai_thu_id) | đã thu / còn thiếu theo dòng |
| phieu_thu | UNIQUE(so_phieu), UNIQUE từng nguồn; CHECK đúng một nguồn theo loại | FK nguồn ON UPDATE RESTRICT vì MySQL không cho CHECK trên cột FK có CASCADE |
| giao_dich_dong_gop (ALTER) | + hinh_thuc NOT NULL DEFAULT 'TIEN_MAT', nguoi_nop, ghi_chu | dữ liệu cũ không mất |

Chứng từ không xóa: mọi FK tới giao dịch / phiếu là `ON DELETE RESTRICT`. Riêng `dong_phai_thu → bang_ke_thu` là CASCADE để lập lại dự thảo; dòng đã có phân bổ thì RESTRICT chặn xóa.

Seed `seed_sprint3.sql` (dữ liệu giả lập): tài khoản `thu01` (KHOAN_THU_XEM + THU_TIEN); căn C-101 không có diện tích + hộ HD030 từ 01/12/2026; kỳ 11/2026 đã phát hành cho HD001–HD020 (hạn 30/11/2026, giá trị demo) với HD002 đã nộp 696.000 đ, phiếu PT-202611-00001; phiếu PT-202610-00002/00003 cho 2 giao dịch đóng góp demo Sprint 2. Kỳ 12/2026 để trống cho demo lập mới.
