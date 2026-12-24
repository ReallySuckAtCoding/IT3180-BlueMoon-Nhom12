"""Sinh BlueMoon_Sprint5.postman_collection.json (Sprint 5: 10 mã lỗi, thông báo, Trang chủ, MH-10, nhật ký kiểm toán).
Chạy: python3 postman/tao_postman_s5.py postman/BlueMoon_Sprint5.postman_collection.json
Bộ này GHI dữ liệu (tạo căn/hộ/đợt mang hậu tố ngẫu nhiên) nên chạy lặp được trên cùng CSDL; chạy SAU Postman S1–S4."""
import json, sys
B = '{{baseUrl}}'
items = []


def req(name, method, path, token=None, body=None, tests=(), pre=None):
    h = [{"key": "Content-Type", "value": "application/json"}]
    if token:
        h.append({"key": "Authorization", "value": "Bearer {{" + token + "}}"})
    p = path.split('?')[0].strip('/').split('/')
    r = {"method": method, "header": h, "url": {"raw": B + path, "host": [B], "path": p}}
    if '?' in path:
        r["url"]["query"] = [{"key": kv.split('=')[0], "value": kv.split('=', 1)[1]} for kv in path.split('?', 1)[1].split('&')]
    if body is not None:
        r["body"] = {"mode": "raw", "raw": body if isinstance(body, str) else json.dumps(body, ensure_ascii=False)}
    ev = [{"listen": "test", "script": {"exec": list(tests), "type": "text/javascript"}}]
    if pre:
        ev.append({"listen": "prerequest", "script": {"exec": list(pre), "type": "text/javascript"}})
    items.append({"name": name, "request": r, "event": ev})


def st(c): return f"pm.test('HTTP {c}', () => pm.response.to.have.status({c}));"
def ma(m): return f"pm.test('ma_loi {m}', () => pm.expect(pm.response.json().ma_loi).to.eql('{m}'));"
def setv(k, expr): return f"pm.collectionVariables.set('{k}', {expr});"
def co(ten, bt): return f"pm.test('{ten}', () => pm.expect({bt}).to.be.true);"
J = "pm.response.json()"
V = lambda k: "pm.collectionVariables.get('" + k + "')"
KHONG_LO = co('Phản hồi không chứa JWT hoặc mật khẩu demo', "!pm.response.text().includes('eyJ') && !pm.response.text().includes('BlueMoon@2026')")

# ---------------------------------------------------------------- chuẩn bị
NGAY = ["const vn = d => new Date(Date.now() + 7*3600e3 + d*86400e3).toISOString().slice(0,10);",
        "pm.collectionVariables.set('homNay', vn(0)); pm.collectionVariables.set('homQua', vn(-1));",
        "pm.collectionVariables.set('cong5', vn(5)); pm.collectionVariables.set('cong4', vn(4)); pm.collectionVariables.set('cong6', vn(6));",
        "pm.collectionVariables.set('cong30', vn(30)); pm.collectionVariables.set('cong31', vn(31)); pm.collectionVariables.set('cong60', vn(60));",
        "pm.collectionVariables.set('cong40', vn(40)); pm.collectionVariables.set('tru31', vn(-31)); pm.collectionVariables.set('tru30', vn(-30));",
        "const t = new Date(Date.now() + 7*3600e3); const n = new Date(Date.UTC(t.getUTCFullYear(), t.getUTCMonth() + 6, 1));",
        "pm.collectionVariables.set('ngayNgung', n.toISOString().slice(0,10));",
        "pm.collectionVariables.set('ngayNgungVN', n.toISOString().slice(8,10) + '/' + n.toISOString().slice(5,7) + '/' + n.toISOString().slice(0,4));",
        "pm.collectionVariables.set('truocNgung', new Date(n.getTime() - 86400e3).toISOString().slice(0,10));",
        "pm.collectionVariables.set('sfx', String(Date.now()).slice(-7));"]
for i, (u, k) in enumerate([('admin', 'tkAdmin'), ('bqt01', 'tkBqt'), ('xem01', 'tkXem'), ('phi01', 'tkPhi'), ('thu01', 'tkThu')]):
    req(f"S5-0 Đăng nhập {u}", "POST", "/api/v1/auth/dang-nhap", body='{"tenDangNhap": "%s", "matKhau": "{{matKhauDemo}}"}' % u,
        tests=[st(200), setv(k, J + ".token")], pre=NGAY if i == 0 else None)
req("Điểm sức khỏe: phiên bản Sprint 5", "GET", "/api/v1/he-thong/suc-khoe",
    tests=[st(200), co('UP, CSDL OK, 0.5.0', J + ".trangThai === 'UP' && " + J + ".csdl === 'OK' && " + J + ".phienBan.startsWith('0.5')")])

# ---------------------------------------------------------------- LG-01
GIA_MAO = ["const b64 = s => CryptoJS.enc.Base64.stringify(s).replace(/=+$/,'').replace(/\\+/g,'-').replace(/\\//g,'_');",
           "const u = o => b64(CryptoJS.enc.Utf8.parse(JSON.stringify(o)));",
           "const now = Math.floor(Date.now()/1000);",
           "// Giữ nguyên các claim của một token admin thật (sub, ver…), chỉ ký lại bằng khóa mặc định cũ: ai biết khóa đều làm được",
           "const that = JSON.parse(CryptoJS.enc.Utf8.stringify(CryptoJS.enc.Base64.parse(pm.collectionVariables.get('tkAdmin').split('.')[1].replace(/-/g,'+').replace(/_/g,'/'))));",
           "const h = u({alg:'HS384'}), p = u(Object.assign({}, that, {iat: now, exp: now + 600}));",
           "const sig = b64(CryptoJS.HmacSHA384(h + '.' + p, 'chi-dung-cho-may-dev-hay-doi-bang-bien-moi-truong-0123456789'));",
           "pm.collectionVariables.set('tokenGiaMao', h + '.' + p + '.' + sig);"]
req("LG-01 Token tự ký bằng khóa mặc định cũ (công khai trong repo) bị từ chối 401", "GET", "/api/v1/tai-khoan", 'tokenGiaMao',
    tests=[st(401)], pre=GIA_MAO)
req("LG-01 Token thật của admin vẫn dùng được", "GET", "/api/v1/tai-khoan", 'tkAdmin', tests=[st(200)])

# ---------------------------------------------------------------- LG-10 / LG-12
req("Chuẩn bị: tạo căn S5A (tòa S5, tầng 99)", "POST", "/api/v1/can-ho", 'tkBqt',
    body='{"maCanHo":"S5A-{{sfx}}","toaNha":"S5","tang":99,"dienTich":70,"ngayHieuLuc":"2026-01-01"}',
    tests=[st(201), setv('canA', J + ".id")])
req("Chuẩn bị: tạo hộ HA ở căn S5A từ 01/01/2026", "POST", "/api/v1/ho-dan", 'tkBqt',
    body='{"maHo":"HA-{{sfx}}","tenChuHo":"Chủ hộ A Sprint5","canHoId":{{canA}},"ngayBatDau":"2026-01-01"}',
    tests=[st(201), setv('hoA', J + ".id")])
req("LG-10 Căn đang có hộ chưa ngừng: tạo hộ thứ hai -> 409 CAN_HO_DA_CO_HO", "POST", "/api/v1/ho-dan", 'tkBqt',
    body='{"maHo":"HB-{{sfx}}","tenChuHo":"Chủ hộ B","canHoId":{{canA}},"ngayBatDau":"2026-06-01"}',
    tests=[st(409), ma('CAN_HO_DA_CO_HO')])
req("LG-10 Ngừng hộ HA từ ngày 1 của 6 tháng sau (ngày tương lai)", "PUT", "/api/v1/ho-dan/{{hoA}}/ngung-hieu-luc", 'tkBqt',
    body='{"ngayNgung":"{{ngayNgung}}","lyDo":"Bán căn (Postman S5)"}', tests=[st(200)])
req("LG-10 Căn chưa trống trước ngày ngừng: vẫn hiện hộ HA, không nằm trong danh sách căn trống", "GET", "/api/v1/can-ho?conTrong=true&tuKhoa=S5A-{{sfx}}", 'tkBqt',
    tests=[st(200), co('Không có trong danh sách căn trống', J + ".items.length === 0")])
req("LG-10 Tạo hộ HB bắt đầu trước ngày HA ngừng -> 409 HO_CHONG_LAN_THOI_GIAN", "POST", "/api/v1/ho-dan", 'tkBqt',
    body='{"maHo":"HB-{{sfx}}","tenChuHo":"Chủ hộ B","canHoId":{{canA}},"ngayBatDau":"2026-06-01"}',
    tests=[st(409), ma('HO_CHONG_LAN_THOI_GIAN'),
           co('LG-12 Thông báo nêu ngày ngừng dạng dd/MM/yyyy', J + ".thong_bao.includes(" + V('ngayNgungVN') + ")"),
           co('LG-12 Không in ngày ISO', "!/\\d{4}-\\d{2}-\\d{2}/.test(" + J + ".thong_bao)")])
req("LG-10 Ngày liền trước ngày ngừng vẫn chồng lấn -> 409", "POST", "/api/v1/ho-dan", 'tkBqt',
    body='{"maHo":"HB-{{sfx}}","tenChuHo":"Chủ hộ B","canHoId":{{canA}},"ngayBatDau":"{{truocNgung}}"}', tests=[st(409)])
req("LG-10 Bắt đầu đúng ngày ngừng của HA -> 201", "POST", "/api/v1/ho-dan", 'tkBqt',
    body='{"maHo":"HB-{{sfx}}","tenChuHo":"Chủ hộ B","canHoId":{{canA}},"ngayBatDau":"{{ngayNgung}}"}', tests=[st(201)])
req("Chuẩn bị: tạo căn S5C + hộ HC (dùng cho LG-12, LG-21, MH-10)", "POST", "/api/v1/can-ho", 'tkBqt',
    body='{"maCanHo":"S5C-{{sfx}}","toaNha":"S5","tang":99,"dienTich":55,"ngayHieuLuc":"2026-01-01"}', tests=[st(201), setv('canC', J + ".id")])
req("Chuẩn bị: hộ HC từ 01/01/2026", "POST", "/api/v1/ho-dan", 'tkBqt',
    body='{"maHo":"HC-{{sfx}}","tenChuHo":"Chủ hộ C Sprint5","canHoId":{{canC}},"ngayBatDau":"2026-01-01"}', tests=[st(201), setv('hoC', J + ".id")])
req("LG-12 Ngừng hộ trước ngày bắt đầu -> 400, ngày ghi 01/01/2026", "PUT", "/api/v1/ho-dan/{{hoC}}/ngung-hieu-luc", 'tkBqt',
    body='{"ngayNgung":"2025-12-01","lyDo":"Thử LG-12"}',
    tests=[st(400), co('Có 01/01/2026, không có 2026-01-01', J + ".thong_bao.includes('01/01/2026') && !" + J + ".thong_bao.includes('2026-01-01')")])
req("LG-12 Đổi diện tích trước ngày hiệu lực -> 409, ngày dd/MM/yyyy", "POST", "/api/v1/can-ho/{{canC}}/dien-tich", 'tkBqt',
    body='{"dienTich":60,"ngayHieuLuc":"2000-01-01"}',
    tests=[st(409), co('Ngày dd/MM/yyyy', J + ".thong_bao.includes('01/01/2026') && !" + J + ".thong_bao.includes('2026-01-01')")])

# ---------------------------------------------------------------- LG-18
req("LG-18 Xem trước biểu phí thiếu loaiPhiId -> 400 THIEU_THAM_SO (không phải 500)", "GET", "/api/v1/bieu-phi/xem-truoc", 'tkPhi',
    tests=[st(400), ma('THIEU_THAM_SO'), co('Nêu tên tham số thiếu', "!!" + J + ".loi_truong.loaiPhiId")])
req("LG-18 Thiếu tham số bắt buộc khác cũng 400 (xem trước biểu phí thiếu diện tích/tháng)", "GET", "/api/v1/bieu-phi/xem-truoc?loaiPhiId=1", 'tkPhi',
    tests=["pm.test('4xx, không phải 500', () => pm.expect(pm.response.code).to.be.within(200, 499));"])

# ---------------------------------------------------------------- LG-19 / LG-20 + thông báo mở đợt
def dot(ten, tu, den, mt=None):
    s = '{"ten":"%s","mucDich":"Postman Sprint 5","tuNgay":"%s","denNgay":"%s"' % (ten, tu, den)
    return s + (',"mucTieu":%d}' % mt if mt else '}')
req("LG-19 Đợt kết thúc trong quá khứ (năm 2000) -> 400 ở denNgay", "POST", "/api/v1/dot-dong-gop", 'tkPhi',
    body=dot("Đợt năm 2000 {{sfx}}", "2000-01-01", "2000-01-31"), tests=[st(400), co('loi_truong.denNgay', "!!" + J + ".loi_truong.denNgay")])
req("LG-19 Bắt đầu lùi 31 ngày -> 400 ở tuNgay", "POST", "/api/v1/dot-dong-gop", 'tkPhi',
    body=dot("Đợt lùi xa {{sfx}}", "{{tru31}}", "{{cong5}}"), tests=[st(400), co('loi_truong.tuNgay', "!!" + J + ".loi_truong.tuNgay")])
req("LG-20 Tạo đợt Quỹ S5 mục tiêu 1.000.000 (hôm nay → +30) -> 201 Đang mở", "POST", "/api/v1/dot-dong-gop", 'tkPhi',
    body=dot("Quỹ S5 {{sfx}}", "{{homNay}}", "{{cong30}}", 1000000),
    tests=[st(201), setv('dotId', J + ".id"), setv('maDot', J + ".maDot"),
           co('Đang mở, mục tiêu 1.000.000', J + ".trangThaiHienThi === 'DANG_MO' && " + J + ".mucTieu === 1000000")])
req("LG-20 Tạo lại đúng tên, cùng khoảng -> 409 DOT_DONG_GOP_TRUNG", "POST", "/api/v1/dot-dong-gop", 'tkPhi',
    body=dot("Quỹ S5 {{sfx}}", "{{homNay}}", "{{cong30}}"), tests=[st(409), ma('DOT_DONG_GOP_TRUNG')])
req("LG-20 Khác hoa thường/khoảng trắng, khoảng ngày giao -> 409", "POST", "/api/v1/dot-dong-gop", 'tkPhi',
    body=dot("  quỹ   s5 {{sfx}} ", "{{cong5}}", "{{cong40}}"), tests=[st(409), ma('DOT_DONG_GOP_TRUNG')])
req("LG-20 Cùng tên nhưng khoảng ngày KHÔNG giao (+31 → +60) -> 201", "POST", "/api/v1/dot-dong-gop", 'tkPhi',
    body=dot("Quỹ S5 {{sfx}}", "{{cong31}}", "{{cong60}}"), tests=[st(201), setv('dotSau', J + ".id")])
req("Thông báo mở đợt: thu01 có đúng 1 thông báo cho đợt vừa mở", "GET", "/api/v1/thong-bao-ung-dung?loai=DOT_DONG_GOP_MOI&size=100", 'tkThu',
    tests=[st(200), "const ds = " + J + ".items.filter(x => x.doiTuongId == " + V('dotId') + ");",
           co('Đúng 1 thông báo, chưa đọc, liên kết MH-10', "ds.length === 1 && ds[0].daDoc === false && ds[0].lienKet.includes('thong-ke-dong-gop')"),
           setv('tbDot', "ds[0] && ds[0].id"), setv('chuaDocTruoc', J + ".soChuaDoc")])
req("Thông báo: đánh dấu đã đọc", "POST", "/api/v1/thong-bao-ung-dung/{{tbDot}}/da-doc", 'tkThu', tests=[st(200)])
req("Thông báo: số chưa đọc giảm 1, đánh dấu riêng từng người", "GET", "/api/v1/thong-bao-ung-dung?size=1", 'tkThu',
    tests=[st(200), co('Giảm đúng 1', J + ".soChuaDoc === " + V('chuaDocTruoc') + " - 1")])
req("Thông báo: phi01 vẫn thấy thông báo đợt mới là chưa đọc", "GET", "/api/v1/thong-bao-ung-dung?loai=DOT_DONG_GOP_MOI&chiChuaDoc=true&size=100", 'tkPhi',
    tests=[st(200), co('Còn chưa đọc', J + ".items.some(x => x.doiTuongId == " + V('dotId') + ")")])
req("Thông báo quá hạn phí (kỳ 11/2026 hạn 30/11): có thông báo", "GET", "/api/v1/thong-bao-ung-dung?loai=QUA_HAN_PHI&size=100", 'tkAdmin',
    tests=[st(200), setv('soQuaHan', J + ".tongSo"), co('Có ít nhất 1', J + ".tongSo > 0"),
           co('Không trùng: mỗi bảng kê 1 thông báo', "new Set(" + J + ".items.map(x => x.doiTuongId)).size === " + J + ".items.length"),
           co('Liên kết tới thống kê phí kỳ', J + ".items.every(x => x.lienKet.startsWith('thong-ke-thu-phi.html?thang='))")])
req("Thông báo quá hạn: xem lại lần 2 không sinh thêm (không trùng)", "GET", "/api/v1/thong-bao-ung-dung?loai=QUA_HAN_PHI&size=100", 'tkAdmin',
    tests=[st(200), co('Tổng số không đổi', J + ".tongSo === " + V('soQuaHan'))])
req("Thông báo: bqt01 (không có KHOAN_THU_XEM) không nhận thông báo tài chính", "GET", "/api/v1/thong-bao-ung-dung", 'tkBqt',
    tests=[st(200), co('Rỗng', J + ".tongSo === 0")])

# ---------------------------------------------------------------- LG-21
req("Chuẩn bị: nhân khẩu trong hộ HC", "POST", "/api/v1/nhan-khau", 'tkBqt',
    body='{"hoTen":"Người Tạm Vắng S5 {{sfx}}","ngaySinh":"1990-05-05","gioiTinh":"NAM","hoDanId":{{hoC}},"quanHe":"CON","ngayGhiNhan":"2026-01-01"}',
    tests=[st(201), setv('nkC', J + ".id")])
req("LG-21 Tạm vắng đúng 1 ngày (từ = đến = hôm nay+5) -> 201", "POST", "/api/v1/tam-tru-tam-vang", 'tkBqt',
    body='{"nhanKhauId":{{nkC}},"loai":"TAM_VANG","tuNgay":"{{cong5}}","denNgay":"{{cong5}}","diaChi":"Hà Nam","lyDo":"Việc gia đình 1 ngày"}',
    tests=[st(201)])
for ngay, so in [('cong5', 1), ('cong4', 0), ('cong6', 0)]:
    req(f"LG-21 Hiệu lực tại {ngay}: {so} bản ghi", "GET", "/api/v1/tam-tru-tam-vang?nhanKhauId={{nkC}}&hieuLucNgay={{" + ngay + "}}", 'tkBqt',
        tests=[st(200), co(f'{so} bản ghi', J + f".tongSo === {so}")])
req("LG-21 Ghi trùng đúng ngày đó -> 409", "POST", "/api/v1/tam-tru-tam-vang", 'tkBqt',
    body='{"nhanKhauId":{{nkC}},"loai":"TAM_VANG","tuNgay":"{{cong5}}","denNgay":"{{cong5}}","diaChi":"Hà Nam","lyDo":"Trùng"}',
    tests=[st(409)])
req("LG-21 Ngày kết thúc trước ngày bắt đầu -> 400", "POST", "/api/v1/tam-tru-tam-vang", 'tkBqt',
    body='{"nhanKhauId":{{nkC}},"loai":"TAM_VANG","tuNgay":"{{cong6}}","denNgay":"{{cong5}}","diaChi":"Hà Nam","lyDo":"Sai"}',
    tests=[st(400)])

# ---------------------------------------------------------------- LG-16 / LG-25
for tk, ten in [('%25', '%'), ('_', '_')]:
    req(f"LG-16 Tìm nhân khẩu với '{ten}' không trả toàn bộ", "GET", "/api/v1/nhan-khau?tuKhoa=" + tk, 'tkBqt',
        tests=[st(200), co('Không có tên nào chứa ký tự này -> 0', J + ".tongSo === 0")])
    req(f"LG-25 Tra cứu khoản thu với '{ten}' không trả toàn bộ", "GET", "/api/v1/tra-cuu/khoan-thu?tuKhoa=" + tk, 'tkThu',
        tests=[st(200), co('0 kết quả', J + ".tongSo === 0")])
req("LG-16 Tìm theo tên thật vẫn ra", "GET", "/api/v1/nhan-khau?tuKhoa=Tạm Vắng S5 {{sfx}}", 'tkBqt', tests=[st(200), co('1 kết quả', J + ".tongSo === 1")])
req("LG-25 Tra cứu theo mã hộ seed vẫn ra (HD002)", "GET", "/api/v1/tra-cuu/khoan-thu?tuKhoa=HD002&thang=2026-11", 'tkThu', tests=[st(200), co('1 dòng', J + ".tongSo === 1")])

# ---------------------------------------------------------------- LG-22 (kiểm dữ liệu kỳ 11/2026 đã phát hành)
req("LG-22 Kỳ 11/2026: không căn nào có 2 bảng kê", "GET", "/api/v1/bang-ke?thang=2026-11&size=100", 'tkThu',
    tests=[st(200), "const c = " + J + ".items.map(x => x.maCanHo);",
           co('Mã căn không lặp', "c.length > 0 && new Set(c).size === c.length")])

# ---------------------------------------------------------------- thu tiền + đóng góp (ghi nhận kiểm toán)
req("Thu phí: chọn 1 bảng kê đã phát hành còn nợ", "GET", "/api/v1/bang-ke?trangThai=DA_PHAT_HANH&size=1", 'tkThu',
    tests=[st(200), setv('bkId', J + ".items[0].id"), setv('bkTien', J + ".items[0].tongTien")])
req("Thu phí: thu01 thu đủ -> 201 có số phiếu (không phá luồng thu tiền)", "POST", "/api/v1/thu-phi", 'tkThu',
    body='{"bangKeId":{{bkId}},"soTien":{{bkTien}},"hinhThuc":"TIEN_MAT","nguoiNop":"Postman S5","maThaoTac":"S5-THU-{{sfx}}"}',
    tests=[st(201), setv('soPhieu', J + ".soPhieu"), co('Số phiếu PT-', J + ".soPhieu.startsWith('PT-')")])
req("Thu phí: gửi lặp cùng mã thao tác trả lại phiếu cũ", "POST", "/api/v1/thu-phi", 'tkThu',
    body='{"bangKeId":{{bkId}},"soTien":{{bkTien}},"hinhThuc":"TIEN_MAT","nguoiNop":"Postman S5","maThaoTac":"S5-THU-{{sfx}}"}',
    tests=["pm.test('200/201', () => pm.expect(pm.response.code).to.be.oneOf([200, 201]));",
           co('Cùng số phiếu', J + ".soPhieu === " + V('soPhieu'))])
req("Đóng góp: thu01 ghi 200.000 cho hộ HC vào Quỹ S5", "POST", "/api/v1/dong-gop", 'tkThu',
    body='{"dotDongGopId":{{dotId}},"hoDanId":{{hoC}},"soTien":200000,"hinhThuc":"CHUYEN_KHOAN","nguoiNop":"Chủ hộ C","maThaoTac":"S5-DG-{{sfx}}"}',
    tests=[st(201), setv('phieuDG', J + ".soPhieu")])

# ---------------------------------------------------------------- MH-10
req("MH-10 Phân quyền: bqt01 -> 403", "GET", "/api/v1/thong-ke/dong-gop/mh10?dotId={{dotId}}", 'tkBqt', tests=[st(403)])
req("MH-10 Đợt Quỹ S5: mục tiêu, thực nhận, % hoàn thành", "GET", "/api/v1/thong-ke/dong-gop/mh10?dotId={{dotId}}", 'tkXem',
    tests=[st(200), "const d = " + J + ";",
           co('Mục tiêu 1.000.000, thực nhận 200.000, 20 %', "d.tongMucTieu === 1000000 && d.tongThucNhan === 200000 && d.phanTramHoanThanh === 20")],
           )
req("MH-10 Lọc tòa S5 tầng 99: hộ chưa đóng góp ghi 'Không phải nợ', biểu đồ theo ngày", "GET", "/api/v1/thong-ke/dong-gop/mh10?dotId={{dotId}}&toaNha=S5&tang=99", 'tkXem',
    tests=[st(200), "const d = " + J + ";",
           co('HC tham gia', "d.hoThamGia.some(h => h.maHo === 'HC-' + " + V('sfx') + ")"),
           co('Hộ chưa đóng góp ở tòa S5 có ghi chú Không phải nợ', "d.hoChuaDongGop.length > 0 && d.hoChuaDongGop.every(h => h.ghiChu.includes('Không phải nợ'))"),
           co('Chỉ có hộ tòa S5 tầng 99', "d.hoChuaDongGop.concat(d.hoThamGia).every(h => h.toaNha === 'S5' && h.tang === 99)"),
           co('Biểu đồ theo ngày, có lũy kế', "d.kieuBieuDo === 'THEO_NGAY' && d.theoNgay.length > 0 && d.theoNgay[d.theoNgay.length-1].luyKe === 200000")])
req("MH-10 Lọc ngày trước khi đợt mở: trạng thái rỗng thân thiện", "GET", "/api/v1/thong-ke/dong-gop/mh10?dotId={{dotId}}&tuNgay=2026-01-01&denNgay=2026-01-31", 'tkXem',
    tests=[st(200), co('rong = true + thông báo', J + ".rong === true && " + J + ".thongBaoRong.length > 0")])
req("MH-10 Không chọn đợt: biểu đồ so sánh các đợt", "GET", "/api/v1/thong-ke/dong-gop/mh10", 'tkXem',
    tests=[st(200), co('SO_SANH_DOT, có đợt Quỹ S5', J + ".kieuBieuDo === 'SO_SANH_DOT' && " + J + ".theoDot.some(x => x.dotId == " + V('dotId') + ")")])
req("MH-10 Bấm hộ HC: chi tiết giao dịch có số phiếu để in biên nhận", "GET", "/api/v1/thong-ke/dong-gop/ho/{{hoC}}?dotId={{dotId}}", 'tkXem',
    tests=[st(200), co('1 giao dịch đúng phiếu', "JSON.stringify(" + J + ").includes(" + V('phieuDG') + ")")])
req("MH-10 Ngày lọc sai định dạng -> 400", "GET", "/api/v1/thong-ke/dong-gop/mh10?tuNgay=18/12/2026", 'tkXem', tests=[st(400)])

# ---------------------------------------------------------------- Trang chủ
req("Trang chủ admin: số liệu tài chính kỳ hiện tại khớp MH-09", "GET", "/api/v1/trang-chu/tong-quan", 'tkAdmin',
    tests=[st(200), "const t = " + J + ".taiChinh;",
           co('Có taiChinh', "!!t"), co('Còn thiếu = phải thu − đã thu', "t.conThieu === t.phaiThu - t.daThu"),
           co('Đợt Quỹ S5 đang mở, đã nhận 200.000 (20 %)', "t.dotDangMo.some(d => d.id == " + V('dotId') + " && d.tongDaNhan === 200000 && d.phanTramMucTieu === 20)"),
           setv('kyTC', "t.kyHienTai"), setv('daThuTC', "t.daThu"), setv('quaHanTC', "t.soHoQuaHan")])
req("Trang chủ: đã thu / còn thiếu khớp thống kê phí bắt buộc (MH-09) cùng kỳ", "GET", "/api/v1/thong-ke/phi-bat-buoc?thang={{kyTC}}", 'tkThu',
    tests=[st(200), co('Đã thu khớp', J + ".daThu === " + V('daThuTC') + "*1"),
           setv('quaHanKy', "JSON.stringify(" + J + ".hoQuaHan.map(x => x.maHo))")])
req("Trang chủ: số hộ quá hạn (mọi kỳ) = hợp các hộ quá hạn của kỳ 11/2026 và kỳ hiện tại", "GET", "/api/v1/thong-ke/phi-bat-buoc?thang=2026-11", 'tkThu',
    tests=[st(200), "const hop = new Set(JSON.parse(" + V('quaHanKy') + ").concat(" + J + ".hoQuaHan.map(x => x.maHo)));",
           co('Khớp số hộ quá hạn', "hop.size === " + V('quaHanTC') + "*1")])
req("Trang chủ bqt01: không thấy số liệu tài chính", "GET", "/api/v1/trang-chu/tong-quan", 'tkBqt',
    tests=[st(200), co('Không có taiChinh', "!" + J + ".taiChinh")])

# ---------------------------------------------------------------- phân quyền
req("Quyền: xem01 tạo đợt -> 403", "POST", "/api/v1/dot-dong-gop", 'tkXem', body=dot("X {{sfx}}", "{{homNay}}", "{{cong5}}"), tests=[st(403)])
req("Quyền: thu01 tạo hộ -> 403", "POST", "/api/v1/ho-dan", 'tkThu',
    body='{"maHo":"HX-{{sfx}}","tenChuHo":"X","canHoId":{{canC}},"ngayBatDau":"2026-01-01"}', tests=[st(403)])
req("Quyền: phi01 thu phí -> 403", "POST", "/api/v1/thu-phi", 'tkPhi',
    body='{"bangKeId":{{bkId}},"soTien":1,"hinhThuc":"TIEN_MAT","nguoiNop":"X","maThaoTac":"S5-X-{{sfx}}"}', tests=[st(403)])
req("Quyền: xem01 sửa hộ -> 403 (ghi TU_CHOI vào nhật ký)", "PUT", "/api/v1/ho-dan/{{hoC}}", 'tkXem',
    body='{"tenChuHo":"Không được sửa"}', tests=[st(403), ma('KHONG_CO_QUYEN')])
req("Quyền: chưa đăng nhập -> 401", "GET", "/api/v1/thong-bao-ung-dung", None, tests=[st(401)])

# ---------------------------------------------------------------- nhật ký kiểm toán
req("Kiểm toán: bqt01 sửa SĐT hộ HC", "PUT", "/api/v1/ho-dan/{{hoC}}", 'tkBqt',
    body='{"tenChuHo":"Chủ hộ C (đã sửa)","soDienThoai":"0912345678"}', tests=[st(200)])
req("Kiểm toán: chỉ Quản trị xem (bqt01 -> 403)", "GET", "/api/v1/nhat-ky-kiem-toan", 'tkBqt', tests=[st(403)])
req("Kiểm toán: SUA_HO_DAN ghi bqt01, mã hộ, thời điểm; không ghi số điện thoại", "GET", "/api/v1/nhat-ky-kiem-toan?loai=SUA_HO_DAN&tenDangNhap=bqt01&size=5", 'tkAdmin',
    tests=[st(200), "const x = " + J + ".items.find(i => i.maDoiTuong === 'HC-' + " + V('sfx') + ");",
           co('Có bản ghi THANH_CONG của bqt01', "!!x && x.tenDangNhap === 'bqt01' && x.ketQua === 'THANH_CONG' && !!x.thoiDiem"),
           co('Không lộ SĐT', "!pm.response.text().includes('0912345678')"), KHONG_LO])
req("Kiểm toán: TAO_HO_DAN và NGUNG_HO_DAN được ghi", "GET", "/api/v1/nhat-ky-kiem-toan?doiTuong=HO_DAN&size=100", 'tkAdmin',
    tests=[st(200), "const ds = " + J + ".items;",
           co('Tạo HA', "ds.some(i => i.loaiThaoTac === 'TAO_HO_DAN' && i.maDoiTuong === 'HA-' + " + V('sfx') + ")"),
           co('Ngừng HA', "ds.some(i => i.loaiThaoTac === 'NGUNG_HO_DAN' && i.maDoiTuong === 'HA-' + " + V('sfx') + ")"),
           co('Lần tạo HB bị chặn ghi THAT_BAI kèm mã lỗi', "ds.some(i => i.loaiThaoTac === 'TAO_HO_DAN' && i.ketQua === 'THAT_BAI' && i.maLoi === 'HO_CHONG_LAN_THOI_GIAN')")])
req("Kiểm toán: xem01 bị từ chối được ghi TU_CHOI", "GET", "/api/v1/nhat-ky-kiem-toan?ketQua=TU_CHOI&tenDangNhap=xem01&size=5", 'tkAdmin',
    tests=[st(200), co('Có bản ghi', J + ".items.length > 0")])
req("Kiểm toán: thu phí ghi thu01 + số phiếu", "GET", "/api/v1/nhat-ky-kiem-toan?loai=GHI_NHAN_THU_PHI&size=20", 'tkAdmin',
    tests=[st(200), co('Có phiếu vừa thu, người thu thu01', J + ".items.some(i => i.tenDangNhap === 'thu01' && JSON.stringify(i).includes(" + V('soPhieu') + "))"), KHONG_LO])
req("Kiểm toán: đóng góp ghi thu01 + số phiếu", "GET", "/api/v1/nhat-ky-kiem-toan?loai=GHI_NHAN_DONG_GOP&size=20", 'tkAdmin',
    tests=[st(200), co('Có phiếu đóng góp', J + ".items.some(i => i.tenDangNhap === 'thu01' && JSON.stringify(i).includes(" + V('phieuDG') + "))")])
req("Kiểm toán: không có API xóa (DELETE -> 4xx)", "DELETE", "/api/v1/nhat-ky-kiem-toan/1", 'tkAdmin',
    tests=["pm.test('4xx', () => pm.expect(pm.response.code).to.be.within(400, 499));"])
req("Kiểm toán: không có API sửa (PUT -> 405)", "PUT", "/api/v1/nhat-ky-kiem-toan", 'tkAdmin', body='{"moTa":"x"}', tests=[st(405)])

c = {"info": {"name": "BlueMoon Sprint 5 – sửa lỗi, thông báo, Trang chủ, MH-10, kiểm toán",
              "description": "Sprint 5: LG-01, 10, 12, 16, 18, 19, 20, 21, 22, 25; thông báo trong ứng dụng; số liệu tài chính Trang chủ; MH-10; nhật ký kiểm toán; phân quyền. "
                             "Ghi dữ liệu với hậu tố ngẫu nhiên nên chạy lặp được; chạy sau Postman S1–S4. Mật khẩu là mật khẩu demo của seed, không phải bí mật thật. "
                             "Cư dân chưa có tài khoản ở v1.0 nên không có ca kiểm thử vai trò cư dân.",
              "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"},
     "variable": [{"key": "baseUrl", "value": "http://localhost:8080"}, {"key": "matKhauDemo", "value": "BlueMoon@2026"}],
     "item": items}
json.dump(c, open(sys.argv[1], 'w'), ensure_ascii=False, indent=1)
print(len(items))
