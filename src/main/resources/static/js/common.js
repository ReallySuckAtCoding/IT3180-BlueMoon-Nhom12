/* =====================================================================
   BlueMoon Nhóm 12 – tiện ích dùng chung (S1-04)
   goiApi: gắn token, xử lý 401 (về đăng nhập), trả lỗi {ma_loi, thong_bao, loi_truong}
   ===================================================================== */
const API_GOC = (location.protocol === 'file:' ? 'http://localhost:8080' : '') + '/api/v1';

class LoiApi extends Error {
  constructor(status, duLieu) {
    super((duLieu && duLieu.thong_bao) || 'Chưa tải được dữ liệu. Thử lại.');
    this.status = status;
    this.maLoi = (duLieu && duLieu.ma_loi) || 'LOI_KHONG_XAC_DINH';
    this.loiTruong = (duLieu && duLieu.loi_truong) || {};
  }
}

async function goiApi(duongDan, { method = 'GET', body, khongChuyenTrang401 = false } = {}) {
  const headers = { 'Accept': 'application/json' };
  const token = localStorage.getItem('bm_token');
  if (token) headers['Authorization'] = 'Bearer ' + token;
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  let res;
  try {
    res = await fetch(API_GOC + duongDan, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
  } catch (e) {
    throw new LoiApi(0, { ma_loi: 'MAT_KET_NOI', thong_bao: 'Không kết nối được máy chủ. Kiểm tra backend đang chạy ở cổng 8080.' });
  }
  const text = await res.text();
  let duLieu = null;
  if (text) { try { duLieu = JSON.parse(text); } catch (e) { duLieu = null; } }
  if (res.status === 401 && !khongChuyenTrang401) {
    localStorage.removeItem('bm_token');
    localStorage.removeItem('bm_nguoi_dung');
    const lyDo = duLieu && duLieu.ma_loi === 'CHUA_DANG_NHAP' ? 'chua_dang_nhap' : 'het_phien';
    location.replace('login.html?ly_do=' + lyDo);
    throw new LoiApi(401, duLieu);
  }
  if (!res.ok) throw new LoiApi(res.status, duLieu);
  return duLieu;
}

/* ---------- hiển thị ---------- */
function e(s) {
  return String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}
function ngay(s) {
  if (!s) return '—';
  const [y, m, d] = String(s).substring(0, 10).split('-');
  return `${d}/${m}/${y}`;
}
function ngayGio(s) {
  if (!s) return '—';
  const t = new Date(s);
  if (isNaN(t)) return s;
  const p = n => String(n).padStart(2, '0');
  return `${p(t.getDate())}/${p(t.getMonth() + 1)}/${t.getFullYear()} ${p(t.getHours())}:${p(t.getMinutes())}`;
}
function soM2(v) {
  if (v === null || v === undefined) return '—';
  return Number(v).toLocaleString('vi-VN', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' m²';
}
function homNay() {
  const t = new Date(); const p = n => String(n).padStart(2, '0');
  return `${t.getFullYear()}-${p(t.getMonth() + 1)}-${p(t.getDate())}`;
}
const NHAN_TRANG_THAI = {
  CHO_DUYET: ['Chờ duyệt', 'tt-vang'], HOAT_DONG: ['Hoạt động', 'tt-xanh'],
  TU_CHOI: ['Từ chối', 'tt-do'], KHOA: ['Bị khóa', 'tt-xam'],
  HIEU_LUC: ['Đang hiệu lực', 'tt-xanh'], NGUNG: ['Ngừng hiệu lực', 'tt-xam'],
  // Sprint 2
  DANG_CU_TRU: ['Đang cư trú', 'tt-xanh'], KHONG_CU_TRU: ['Không còn cư trú', 'tt-xam'], SAP_CU_TRU: ['Sắp cư trú', 'tt-vang'],
  DANG_HIEU_LUC: ['Đang hiệu lực', 'tt-xanh'], SAP_HIEU_LUC: ['Sắp hiệu lực', 'tt-vang'], DA_KET_THUC: ['Đã kết thúc', 'tt-xam'],
  DANG_AP_DUNG: ['Đang áp dụng', 'tt-xanh'], SAP_AP_DUNG: ['Sắp áp dụng', 'tt-vang'], HET_HIEU_LUC: ['Hết hiệu lực (chỉ xem)', 'tt-xam'],
  DANG_MO: ['Đang mở', 'tt-xanh'], CHUA_BAT_DAU: ['Chưa bắt đầu', 'tt-vang'], QUA_HAN: ['Quá ngày kết thúc', 'tt-do'],
  TAM_TRU: ['Tạm trú', 'tt-lam'], TAM_VANG: ['Tạm vắng', 'tt-vang'],
  // Sprint 3: kỳ thu, đóng góp theo hộ
  CHUA_LAP: ['Chưa lập', 'tt-xam'], DU_THAO: ['Dự thảo', 'tt-xam'], PHAT_HANH_MOT_PHAN: ['Phát hành một phần', 'tt-vang'], DA_PHAT_HANH: ['Đã phát hành', 'tt-lam'],
  DA_DONG_GOP: ['Đã đóng góp', 'tt-xanh'], CHUA_GHI_NHAN: ['Chưa ghi nhận đóng góp', 'tt-xam'],
};
/** Trạng thái bảng kê (MH-03…05). QUA_HAN ở đây là quá hạn nộp, khác QUA_HAN của đợt đóng góp. */
const NHAN_BANG_KE = {
  DU_THAO: ['Dự thảo', 'tt-xam'], CHUA_NOP: ['Chưa nộp', 'tt-vang'], QUA_HAN: ['Quá hạn', 'tt-do'], DA_NOP: ['Đã nộp', 'tt-xanh'],
};
function nhanBangKe(ma) {
  const [ten, lop] = NHAN_BANG_KE[ma] || [ma, 'tt-xam'];
  return `<span class="nhan-tt ${lop}">${e(ten)}</span>`;
}
/** Mã thao tác chống gửi lặp (NFR-012): sinh một lần khi mở hộp thu tiền, gửi lại cùng mã nếu bấm lại. */
function maThaoTacMoi() {
  if (window.crypto && crypto.randomUUID) return crypto.randomUUID();
  return 'MT-' + Date.now() + '-' + Math.random().toString(36).slice(2, 10);
}
function thangHienTai() {
  const t = new Date(); return `${t.getFullYear()}-${String(t.getMonth() + 1).padStart(2, '0')}`;
}
function thangVN(s) { if (!s) return '—'; const [y, m] = String(s).split('-'); return `${m}/${y}`; }
const TEN_QUAN_HE = { CHU_HO: 'Chủ hộ', VO_CHONG: 'Vợ/chồng', CON: 'Con', CHA_ME: 'Cha/mẹ', ANH_CHI_EM: 'Anh/chị/em', ONG_BA: 'Ông/bà', CHAU: 'Cháu', KHAC: 'Khác' };
const TEN_GIOI_TINH = { NAM: 'Nam', NU: 'Nữ', KHAC: 'Khác' };
const TEN_BIEN_DONG = { GHI_NHAN_BAN_DAU: 'Ghi nhận ban đầu', CHUYEN_DEN: 'Chuyển đến', CHUYEN_DI: 'Chuyển đi', DOI_QUAN_HE: 'Đổi quan hệ' };
function luaChon(doiTuong, chon) {
  return Object.entries(doiTuong).map(([ma, ten]) => `<option value="${ma}"${ma === chon ? ' selected' : ''}>${e(ten)}</option>`).join('');
}
/** Số tiền VNĐ, không dùng phép tính số thực để ra tiền – chỉ hiển thị giá trị máy chủ trả về (QD-09). */
function tien(v) {
  if (v === null || v === undefined) return '—';
  return Number(v).toLocaleString('vi-VN', { maximumFractionDigits: 2 }) + ' đ';
}
/** Ngày trước một ngày ISO (để hiển thị khoảng [từ, đến) dạng "đến hết ngày …"). */
function ngayTruoc(s) {
  if (!s) return null;
  const t = new Date(s + 'T00:00:00'); t.setDate(t.getDate() - 1);
  const p = n => String(n).padStart(2, '0');
  return `${t.getFullYear()}-${p(t.getMonth() + 1)}-${p(t.getDate())}`;
}
function nhanTrangThai(ma) {
  const [ten, lop] = NHAN_TRANG_THAI[ma] || [ma, 'tt-xam'];
  return `<span class="nhan-tt ${lop}">${e(ten)}</span>`;
}

/* ---------- toast ---------- */
function toast(noiDung, loai = 'thanh-cong') {
  let vung = document.getElementById('vung-toast');
  if (!vung) { vung = document.createElement('div'); vung.id = 'vung-toast'; vung.setAttribute('role', 'status'); document.body.appendChild(vung); }
  const t = document.createElement('div');
  t.className = 'toast' + (loai === 'loi' ? ' loi' : '');
  t.textContent = noiDung;
  vung.appendChild(t);
  setTimeout(() => t.remove(), 4500);
}

/* ---------- lỗi biểu mẫu: tô viền và ghi lỗi cạnh trường ---------- */
function xoaLoiForm(form) {
  form.querySelectorAll('.co-loi').forEach(x => x.classList.remove('co-loi'));
  form.querySelectorAll('.loi-truong').forEach(x => { x.textContent = ''; });
  const chung = form.querySelector('.loi-chung');
  if (chung) { chung.textContent = ''; chung.classList.add('an'); }
}
function hienLoiForm(form, loi) {
  xoaLoiForm(form);
  let dauTien = null;
  const truong = (loi && loi.loiTruong) || {};
  Object.entries(truong).forEach(([ten, tb]) => {
    const o = form.querySelector(`[name="${ten}"]`);
    const cho = form.querySelector(`.loi-truong[data-cho="${ten}"]`);
    if (o) { o.classList.add('co-loi'); o.setAttribute('aria-invalid', 'true'); dauTien = dauTien || o; }
    if (cho) cho.textContent = tb;
  });
  const chung = form.querySelector('.loi-chung');
  if (chung && (!dauTien || !Object.keys(truong).length)) {
    chung.textContent = loi.message; chung.classList.remove('an');
  } else if (!chung && !dauTien) {
    toast(loi.message, 'loi');
  }
  if (dauTien) dauTien.focus();
}
function duLieuForm(form) {
  const kq = {};
  new FormData(form).forEach((v, k) => { kq[k] = typeof v === 'string' ? v : v; });
  return kq;
}
/** Khóa nút gửi trong lúc xử lý để không gửi lặp. */
async function dangXuLy(nut, nhan, hanhDong) {
  const cu = nut.textContent;
  nut.disabled = true; nut.textContent = nhan;
  try { return await hanhDong(); } finally { nut.disabled = false; nut.textContent = cu; }
}

/* ---------- hộp xác nhận (chuyển tiêu điểm vào hộp, trả về nút mở khi đóng) ---------- */
function xacNhan({ tieuDe, noiDung, nutXacNhan = 'Xác nhận', kieu = 'chinh' }) {
  return new Promise(resolve => {
    const truoc = document.activeElement;
    const lop = document.createElement('div');
    lop.className = 'lop-phu';
    lop.innerHTML = `<div class="hop-thoai" role="dialog" aria-modal="true" aria-labelledby="hop-tieu-de">
        <h3 id="hop-tieu-de">${e(tieuDe)}</h3>
        <div class="noi-dung-hop">${noiDung}</div>
        <div class="nhom-nut">
          <button type="button" class="nut nut-phu" data-tl="0">Hủy</button>
          <button type="button" class="nut ${kieu === 'canh-bao' ? 'nut-canh-bao' : 'nut-chinh'}" data-tl="1">${e(nutXacNhan)}</button>
        </div></div>`;
    const dong = kq => { lop.remove(); document.removeEventListener('keydown', phim); if (truoc) truoc.focus(); resolve(kq); };
    const phim = ev => { if (ev.key === 'Escape') dong(false); };
    lop.addEventListener('click', ev => {
      if (ev.target === lop) dong(false);
      const b = ev.target.closest('button[data-tl]');
      if (b) dong(b.dataset.tl === '1');
    });
    document.addEventListener('keydown', phim);
    document.body.appendChild(lop);
    lop.querySelector('button[data-tl="1"]').focus();
  });
}

/** Mở hộp thoại chứa biểu mẫu (HTML), trả về phần tử lớp phủ; gọi .dong() để đóng. */
function moHopThoai(tieuDe, htmlNoiDung) {
  const truoc = document.activeElement;
  const lop = document.createElement('div');
  lop.className = 'lop-phu';
  lop.innerHTML = `<div class="hop-thoai" role="dialog" aria-modal="true" aria-label="${e(tieuDe)}"><h3>${e(tieuDe)}</h3>${htmlNoiDung}</div>`;
  const phim = ev => { if (ev.key === 'Escape') lop.dong(); };
  lop.dong = () => { lop.remove(); document.removeEventListener('keydown', phim); if (truoc) truoc.focus(); };
  lop.addEventListener('click', ev => { if (ev.target === lop || ev.target.closest('[data-dong]')) lop.dong(); });
  document.addEventListener('keydown', phim);
  document.body.appendChild(lop);
  const dau = lop.querySelector('input:not([type=hidden]):not([readonly]), select, textarea');
  if (dau) dau.focus();
  return lop;
}

/** Nút hiện/ẩn mật khẩu cho mọi .o-mat-khau. */
function ganNutHienMatKhau(goc = document) {
  goc.querySelectorAll('.o-mat-khau').forEach(w => {
    const o = w.querySelector('input'); const b = w.querySelector('button');
    if (!o || !b) return;
    b.addEventListener('click', () => {
      const hien = o.type === 'password';
      o.type = hien ? 'text' : 'password';
      b.textContent = hien ? 'Ẩn' : 'Hiện';
      b.setAttribute('aria-label', hien ? 'Ẩn mật khẩu' : 'Hiện mật khẩu');
    });
  });
}

function phanTrangHtml(kq, goi) {
  if (!kq || kq.tongTrang <= 1) return `<span>${kq ? kq.tongSo : 0} kết quả</span><span></span>`;
  return `<span>${kq.tongSo} kết quả · Trang ${kq.page + 1}/${kq.tongTrang}</span>
    <span class="nhom-nut">
      <button class="nut nut-phu nut-nho" ${kq.page === 0 ? 'disabled' : ''} onclick="${goi}(${kq.page - 1})">‹ Trước</button>
      <button class="nut nut-phu nut-nho" ${kq.page + 1 >= kq.tongTrang ? 'disabled' : ''} onclick="${goi}(${kq.page + 1})">Sau ›</button>
    </span>`;
}

/* ---------- Sprint 4: tải file và in, dùng chung cho web và bản desktop (S4-DT-03) ----------
   Bản desktop (JavaFX WebView) không hỗ trợ <a download> và window.print, nên ứng dụng desktop gắn
   đối tượng window.bluemoonDesktop { luuFile(tenFile, base64), inTrang() }. Trình duyệt thường dùng cách mặc định. */
function tenFileTuHeader(res, macDinh) {
  const cd = res.headers.get('Content-Disposition') || '';
  const m = /filename\*=UTF-8''([^;]+)/i.exec(cd) || /filename="?([^";]+)"?/i.exec(cd);
  return m ? decodeURIComponent(m[1]) : macDinh;
}
async function taiXuong(duongDan, tenMacDinh = 'bao-cao.xlsx') {
  const headers = {};
  const token = localStorage.getItem('bm_token');
  if (token) headers['Authorization'] = 'Bearer ' + token;
  let res;
  try { res = await fetch(API_GOC + duongDan, { headers }); }
  catch (err) { throw new LoiApi(0, { ma_loi: 'MAT_KET_NOI', thong_bao: 'Không kết nối được máy chủ.' }); }
  if (!res.ok) {
    let duLieu = null; try { duLieu = JSON.parse(await res.text()); } catch (err) { duLieu = null; }
    if (res.status === 401) { location.replace('login.html?ly_do=het_phien'); }
    throw new LoiApi(res.status, duLieu);  // không tạo file khi lỗi hoặc không có quyền (AC-010C, AC-020C)
  }
  const ten = tenFileTuHeader(res, tenMacDinh);
  const buf = await res.arrayBuffer();
  if (window.bluemoonDesktop && window.bluemoonDesktop.luuFile) {
    let nhiPhan = ''; const b = new Uint8Array(buf);
    for (let i = 0; i < b.length; i += 0x8000) nhiPhan += String.fromCharCode.apply(null, b.subarray(i, i + 0x8000));
    const kq = window.bluemoonDesktop.luuFile(ten, btoa(nhiPhan));
    return kq ? ten : null;
  }
  const url = URL.createObjectURL(new Blob([buf], { type: res.headers.get('Content-Type') || 'application/octet-stream' }));
  const a = document.createElement('a'); a.href = url; a.download = ten; document.body.appendChild(a); a.click(); a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 2000);
  return ten;
}
function inTrang() {
  if (window.bluemoonDesktop && window.bluemoonDesktop.inTrang) window.bluemoonDesktop.inTrang(); else window.print();
}
/** Chuỗi truy vấn từ đối tượng, bỏ trường rỗng. */
function truyVan(dt) {
  const q = new URLSearchParams();
  Object.entries(dt).forEach(([k, v]) => { if (v !== null && v !== undefined && String(v).trim() !== '') q.set(k, String(v).trim()); });
  return q.toString();
}
/** Tỷ lệ % từ máy chủ; null = "Không áp dụng" (AC-018C). */
function tyLe(v) { return v === null || v === undefined ? 'Không áp dụng' : Number(v).toLocaleString('vi-VN', { maximumFractionDigits: 2 }) + ' %'; }
