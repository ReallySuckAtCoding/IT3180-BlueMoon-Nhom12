/* =====================================================================
   BlueMoon Nhóm 12 – phiên, khung trang và menu theo quyền (S1-04, S1-12, S1-23)
   - Lưu token trong localStorage; mọi lời gọi API đi qua goiApi (common.js) có gắn token.
   - Menu và nút được ẩn theo quyền; máy chủ vẫn kiểm tra quyền cho mọi API.
   - Gõ thẳng URL trang không có quyền -> 403.html. Hết phiên -> login.html.
   ===================================================================== */
const AUTH = (() => {
  const doc = () => { try { return JSON.parse(localStorage.getItem('bm_nguoi_dung') || 'null'); } catch (e) { return null; } };

  /** Cây menu GUI: mỗi mục trỏ tới mã GUI và quyền cần có (xem docs/ma-tran-quyen.md). */
  const MENU = [
    { nhom: 'Tổng quan', muc: [
      { khoa: 'trang-chu', href: 'trang-chu.html', ten: 'Trang chủ', gui: 'GUI-00', can: null },
    ]},
    { nhom: 'Dân cư', muc: [
      { khoa: 'ho-dan', href: 'ho-dan.html', ten: 'Hộ dân', gui: 'GUI-07/08/09', can: 'HO_DAN_XEM' },
      { khoa: 'can-ho', href: 'can-ho.html', ten: 'Căn hộ', gui: 'GUI-07 (căn hộ)', can: 'HO_DAN_XEM' },
      { khoa: 'nhan-khau', href: 'nhan-khau.html', ten: 'Nhân khẩu', gui: 'GUI-10', can: 'HO_DAN_XEM' },
      { khoa: 'bien-dong', href: 'bien-dong.html', ten: 'Biến động & hộ theo ngày', gui: 'GUI-11/12', can: 'HO_DAN_XEM' },
      { khoa: 'tam-tru', href: 'tam-tru.html', ten: 'Tạm trú / tạm vắng', gui: 'GUI-13', can: 'HO_DAN_XEM' },
    ]},
    { nhom: 'Thu phí', muc: [
      { khoa: 'danh-muc-phi', href: 'danh-muc-phi.html', ten: 'Biểu phí bắt buộc', gui: 'MH-01', can: 'KHOAN_THU_XEM' },
      { khoa: 'dot-dong-gop', href: 'dot-dong-gop.html', ten: 'Đợt đóng góp tự nguyện', gui: 'MH-02', can: 'KHOAN_THU_XEM' },
      { khoa: 'ky-thu', href: 'ky-thu.html', ten: 'Kỳ thu & phát hành', gui: 'MH-03/04', can: 'KHOAN_THU_XEM' },
      { khoa: 'thu-phi', href: 'thu-phi.html', ten: 'Thu phí bắt buộc', gui: 'MH-05/07', can: 'THU_TIEN' },
      { khoa: 'thu-dong-gop', href: 'thu-dong-gop.html', ten: 'Ghi nhận đóng góp', gui: 'MH-06/07', can: 'THU_TIEN' },
    ]},
    // Sprint 4: tra cứu, thống kê, báo cáo (BM-US-010, 017–020). Xem và xuất dùng quyền dữ liệu sẵn có (D21, D22 – Proposed).
    { nhom: 'Tra cứu & báo cáo', muc: [
      { khoa: 'tra-cuu-khoan-thu', href: 'tra-cuu-khoan-thu.html', ten: 'Tra cứu khoản thu', gui: 'MH-08', can: 'KHOAN_THU_XEM' },
      { khoa: 'thong-ke-thu-phi', href: 'thong-ke-thu-phi.html', ten: 'Thống kê phí bắt buộc', gui: 'MH-09', can: 'KHOAN_THU_XEM' },
      { khoa: 'thong-ke-dong-gop', href: 'thong-ke-dong-gop.html', ten: 'Thống kê đóng góp', gui: 'MH-10', can: 'KHOAN_THU_XEM' },
      { khoa: 'bao-cao-dan-cu', href: 'bao-cao-dan-cu.html', ten: 'Báo cáo dân cư', gui: 'GUI-14', can: 'HO_DAN_XEM' },
      // Sprint 5: thông báo trong ứng dụng (quá hạn phí, đợt mới) – Phần 04
      { khoa: 'thong-bao-ung-dung', href: 'thong-bao-ung-dung.html', ten: 'Thông báo', gui: 'S5-TB', can: 'KHOAN_THU_XEM' },
    ]},
    { nhom: 'Hệ thống', muc: [
      { khoa: 'phan-quyen', href: 'phan-quyen.html', ten: 'Tài khoản & phân quyền', gui: 'GUI-03/06', can: 'QUAN_TRI' },
      // Sprint 5: nhật ký kiểm toán (audit log), chỉ đọc – Phần 01
      { khoa: 'nhat-ky-kiem-toan', href: 'nhat-ky-kiem-toan.html', ten: 'Nhật ký kiểm toán', gui: 'S5-AL', can: 'QUAN_TRI' },
    ]},
    { nhom: 'Cá nhân', muc: [
      { khoa: 'ho-so', href: 'ho-so.html', ten: 'Thông tin cá nhân', gui: 'GUI-04', can: null },
      { khoa: 'doi-mat-khau', href: 'doi-mat-khau.html', ten: 'Đổi mật khẩu', gui: 'GUI-05', can: null },
    ]},
  ];

  function nguoiDung() { return doc(); }
  function daDangNhap() { return !!localStorage.getItem('bm_token') && !!doc(); }
  function laQuanTri() { const n = doc(); return !!n && n.vaiTro === 'QUAN_TRI'; }
  function coQuyen(q) {
    if (!q) return true;
    const n = doc(); if (!n) return false;
    if (q === 'QUAN_TRI') return n.vaiTro === 'QUAN_TRI';
    return (n.danhSachQuyen || []).includes(q);
  }
  function luuPhien(kq) {
    localStorage.setItem('bm_token', kq.token);
    localStorage.setItem('bm_nguoi_dung', JSON.stringify(kq.nguoiDung));
    localStorage.setItem('bm_het_han', kq.hetHanLuc);
  }
  function xoaPhien() {
    ['bm_token', 'bm_nguoi_dung', 'bm_het_han'].forEach(k => localStorage.removeItem(k));
  }

  async function dangXuat() {
    const ok = await xacNhan({ tieuDe: 'Đăng xuất', noiDung: 'Bạn muốn kết thúc phiên làm việc?', nutXacNhan: 'Đăng xuất' });
    if (!ok) return;
    try { await goiApi('/auth/dang-xuat', { method: 'POST', khongChuyenTrang401: true }); } catch (e) { /* phiên đã hết thì vẫn xóa */ }
    xoaPhien();
    location.replace('login.html?ly_do=da_dang_xuat');
  }

  function veKhung(khoaTrang, duongDan) {
    const n = doc();
    const tenVaiTro = { QUAN_TRI: 'Quản trị', THANH_VIEN_BQT: 'Thành viên BQT' }[n.vaiTro] || n.vaiTro;
    const tren = document.createElement('header');
    tren.className = 'thanh-tren';
    tren.innerHTML = `
      <div class="logo"><span class="bieu-tuong" aria-hidden="true">BM</span><span>BlueMoon<small>Quản lý chung cư</small></span>
        <button class="nut-mo-menu" type="button" aria-label="Mở menu" onclick="document.querySelector('.menu-trai').classList.toggle('mo')"><svg class="bieu-tuong-svg" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 6h16M4 12h16M4 18h16"/></svg></button></div>
      <div class="duong-dan">${duongDan}</div>
      <div class="tai-khoan">
        <div><div class="ten">${e(n.hoTen)}</div><div class="vai-tro">${e(tenVaiTro)} · ${e(n.tenDangNhap)}</div></div>
        <div class="avatar" aria-hidden="true">${e((n.hoTen || 'U').trim().split(/\s+/).pop()[0] || 'U')}</div>
      </div>`;
    const menu = document.createElement('nav');
    menu.className = 'menu-trai';
    menu.setAttribute('aria-label', 'Menu chính');
    let html = '';
    MENU.forEach(nhom => {
      const muc = nhom.muc.filter(m => coQuyen(m.can));
      if (!muc.length) return;
      html += `<div class="nhom-menu"><div class="nhan">${e(nhom.nhom)}</div>` +
        muc.map(m => `<a class="muc-menu${m.khoa === khoaTrang ? ' dang-mo' : ''}" href="${m.href}"${m.khoa === khoaTrang ? ' aria-current="page"' : ''}>${e(m.ten)}</a>`).join('') + '</div>';
    });
    html += `<div class="chan-menu"><button type="button" class="nut-dang-xuat" id="nut-dang-xuat"><svg class="bieu-tuong-svg" viewBox="0 0 24 24" aria-hidden="true"><path d="M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3M10 17l-5-5 5-5M5 12h11"/></svg>Đăng xuất</button></div>`;
    menu.innerHTML = html;
    const chan = document.createElement('footer');
    chan.className = 'chan-trang';
    chan.innerHTML = `<span>BlueMoon · Nhóm 12 · IT3180</span><span>Phiên bản 0.5</span>`;
    document.body.prepend(menu);
    document.body.prepend(tren);
    document.body.appendChild(chan);
    document.getElementById('nut-dang-xuat').addEventListener('click', dangXuat);
    // Sprint 5: chuông thông báo (js/thong-bao.js, Phần 04) – trang nào nạp file đó mới có chuông
    if (typeof THONG_BAO !== 'undefined') THONG_BAO.ganChuong();
    else if (!/login|dang-ky|403/.test(location.pathname)) {
      const sc = document.createElement('script'); sc.src = 'js/thong-bao.js'; sc.onload = () => THONG_BAO.ganChuong(); document.body.appendChild(sc);
    }
  }

  /**
   * Gọi đầu mỗi trang có đăng nhập. Trả về false nếu đã chuyển trang.
   * @param khoaTrang khóa mục menu đang mở
   * @param can quyền cần có để mở trang (null, 'QUAN_TRI' hoặc mã quyền)
   */
  function batDauTrang(khoaTrang, can, duongDan) {
    const hetHan = localStorage.getItem('bm_het_han');
    if (!daDangNhap()) { location.replace('login.html?ly_do=chua_dang_nhap'); return false; }
    if (hetHan && new Date(hetHan) <= new Date()) { xoaPhien(); location.replace('login.html?ly_do=het_phien'); return false; }
    if (!coQuyen(can)) { location.replace('403.html'); return false; }
    veKhung(khoaTrang, duongDan || '');
    return true;
  }

  // Bấm Back sau khi đăng xuất: trang lấy từ bộ nhớ đệm sẽ bị đẩy về đăng nhập, không hiện lại dữ liệu
  window.addEventListener('pageshow', ev => {
    const laTrangCongKhai = /(login|dang-ky|403)\.html$/.test(location.pathname) || location.pathname.endsWith('/');
    if (!laTrangCongKhai && !daDangNhap()) {
      document.body.innerHTML = '';
      location.replace('login.html?ly_do=chua_dang_nhap');
    }
  });

  return { batDauTrang, coQuyen, laQuanTri, nguoiDung, daDangNhap, luuPhien, xoaPhien, dangXuat };
})();
