// Luồng E2E giao diện Sprint 3: lập dự thảo kỳ (US-013) → phát hành + in thông báo (US-014)
// → thu phí bắt buộc + phiếu thu (US-015) → ghi nhận đóng góp tự nguyện (US-016) → quyền THU_TIEN.
// Chạy trên CSDL vừa nạp 6 script (seed Sprint 1 + 2 + 3), kỳ 12/2026 chưa lập. Ảnh đánh số từ 60.
const { chromium } = require('playwright-core');
const OUT = process.argv[2]; const B = 'http://localhost:8080'; const PW = 'BlueMoon@2026';
const KY = process.env.KY || '2026-12'; const HAN = process.env.HAN_NOP || '2026-12-31';
let stt = 60;
function kiem(ten, dk) { console.log(dk ? 'Đạt' : 'KHÔNG ĐẠT', ten); if (!dk) process.exitCode = 1; }
(async () => {
  const br = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', args: ['--no-sandbox'] });
  const moi = async () => { const c = await br.newContext({ viewport: { width: 1440, height: 900 } }); return c.newPage(); };
  const chup = (p, ten) => p.screenshot({ path: `${OUT}/${stt++}-${ten}.png`, fullPage: true });
  const dangNhap = async (p, u) => { await p.goto(B + '/login.html'); await p.fill('#tenDangNhap', u); await p.fill('#matKhau', PW); await p.click('#nut-dang-nhap'); await p.waitForURL(/trang-chu/, { timeout: 8000 }); };
  const chu = async (p, sel) => (await p.textContent(sel)) || '';

  // US-013: phụ trách phí lập dự thảo kỳ 12/2026
  const a = await moi(); await dangNhap(a, 'phi01');
  kiem('Menu phi01 có "Kỳ thu & phát hành", không có "Thu phí bắt buộc"', (await a.locator('nav >> text=Kỳ thu').count()) > 0 && !(await a.locator('nav >> text=Thu phí bắt buộc').count()));
  await a.goto(B + '/ky-thu.html?thang=' + KY); await a.waitForTimeout(900);
  kiem('US-013 Kỳ chưa lập hiển thị trạng thái Chưa lập', (await chu(a, '#so-lieu')).includes('Chưa lập')); await chup(a, 'ky-thu-chua-lap');
  await a.click('#nut-du-thao'); await a.waitForTimeout(1500);
  const kq = await chu(a, '#ket-qua');
  kiem('US-013 Thông báo "Đã lập xong bảng kê dự thảo cho kỳ 12/2026."', kq.includes('Đã lập xong bảng kê dự thảo cho kỳ 12/2026.'));
  kiem('US-013 Cảnh báo "Phát hiện 1 hộ thiếu dữ liệu diện tích hoặc đơn giá"', kq.includes('Phát hiện 1 hộ thiếu dữ liệu diện tích hoặc đơn giá'));
  const soDuThao = +(await a.textContent('#so-lieu .o-so-lieu:nth-child(3) .so'));
  kiem(`US-013 Tab hộ hợp lệ có ${soDuThao} bảng kê dự thảo (seed sạch: 20)`, soDuThao >= 20 && (await a.locator('#than-bang tr').count()) === soDuThao); await chup(a, 'ky-thu-du-thao');
  await a.click('#than-bang tr:has-text("HD001") [data-xem]'); await a.waitForTimeout(500);
  kiem('US-013 Chi tiết HD001: 66,2 m² × 5.000 = 331.000 đ', (await chu(a, '.hop-thoai')).includes('66.2 m² × 5000 đ/m²')); await chup(a, 'ky-thu-chi-tiet-cong-thuc');
  await a.click('.hop-thoai [data-dong]');
  await a.click('button[data-tab=loi]'); await a.waitForTimeout(300);
  kiem('US-013 Tab lỗi có HD030 thiếu diện tích căn C-101', (await chu(a, '#than-loi')).includes('HD030') && (await chu(a, '#than-loi')).includes('Thiếu diện tích')); await chup(a, 'ky-thu-tab-loi');
  await a.click('button[data-tab=hop-le]');

  // US-014: phát hành, bắt buộc hạn nộp
  await a.click('#nut-phat-hanh'); await a.waitForTimeout(400); await a.click('#nut-xn'); await a.waitForTimeout(300);
  kiem('US-014 Thiếu hạn nộp → "Vui lòng chọn ngày hạn nộp tiền trước khi phát hành."', (await chu(a, '[data-cho=hanNop]')).includes('Vui lòng chọn ngày hạn nộp tiền trước khi phát hành.')); await chup(a, 'phat-hanh-thieu-han-nop');
  await a.fill('#hanNop', HAN); await a.click('#nut-xn'); await a.waitForTimeout(1500);
  kiem(`US-014 "Đã phát hành thành công ${soDuThao} thông báo thu phí kỳ 12/2026."`, (await chu(a, '#ket-qua')).includes(`Đã phát hành thành công ${soDuThao} thông báo thu phí kỳ 12/2026.`));
  kiem('US-014 Sau phát hành nút Phát hành bị khóa (không còn dự thảo)', await a.isDisabled('#nut-phat-hanh')); await chup(a, 'phat-hanh-thanh-cong');
  const href = await a.getAttribute('#than-bang tr:has-text("HD001") a[href^="thong-bao-phi"]', 'href');
  await a.goto(B + '/' + href); await a.waitForTimeout(900);
  const tb = await chu(a, '#giay');
  kiem('US-014 Thông báo HD001 có mã BK-202612-HD001, hạn 31/12/2026, tổng 794.400 đ', tb.includes('BK-202612-HD001') && tb.includes('31/12/2026') && tb.includes('794.400'));
  await chup(a, 'thong-bao-phi-in');

  // US-015: thu ngân thu tiền
  const t = await moi(); await dangNhap(t, 'thu01');
  await t.goto(B + '/ky-thu.html?thang=' + KY); await t.waitForTimeout(900);
  kiem('THU_TIEN: thu01 xem kỳ thu nhưng không thấy nút lập/phát hành', !(await t.isVisible('#nut-du-thao')) && !(await t.isVisible('#nut-phat-hanh')));
  await t.goto(B + '/thu-phi.html?thang=' + KY); await t.waitForTimeout(500); await t.fill('#tuKhoa', 'HD001'); await t.click('#form-loc button[type=submit]'); await t.waitForTimeout(900);
  kiem('US-015 Danh sách bảng kê chưa nộp kỳ 12/2026 có dữ liệu', (await t.locator('#than-bang [data-thu]').count()) > 0); await chup(t, 'thu-phi-danh-sach');
  await t.click('#than-bang tr:first-child [data-thu]'); await t.waitForTimeout(700);
  await t.click('#nut-luu'); await t.waitForTimeout(300);
  kiem('US-015 Chưa chọn hình thức → "Vui lòng chọn hình thức thanh toán."', (await chu(t, '[data-cho=hinhThuc]')).includes('Vui lòng chọn hình thức thanh toán.'));
  await t.fill('#soTien', '500000'); await t.check('input[name=hinhThuc][value=TIEN_MAT]'); await t.click('#nut-luu'); await t.waitForTimeout(800);
  kiem('US-015 Thu 500.000 → từ chối "Số tiền thực nhận phải bằng đúng … (794.400 đ)"', (await chu(t, '.hop-thoai .loi-chung')).includes('Số tiền thực nhận phải bằng đúng tổng số tiền phải thu của bảng kê (794.400 đ)'));
  await chup(t, 'thu-phi-sai-so-tien');
  await t.fill('#soTien', '794400'); await t.click('#nut-luu'); await t.waitForURL(/phieu-thu/, { timeout: 8000 }); await t.waitForTimeout(900);
  const pt = await chu(t, '#giay');
  kiem('US-015 Thu đúng → phiếu thu PT-…, bằng chữ, chân phiếu khóa chỉnh sửa', /PT-\d{6}-\d{5}/.test(pt) && pt.includes('Bảy trăm chín mươi tư nghìn bốn trăm đồng') && pt.includes('Chứng từ điện tử đã khóa chỉnh sửa. Bản in lại giữ nguyên mã phiếu gốc.'));
  kiem('MH-07 Phiếu thu không có nút Sửa/Xóa', !(await t.locator('button:has-text("Sửa"), button:has-text("Xóa")').count()));
  await chup(t, 'phieu-thu-bat-buoc');
  await t.goto(B + '/thu-phi.html?thang=' + KY); await t.waitForTimeout(500); await t.selectOption('#trangThai', 'DA_NOP'); await t.fill('#tuKhoa', ''); await t.click('#form-loc button[type=submit]'); await t.waitForTimeout(900);
  kiem('US-015 Bảng kê HD001 chuyển Đã nộp, có nút Xem phiếu', (await chu(t, '#than-bang')).includes('HD001') && (await chu(t, '#than-bang')).includes('Xem phiếu')); await chup(t, 'thu-phi-da-nop');

  // US-016: đóng góp tự nguyện (đợt DOT-2026-02 đang mở trong seed)
  await t.goto(B + '/thu-dong-gop.html'); await t.waitForTimeout(1200);
  kiem('US-016 Hộ chưa đóng hiển thị "Chưa ghi nhận đóng góp"', (await chu(t, '#than-bang')).includes('Chưa ghi nhận đóng góp')); await chup(t, 'dong-gop-danh-sach');
  await t.click('#than-bang tr:first-child [data-ho]'); await t.waitForTimeout(500);
  await t.fill('#soTien', '0'); await t.click('#nut-luu'); await t.waitForTimeout(300);
  kiem('US-016 Số tiền 0 → "Số tiền đóng góp tự nguyện phải lớn hơn 0 đồng."', (await chu(t, '[data-cho=soTien]')).includes('phải lớn hơn 0 đồng'));
  await t.fill('#soTien', '150000'); await t.click('#nut-luu'); await t.waitForTimeout(1200);
  kiem('US-016 Ghi nhận thành công, hỏi mở phiếu', (await chu(t, '.hop-thoai')).includes('Đã lập phiếu PT-')); await chup(t, 'dong-gop-thanh-cong');
  await t.click('.hop-thoai button[data-tl="1"]'); await t.waitForURL(/phieu-thu/, { timeout: 8000 }); await t.waitForTimeout(800);
  kiem('US-016 Phiếu thu đóng góp tự nguyện 150.000 đ', (await chu(t, '#giay')).includes('Đóng góp tự nguyện') && (await chu(t, '#giay')).includes('150.000')); await chup(t, 'phieu-thu-tu-nguyen');
  await t.goto(B + '/thu-dong-gop.html?dot=1'); await t.waitForTimeout(1200);
  kiem('US-016 Đợt đã kết thúc: cảnh báo, không có nút Ghi nhận', (await chu(t, '#canh-bao-dot')).includes('Đợt vận động này đã kết thúc, hệ thống ngừng tiếp nhận đóng góp bổ sung.') && !(await t.locator('[data-ho]').count()));
  await chup(t, 'dong-gop-dot-ket-thuc');

  // Quyền: phi01 không có THU_TIEN gõ thẳng URL → 403
  await a.goto(B + '/thu-phi.html'); await a.waitForTimeout(600);
  kiem('THU_TIEN: phi01 mở thu-phi.html → trang 403', /403/.test(a.url())); 
  await br.close();
})();
