# Sơ đồ tuần tự thu phí Sprint 3 (S3-06, DỰ THẢO)

> Người phụ trách theo bảng: Lường Nguyễn Anh Minh. Vẽ theo mã 0.3.0-sprint3 để nhóm so với biểu đồ tuần tự 5.3 (chưa tìm thấy bản của nhóm trên Drive).

## Lập dự thảo và phát hành (US-013, US-014)
```mermaid
sequenceDiagram
  actor P as Phụ trách phí
  participant UI as ky-thu.html
  participant API as KyThuController
  participant S as KyThuService
  participant DB as MySQL
  P->>UI: Chọn kỳ, bấm "Lập / cập nhật bảng kê dự thảo"
  UI->>API: POST /ky-thu/{thang}/du-thao
  API->>S: taoDuThao (KHOAN_THU_CAU_HINH)
  S->>DB: Hộ hiệu lực tại ngày 1, diện tích + đơn giá tại ngày 1
  alt Hộ thiếu dữ liệu
    S-->>S: đưa vào hoLoi, xóa dự thảo cũ của hộ đó
  else Hộ hợp lệ, chưa phát hành
    S->>DB: Lưu/tính lại bảng kê DU_THAO + dòng (HALF_UP từng dòng)
  end
  API-->>UI: KyThuDTO + thongBao
  P->>UI: "Phát hành thông báo", chọn hạn nộp
  UI->>API: POST /ky-thu/{thang}/phat-hanh {hanNop}
  S->>DB: Khóa bi quan các bảng kê DU_THAO, kiểm lại, gán mã BK-, DA_PHAT_HANH
  API-->>UI: "Đã phát hành thành công N thông báo…"
```

## Thu phí bắt buộc, chống trùng (US-015)
```mermaid
sequenceDiagram
  actor T as Thu ngân
  participant UI as thu-phi.html
  participant API as ThuTienController
  participant S as ThuPhiService
  participant DB as MySQL
  T->>UI: Bấm "Thu tiền" (sinh maThaoTac)
  T->>UI: Nhập số tiền, hình thức, xác nhận
  UI->>API: POST /thu-phi {bangKeId, soTien, hinhThuc, maThaoTac}
  API->>S: thu (THU_TIEN), @Transactional
  S->>DB: Tìm giao dịch theo maThaoTac
  alt Đã có (gửi lặp)
    S-->>UI: 200 phiếu cũ (daGhiTruoc)
  else Chưa có
    S->>DB: SELECT … FOR UPDATE bảng kê
    S->>S: Kiểm trạng thái, số tiền = tổng
    S->>DB: giao_dich_thu_phi, phan_bo_thu_phi, phieu_thu, DA_NOP, nhật ký
    S-->>UI: 201 phiếu PT-…
  end
  Note over S,DB: Lỗi giữa chừng → rollback toàn bộ (AC-015E)
```
