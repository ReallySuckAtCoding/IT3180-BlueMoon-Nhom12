// Luồng E2E giao diện: Đăng ký → Duyệt → Đăng nhập → Đổi MK → Hồ sơ → Tạo hộ (lỗi trùng, rồi thành công) → Đăng xuất + Back
const { chromium } = require('playwright-core');
const OUT = process.argv[2]; const B = 'http://localhost:8080'; const PW = 'BlueMoon@2026';
const ketQua = []; let stt = 20;
function kiem(ten, dk) { ketQua.push([ten, dk ? 'Đạt' : 'KHÔNG ĐẠT']); console.log(dk ? 'Đạt' : 'KHÔNG ĐẠT', ten); if (!dk) process.exitCode = 1; }
(async () => {
  const br = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', args: ['--no-sandbox'] });
  const moi = async () => { const c = await br.newContext({ viewport: { width: 1440, height: 900 } }); return c.newPage(); };
  const chup = (p, ten) => p.screenshot({ path: `${OUT}/${stt++}-${ten}.png` });
  const dangNhap = async (p, u, mk) => { await p.goto(B + '/login.html'); await p.fill('#tenDangNhap', u); await p.fill('#matKhau', mk); await p.click('#nut-dang-nhap'); };
  const tdn = 'nv.demo' + (Date.now() % 10000);
  // 0. Phiên hết hạn ở trình duyệt → tự về đăng nhập (S1-04)
  let h = await moi(); await h.goto(B + '/login.html');
  await h.evaluate(() => { localStorage.setItem('bm_token', 'x'); localStorage.setItem('bm_nguoi_dung', '{"tenDangNhap":"x","danhSachQuyen":[]}'); localStorage.setItem('bm_het_han', '2000-01-01T00:00:00Z'); });
  await h.goto(B + '/trang-chu.html'); await h.waitForTimeout(800);
  kiem('S1-04 Token hết hạn → tự chuyển login.html', h.url().includes('login.html'));
  // 1. Đăng ký: trùng tên → lỗi dưới trường; rồi tên mới
  let k = await moi();
  await k.goto(B + '/dang-ky.html');
  for (const [id, v] of [['tenDangNhap', 'admin'], ['hoTen', 'Thử trùng'], ['matKhau', PW], ['xacNhanMatKhau', PW]]) await k.fill('#' + id, v);
  await k.click('#nut-gui'); await k.waitForTimeout(800);
  kiem('US-001 Trùng tên đăng nhập hiện lỗi dưới trường', ((await k.textContent('[data-cho=tenDangNhap]')) || '').includes('đã được sử dụng')); await chup(k, 'gd-dang-ky-trung-ten');
  await k.goto(B + '/dang-ky.html');
  for (const [id, v] of [['tenDangNhap', tdn], ['hoTen', 'Nhân viên Demo'], ['soDienThoai', '0933444555'], ['email', 'nv.demo@vidu.vn'], ['matKhau', PW], ['xacNhanMatKhau', PW]]) await k.fill('#' + id, v);
  await k.click('#nut-gui'); await k.waitForTimeout(800);
  kiem('US-001 Đăng ký qua giao diện hiện thông báo chờ duyệt', (await k.textContent('#ket-qua')).includes('chờ quản trị duyệt')); await chup(k, 'gd-dang-ky-thanh-cong');
  // 2. Quản trị duyệt
  let a = await moi(); await dangNhap(a, 'admin', PW); await a.waitForURL(/trang-chu/);
  await a.goto(B + '/phan-quyen.html'); await a.waitForTimeout(800);
  await a.click(`tr[data-id] >> text=${tdn}`); await a.waitForTimeout(500); await chup(a, 'gd-chon-yeu-cau');
  await a.click('#form-duyet button[type=submit]'); await a.waitForTimeout(400); await chup(a, 'gd-xac-nhan-duyet');
  await a.click('.lop-phu .nut-chinh'); await a.waitForTimeout(900);
  kiem('US-001 Quản trị duyệt qua giao diện (yêu cầu rời tab Chờ duyệt)', !(await a.content()).includes(`>${tdn}<`)); await chup(a, 'gd-da-duyet');
  // 3. Đăng nhập tài khoản mới, thấy menu theo quyền (chỉ xem)
  let n = await moi(); await dangNhap(n, tdn, PW); await n.waitForURL(/trang-chu/, { timeout: 8000 }); await n.waitForTimeout(600);
  kiem('US-002/005 Tài khoản mới đăng nhập, không thấy menu Tài khoản & phân quyền', !(await n.locator('nav >> text=Tài khoản & phân quyền').count()));
  await n.goto(B + '/ho-dan.html'); await n.waitForTimeout(800);
  kiem('US-005 Chỉ quyền Xem: nút Tạo hồ sơ hộ bị ẩn', !(await n.isVisible('#nut-tao')));
  // 4. Hồ sơ
  await n.goto(B + '/ho-so.html'); await n.waitForTimeout(600);
  await n.fill('#soDienThoai', '12345'); await n.click('#nut-luu'); await n.waitForTimeout(500);
  kiem('US-004 SĐT sai định dạng báo lỗi dưới trường', (await n.content()).includes('10 chữ số')); await chup(n, 'gd-ho-so-loi-sdt');
  await n.fill('#soDienThoai', '0933444556'); await n.click('#nut-luu'); await n.waitForTimeout(800);
  await n.reload(); await n.waitForTimeout(700);
  kiem('US-004 Lưu SĐT hợp lệ, tải lại vẫn còn', (await n.inputValue('#soDienThoai')) === '0933444556');
  // 5. Đổi mật khẩu: sai MK cũ rồi đúng
  await n.goto(B + '/doi-mat-khau.html'); await n.waitForTimeout(500);
  const ids = await n.$$eval('form input[type=password]', xs => xs.map(x => x.id));
  await n.fill('#' + ids[0], 'sai-mat-khau-cu'); await n.fill('#' + ids[1], PW + '#2'); await n.fill('#' + ids[2], PW + '#2');
  await n.click('#nut-luu'); await n.waitForTimeout(700);
  kiem('US-003 Sai mật khẩu hiện tại báo lỗi', (await n.content()).includes('không đúng')); await chup(n, 'gd-doi-mk-sai');
  await n.fill('#' + ids[0], PW); await n.fill('#' + ids[1], PW + '#2'); await n.fill('#' + ids[2], PW + '#2'); await n.click('#nut-luu'); await n.waitForTimeout(400);
  if (await n.isVisible('.lop-phu .nut-chinh')) await n.click('.lop-phu .nut-chinh');
  await n.waitForURL(/login/, { timeout: 8000 }).catch(() => {});
  kiem('US-003 Đổi MK thành công → về trang đăng nhập', n.url().includes('login')); await n.waitForTimeout(400); await chup(n, 'gd-doi-mk-xong');
  await dangNhap(n, tdn, PW + '#2'); await n.waitForURL(/trang-chu/, { timeout: 8000 }).catch(() => {});
  kiem('US-003 Đăng nhập bằng mật khẩu mới', n.url().includes('trang-chu'));
  // 6. Tạo hộ bằng quản trị: trùng mã → lỗi; rồi mã mới → thành công, tìm lại được
  await a.goto(B + '/ho-dan.html'); await a.waitForTimeout(800); await a.click('#nut-tao'); await a.waitForTimeout(600);
  await a.fill('#maHo', 'HD001'); await a.selectOption('#canHoId', { index: 1 }); await a.fill('#tenChuHo', 'Trần Demo');
  await a.click('#nut-luu-tao'); await a.waitForTimeout(700);
  kiem('US-006 Trùng mã hộ báo lỗi dưới trường', (await a.content()).includes('đã tồn tại') || (await a.content()).includes('đã được sử dụng')); await chup(a, 'gd-tao-ho-trung-ma');
  await a.fill('#maHo', 'HD021'); await a.click('#nut-luu-tao'); await a.waitForTimeout(900);
  await a.fill('#form-loc input', 'HD021'); await a.click('#form-loc button[type=submit]'); await a.waitForTimeout(800);
  kiem('US-006 Tạo hộ HD021 và tìm lại được', (await a.locator('tbody >> text=HD021').count()) > 0); await chup(a, 'gd-tao-ho-thanh-cong');
  // 6b. Quản trị đổi quyền (thêm HO_DAN_SUA) → phiên cũ của tài khoản đích bị hủy
  await a.goto(B + '/phan-quyen.html'); await a.waitForTimeout(800);
  await a.click('button[data-tab=""]'); await a.waitForTimeout(800);
  await a.click(`tr[data-id] >> text=${tdn}`); await a.waitForTimeout(500);
  await a.check('#form-vai-tro input[value=HO_DAN_SUA]'); await a.click('#form-vai-tro button[type=submit]'); await a.waitForTimeout(400);
  await a.click('.lop-phu .nut-chinh'); await a.waitForTimeout(900); await chup(a, 'gd-doi-quyen');
  await n.goto(B + '/ho-dan.html'); await n.waitForTimeout(1200);
  kiem('US-005 Sau khi quản trị đổi quyền, phiên cũ bị đưa về đăng nhập', n.url().includes('login'));
  await dangNhap(n, tdn, PW + '#2'); await n.waitForURL(/trang-chu/, { timeout: 8000 }).catch(() => {});
  await n.goto(B + '/ho-dan.html'); await n.waitForTimeout(800);
  kiem('US-005 Đăng nhập lại có quyền Sửa: thấy nút Tạo hồ sơ hộ', await n.isVisible('#nut-tao'));
  // 7. Đăng xuất rồi Back
  await n.click('#nut-dang-xuat'); await n.waitForTimeout(300); await n.click('.lop-phu .nut-chinh'); await n.waitForURL(/login/, { timeout: 8000 }).catch(() => {});
  kiem('US-002 Đăng xuất (có hộp xác nhận) về trang đăng nhập', n.url().includes('login'));
  await n.goBack(); await n.waitForTimeout(1200);
  kiem('US-002 Sau đăng xuất bấm Back không xem lại được trang nghiệp vụ', n.url().includes('login')); await chup(n, 'gd-dang-xuat-back');
  await br.close();
  console.log(ketQua.map(r => `${r[1]}\t${r[0]}`).join('\n'));
})().catch(e => { console.error(e); process.exit(1); });
