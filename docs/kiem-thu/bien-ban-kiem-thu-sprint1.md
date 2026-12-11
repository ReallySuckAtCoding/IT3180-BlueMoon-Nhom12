# Biên bản kiểm thử Sprint 1 – US-001…US-006 (S1-09, S1-13, S1-16, S1-20, S1-24, S1-29, S1-31)

> Người phụ trách theo bảng: S1-31 Hoàng Phúc Bảo (phối hợp Đoàn Trung Nghĩa); các ca AC theo từng nhiệm vụ S1-09/13/16/20/24/29.
> **Người chạy thực tế: trợ lý AI (Claude)**, trên máy ảo của phiên làm việc, ngày 11/12/2026. Không thành viên nào đã chạy lại. Kết quả dưới đây là kết quả thật của các lần chạy đó; bằng chứng thô ở `kiem-thu/junit/` và `kiem-thu/newman-ket-qua.txt`.

## 1. Môi trường
| Thành phần | Phiên bản |
|---|---|
| JDK | OpenJDK 21 (mã biên dịch mức Java 17) |
| Maven | 3.9.11 |
| Spring Boot | 3.3.0 |
| CSDL kiểm thử tự động | H2 (chế độ MySQL), tạo lại cho mỗi ca |
| CSDL kiểm thử API/E2E | MySQL 8.0.46, nạp `schema_sprint1.sql` + `seed_sprint1.sql` trên CSDL trống |
| Trình duyệt chụp ảnh | Google Chrome headless qua Playwright |

## 2. Tổng hợp
| Bộ kiểm thử | Số ca | Đạt | Không đạt | Lệnh |
|---|---|---|---|---|
| JUnit (MockMvc, H2) | 24 | 24 | 0 | `mvn test` |
| Postman/newman trên MySQL (lần 1, CSDL mới) | 49 request / 87 assertion | 49 / 87 | 0 | `npx newman run postman/BlueMoon_Sprint1.postman_collection.json` |
| Postman/newman chạy lại lần 2 cùng CSDL | 49 / 87 | 49 / 87 | 0 | như trên (dữ liệu sinh ngẫu nhiên mỗi lần) |
| Kiểm tra ràng buộc CSDL MySQL | 6 | 6 | 0 | SQL thủ công (xem docs/thiet-ke-csdl-sprint1.md) |
| Giao diện: luồng E2E trên Chrome (hết phiên → đăng ký → duyệt → đăng nhập → hồ sơ → đổi MK → tạo hộ → đổi quyền → đăng xuất + Back) | 17 điểm kiểm | 17 | 0 | `node kiem-thu-giao-dien/luong-giao-dien.js` |
| Giao diện: chụp 16 màn hình chính (xem bằng mắt 9 ảnh) | 16 | 16 tải được, không lỗi JS | 0 | `node kiem-thu-giao-dien/chup-man-hinh.js` |

Ghi chú lỗi phát hiện trong quá trình kiểm thử, đã sửa:
| # | Lỗi | Mức | Xử lý | Trạng thái |
|---|---|---|---|---|
| L-01 | Bảng hộ dân bị tràn ngang, cột Trạng thái bị cắt ở màn 1366px | Thấp | Sửa `layout.css` (không xuống dòng ô, chia lại cột) | Đã sửa, chụp lại ảnh |
| L-02 | Trình duyệt báo 404 favicon | Thấp | Thêm `<link rel="icon" href="data:,">` | Đã sửa |
| L-03 | Thời điểm `ngayTao` lệch 7 giờ (JVM chạy UTC, JDBC dùng giờ VN) | Trung bình | Đặt múi giờ mặc định Asia/Ho_Chi_Minh trong `BlueMoonApplication` | Đã sửa, chạy lại 24 JUnit + 49 Postman: đạt |
| L-05 | Ca kiểm thử giao diện ban đầu chỉ nhập lại 1 ô mật khẩu sau lỗi (trang xóa cả 3 ô theo thiết kế) | Thấp (lỗi ca kiểm thử) | Sửa script | Đã sửa |
| L-06 | Ca "đăng xuất rồi Back" ở lần chạy đầu báo Đạt nhầm: script không bấm nút xác nhận trong hộp thoại Đăng xuất | Thấp (lỗi ca kiểm thử, dương tính giả) | Sửa script bấm xác nhận và thêm điểm kiểm "về trang đăng nhập"; chạy lại: Đạt | Đã sửa |
| L-04 | Collection Postman không chạy lại được lần 2 (mã hộ cố định) | Thấp (lỗi ca kiểm thử) | Sinh mã hộ/mã căn ngẫu nhiên | Đã sửa |
Không còn lỗi Blocker/High đang mở (theo các ca đã chạy).

## 3. Kết quả theo AC
| AC | Nội dung rút gọn | JUnit | Postman | Kết quả |
|---|---|---|---|---|
| AC-001A | Đăng ký hợp lệ → Chờ duyệt, mật khẩu băm | ac001A | AC-001A | Đạt |
| AC-001B | Trùng tên / thiếu trường → lỗi theo trường | ac001B | AC-001B | Đạt |
| AC-001C | Quản trị duyệt, chọn vai trò; lưu người duyệt, thời điểm | ac001C | AC-001C | Đạt |
| AC-001D | Chờ duyệt / Từ chối không có phiên | ac001D | AC-001D, AC-001F | Đạt |
| AC-001E | Người không có quyền gọi API duyệt → 403; gửi vaiTro khi đăng ký → 400 | ac001E | AC-001E, "bqt01 duyệt -> 403" | Đạt |
| AC-001F | Từ chối có lý do | ac001F | AC-001F | Đạt |
| AC-002A | Đăng nhập đúng → phiên hợp lệ | ac002A | AC-002A | Đạt |
| AC-002B | Sai thông tin / bị khóa → không có phiên, thông báo chung | ac002B | AC-002B ×2, QD-04 khóa | Đạt |
| AC-002C | Sau đăng xuất token cũ 401; token hết hạn / bị sửa 401 | ac002C_dangXuat, ac002C_hetHanVaSua | AC-002C, Token giả | Đạt |
| AC-003A | Đổi MK đúng → MK cũ hết dùng, phiên cũ hủy | ac003A | AC-003A ×4 | Đạt |
| AC-003B | Sai MK hiện tại / không khớp → giữ MK cũ | ac003B | AC-003B | Đạt |
| AC-003C | Không đổi được MK người khác | ac003C | (không có API) | Đạt |
| AC-004A | Xem/sửa hồ sơ của mình | ac004A | AC-004A ×2 | Đạt |
| AC-004B | SĐT/email sai → lỗi theo trường | ac004B | AC-004B | Đạt |
| AC-004C | Sửa request để đổi vai trò → từ chối | ac004C | AC-004C | Đạt |
| AC-005A | Đổi vai trò → lưu, ghi nhật ký, hủy phiên cũ | ac005A | AC-005A ×3, QD-04 | Đạt |
| AC-005B | Không có quyền thu phí gửi ghi thu trực tiếp → từ chối | ac005B (thay thế) | AC-005C (BQT gọi API quản trị) | **Đạt một phần** – Sprint 1 chưa có API thu phí; đã kiểm cùng cơ chế @PreAuthorize trên API quản trị/hộ dân. Cần kiểm lại khi có API khoản thu (Sprint 2). |
| AC-005C | Tài khoản chỉ xem sửa/xóa → 403, dữ liệu giữ nguyên | ac005C | AC-005C | Đạt |
| AC-006A | Thêm căn, thêm hộ, tra cứu lại | ac006A | AC-006A, AC-006C thêm căn | Đạt |
| AC-006B | Trùng mã / diện tích ≤ 0 / căn đã có hộ → lỗi | ac006B | AC-006B ×2, Diện tích 0 | Đạt |
| AC-006C | Cập nhật diện tích có ngày hiệu lực, giữ lịch sử | ac006C | AC-006C ×2 | Đạt |
| AC-006D | Xóa hộ bị từ chối; ngừng hiệu lực giữ hồ sơ | ac006D | AC-006D ×2, chi tiết có nhật ký | Đạt |

**Kiểm thử giao diện:** chạy tự động trên Chrome headless (Playwright), kết quả `kiem-thu/ket-qua-luong-giao-dien.txt`, ảnh 20–31 trong `demo/anh/`. Đã kiểm: token hết hạn tự về đăng nhập, đăng ký trùng tên (lỗi dưới trường), đăng ký, duyệt qua hộp xác nhận, menu/nút ẩn theo quyền, lỗi SĐT dưới trường, lưu hồ sơ, đổi mật khẩu sai/đúng rồi đăng nhập lại, trùng mã hộ, tạo hộ và tìm lại, quản trị đổi quyền làm phiên cũ bị hủy rồi đăng nhập lại có quyền mới, đăng xuất (có hộp xác nhận) rồi Back. **Chưa** chạy trên giao diện: Từ chối, Khóa/Mở khóa, Cập nhật diện tích, Ngừng hiệu lực (các chức năng này đã kiểm ở mức API). Chưa có thành viên nào chạy thử thủ công.

## 4. Kiểm thử phân quyền (S1-24)
Mỗi dòng API trong `docs/ma-tran-quyen.md` có ít nhất một ca trong JUnit hoặc Postman; riêng `khoa`/`mo-khoa` và `danh-muc`, `trang-chu/tong-quan` chưa có ca riêng theo từng vai trò (chỉ dùng gián tiếp qua giao diện). → Tiêu chí "mọi ô trong ma trận có 1 ca Đạt" **chưa đạt đầy đủ**.

## 5. Chi tiết Postman (lần chạy cuối, CSDL mới)
| # | Ca kiểm thử (Postman) | Phương thức | HTTP thực tế | Số assertion | Kết quả |
|---|---|---|---|---|---|
| 1 | S-01 Đăng nhập admin | POST | 200 | 1 | Đạt |
| 2 | S-02 Đăng nhập bqt01 | POST | 200 | 1 | Đạt |
| 3 | S-03 Đăng nhập xem01 | POST | 200 | 1 | Đạt |
| 4 | AC-001A Đăng ký tài khoản mới -> Chờ duyệt | POST | 201 | 2 | Đạt |
| 5 | AC-001B Trùng tên đăng nhập -> 409 | POST | 409 | 2 | Đạt |
| 6 | AC-001E Tự gửi vaiTro khi đăng ký -> 400 | POST | 400 | 2 | Đạt |
| 7 | AC-001D Tài khoản chờ duyệt đăng nhập -> 403 | POST | 403 | 2 | Đạt |
| 8 | AC-001 bqt01 (không phải Quản trị) duyệt -> 403 | PUT | 403 | 2 | Đạt |
| 9 | AC-001C Quản trị duyệt, cấp quyền HO_DAN_XEM | PUT | 200 | 2 | Đạt |
| 10 | AC-001F Đăng nhập tài khoản bị từ chối -> 403 | POST | 403 | 2 | Đạt |
| 11 | AC-002A Tài khoản vừa duyệt đăng nhập | POST | 200 | 2 | Đạt |
| 12 | AC-002B Sai mật khẩu -> 401 thông báo chung | POST | 401 | 2 | Đạt |
| 13 | AC-002B Tên không tồn tại -> 401 cùng thông báo | POST | 401 | 2 | Đạt |
| 14 | QD-04 Tài khoản bị khóa -> 403 | POST | 403 | 2 | Đạt |
| 15 | Không token gọi API -> 401 | GET | 401 | 2 | Đạt |
| 16 | Token giả -> 401 | GET | 401 | 2 | Đạt |
| 17 | AC-004A Xem hồ sơ của mình | GET | 200 | 2 | Đạt |
| 18 | AC-004A Sửa hồ sơ hợp lệ | PUT | 200 | 2 | Đạt |
| 19 | AC-004B SĐT/email sai định dạng -> 400 | PUT | 400 | 3 | Đạt |
| 20 | AC-004C Tự sửa vai trò qua hồ sơ -> 400 | PUT | 400 | 2 | Đạt |
| 21 | AC-005A Có quyền HO_DAN_XEM xem danh sách hộ | GET | 200 | 2 | Đạt |
| 22 | AC-005C Thiếu quyền HO_DAN_SUA tạo hộ -> 403 | POST | 403 | 2 | Đạt |
| 23 | AC-005C Thành viên BQT gọi API quản trị -> 403 | GET | 403 | 2 | Đạt |
| 24 | AC-005A Quản trị thêm quyền HO_DAN_SUA (đổi quyền) | PUT | 200 | 1 | Đạt |
| 25 | QD-04 Token cũ sau đổi quyền -> 401 | GET | 401 | 2 | Đạt |
| 26 | AC-005A Đăng nhập lại nhận quyền mới | POST | 200 | 2 | Đạt |
| 27 | Quản trị không tự đổi vai trò của mình -> 409 | PUT | 409 | 2 | Đạt |
| 28 | AC-006 Tìm căn hộ trống B-301 | GET | 200 | 1 | Đạt |
| 29 | AC-006A Thêm hộ dân mới | POST | 201 | 1 | Đạt |
| 30 | AC-006B Trùng mã hộ -> 409 | POST | 409 | 2 | Đạt |
| 31 | AC-006B Căn hộ đã có hộ -> 409 | POST | 409 | 2 | Đạt |
| 32 | AC-006 Thiếu trường bắt buộc -> 400 | POST | 400 | 2 | Đạt |
| 33 | AC-006A Sửa thông tin hộ | PUT | 200 | 1 | Đạt |
| 34 | AC-006D Xóa vật lý hộ -> 409 | DELETE | 409 | 2 | Đạt |
| 35 | AC-006D Ngừng hiệu lực hộ | PUT | 200 | 2 | Đạt |
| 36 | AC-006 Xem chi tiết hộ có nhật ký | GET | 200 | 2 | Đạt |
| 37 | AC-006C Thêm căn hộ mới | POST | 201 | 1 | Đạt |
| 38 | AC-006C Diện tích 0 -> 400 | POST | 400 | 2 | Đạt |
| 39 | AC-006C Cập nhật diện tích có hiệu lực mới | POST | 200 | 2 | Đạt |
| 40 | AC-006C Ngày hiệu lực không sau bản hiện tại -> 409 | POST | 409 | 2 | Đạt |
| 41 | Phân trang size=101 -> 400 | GET | 400 | 2 | Đạt |
| 42 | AC-003B Mật khẩu hiện tại sai -> 400 | PUT | 400 | 2 | Đạt |
| 43 | AC-003C Mật khẩu mới quá ngắn -> 400 | PUT | 400 | 2 | Đạt |
| 44 | AC-003A Đổi mật khẩu thành công | PUT | 200 | 1 | Đạt |
| 45 | AC-003A Token cũ sau đổi mật khẩu -> 401 | GET | 401 | 2 | Đạt |
| 46 | AC-003A Mật khẩu cũ không đăng nhập được | POST | 401 | 1 | Đạt |
| 47 | AC-003A Đăng nhập bằng mật khẩu mới | POST | 200 | 1 | Đạt |
| 48 | AC-002C Đăng xuất | POST | 200 | 1 | Đạt |
| 49 | AC-002C Token sau đăng xuất -> 401 | GET | 401 | 2 | Đạt |
