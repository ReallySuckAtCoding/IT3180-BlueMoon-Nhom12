# Thiết kế CSDL Sprint 1 (bổ sung cho SDD 2.2.1) – S1-34 / S1-03 / S1-06 / S1-17 / S1-26 (DỰ THẢO)

> Người phụ trách theo bảng: Hoàng Phúc Bảo (S1-34, S1-03, S1-06, S1-17, S1-26). Bản này do trợ lý AI soạn để đối chiếu với script `database/schema_sprint1.sql`; **chưa** được đưa vào tài liệu SDD 2.2.1 gốc (trợ lý không có quyền sửa tài liệu đó) và **chưa** có xác nhận của người nhận xét (Hoàng Việt Anh, NX-03).
> Nguồn đối chiếu: được sinh từ `information_schema` của MySQL 8.0 sau khi chạy script trên CSDL trống (11/12/2026).

## Sơ đồ quan hệ
```mermaid
erDiagram
  vai_tro ||--o{ nguoi_dung : "vai_tro (RESTRICT)"
  nguoi_dung ||--o{ nguoi_dung : "nguoi_duyet_id (SET NULL)"
  nguoi_dung ||--o{ nguoi_dung_quyen : "CASCADE"
  quyen ||--o{ nguoi_dung_quyen : "RESTRICT"
  can_ho ||--o{ dien_tich_can_ho : "RESTRICT"
  can_ho ||--o{ ho_dan : "RESTRICT"
  nguoi_dung ||--o{ dien_tich_can_ho : "nguoi_ghi_id (SET NULL)"
  nguoi_dung ||--o{ nhat_ky_hoat_dong : "nguoi_thuc_hien_id (SET NULL)"
```

## Bảng
| Bảng | Cột chính | Ràng buộc |
|---|---|---|
| `vai_tro` | ma (PK), ten, mo_ta | Dữ liệu cố định: QUAN_TRI, THANH_VIEN_BQT |
| `quyen` | ma (PK), ten, mo_ta | HO_DAN_XEM, HO_DAN_SUA |
| `nguoi_dung` | id, ten_dang_nhap varchar(32), mat_khau (BCrypt), ho_ten, so_dien_thoai, email, vai_tro, trang_thai ENUM(CHO_DUYET, HOAT_DONG, TU_CHOI, KHOA) mặc định CHO_DUYET, nguoi_duyet_id, thoi_diem_duyet, ly_do_tu_choi, token_version | UNIQUE ten_dang_nhap; CHECK SĐT `^0[0-9]{9}$`; CHECK email; vai_tro NULL khi chưa duyệt |
| `nguoi_dung_quyen` | nguoi_dung_id, ma_quyen | PK ghép |
| `can_ho` | id, ma_can_ho, toa_nha, tang, trang_thai HIEU_LUC/NGUNG, ghi_chu | UNIQUE ma_can_ho; CHECK tầng 1–100 |
| `dien_tich_can_ho` | can_ho_id, dien_tich decimal(8,2), tu_ngay, den_ngay (NULL = đang áp dụng), nguoi_ghi_id | CHECK dien_tich > 0; CHECK den_ngay > tu_ngay; UNIQUE (can_ho_id, tu_ngay) |
| `ho_dan` | id, ma_ho, ten_chu_ho, so_dien_thoai, can_ho_id, ngay_bat_dau, trang_thai HIEU_LUC/NGUNG, ngay_ngung, ly_do_ngung | UNIQUE ma_ho (+ chỉ mục idx_ho_dan_ma_ho); FK can_ho RESTRICT |
| `nhat_ky_hoat_dong` | nguoi_thuc_hien_id, hanh_dong, doi_tuong, doi_tuong_id, noi_dung, thoi_gian | Chỉ ghi thêm |

Mọi bảng nghiệp vụ có `created_at`, `updated_at` (riêng `nhat_ky_hoat_dong` chỉ ghi thêm nên dùng `thoi_gian`; `nguoi_dung_quyen` chỉ có `created_at`).

## Quyết định thiết kế (cần nhóm xác nhận)
1. **Tách căn hộ khỏi hộ dân (QD-05):** mã hộ ≠ mã căn; một căn chỉ có tối đa một hộ HIEU_LUC — kiểm tra ở tầng dịch vụ (`CAN_HO_DA_CO_HO`) vì MySQL không có chỉ mục duy nhất có điều kiện.
2. **Diện tích gắn với căn hộ** và có lịch sử theo khoảng `[tu_ngay, den_ngay)`; thêm phiên bản mới sẽ đóng phiên bản đang mở.
3. **Không xóa vật lý hộ dân:** FK RESTRICT + API DELETE luôn 409; dùng ngừng hiệu lực.
4. **Hủy phiên bằng token_version** thay cho bảng phiên/danh sách đen.

## Dữ liệu demo (`seed_sprint1.sql`)
6 tài khoản (admin, bqt01, xem01, cho01, tuchoi01, khoa01; mật khẩu demo dùng chung, xem README), 24 căn A/B-101…304, 20 hộ HD001–HD020, 4 căn trống B-301…B-304; A-101 có 2 phiên bản diện tích (từ 01/01/2026 và 01/12/2026).

## Kiểm tra đã chạy trên MySQL 8.0 (11/12/2026)
Chạy schema + seed trên CSDL trống: không lỗi. Thử chèn trùng `admin` → lỗi 1062; trùng `A-101` → 1062; trùng `HD001` → 1062; diện tích 0 → 3819 (ck_dien_tich_duong); xóa căn đang có hộ → 1451 (FK RESTRICT); tài khoản chèn mới không ghi trạng thái → CHO_DUYET, token_version 0.
