# Sơ đồ tuần tự: xuất báo cáo XLSX (US-020, US-010) – DỰ THẢO theo mã 0.4.0

```mermaid
sequenceDiagram
  actor ND as Người dùng (KHOAN_THU_XEM / HO_DAN_XEM)
  participant UI as Trang MH-08/09/10, GUI-14 (web hoặc WebView desktop)
  participant API as BaoCaoThuPhiController / BaoCaoDanCuController
  participant SV as ThongKeService / TraCuuKhoanThuService / BaoCaoDanCuService
  participant X as XuatXlsx (Apache POI)
  participant DB as MySQL
  ND->>UI: Bấm "Xuất Excel (XLSX)" với bộ lọc đang hiển thị
  UI->>API: GET .../xuat?bộ lọc (Bearer token)
  alt Thiếu quyền
    API-->>UI: 403 JSON (không có file) – AC-020C / AC-010C
    UI-->>ND: Thông báo lỗi, không tải file
  else Đủ quyền
    API->>SV: Tính đúng số liệu như màn hình (mốc T = ngày chốt 23:59:59)
    SV->>DB: Đọc bảng kê, giao dịch ≤ T / hộ, nhân khẩu theo mốc
    SV->>X: BangBaoCao (tiêu đề, bộ lọc, T, các phần)
    X-->>SV: byte[] XLSX (phần rỗng ghi "Không có dữ liệu")
    SV->>DB: Ghi nhật ký XUAT_BAO_CAO
    API-->>UI: 200 file + Content-Disposition
    alt Web
      UI-->>ND: Trình duyệt tải file
    else Desktop
      UI->>UI: window.bluemoonDesktop.luuFile(tên, base64)
      UI-->>ND: Hộp thoại Lưu file của Java
    end
  end
```
