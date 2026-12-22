# Decision Log BlueMoon D1–D25 (cập nhật Sprint 4, 12/12/2026)

> Đây là **Decision Log**, không phải biên bản họp. Không có cuộc họp nào được tổ chức để chốt các mục dưới đây
> (buổi chốt thiết kế S3-01: **Skipped – không tổ chức họp theo yêu cầu**). Không ghi người tham dự, biểu quyết hay chữ ký.
> Nguồn của từng mục là tài liệu và mã có thật. Mã 0.4.0 đang chạy theo các quyết định này.
>
> Trạng thái chỉ dùng hai giá trị:
> - **Proposed**: đề xuất theo tài liệu nhóm, đã dùng trong mã, **chưa thành viên nào xác nhận**.
> - **Needs Lecturer Confirmation**: cần giảng viên trả lời; không có bằng chứng giảng viên đã duyệt.
>
> Cách chốt không cần họp (đề xuất): mỗi người phụ trách ghi "Đồng ý / Đề nghị sửa: …" vào cột Ý kiến của file
> `Nhan_xet_Sprint_3.xlsx` (tab Rủi ro và quyết định). Khi đủ ý kiến, người phụ trách đổi trạng thái kèm đường dẫn bằng chứng.

| Mã | Chủ đề | Quyết định đang dùng trong mã | Nguồn / căn cứ | Bằng chứng trong mã, kiểm thử | Câu hỏi mở | Người cần trả lời | Trạng thái |
|---|---|---|---|---|---|---|---|
| D1 | Liên kết nhân khẩu – hộ | Bảng `cu_tru` theo khoảng [từ, đến), không lưu hộ cố định | AC-008B, QD-07 | schema_sprint2.sql; US008 JUnit | Đồng ý mô hình khoảng? | Hoàng Phúc Bảo | Proposed |
| D2 | Chủ hộ | Tối đa 1 CHU_HO mỗi thời điểm (409); `ten_chu_ho` chưa tự đồng bộ | AC-007B | US007 JUnit | Có đồng bộ tên chủ hộ? | Hoàng Tùng Lâm | Proposed |
| D3 | Loại biến động | GHI_NHAN_BAN_DAU, CHUYEN_DEN, CHUYEN_DI, DOI_QUAN_HE | AC-008A/C | US008 JUnit | Thêm "Qua đời", "Mới sinh"? (Backlog) | Hoàng Tùng Lâm | Proposed |
| D4 | Tạm trú/tạm vắng | Người phải là nhân khẩu của hộ tại ngày bắt đầu; chỉ kết thúc, không xóa | AC-009 | US009 JUnit | Tạm trú cho người ngoài? | Hoàng Tùng Lâm | Proposed |
| D5 | Quyền dân cư | Dùng lại HO_DAN_XEM/HO_DAN_SUA | Ma trận quyền S1 | US005 JUnit | Tách NHAN_KHAU_*? | Hoàng Việt Anh | Proposed |
| D6 | Quyền khoản thu | KHOAN_THU_XEM, KHOAN_THU_CAU_HINH (CAU_HINH kéo theo XEM) | S1-35, GUI khoản thu | US005PhanQuyenSprint2Test | Tên quyền khác tài liệu API (FEE_CONFIG_MANAGE) | Hoàng Việt Anh, Đoàn Trung Nghĩa | Proposed |
| D7 | Đơn giá biểu phí | Đơn giá > 0 (theo MH-01); mỗi lần đổi giá là phiên bản mới từ mùng 1 | MH-01, AC-011C | US011 JUnit | Sheet ghi ≥ 0, MH-01 ghi > 0 | Nguyễn Gia Bảo | Proposed |
| D8 | Làm tròn | Diện tích × đơn giá, HALF_UP đến đồng; diện tích 2 chữ số thập phân | QD-09 | US011, US013 (80,25 m² × 5.001 đ) | Làm tròn từng dòng hay tổng? (đang: từng dòng) | Hoàng Tùng Lâm | Proposed |
| D9 | Đợt đóng góp | Mã DOT-yyyy-nn; đến ngày tính cả ngày; trạng thái hiển thị CHUA_BAT_DAU/QUA_HAN | MH-02 | US012 JUnit | Quá hạn có tự kết thúc? | Nguyễn Gia Bảo | Proposed |
| D10 | Xóa đợt | Chỉ xóa khi chưa có giao dịch | AC-012C | US012 JUnit, Postman S2 | – | – | Proposed |
| D11 | Ngừng hiệu lực hộ | Chưa tự đóng cư trú của thành viên | – | – | Chặn khi còn thành viên hay tự đóng? | Hoàng Tùng Lâm | Proposed |
| D12 | Quy ước API | Tiếng Việt kebab, `ma_loi`, phân trang `tongSo` | QUY_UOC.md | Toàn bộ API | Lệch tài liệu API tiếng Anh (S1-01) | Đoàn Trung Nghĩa | Proposed |
| D13 | Quyền thu tiền | THU_TIEN (kéo theo KHOAN_THU_XEM) cho MH-05/06; lập/phát hành dùng KHOAN_THU_CAU_HINH | AC-005B (mapping đề xuất), NX3-05 | US005PhanQuyenSprint3Test; Postman S3 403 | Đối chiếu PAYMENT_COLLECT | Hoàng Việt Anh | Proposed |
| D14 | Hộ được lập phí | Hộ bắt đầu ≤ ngày 1 của kỳ; diện tích, đơn giá tại ngày 1; hộ thiếu dữ liệu vào "Hộ lỗi" | AC-013A/B, QD-08 | US013 JUnit | Hộ vào giữa tháng có tính phí? | Hoàng Tùng Lâm | Proposed |
| D15 | Kỳ và trạng thái bảng kê | DU_THAO → DA_PHAT_HANH → DA_NOP; đã phát hành khóa số liệu | AC-013C, AC-014C | US013/014 JUnit | Cần "hủy phát hành"? | Hoàng Tùng Lâm | Proposed |
| D16 | Hạn nộp, quá hạn | Hạn nộp bắt buộc khi phát hành; quá hạn từ ngày D+1 theo Asia/Ho_Chi_Minh | AC-014B, QD-14, AC-018B | US014, US018 JUnit; Postman S4 D/D+1 | Hạn nộp mặc định? | Hoàng Phúc Bảo | Proposed |
| D17 | Thu đủ một lần | Chỉ nhận đúng tổng bảng kê; không thu một phần | QD-10, AC-015B | US015 JUnit; SO_TIEN_KHONG_KHOP | Đề bài có yêu cầu thu nhiều lần/một phần? | Giảng viên (qua Hoàng Việt Anh) | Needs Lecturer Confirmation |
| D18 | Chống trùng giao dịch | `maThaoTac` trong body; gửi lại cùng mã → 200 trả phiếu cũ; khóa bi quan + UNIQUE | AC-015C, NFR-012 | US015 (đồng thời, rollback); desktop DT-06 | Header Idempotency-Key như tài liệu API? | Hoàng Việt Anh, Đoàn Trung Nghĩa | Proposed |
| D19 | Mã chứng từ | BK-yyyyMM-<mã hộ>, GD-yyyyMM-xxxxx, PT-yyyyMM-xxxxx; phiếu không sửa/xóa, in lại giữ số | MH-07, QD-12 | US015/016; AC-017C | Quy tắc đánh số chính thức | Đoàn Trung Nghĩa | Proposed |
| D20 | Đóng góp tự nguyện | Số tiền nguyên > 0, đóng nhiều lần; đợt kết thúc → 409; không tạo nợ | QD-11, AC-016 | US016 JUnit; AC-019C | Giới hạn số tiền tối đa? | Nguyễn Gia Bảo | Proposed |
| D21 | Quyền báo cáo dân cư (mới) | US-010 dùng HO_DAN_XEM để xem và xuất; ghi nhật ký XUAT_BAO_CAO | AC-010C | US010 JUnit; Postman S4 403 | Có cần quyền báo cáo riêng (REPORT_VIEW)? | Hoàng Việt Anh | Proposed |
| D22 | Quyền thống kê/tra cứu thu phí (mới) | US-017…020 dùng KHOAN_THU_XEM | AC-020C | US017–020 JUnit; Postman S4 | Như D21 | Hoàng Việt Anh | Proposed |
| D23 | Mốc chốt số liệu T (mới) | `ngayChot = D` nghĩa là 23:59:59 ngày D; bỏ trống = thời điểm hiện tại | AC-018A, QD-13 | US018/019 JUnit; Postman S4 | Đồng ý cách hiểu T? | Hoàng Phúc Bảo | Proposed |
| D24 | Web hay desktop (mới) | Giữ backend web; thêm vỏ desktop JavaFX WebView (không viết lại giao diện) | Đề bài "desktop Java + MySQL"; Backlog QD-01 chọn Web, ghi "không coi là GV duyệt" | desktop/ tự kiểm tra 17/17 | Vỏ WebView có được coi là ứng dụng desktop? | Giảng viên (qua Hoàng Việt Anh, NP3-03) | Needs Lecturer Confirmation |
| D25 | Định dạng xuất (mới) | Chỉ XLSX (Apache POI); không PDF; mẫu hành chính riêng chưa làm | QD-13, AC-020A | S4XuatXlsxTest, US020 | Có bắt buộc mẫu báo cáo hành chính/PDF? | Giảng viên | Needs Lecturer Confirmation |
