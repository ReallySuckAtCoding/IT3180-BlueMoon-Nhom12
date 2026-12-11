# BlueMoon – Quản lý cư dân & thu phí chung cư (Nhóm 12, IT3180)

Bản **v0.1-sprint1**: US-001…US-006 (đăng ký/duyệt tài khoản, đăng nhập/đăng xuất, đổi mật khẩu, hồ sơ cá nhân, phân quyền, quản lý hộ dân – căn hộ).
Phạm vi Sprint 2 (US-007, 008, 009, 011, 012) và US-010 **chưa** có trong bản này.

> Mã nguồn được viết mới cho Nhóm 12 với sự hỗ trợ của trợ lý AI (Claude), theo bảng phân công Sprint 1. Bài mẫu Nhóm 13 chỉ dùng để tham khảo cấu trúc; không sao chép mã.

## Công nghệ
Java 17 · Spring Boot 3.3 (Web, Security, Data JPA, Validation) · JWT (jjwt 0.12) · MySQL 8 · HTML/CSS/JS thuần (phục vụ tĩnh bởi Spring) · springdoc-openapi (Swagger) · JUnit 5 + H2 cho kiểm thử · Postman/newman cho kiểm thử API.

## Chạy nhanh (≈ 10 phút trên máy sạch)
Yêu cầu: JDK 17+, Maven 3.9+, MySQL 8.

```bash
# 1. Tạo CSDL bluemoon_db và dữ liệu demo (script tự CREATE DATABASE)
mysql -u root -p < database/schema_sprint1.sql
mysql -u root -p < database/seed_sprint1.sql

# 2. Cấu hình kết nối (mặc định root, mật khẩu rỗng, localhost:3306)
export DB_USERNAME=root
export DB_PASSWORD='<mật khẩu MySQL của bạn>'
export BLUEMOON_JWT_SECRET='<chuỗi ngẫu nhiên ≥ 32 ký tự>'   # bắt buộc đổi khi triển khai thật

# 3. Chạy
mvn spring-boot:run
```

Mở trình duyệt:
- Giao diện: http://localhost:8080/login.html
- Swagger: http://localhost:8080/swagger-ui.html

Chạy lại script schema sẽ báo lỗi nếu bảng đã tồn tại; muốn làm sạch: `DROP DATABASE bluemoon_db;` rồi chạy lại bước 1.

## Tài khoản demo (chỉ dữ liệu thử, không phải bí mật thật)
Mật khẩu chung của mọi tài khoản demo: `BlueMoon@2026`

| Tên đăng nhập | Vai trò / trạng thái | Dùng để demo |
|---|---|---|
| admin | Quản trị | Duyệt, từ chối, đổi vai trò, khóa; toàn quyền hộ dân |
| bqt01 | Thành viên BQT, quyền Xem + Sửa hộ dân | Thêm/sửa/ngừng hiệu lực hộ, căn |
| xem01 | Thành viên BQT, chỉ quyền Xem | Thấy dữ liệu nhưng không có nút sửa; gọi API ghi bị 403 |
| cho01 | Chờ duyệt | Đăng nhập bị chặn; xuất hiện ở tab Chờ duyệt |
| tuchoi01 | Bị từ chối | Đăng nhập bị chặn kèm lý do |
| khoa01 | Bị khóa | Đăng nhập bị chặn |

## Kiểm thử
```bash
mvn test                       # 24 ca JUnit theo AC-001…AC-006, dùng H2, không cần MySQL
npx newman run postman/BlueMoon_Sprint1.postman_collection.json   # 49 request, cần app đang chạy trên CSDL vừa nạp seed
```

## Cấu trúc
```
database/        schema_sprint1.sql, seed_sprint1.sql
src/main/java/com/bluemoon/
  config/ controller/ dto/ exception/ model/ repository/ security/ service/
src/main/resources/static/   login, dang-ky, trang-chu, phan-quyen, ho-so, doi-mat-khau, ho-dan, can-ho, 403 + css/js
src/test/java/com/bluemoon/  US001…US006 *Test.java
postman/         Collection kiểm thử API + phân quyền
docs/            Quy ước, CSDL, API, ma trận quyền, bổ sung GUI, sơ đồ tuần tự, kết quả kiểm thử, kịch bản demo
```

## Quy ước chính
Xem `docs/QUY_UOC.md`. Tóm tắt: API `/api/v1/<tài-nguyên>` kebab-case tiếng Việt; lỗi `{ma_loi, thong_bao, loi_truong, thoi_diem}`; phân trang `{items, page, size, tongSo, tongTrang}`; không xóa vật lý hộ dân (ngừng hiệu lực).
