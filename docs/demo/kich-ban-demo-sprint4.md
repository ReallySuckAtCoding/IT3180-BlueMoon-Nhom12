# Kịch bản demo Sprint 4 (DỰ THẢO – người phụ trách demo: Nguyễn Gia Bảo, S4-DM-01)

> Buổi demo thật **chưa diễn ra**. Kịch bản dựa trên dữ liệu seed và đã được chạy tự động (giao diện S4 20/20, desktop 17/17).
Chuẩn bị: MySQL đã nạp 7 script; mở **bản desktop** (`desktop/dong-goi/chay-desktop.sh` hoặc bản jpackage). Bản web là dự phòng.

1. Mở app desktop: màn hình chờ → (lần đầu) nhập tài khoản MySQL → app tự chạy backend → trang đăng nhập. Nói rõ: không cần trình duyệt.
2. Đăng nhập `thu01`: menu có "Tra cứu & báo cáo", không có "Báo cáo dân cư" (quyền).
3. MH-08: tìm `HD002`, kỳ 11/2026 → bảng kê đã nộp, bấm số phiếu PT-202611-00001 → in lại phiếu gốc (AC-017C). Lọc theo đợt DOT-2026-01 → chỉ dòng tự nguyện.
4. MH-09: kỳ 11/2026, ngày chốt 30/11/2026 → 0 hộ quá hạn; đổi 01/12/2026 → các hộ chưa nộp quá hạn 1 ngày (AC-018B). Kỳ 05/2026 → "Không áp dụng".
5. Bấm "Xuất Excel (XLSX)" → hộp thoại Lưu file → mở file: có bộ lọc, thời điểm chốt T, thời điểm xuất (AC-020A).
6. MH-10: đợt DOT-2026-01, chốt 31/10/2026 → 300.000 đ, 2 hộ, ghi chú mẫu số và "không bị tính nợ" (AC-019).
7. Đăng xuất, đăng nhập `bqt01`: GUI-14 báo cáo hộ, tìm `HD001` → xuất XLSX (AC-010A). Gõ thẳng `thong-ke-thu-phi.html` → trang 403.
8. Đóng app → backend tự dừng.
Mật khẩu demo nằm trong README (dữ liệu thử, không phải bí mật thật).
