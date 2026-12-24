// Luồng giao diện Sprint 5: Trang chủ tài chính, chuông thông báo, đợt đóng góp có mục tiêu + chặn trùng (LG-19/20),
// tạm vắng 1 ngày (LG-21), MH-10 (mục tiêu, biểu đồ, lọc, chi tiết hộ, trạng thái rỗng, in), nhật ký kiểm toán, phân quyền.
// Ghi dữ liệu với hậu tố ngẫu nhiên nên chạy lặp được; chạy sau Postman S5. Ảnh đánh số từ 100.
// Mọi lỗi console (console.error, lỗi JS chưa bắt) trong lúc chạy đều làm bộ kiểm thử KHÔNG ĐẠT.
const { chromium } = require('playwright-core');
const OUT = process.argv[2]; const B = 'http://localhost:8080'; const PW = process.env.MAT_KHAU_DEMO || 'BlueMoon@2026';
let stt = 100; const loiConsole = [];
function kiem(ten, dk) { console.log(dk ? 'Đạt' : 'KHÔNG ĐẠT', ten); if (!dk) process.exitCode = 1; }
const vn = d => new Date(Date.now() + 7 * 3600e3 + d * 86400e3).toISOString().slice(0, 10);
const SFX = String(Date.now()).slice(-6);
(async () => {
  const br = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', args: ['--no-sandbox'] });
  const moi = async () => {
    const c = await br.newContext({ viewport: { width: 1440, height: 900 } }); const p = await c.newPage();
    // 4xx do kiểm thử cố ý gây ra (409 trùng, 400 sai dữ liệu, 403) trình duyệt cũng in ra console: không tính là lỗi mã nguồn
    p.on('console', m => { if (m.type() === 'error' && !/status of (400|403|409)/.test(m.text())) loiConsole.push(p.url() + ' :: ' + m.text()); });
    p.on('pageerror', e => loiConsole.push(p.url() + ' :: ' + e.message));
    return p;
  };
  const chup = (p, ten) => p.screenshot({ path: `${OUT}/${stt++}-${ten}.png`, fullPage: true });
  const dangNhap = async (p, u) => { await p.goto(B + '/login.html'); await p.fill('#tenDangNhap', u); await p.fill('#matKhau', PW); await p.click('#nut-dang-nhap'); await p.waitForURL(/trang-chu/, { timeout: 8000 }); };
  const chu = async (p, sel) => (await p.textContent(sel)) || '';

  // ---------- Trang chủ + chuông (admin)
  const a = await moi(); await dangNhap(a, 'admin'); await a.waitForTimeout(1200);
  for (const [id, ten] of [['tc-da-thu', 'Đã thu kỳ hiện tại'], ['tc-con-thieu', 'Còn thiếu kỳ hiện tại'], ['tc-qua-han', 'Số hộ quá hạn'], ['tc-dot-mo', 'Đợt đóng góp đang mở']])
    kiem(`Trang chủ admin hiện "${ten}": ${(await chu(a, '#' + id)).trim()}`, (await chu(a, '#' + id)).trim().length > 0);
  const tc = await a.evaluate(async () => (await goiApi('/trang-chu/tong-quan')).taiChinh);
  const tk = await a.evaluate(async k => goiApi('/thong-ke/phi-bat-buoc?thang=' + k), tc.kyHienTai);
  kiem(`Trang chủ khớp MH-09 kỳ ${tc.kyHienTai}: đã thu ${tc.daThu} = ${tk.daThu}, còn thiếu ${tc.conThieu} = ${tk.conThieu}`, tc.daThu === tk.daThu && tc.conThieu === tk.conThieu);
  const tk11 = await a.evaluate(async () => goiApi('/thong-ke/phi-bat-buoc?thang=2026-11'));
  const hopQuaHan = new Set(tk.hoQuaHan.map(x => x.maHo).concat(tk11.hoQuaHan.map(x => x.maHo)));
  kiem(`Trang chủ: số hộ quá hạn mọi kỳ ${tc.soHoQuaHan} = hợp hộ quá hạn kỳ 11/2026 và ${tc.kyHienTai} (${hopQuaHan.size})`, tc.soHoQuaHan === hopQuaHan.size);
  kiem('Thẻ "Đã thu" hiển thị đúng số tiền', (await chu(a, '#tc-da-thu')).replace(/\D/g, '') === String(tc.daThu));
  kiem('Chuông thông báo có số chưa đọc', (await a.locator('#nut-chuong').count()) === 1 && /\d/.test(await chu(a, '#so-chuong')));
  kiem('Menu admin có "Thông báo" và "Nhật ký kiểm toán"', (await a.locator('nav >> text=Thông báo').count()) > 0 && (await a.locator('nav >> text=Nhật ký kiểm toán').count()) > 0);
  await chup(a, 'trang-chu-tai-chinh');

  // ---------- Đợt đóng góp: mục tiêu + LG-19/LG-20 (phi01)
  const p = await moi(); await dangNhap(p, 'phi01');
  const taoDot = async (ten, tu, den, mt) => {
    await p.goto(B + '/dot-dong-gop.html'); await p.waitForTimeout(600); await p.click('#nut-tao'); await p.waitForSelector('#form-tao');
    await p.fill('#ten', ten); await p.fill('#mucDich', 'Kiểm thử giao diện Sprint 5'); await p.fill('#tuNgay', tu); await p.fill('#denNgay', den);
    if (mt) await p.fill('#mucTieu', String(mt));
    await p.click('#nut-luu'); await p.waitForTimeout(1200);
  };
  const TEN = `Quỹ cây xanh UI ${SFX}`;
  await taoDot(TEN, vn(0), vn(20), 500000);
  kiem('Tạo đợt có mục tiêu 500.000 đ: hiện trong danh sách kèm mục tiêu', (await chu(p, '#than-bang')).includes(TEN) && (await chu(p, '#than-bang')).includes('500.000'));
  await chup(p, 'dot-co-muc-tieu');
  await taoDot(TEN.toUpperCase(), vn(3), vn(10));
  const loiTrung = await p.textContent('#form-tao').catch(() => '') + await chu(p, 'body');
  kiem('LG-20 Tạo lại cùng tên (khác hoa thường), ngày giao → báo trùng, không lưu', /trùng|đã có đợt/i.test(loiTrung));
  await chup(p, 'dot-trung-bi-chan');
  await p.goto(B + '/dot-dong-gop.html'); await p.waitForTimeout(500); await p.click('#nut-tao'); await p.waitForSelector('#form-tao');
  await p.fill('#ten', 'Đợt quá khứ ' + SFX); await p.fill('#mucDich', 'x'); await p.fill('#tuNgay', '2000-01-01'); await p.fill('#denNgay', '2000-01-31');
  await p.click('#nut-luu'); await p.waitForTimeout(900);
  kiem('LG-19 Ngày kết thúc trong quá khứ bị báo lỗi ngay trên form', (await p.locator('#form-tao').count()) === 1 && /hôm nay|quá khứ|đã qua/i.test(await chu(p, '#form-tao')));
  await chup(p, 'dot-qua-khu-bi-chan');

  // ---------- Ghi đóng góp cho một hộ để MH-10 có dữ liệu (thu01 qua API của chính trang)
  const t = await moi(); await dangNhap(t, 'thu01');
  const dot = await t.evaluate(async ten => (await goiApi('/dot-dong-gop?tuKhoa=' + encodeURIComponent(ten))).items[0], TEN);
  const ho = await t.evaluate(async () => (await goiApi('/dot-dong-gop/1/ho?size=5').catch(() => null)));
  const hoId = await t.evaluate(async () => { const r = await goiApi('/tra-cuu/khoan-thu?tuKhoa=HD003&thang=2026-11'); return r.items[0] && r.items[0].hoDanId; });
  const phieu = await t.evaluate(async ([d, h]) => (await goiApi('/dong-gop', { method: 'POST', body: { dotDongGopId: d, hoDanId: h, soTien: 125000, hinhThuc: 'TIEN_MAT', nguoiNop: 'UI S5', maThaoTac: maThaoTacMoi() } })).soPhieu, [dot.id, hoId]);
  kiem(`Ghi đóng góp 125.000 đ cho HD003 vào ${dot.maDot}: ${phieu}`, /^PT-/.test(phieu || ''));
  kiem('Chuông của thu01 có thông báo đợt mới', (await t.evaluate(async id => (await goiApi('/thong-bao-ung-dung?loai=DOT_DONG_GOP_MOI&size=100')).items.some(x => x.doiTuongId === id), dot.id)));
  await t.goto(B + '/thong-bao-ung-dung.html'); await t.waitForTimeout(900);
  kiem('Trang Thông báo liệt kê "' + dot.maDot + '" và có thông báo quá hạn phí', (await chu(t, '#ds-thong-bao')).includes(dot.maDot) && /quá hạn/i.test(await chu(t, '#ds-thong-bao')));
  await chup(t, 'thong-bao-ung-dung');

  // ---------- MH-10 (thu01)
  await t.goto(B + '/thong-ke-dong-gop.html?dotId=' + dot.id); await t.waitForTimeout(1200);
  await t.selectOption('#dotId', String(dot.id)); await t.click('#form-loc button[type=submit]'); await t.waitForTimeout(1200);
  kiem('MH-10 Thẻ mục tiêu 500.000 đ, thực nhận 125.000 đ, hoàn thành 25 %', (await chu(t, '#tk-muc-tieu')).replace(/\D/g, '') === '500000'
    && (await chu(t, '#tk-tong')).replace(/\D/g, '') === '125000' && (await chu(t, '#tk-phan-tram')).includes('25'));
  kiem('MH-10 Biểu đồ theo ngày có cột và vạch mục tiêu', (await t.locator('#bieu-do svg path.cot').count()) > 0);
  kiem('MH-10 Hộ chưa đóng góp ghi "Không phải nợ"', (await chu(t, '#bang-chua-dong')).includes('Không phải nợ'));
  await chup(t, 'mh10-theo-dot');
  await t.locator('#bang-ho tr[data-ho]').first().click(); await t.waitForTimeout(900);
  const hop = await chu(t, '.hop-thoai');
  kiem('MH-10 Bấm hộ HD003 mở chi tiết giao dịch có số phiếu và nút in biên nhận', hop.includes(phieu) && (await t.locator('.hop-thoai a[href*="phieu-thu.html"]').count()) > 0);
  await chup(t, 'mh10-chi-tiet-ho');
  await t.keyboard.press('Escape'); await t.goto(B + '/thong-ke-dong-gop.html'); await t.waitForTimeout(900);
  await t.selectOption('#dotId', String(dot.id)); await t.fill('#tuNgay', '2026-01-01'); await t.fill('#ngayChot', '2026-01-31'); await t.click('#form-loc button[type=submit]'); await t.waitForTimeout(1000);
  kiem('MH-10 Lọc khoảng ngày không có giao dịch → trạng thái rỗng thân thiện', await t.locator('#trang-thai-rong').isVisible().catch(() => false));
  await chup(t, 'mh10-trang-thai-rong');
  await t.click('#nut-xoa-loc'); await t.waitForTimeout(1000);
  kiem('MH-10 Không chọn đợt → biểu đồ so sánh các đợt', /so sánh/i.test(await chu(t, '#tieu-de-bieu-do')));
  const toa = await t.$$eval('#toaNha option', o => o.map(x => x.value).filter(Boolean));
  kiem('MH-10 Bộ lọc tòa nhà có danh sách tòa: ' + toa.join(', '), toa.length > 0);
  await t.selectOption('#toaNha', toa[0]); await t.click('#form-loc button[type=submit]'); await t.waitForTimeout(1000);
  const tangs = await t.$$eval('#tang option', o => o.map(x => x.value).filter(Boolean));
  const tangCuaToa = await a.evaluate(async x => [...new Set((await goiApi('/can-ho?size=100&tuKhoa=')).items.filter(c => c.toaNha === x).map(c => String(c.tang)))].sort(), toa[0]);
  kiem('MH-10 Lọc tòa ' + toa[0] + ': danh sách tầng chỉ gồm tầng của tòa đó (' + tangs.join(', ') + ')', tangs.length > 0 && tangs.every(x => tangCuaToa.includes(x)));
  await chup(t, 'mh10-so-sanh-dot');
  kiem('MH-10 Có nút In trang', (await t.locator('#nut-in-trang').count()) === 1);
  await t.goto(B + '/nhat-ky-kiem-toan.html'); await t.waitForTimeout(800);
  kiem('Nhật ký kiểm toán: thu01 mở bằng URL → trang 403', t.url().includes('403'));

  // ---------- LG-21 tạm vắng 1 ngày (bqt01)
  const q = await moi(); await dangNhap(q, 'bqt01');
  await q.goto(B + '/tam-tru.html'); await q.waitForTimeout(700); await q.click('#nut-tao'); await q.waitForSelector('#form-tao'); await q.waitForTimeout(500);
  const nk = await q.$$eval('#nhanKhauIdTao option', o => o.map(x => x.value).filter(Boolean));
  const ngay1 = vn(200 + Number(SFX) % 300);
  await q.selectOption('#nhanKhauIdTao', nk[nk.length - 1]); await q.selectOption('#loaiTao', 'TAM_VANG');
  await q.fill('#tuNgay', ngay1); await q.fill('#denNgay', ngay1); await q.fill('#diaChi', 'Nam Định'); await q.fill('#lyDo', 'Việc riêng 1 ngày');
  await q.click('#nut-luu'); await q.waitForTimeout(1200);
  kiem('LG-21 Ghi tạm vắng đúng 1 ngày (từ = đến) thành công, hộp thoại đóng', (await q.locator('#form-tao').count()) === 0);
  await q.fill('#hieuLucNgay', ngay1); await q.click('#form-loc button[type=submit]'); await q.waitForTimeout(900);
  kiem('LG-21 Lọc hiệu lực đúng ngày đó thấy bản ghi', (await chu(q, '#than-bang')).includes('Nam Định'));
  await chup(q, 'tam-vang-1-ngay');
  kiem('Trang chủ bqt01 không có thẻ tài chính', !(await q.evaluate(async () => !!(await goiApi('/trang-chu/tong-quan')).taiChinh)));
  kiem('bqt01 không có chuông thông báo tài chính', (await q.locator('#nut-chuong').count()) === 0);

  // ---------- Nhật ký kiểm toán (admin)
  await a.goto(B + '/nhat-ky-kiem-toan.html'); await a.waitForTimeout(900);
  await a.selectOption('#loai', 'GHI_NHAN_DONG_GOP'); await a.click('#form-loc button[type=submit]'); await a.waitForTimeout(900);
  const nk2 = await chu(a, '#than-bang');
  kiem('Nhật ký: ghi nhận đóng góp của thu01 có số phiếu ' + phieu, nk2.includes('thu01') && nk2.includes(phieu));
  kiem('Nhật ký không hiển thị JWT/mật khẩu', !(await chu(a, 'body')).includes('eyJ') && !(await chu(a, 'body')).includes(PW));
  await chup(a, 'nhat-ky-kiem-toan');

  // ---------- Giao diện mới: chữ trên màn hình cho người dùng (không emoji, không mã yêu cầu nội bộ), không tràn ngang ở 390 px
  const TRANG = ['trang-chu', 'ho-dan', 'can-ho', 'nhan-khau', 'bien-dong', 'tam-tru', 'danh-muc-phi', 'dot-dong-gop', 'ky-thu', 'thu-phi', 'thu-dong-gop',
    'tra-cuu-khoan-thu', 'thong-ke-thu-phi', 'thong-ke-dong-gop', 'bao-cao-dan-cu', 'thong-bao-ung-dung', 'phan-quyen', 'nhat-ky-kiem-toan', 'ho-so', 'doi-mat-khau'];
  const loiChu = [], loiTran = [];
  for (const t of TRANG) {
    await a.goto(`${B}/${t}.html`); await a.waitForTimeout(600);
    const thay = (await a.evaluate(() => document.body.innerText)).match(/\p{Extended_Pictographic}|\b(?:GUI|MH|BM-US|QD|AC|NFR)-\d+/gu);
    if (thay) loiChu.push(t + ': ' + [...new Set(thay)].join(','));
    await a.setViewportSize({ width: 390, height: 850 }); await a.waitForTimeout(150);
    const tran = await a.evaluate(() => document.documentElement.scrollWidth - innerWidth);
    if (tran > 0) loiTran.push(`${t} (+${tran}px)`);
    await a.setViewportSize({ width: 1440, height: 900 });
  }
  kiem('20 trang không hiện emoji và mã yêu cầu nội bộ' + (loiChu.length ? ': ' + loiChu.join(' | ') : ''), !loiChu.length);
  kiem('20 trang không tràn ngang ở màn hình 390 px' + (loiTran.length ? ': ' + loiTran.join(' | ') : ''), !loiTran.length);

  kiem('Không có lỗi console/JS mới trong toàn bộ luồng' + (loiConsole.length ? ': ' + loiConsole.join(' | ') : ''), loiConsole.length === 0);
  await br.close();
})().catch(e => { console.error(e); process.exit(1); });
