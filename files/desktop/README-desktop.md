# BlueMoon Desktop (Sprint 4, bản thử)

Vỏ ứng dụng desktop Java cho BlueMoon. **Giữ nguyên** backend Spring Boot, nghiệp vụ, phân quyền và CSDL MySQL;
JavaFX WebView hiển thị đúng giao diện hiện có, nên không cần trình duyệt. Bản web vẫn chạy như cũ (phương án dự phòng).

> Trạng thái quyết định: D24 "desktop = vỏ JavaFX WebView" là **Needs Lecturer Confirmation**. Đề bài ghi "ứng dụng desktop
> Java + MySQL"; nhóm cần hỏi giảng viên cách làm này có được chấp nhận không.
> Phụ trách: Hoàng Tùng Lâm (Part-05).

## Cách hoạt động
1. Mở cửa sổ chờ, đọc cấu hình (biến môi trường → `~/.bluemoon/bluemoon-desktop.properties` → mặc định).
2. Lần chạy đầu (chưa có mật khẩu CSDL) hiện hộp thoại nhập URL/tài khoản/mật khẩu MySQL. Có thể chọn không lưu mật khẩu.
3. Gọi `GET http://127.0.0.1:<cổng>/api/v1/he-thong/suc-khoe`:
   - 200 `UP` → dùng backend đang chạy (chế độ KẾT NỐI).
   - 503 → backend chạy nhưng không vào được CSDL → báo lỗi rõ ràng.
   - Không phản hồi → tự chạy `bluemoon-backend.jar` bằng chính bộ Java đi kèm, chờ tối đa 120 giây.
4. Chỉ khi sức khỏe `UP` mới mở `login.html` trong WebView. Lỗi → hộp thoại có đuôi nhật ký và nút "Sửa cấu hình và thử lại".
5. Đóng cửa sổ → dừng backend do chính app khởi động (chờ 15 giây rồi buộc dừng), giải phóng cổng.

Không có mật khẩu nào trong mã. Khóa JWT sinh ngẫu nhiên lần đầu và lưu trong file cấu hình (quyền rw------- trên Linux/macOS).
Nhật ký backend: `~/.bluemoon/logs/backend.log`.

| Biến môi trường | Ý nghĩa | Mặc định |
|---|---|---|
| `DB_URL` | JDBC MySQL | `jdbc:mysql://localhost:3306/bluemoon_db?...` |
| `DB_USERNAME` / `DB_PASSWORD` | Tài khoản MySQL | `root` / (hỏi lần đầu) |
| `BLUEMOON_PORT` | Cổng backend | `8080` |
| `BLUEMOON_CHE_DO` | `TU_DONG` (kết nối hoặc tự chạy), `KET_NOI` (chỉ kết nối) | `TU_DONG` |
| `BLUEMOON_BACKEND_JAR` | Đường dẫn jar backend khác | tự tìm |
| `BLUEMOON_JWT_SECRET` | Khóa JWT (≥ 32 ký tự) | sinh ngẫu nhiên |
| `BLUEMOON_DESKTOP_HOME` | Thư mục cấu hình thay cho `~/.bluemoon` | |

## Chạy từ mã nguồn
Cần JDK 17+ (đã thử JDK 21), Maven, MySQL 8 đã nạp `database/schema_sprint1..4.sql` và seed.
```bash
mvn -DskipTests package                 # ở thư mục gốc: tạo target/bluemoon-nhom12-0.4.0-sprint4.jar
cd desktop && mvn package               # tạo desktop/target/bluemoon-desktop.jar + lib/ (JavaFX theo hệ điều hành đang build)
./dong-goi/chay-desktop.sh              # Windows: dong-goi\chay-desktop.bat
```

## Đóng gói bằng jpackage
```bash
desktop/dong-goi/dong-goi-linux.sh app-image      # hoặc deb / rpm
desktop\dong-goi\dong-goi-windows.bat app-image   # hoặc exe / msi (cần WiX Toolset 3.x)
```
Kết quả ở `desktop/target/dist/BlueMoon/`. Script giữ lệnh `java` trong runtime (không dùng `--strip-native-commands`)
vì vỏ desktop cần nó để chạy backend; jar backend nằm ở `lib/app/backend/bluemoon-backend.jar` (Linux) hoặc `app\backend\` (Windows).
Người dùng cuối vẫn cần **MySQL** cài sẵn và đã nạp script CSDL; app không cài MySQL.

## Tự kiểm tra (dùng cho bằng chứng)
```bash
BLUEMOON_TK_MAT_KHAU=<mật khẩu tài khoản demo> java -jar target/bluemoon-desktop.jar --tu-kiem-tra=/tmp/dt-kq
# Linux không màn hình: xvfb-run java -jar ...
```
Chạy 11 nhóm bước DT-01…DT-11 (khởi động backend, đăng nhập trong WebView, gọi API thống kê, tra cứu, thu một bảng kê,
gửi lại cùng mã thao tác, xuất 2 file XLSX qua cầu nối, đóng app và kiểm tra cổng đã đóng), ghi `ket-qua-tu-kiem-tra.txt` và ảnh PNG.
**Lưu ý:** bước thu tiền ghi một giao dịch thật vào CSDL; chỉ chạy trên CSDL thử.

## Đã kiểm chứng / chưa kiểm chứng (12/12/2026, trên máy Linux)
- Đã: build, 2 test đơn vị, tự kiểm tra trên `java -jar` và trên bản app-image jpackage Linux (xvfb), xuất XLSX, dừng backend khi đóng.
- Chưa: bản Windows `.exe`/`.msi` (không có Windows/WiX trong môi trường), in thật ra máy in (chỉ gọi được hộp thoại in),
  hiển thị trên màn hình thật (chỉ màn hình ảo), macOS. Nhóm cần chạy thử trên máy Windows trước khi demo.
