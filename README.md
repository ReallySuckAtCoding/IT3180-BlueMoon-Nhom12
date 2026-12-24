# BlueMoon – Quản lý cư dân & thu phí chung cư (Nhóm 12, IT3180)

Bản **0.5.0-sprint5**:
- Sprint 1: US-001…US-006 (đăng ký/duyệt tài khoản, đăng nhập/đăng xuất, đổi mật khẩu, hồ sơ cá nhân, phân quyền, quản lý hộ dân – căn hộ).
- Sprint 2: US-007 nhân khẩu, US-008 biến động & hộ tại ngày D, US-009 tạm trú/tạm vắng, US-011 biểu phí bắt buộc (MH-01), US-012 đợt đóng góp tự nguyện (MH-02).
- Sprint 3: US-013 lập khoản phải thu theo kỳ (MH-03), US-014 phát hành thông báo (MH-04), US-015 thu phí bắt buộc (MH-05), US-016 ghi nhận đóng góp tự nguyện (MH-06), phiếu thu (MH-07), quyền mới THU_TIEN (mapping đề xuất).
- Sprint 4: US-010 báo cáo dân cư (GUI-14), US-017 tra cứu khoản thu và lịch sử (MH-08), US-018 thống kê phí bắt buộc (MH-09), US-019 thống kê đóng góp tự nguyện (MH-10), US-020 xuất báo cáo thu phí XLSX; điểm sức khỏe `/api/v1/he-thong/suc-khoe`; **ứng dụng desktop JavaFX WebView** (thư mục `desktop/`, xem `desktop/README-desktop.md`).
- Quyết định Sprint 4 (D21–D25) đang ở trạng thái Proposed / Needs Lecturer Confirmation: `docs/thiet-ke/decision-log-sprint4.md`.
- Sau Sprint 5 (25/12/2026): giới hạn đăng nhập sai (5 lần → chặn 5 phút), gửi trùng cùng lúc trả lại phiếu cũ thay vì báo lỗi, sửa link in biên nhận ở MH-10 và nhãn ngày kết thúc ở Tạm trú/tạm vắng.
- Sprint 5: sửa 10 lỗi LG-01, 10, 12, 16, 18, 19, 20, 21, 22, 25 (DOCX rà soát lỗi); làm lại giao diện web (màu trầm, bảng gọn, bỏ biểu tượng emoji và mã yêu cầu trên tiêu đề trang); MH-10 mở rộng (mục tiêu, % hoàn thành, biểu đồ, lọc ngày/tòa/tầng, chi tiết hộ, in biên nhận); thông báo trong ứng dụng (quá hạn phí, đợt đóng góp mới); số liệu tài chính ở Trang chủ; nhật ký kiểm toán chỉ thêm mới. Quyết định D26–D38: `docs/thiet-ke/decision-log-sprint5.md`; API: `docs/api-sprint5.md`; CSDL: `docs/thiet-ke-csdl-sprint5.md`.

> Mã nguồn được viết mới cho Nhóm 12, theo bảng phân công Sprint 1. Bài mẫu Nhóm 13 chỉ dùng để tham khảo cấu trúc; không sao chép mã.

## Công nghệ
Java 17 · Spring Boot 3.3 (Web, Security, Data JPA, Validation) · JWT (jjwt 0.12) · MySQL 8 · HTML/CSS/JS thuần (phục vụ tĩnh bởi Spring) · springdoc-openapi (Swagger) · JUnit 5 + H2 cho kiểm thử · Postman/newman cho kiểm thử API.

## Chạy nhanh (≈ 10 phút trên máy sạch)
Yêu cầu: JDK 17+, Maven 3.9+, MySQL 8.

```bash
# 1. Tạo CSDL bluemoon_db + dữ liệu demo: 11 script Sprint 1–5 (XÓA bluemoon_db cũ). Mật khẩu MySQL hỏi khi chạy, không lưu vào file.
./database/nap-csdl.sh root          # Windows: database\nap-csdl.bat root
#    Nâng cấp CSDL Sprint 4 đang có (không xóa): chạy lần lượt database/schema_sprint5_01…04.sql (đọc ghi chú trong 03 trước).

# 2. Cấu hình kết nối và khóa JWT (LG-01: mã nguồn không còn khóa mặc định)
export DB_USERNAME=root
export DB_PASSWORD='<mật khẩu MySQL của bạn>'
export BLUEMOON_JWT_SECRET='<chuỗi ngẫu nhiên ≥ 32 ký tự>'   # bỏ trống: khóa tạm mỗi lần chạy, phải đăng nhập lại sau khi khởi động lại

# 3. Chạy (nên đặt múi giờ Việt Nam vì hạn nộp/quá hạn tính theo Asia/Ho_Chi_Minh)
mvn spring-boot:run -Dspring-boot.run.jvmArguments=-Duser.timezone=Asia/Ho_Chi_Minh
```

Bản desktop của Sprint 4 (Sprint 5 không phát triển thêm): `cd desktop && mvn package && ./dong-goi/chay-desktop.sh` – chi tiết, đóng gói jpackage và những gì chưa kiểm chứng trên Windows: `desktop/README-desktop.md`.

Mở trình duyệt:
- Giao diện: http://localhost:8080/login.html
- Swagger: http://localhost:8080/swagger-ui.html

`nap-csdl` luôn xóa và tạo lại `bluemoon_db`; chỉ dùng trên CSDL thử.

## Tài khoản demo (chỉ dữ liệu thử, không phải bí mật thật)
Mật khẩu chung của mọi tài khoản demo: `BlueMoon@2026`

| Tên đăng nhập | Vai trò / trạng thái | Dùng để demo |
|---|---|---|
| admin | Quản trị | Duyệt, từ chối, đổi vai trò, khóa; toàn quyền hộ dân |
| bqt01 | Thành viên BQT, quyền Xem + Sửa hộ dân | Thêm/sửa/ngừng hiệu lực hộ, căn |
| xem01 | Thành viên BQT, chỉ quyền Xem (hộ dân + khoản thu) | Thấy dữ liệu nhưng không có nút sửa; gọi API ghi bị 403 |
| phi01 | Thành viên BQT, quyền Xem + Cấu hình khoản thu (Sprint 2) | Thêm mức giá biểu phí, tạo/kết thúc/xóa đợt đóng góp; không sửa được hộ dân |
| thu01 | Thành viên BQT, quyền Xem khoản thu + Thu tiền (Sprint 3) | Thu phí, ghi nhận đóng góp, in phiếu; không lập/phát hành kỳ thu |
| cho01 | Chờ duyệt | Đăng nhập bị chặn; xuất hiện ở tab Chờ duyệt |
| tuchoi01 | Bị từ chối | Đăng nhập bị chặn kèm lý do |
| khoa01 | Bị khóa | Đăng nhập bị chặn |

## Kiểm thử
```bash
mvn test                       # 102 ca JUnit (78 ca Sprint 1–4 + 24 ca Sprint 5), dùng H2, không cần MySQL
# Cần app đang chạy trên CSDL vừa nạp bằng nap-csdl. Thứ tự (giao diện S3 và Postman S3 chạy được một lần mỗi lần nạp):
cd kiem-thu-giao-dien && npm i playwright-core && node luong-giao-dien-sprint3.js ../docs/demo/anh && cd ..   # 24 điểm kiểm
npx newman run postman/BlueMoon_Sprint3.postman_collection.json   # 91 kiểm tra
npx newman run postman/BlueMoon_Sprint2.postman_collection.json   # 109 kiểm tra
npx newman run postman/BlueMoon_Sprint1.postman_collection.json   # 87 kiểm tra
cd kiem-thu-giao-dien && node luong-giao-dien-sprint2.js ../docs/demo/anh && node luong-giao-dien.js ../docs/demo/anh && cd ..   # 30 + 34 điểm kiểm
npx newman run postman/BlueMoon_Sprint4.postman_collection.json   # 92 kiểm tra
cd kiem-thu-giao-dien && node luong-giao-dien-sprint4.js ../docs/demo/anh-sprint4 && cd ..   # 20 điểm kiểm
npx newman run postman/BlueMoon_Sprint5.postman_collection.json   # 78 request, 138 kiểm tra (ghi dữ liệu có hậu tố ngẫu nhiên, chạy lặp được)
cd kiem-thu-giao-dien && node luong-giao-dien-sprint5.js ../docs/demo/anh-sprint5 && cd ..   # 34 điểm kiểm, có kiểm tra lỗi console
```
Kết quả kiểm thử: `docs/kiem-thu/bien-ban-kiem-thu-sprint5.md`.

## Cấu trúc
```
database/        nap-csdl.sh/.bat (nạp 11 script), schema_sprint1…4.sql, seed_sprint1…3.sql, schema_sprint5_01…04.sql
src/main/java/com/bluemoon/
  config/ controller/ dto/ exception/ model/ repository/ security/ service/
src/main/resources/static/   login, dang-ky, trang-chu, phan-quyen, ho-so, doi-mat-khau, ho-dan, can-ho, nhan-khau, bien-dong, tam-tru, danh-muc-phi, dot-dong-gop, ky-thu, thong-bao-phi, thu-phi, thu-dong-gop, phieu-thu, tra-cuu-khoan-thu, thong-ke-thu-phi, thong-ke-dong-gop, bao-cao-dan-cu, thong-bao-ung-dung, nhat-ky-kiem-toan, 403 + css/js
src/test/java/com/bluemoon/  US001…US020 *Test.java, S4*/S5*Test.java
desktop/         Vỏ JavaFX WebView + đóng gói jpackage (desktop/README-desktop.md)
postman/         Collection kiểm thử API + phân quyền
docs/            Quy ước, CSDL, API, ma trận quyền, bổ sung GUI, sơ đồ tuần tự, kết quả kiểm thử, kịch bản demo
```

## Quy ước chính
Xem `docs/QUY_UOC.md`. Tóm tắt: API `/api/v1/<tài-nguyên>` kebab-case tiếng Việt; lỗi `{ma_loi, thong_bao, loi_truong, thoi_diem}`; phân trang `{items, page, size, tongSo, tongTrang}`; không xóa vật lý hộ dân (ngừng hiệu lực).
