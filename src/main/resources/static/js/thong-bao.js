/* =====================================================================
   Sprint 5 – Phần 04: chuông thông báo trong ứng dụng (quá hạn phí, đợt đóng góp mới).
   auth.js gọi THONG_BAO.ganChuong() sau khi vẽ khung trang. Chỉ người có KHOAN_THU_XEM (hoặc Quản trị) thấy chuông.
   Cập nhật số chưa đọc mỗi 60 giây; lỗi mạng chỉ ẩn số, không làm hỏng trang.
   ===================================================================== */
const THONG_BAO = (() => {
  const ICON = { QUA_HAN_PHI: 'Quá hạn phí', DOT_DONG_GOP_MOI: 'Đợt đóng góp mới' };
  let hen = null;

  function ganChuong() {
    if (!(AUTH.laQuanTri() || AUTH.coQuyen('KHOAN_THU_XEM'))) return;
    const tk = document.querySelector('.thanh-tren .tai-khoan');
    if (!tk || document.getElementById('nut-chuong')) return;
    const nut = document.createElement('a');
    nut.id = 'nut-chuong';
    nut.href = 'thong-bao-ung-dung.html';
    nut.className = 'nut-chuong';
    nut.setAttribute('aria-label', 'Thông báo');
    nut.innerHTML = '<svg class="bieu-tuong-svg" viewBox="0 0 24 24" aria-hidden="true"><path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9M10.3 21a1.94 1.94 0 0 0 3.4 0"/></svg><span class="so-chuong an" id="so-chuong">0</span>';
    tk.prepend(nut);
    capNhat();
    hen = setInterval(capNhat, 60000);
  }

  async function capNhat() {
    const so = document.getElementById('so-chuong');
    if (!so) return;
    try {
      const kq = await goiApi('/thong-bao-ung-dung?size=1');
      so.textContent = kq.soChuaDoc > 99 ? '99+' : kq.soChuaDoc;
      so.classList.toggle('an', !kq.soChuaDoc);
      document.getElementById('nut-chuong').title = kq.soChuaDoc ? kq.soChuaDoc + ' thông báo chưa đọc' : 'Không có thông báo mới';
    } catch (e) { so.classList.add('an'); if (hen) { clearInterval(hen); hen = null; } }
  }

  return { ganChuong, capNhat, ICON };
})();
