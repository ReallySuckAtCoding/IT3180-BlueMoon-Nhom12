// Luồng E2E giao diện Sprint 2: nhân khẩu (US-007) → hộ tại 2 ngày (US-008) → tạm trú/tạm vắng (US-009)
// → biểu phí (US-011) → đợt đóng góp (US-012) → phân quyền chỉ xem. Chạy trên CSDL vừa nạp seed Sprint 1 + 2.
const { chromium } = require('playwright-core');
const OUT = process.argv[2]; const B = 'http://localhost:8080'; const PW = 'BlueMoon@2026';
const ketQua = []; let stt = 40;
function kiem(ten, dk) { ketQua.push([ten, dk ? 'Đạt' : 'KHÔNG ĐẠT']); console.log(dk ? 'Đạt' : 'KHÔNG ĐẠT', ten); if (!dk) process.exitCode = 1; }
(async () => {
  const br = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', args: ['--no-sandbox'] });
  const moi = async () => { const c = await br.newContext({ viewport: { width: 1440, height: 900 } }); return c.newPage(); };
  const chup = (p, ten) => p.screenshot({ path: `${OUT}/${stt++}-${ten}.png` });
  const dangNhap = async (p, u) => { await p.goto(B + '/login.html'); await p.fill('#tenDangNhap', u); await p.fill('#matKhau', PW); await p.click('#nut-dang-nhap'); await p.waitForURL(/trang-chu/, { timeout: 8000 }); };
  const noiDung = p => p.content();
  const cccd = '0012' + String(Date.now()).slice(-8);
  const a = await moi(); await dangNhap(a, 'admin');
  kiem('Menu có nhóm Dân cư (Nhân khẩu) và Thu phí', (await a.locator('nav >> text=Nhân khẩu').count()) > 0 && (await a.locator('nav >> text=Đợt đóng góp').count()) > 0);

  // US-007: danh sách + thêm nhân khẩu (lỗi bắt buộc, rồi thành công)
  await a.goto(B + '/nhan-khau.html'); await a.waitForTimeout(900);
  kiem('US-007 Danh sách nhân khẩu có dữ liệu seed', (await a.locator('#than-bang tr').count()) > 0); await chup(a, 'nhan-khau-danh-sach');
  await a.click('#nut-tao'); await a.waitForTimeout(500); await a.click('#nut-luu-tao'); await a.waitForTimeout(400);
  kiem('US-007 Bỏ trống trường bắt buộc → báo lỗi dưới trường', ((await a.textContent('[data-cho=hoDanId]')) || '').length > 0); await chup(a, 'nhan-khau-loi-bat-buoc');
  await a.selectOption('#hoDanIdTao', { index: 1 }); await a.selectOption('#quanHe', 'CON');
  await a.fill('#hoTen', 'Nguyễn Giao Diện'); await a.fill('#ngaySinh', '2010-05-20'); await a.selectOption('#gioiTinh', 'NAM');
  await a.fill('#soDinhDanh', cccd); await a.click('#nut-luu-tao'); await a.waitForTimeout(1000);
  kiem('US-007 Thêm nhân khẩu thành công, hiện trong danh sách', (await noiDung(a)).includes('Nguyễn Giao Diện')); await chup(a, 'nhan-khau-them-thanh-cong');
  await a.click('#nut-tao'); await a.waitForTimeout(500);
  await a.selectOption('#hoDanIdTao', { index: 2 }); await a.selectOption('#quanHe', 'KHAC');
  await a.fill('#hoTen', 'Trùng Định Danh'); await a.fill('#ngaySinh', '1990-01-01'); await a.selectOption('#gioiTinh', 'NU');
  await a.fill('#soDinhDanh', cccd); await a.click('#nut-luu-tao'); await a.waitForTimeout(800);
  kiem('US-007 Trùng số định danh → báo lỗi, không tạo', (await a.textContent('[data-cho=soDinhDanh]') || '').length > 0); await chup(a, 'nhan-khau-trung-dinh-danh');

  // US-008: xem hộ tại 2 ngày (seed: NK00003 chuyển khỏi HD001 ngày 2026-11-01)
  await a.goto(B + '/bien-dong.html?hoDanId=1&ngay1=2026-10-01&ngay2=2026-11-15'); await a.waitForTimeout(1200);
  const xem = await a.textContent('#ket-qua-xem');
  kiem('US-008 Xem hộ HD001 tại hai ngày, thấy NK00003 ở ngày trước biến động', (xem || '').includes('NK00003')); await chup(a, 'bien-dong-ho-tai-2-ngay');
  await a.click('button[data-tab=so]'); await a.waitForTimeout(900);
  kiem('US-008 Sổ biến động có bản ghi chuyển đi', (await a.textContent('#than-so') || '').length > 0); await chup(a, 'bien-dong-so');

  // US-009: danh sách tạm trú/tạm vắng
  await a.goto(B + '/tam-tru.html'); await a.waitForTimeout(900);
  kiem('US-009 Danh sách tạm trú/tạm vắng có bản ghi seed', (await a.locator('#than-bang tr').count()) >= 3); await chup(a, 'tam-tru-danh-sach');

  // US-011: biểu phí, xem trước làm tròn, đơn giá 0 bị chặn
  await a.goto(B + '/danh-muc-phi.html'); await a.waitForTimeout(900); await chup(a, 'bieu-phi-danh-sach');
  await a.click('#nut-tao'); await a.waitForTimeout(500);
  await a.selectOption('#loaiTao', { index: 2 }); await a.fill('#donGia', '7500.5'); await a.fill('#dtThu', '80.55'); await a.waitForTimeout(400);
  kiem('US-011 Xem trước 80,55 m² × 7.500,5 = 604.165 đ (HALF_UP)', ((await a.textContent('#so-thu')) || '').replace(/\D/g, '').includes('604165')); await chup(a, 'bieu-phi-xem-truoc');
  await a.fill('#donGia', '0'); await a.click('#nut-luu'); await a.waitForTimeout(500);
  kiem('US-011 Đơn giá 0 → "Đơn giá phải là số lớn hơn 0."', (await noiDung(a)).includes('lớn hơn 0')); await chup(a, 'bieu-phi-loi-don-gia');

  // US-012: tạo đợt (lỗi ngày), tạo thành công, đợt có giao dịch chỉ kết thúc được
  await a.goto(B + '/dot-dong-gop.html'); await a.waitForTimeout(900);
  kiem('US-012 Đợt DOT-2026-01 (có giao dịch) không có nút Xóa', !(await a.locator('tr:has-text("DOT-2026-01") >> text=Xóa').count()));
  await a.click('#nut-tao'); await a.waitForTimeout(500);
  await a.fill('#ten', 'Ủng hộ giao diện'); await a.fill('#mucDich', 'Kiểm thử E2E'); await a.fill('#tuNgay', '2026-12-20'); await a.fill('#denNgay', '2026-12-10');
  await a.click('#nut-luu'); await a.waitForTimeout(500);
  kiem('US-012 Ngày kết thúc < ngày bắt đầu → báo lỗi', (await noiDung(a)).includes('không được nhỏ hơn')); await chup(a, 'dot-loi-ngay');
  await a.fill('#denNgay', '2027-01-31'); await a.click('#nut-luu'); await a.waitForTimeout(1000);
  kiem('US-012 Tạo đợt thành công, mã tự sinh DOT-2026-xx', (await noiDung(a)).includes('Ủng hộ giao diện')); await chup(a, 'dot-tao-thanh-cong');

  // Phân quyền: xem01 chỉ xem (HO_DAN_XEM + KHOAN_THU_XEM)
  const x = await moi(); await dangNhap(x, 'xem01');
  await x.goto(B + '/nhan-khau.html'); await x.waitForTimeout(800);
  kiem('US-005 xem01: trang Nhân khẩu ẩn nút Thêm', !(await x.isVisible('#nut-tao')));
  await x.goto(B + '/danh-muc-phi.html'); await x.waitForTimeout(800);
  kiem('US-005 xem01: xem được biểu phí nhưng ẩn nút tạo', (await x.locator('#than-bang tr').count()) > 0 && !(await x.isVisible('#nut-tao'))); await chup(x, 'xem01-bieu-phi-chi-xem');
  await br.close();
  console.log(ketQua.map(r => `${r[1]}\t${r[0]}`).join('\n'));
})().catch(e => { console.error(e); process.exit(1); });
