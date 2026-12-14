# Thiết kế CSDL Sprint 2 (S2-02, S2-27, DỰ THẢO)

> Người phụ trách theo bảng: Hoàng Phúc Bảo; phối hợp: Đoàn Trung Nghĩa. Script thật: `database/schema_sprint2.sql`, `database/seed_sprint2.sql` (chạy sau 2 script Sprint 1). Đã nạp thử trên MySQL 8.0 trống ngày 11/12/2026 không lỗi. Chưa đưa vào SDD mục 2.2.1.

| Bảng | Mục đích | Cột/ràng buộc chính |
|---|---|---|
| nhan_khau | Hồ sơ người | ma_nhan_khau UNIQUE (NKxxxxx), so_dinh_danh UNIQUE (cho phép NULL), gioi_tinh, ngay_sinh |
| cu_tru | Khoảng người thuộc hộ | nhan_khau_id, ho_dan_id, quan_he, tu_ngay, den_ngay NULL; CHECK den_ngay > tu_ngay; không chồng khoảng (kiểm ở service, khóa bi quan trên nhan_khau) |
| bien_dong_nhan_khau | Sổ biến động | loai, ngay_hieu_luc, ho_dan_cu_id, ho_dan_moi_id, quan_he_moi, ly_do, nguoi_ghi_id |
| tam_tru_tam_vang | Tạm trú / tạm vắng | nhan_khau_id, loai, tu_ngay, den_ngay NULL, dia_chi, ly_do |
| loai_phi | Danh mục phí cố định | ma UNIQUE, ten, cach_tinh (THEO_M2/THEO_HO); seed 2 dòng |
| bieu_phi | Phiên bản đơn giá | loai_phi_id, don_gia DECIMAL(15,2) CHECK > 0, tu_ngay, den_ngay NULL; không chồng giai đoạn (khóa bi quan theo loại phí) |
| dot_dong_gop | Đợt tự nguyện | ma_dot UNIQUE (DOT-yyyy-nn), ten ≤150, muc_dich, tu_ngay, den_ngay (tính cả ngày), trang_thai, ngay_ket_thuc_thuc_te |
| giao_dich_dong_gop | Đóng góp (Sprint 3 mới có API) | dot_dong_gop_id FK, ho_dan_id FK, so_tien DECIMAL CHECK > 0 |

Bảng `quyen` thêm KHOAN_THU_XEM, KHOAN_THU_CAU_HINH; nhãn các quyền cũ được cập nhật (UPDATE, không đổi mã).

Ghi chú mở: `ho_dan.ten_chu_ho` (Sprint 1) chưa tự đồng bộ với nhân khẩu CHU_HO; ngừng hiệu lực hộ chưa tự đóng khoảng cư trú. Seed giả định id hộ HD001…HD012 là 1…12 (đúng với seed Sprint 1).
