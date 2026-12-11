# Biểu đồ tuần tự 5.1 – Đăng nhập (S1-10, DỰ THẢO)

> Người phụ trách theo bảng: Lường Nguyễn Anh Minh; phối hợp: Hoàng Tùng Lâm, Hoàng Việt Anh. Trợ lý AI vẽ lại theo đúng tên lớp trong mã Sprint 1 để tác giả cập nhật biểu đồ 5.1 gốc. Chưa có xác nhận.
> Ghi chú tên DTO: nhiệm vụ ghi `LoginRequest/LoginResponse`; theo quy ước tiếng Việt (S1-01) mã dùng `DangNhapRequest` / `DangNhapResponse`. Cần nhóm chốt một tên.

```mermaid
sequenceDiagram
  actor ND as Người dùng
  participant UI as login.html / auth.js
  participant AC as AuthController
  participant AS as AuthService
  participant R as NguoiDungRepository
  participant J as JwtUtils
  ND->>UI: Nhập tên đăng nhập, mật khẩu
  UI->>AC: POST /api/v1/auth/dang-nhap (DangNhapRequest)
  AC->>AS: dangNhap(req)
  AS->>R: findByTenDangNhap(tdn)
  alt Không tồn tại hoặc sai mật khẩu
    AS-->>AC: LoiNghiepVu 401 SAI_THONG_TIN_DANG_NHAP (so BCrypt giả để không lộ tên)
    AC-->>UI: 401 {ma_loi, thong_bao}
  else trangThai ≠ HOAT_DONG
    AS-->>AC: 403 TAI_KHOAN_CHO_DUYET / BI_TU_CHOI (kèm lý do) / BI_KHOA
    AC-->>UI: 403
  else Hợp lệ
    AS->>J: taoToken(NguoiDung) – claims sub, tdn, vaiTro, quyen, ver = token_version
    J-->>AS: JWT (15 phút)
    AS-->>AC: DangNhapResponse {token, hetHanLuc, nguoiDung}
    AC-->>UI: 200
    UI->>UI: Lưu token, dựng menu theo quyền, chuyển GUI-00
  end
  Note over UI,J: Mỗi request sau: JwtAuthenticationFilter kiểm chữ ký, hạn, và ver == nguoi_dung.token_version;<br/>lệch → 401 PHIEN_HET_HAN (sau đăng xuất / đổi MK / đổi quyền / khóa)
```

## Đăng xuất
```mermaid
sequenceDiagram
  participant UI as auth.js
  participant AC as AuthController
  participant AS as AuthService
  UI->>AC: POST /api/v1/auth/dang-xuat (Bearer)
  AC->>AS: dangXuat(id)
  AS->>AS: nguoiDung.huyCacPhienCu() → token_version + 1
  AC-->>UI: 200
  UI->>UI: Xóa token, về login.html (pageshow chặn Back)
```
