# Sơ đồ tuần tự 5.2 – Ghi biến động nhân khẩu (S2-07, DỰ THẢO)

> Người phụ trách theo bảng: Lường Nguyễn Anh Minh; phối hợp: Hoàng Phúc Bảo. Vẽ lại theo mã đang chạy (`BienDongController` → `BienDongService.ghi`), để tác giả đối chiếu với biểu đồ 5.2 gốc. Tên lớp khớp mã 0.2.0-sprint2.

```mermaid
sequenceDiagram
  actor BQT as Thành viên BQT (HO_DAN_SUA)
  participant UI as bien-dong.html
  participant C as BienDongController
  participant S as BienDongService
  participant NK as NhanKhauRepository
  participant CT as CuTruRepository
  participant TT as TamTruTamVangRepository
  participant NKy as NhatKyService
  BQT->>UI: Chọn nhân khẩu, loại, ngày D, lý do
  UI->>BQT: Hộp xác nhận (tóm tắt hộ cũ → hộ mới)
  BQT->>UI: Xác nhận
  UI->>C: POST /api/v1/bien-dong
  C->>S: ghi(req, nguoiThucHienId)
  Note over S: @Transactional – bắt đầu giao dịch
  S->>NK: khoa(nhanKhauId) (SELECT … FOR UPDATE)
  S->>CT: lịch sử cư trú của nhân khẩu
  alt CHUYEN_DI
    S->>TT: còn tạm trú/tạm vắng qua ngày D?
    alt còn
      S-->>C: 409 KHOANG_CU_TRU_XUNG_DOT
    else không
      S->>CT: đóng khoảng đang mở: den_ngay = D
    end
  else CHUYEN_DEN
    alt đang thuộc hộ khác hoặc D chồng lịch sử
      S-->>C: 409 KHOANG_CU_TRU_XUNG_DOT
    else quan hệ mới = CHU_HO và hộ đã có chủ hộ
      S-->>C: 409 QUAN_HE_XUNG_DOT
    else hợp lệ
      S->>CT: mở khoảng mới [D, null) ở hộ mới
    end
  else DOI_QUAN_HE
    S->>CT: đóng khoảng tại D, mở khoảng mới cùng hộ với quan hệ mới
  end
  S->>S: lưu BienDongNhanKhau
  S->>NKy: ghi nhật ký GHI_BIEN_DONG
  Note over S: Kết thúc giao dịch – lỗi ở bất kỳ bước nào thì rollback toàn bộ (AC-008C)
  C-->>UI: 201 BienDong / 4xx {ma_loi, thong_bao, loi_truong}
  UI-->>BQT: Thông báo thành công hoặc lỗi dưới trường ngày D
```
