const { chromium } = require('playwright-core');
const OUT = process.argv[2]; const B = 'http://localhost:8080';
(async () => {
  const br = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', args: ['--no-sandbox'] });
  const loi = [];
  async function trang(user) {
    const ctx = await br.newContext({ viewport: { width: 1440, height: 900 }, locale: 'vi-VN' });
    const p = await ctx.newPage();
    p.on('console', m => { if (m.type() === 'error') loi.push(`[${user}] ${p.url()} ${m.text()}`); });
    p.on('response', r => { if (r.status() === 404) loi.push('404 ' + r.url()); });
    p.on('pageerror', e => loi.push(`[${user}] ${p.url()} ${e.message}`));
    return p;
  }
  const chup = (p, ten) => p.screenshot({ path: `${OUT}/${ten}.png`, fullPage: false });
  async function dangNhap(p, u) {
    await p.goto(B + '/login.html'); await p.fill('#tenDangNhap', u); await p.fill('#matKhau', 'BlueMoon@2026');
    await p.click('#nut-dang-nhap'); await p.waitForURL(/trang-chu|ho-dan|phan-quyen/, { timeout: 8000 }); await p.waitForTimeout(800);
  }
  // khách
  let p = await trang('khach');
  await p.goto(B + '/login.html'); await p.waitForTimeout(400); await chup(p, '01-dang-nhap');
  await p.fill('#tenDangNhap', 'admin'); await p.fill('#matKhau', 'sai-mat-khau-123'); await p.click('#nut-dang-nhap'); await p.waitForTimeout(800); await chup(p, '02-dang-nhap-sai');
  await p.fill('#tenDangNhap', 'cho01'); await p.fill('#matKhau', 'BlueMoon@2026'); await p.click('#nut-dang-nhap'); await p.waitForTimeout(800); await chup(p, '03-dang-nhap-cho-duyet');
  await p.goto(B + '/dang-ky.html'); await p.fill('#tenDangNhap', 'admin'); await p.fill('#hoTen', 'Thử trùng tên');
  await p.fill('#soDienThoai', '123'); await p.fill('#matKhau', 'BlueMoon@2026'); await p.fill('#xacNhanMatKhau', 'BlueMoon@2026'); await p.click('#nut-gui'); await p.waitForTimeout(800); await chup(p, '04-dang-ky-loi-truong');
  await p.goto(B + '/ho-dan.html'); await p.waitForTimeout(800); await chup(p, '05-chua-dang-nhap-chuyen-login');
  // admin
  p = await trang('admin'); await dangNhap(p, 'admin'); await chup(p, '06-trang-chu-quan-tri');
  await p.goto(B + '/phan-quyen.html'); await p.waitForTimeout(1000); await chup(p, '07-phan-quyen-cho-duyet');
  await p.click('button[data-tab=""]'); await p.waitForTimeout(800); await chup(p, '08-phan-quyen-tat-ca');
  await p.goto(B + '/ho-dan.html'); await p.waitForTimeout(1000); await chup(p, '09-ho-dan-danh-sach');
  await p.click('#nut-tao'); await p.waitForTimeout(600); await chup(p, '10-ho-dan-them-moi');
  await p.goto(B + '/can-ho.html'); await p.waitForTimeout(1000); await chup(p, '11-can-ho-danh-sach');
  await p.goto(B + '/ho-so.html'); await p.waitForTimeout(800); await chup(p, '12-ho-so-ca-nhan');
  await p.goto(B + '/doi-mat-khau.html'); await p.waitForTimeout(600); await chup(p, '13-doi-mat-khau');
  // xem01: chỉ xem
  p = await trang('xem01'); await dangNhap(p, 'xem01'); await chup(p, '14-trang-chu-chi-xem');
  await p.goto(B + '/ho-dan.html'); await p.waitForTimeout(1000); await chup(p, '15-ho-dan-chi-xem');
  await p.goto(B + '/phan-quyen.html'); await p.waitForTimeout(1000); await chup(p, '16-khong-co-quyen-403');
  await br.close();
  console.log('Lỗi console:', loi.length ? '\n' + loi.join('\n') : 'không có');
})().catch(e => { console.error(e); process.exit(1); });
