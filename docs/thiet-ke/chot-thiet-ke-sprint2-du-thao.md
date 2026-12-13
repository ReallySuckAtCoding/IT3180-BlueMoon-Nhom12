# Đề xuất chốt thiết kế vừa đủ Sprint 2 (S2-01, DỰ THẢO để họp)

> Người phụ trách theo bảng: Hoàng Phúc Bảo; phối hợp: Đoàn Trung Nghĩa, Hoàng Tùng Lâm, Nguyễn Gia Bảo, Lường Nguyễn Anh Minh. Ghi lại các quyết định **đã dùng trong mã 0.2.0-sprint2** để nhóm duyệt hoặc sửa trong 1 buổi. Chưa có biên bản họp thật. Cột "Cần chốt" là chỗ nhóm phải trả lời.

| # | Chủ đề | Đã làm trong mã | Căn cứ | Cần chốt |
|---|---|---|---|---|
| D1 | Liên kết nhân khẩu – hộ | Bảng `cu_tru` theo khoảng [tu, den), không lưu hộ cố định trên nhân khẩu | AC-008B, QD-07 | Đồng ý mô hình khoảng? |
| D2 | Chủ hộ | Mỗi hộ tại một thời điểm có tối đa 1 CHU_HO (409 QUAN_HE_XUNG_DOT); `ho_dan.ten_chu_ho` Sprint 1 chưa tự đồng bộ | AC-007B | Có đồng bộ tên chủ hộ không? Ai làm? |
| D3 | Loại biến động | GHI_NHAN_BAN_DAU (tự sinh khi thêm), CHUYEN_DEN, CHUYEN_DI, DOI_QUAN_HE; ghi trong 1 giao dịch | AC-008A/C | Có cần thêm "Qua đời", "Mới sinh" không? (để Backlog) |
| D4 | Tạm trú/tạm vắng | Người phải là nhân khẩu thuộc một hộ tại ngày bắt đầu; không xóa, chỉ kết thúc | AC-009 | Tạm trú cho người ngoài (chưa là nhân khẩu) có cần không? |
| D5 | Quyền dân cư | Dùng lại HO_DAN_XEM/HO_DAN_SUA cho nhân khẩu, biến động, tạm trú | Ma trận quyền Sprint 1 | Có tách NHAN_KHAU_* không? |
| D6 | Quyền khoản thu | Thêm KHOAN_THU_XEM, KHOAN_THU_CAU_HINH (CAU_HINH kéo theo XEM); THU_TIEN để Sprint 3 | S1-35, GUI khoản thu | Duyệt tên quyền và bảng MH-01…10 trong `ma-tran-quyen.md` |
| D7 | Biểu phí | 2 loại phí cố định (seed); mỗi lần đổi giá là phiên bản mới theo tháng (mùng 1), không sửa bản cũ; tự đóng bản mở trước đó; đơn giá > 0 | MH-01, AC-011C | Sheet ghi đơn giá ≥ 0, MH-01 ghi > 0: chọn bên nào? (mã đang theo MH-01) |
| D8 | Làm tròn | soTien = diện tích × đơn giá, HALF_UP đến đồng | QD-09 | – |
| D9 | Đợt đóng góp | Mã DOT-yyyy-nn tự sinh; denNgay tính cả ngày; trạng thái lưu DANG_MO/DA_KET_THUC, hiển thị thêm CHUA_BAT_DAU/QUA_HAN | MH-02 | Quá hạn có tự kết thúc không? (hiện không) |
| D10 | Xóa đợt | Chỉ xóa khi chưa có giao dịch; có giao dịch thì chỉ Kết thúc. Bảng giao dịch đã tạo, API ghi nhận ở Sprint 3 | AC-012C | – |
| D11 | Ngừng hiệu lực hộ | Chưa tự đóng khoảng cư trú của thành viên | – | Cần quy tắc: chặn ngừng khi còn thành viên, hay tự đóng? |
| D12 | Quy ước API | Giữ quy ước Sprint 1 (tiếng Việt kebab, lỗi ma_loi…) | QUY_UOC.md | Vẫn lệch tài liệu API của Nghĩa (S1-01 chưa chốt) |
