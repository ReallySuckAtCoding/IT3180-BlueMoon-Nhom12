import json, sys
B='{{baseUrl}}'
items=[]
def req(name, method, path, token=None, body=None, tests=(), pre=None):
    h=[{"key":"Content-Type","value":"application/json"}]
    if token: h.append({"key":"Authorization","value":"Bearer {{"+token+"}}"})
    p=path.split('?')[0].strip('/').split('/')
    r={"method":method,"header":h,"url":{"raw":B+path,"host":[B],"path":p}}
    if '?' in path:
        r["url"]["query"]=[{"key":kv.split('=')[0],"value":kv.split('=',1)[1]} for kv in path.split('?',1)[1].split('&')]
    if body is not None: r["body"]={"mode":"raw","raw":body if isinstance(body,str) else json.dumps(body,ensure_ascii=False)}
    ev=[{"listen":"test","script":{"exec":list(tests),"type":"text/javascript"}}]
    if pre: ev.append({"listen":"prerequest","script":{"exec":list(pre),"type":"text/javascript"}})
    items.append({"name":name,"request":r,"event":ev})
def st(c): return f"pm.test('HTTP {c}', () => pm.response.to.have.status({c}));"
def ma(m): return f"pm.test('ma_loi {m}', () => pm.expect(pm.response.json().ma_loi).to.eql('{m}'));"
def setv(k,expr): return f"pm.collectionVariables.set('{k}', {expr});"
J="pm.response.json()"
# Đăng nhập
for u,k in [('admin','tkAdmin'),('bqt01','tkBqt'),('xem01','tkXem'),('phi01','tkPhi')]:
    req(f"S-0 Đăng nhập {u}","POST","/api/v1/auth/dang-nhap",body='{"tenDangNhap": "%s", "matKhau": "{{matKhauDemo}}"}'%u,tests=[st(200),setv(k,J+".token")])
NGAY=["const p=n=>String(n).padStart(2,'0'); const f=d=>`${d.getFullYear()}-${p(d.getMonth()+1)}-${p(d.getDate())}`;",
      "const t=new Date(); const m=new Date(t); m.setDate(t.getDate()+1);",
      "pm.collectionVariables.set('homNay', f(t)); pm.collectionVariables.set('ngayMai', f(m));"]
req("Chuẩn bị: tìm hộ HD012","GET","/api/v1/ho-dan?tuKhoa=HD012",'tkBqt',tests=[st(200),setv('idHo12',J+".items[0].id")],pre=NGAY+[
    "pm.collectionVariables.set('cccd', '0'+String(Date.now()).slice(-11)); pm.collectionVariables.set('cccd2', '1'+String(Date.now()+7).slice(-11));",
    "pm.collectionVariables.set('tenNk', 'Kiểm Thử ' + (Date.now()%100000));"])
req("Chuẩn bị: tìm hộ HD011","GET","/api/v1/ho-dan?tuKhoa=HD011",'tkBqt',tests=[st(200),setv('idHo11',J+".items[0].id")])
req("Chuẩn bị: tìm hộ HD001","GET","/api/v1/ho-dan?tuKhoa=HD001",'tkBqt',tests=[st(200),setv('idHo1',J+".items[0].id")])
# US-007
req("AC-007A Thêm nhân khẩu gắn hộ HD012","POST","/api/v1/nhan-khau",'tkBqt',
    body='{"hoTen": "{{tenNk}}", "ngaySinh": "1995-04-12", "gioiTinh": "NAM", "soDinhDanh": "{{cccd}}", "hoDanId": {{idHo12}}, "quanHe": "CON", "ngayGhiNhan": "{{homNay}}"}',
    tests=[st(201),setv('idNk',J+".id"),"pm.test('Mã NK và hộ', () => { pm.expect("+J+".maNhanKhau).to.match(/^NK\\d{5}$/); pm.expect("+J+".maHo).to.eql('HD012'); });"])
req("AC-007A Thêm nhân khẩu thứ hai (trẻ em, không CCCD)","POST","/api/v1/nhan-khau",'tkBqt',
    body='{"hoTen": "Bé {{tenNk}}", "ngaySinh": "2021-09-01", "gioiTinh": "NU", "soDinhDanh": "", "hoDanId": {{idHo12}}, "quanHe": "CHAU", "ngayGhiNhan": "{{homNay}}"}',
    tests=[st(201),setv('idNk2',J+".id"),"pm.test('Không ép CCCD', () => pm.expect("+J+".soDinhDanh).to.eql(null));"])
req("AC-007A Nhân khẩu mới hiện trong danh sách hộ","GET","/api/v1/nhan-khau?hoDanId={{idHo12}}&tuKhoa={{tenNk}}",'tkXem',
    tests=[st(200),"pm.test('Có trong danh sách', () => pm.expect("+J+".items.map(x=>x.id)).to.include(pm.collectionVariables.get('idNk')*1));"])
req("AC-007B Trùng CCCD -> 409","POST","/api/v1/nhan-khau",'tkBqt',
    body='{"hoTen": "Trùng", "ngaySinh": "1990-01-01", "gioiTinh": "NU", "soDinhDanh": "{{cccd}}", "hoDanId": {{idHo12}}, "quanHe": "CON", "ngayGhiNhan": "{{homNay}}"}',
    tests=[st(409),ma('DINH_DANH_DA_TON_TAI'),"pm.test('Lỗi dưới trường soDinhDanh', () => pm.expect("+J+".loi_truong.soDinhDanh).to.be.a('string'));"])
req("AC-007B Thiếu họ tên -> 400","POST","/api/v1/nhan-khau",'tkBqt',
    body='{"ngaySinh": "1990-01-01", "gioiTinh": "NU", "hoDanId": {{idHo12}}, "quanHe": "CON", "ngayGhiNhan": "{{homNay}}"}',
    tests=[st(400),"pm.test('loi_truong.hoTen', () => pm.expect("+J+".loi_truong.hoTen).to.be.a('string'));"])
req("AC-007B Ngày sinh sau ngày ghi nhận -> 400","POST","/api/v1/nhan-khau",'tkBqt',
    body='{"hoTen": "Sai ngày", "ngaySinh": "2026-06-02", "gioiTinh": "NU", "hoDanId": {{idHo12}}, "quanHe": "CON", "ngayGhiNhan": "2026-06-01"}',
    tests=[st(400),"pm.test('loi_truong.ngaySinh', () => pm.expect("+J+".loi_truong.ngaySinh).to.be.a('string'));"])
req("AC-007B Chủ hộ thứ hai cùng lúc -> 409","POST","/api/v1/nhan-khau",'tkBqt',
    body='{"hoTen": "Chủ hộ thứ hai", "ngaySinh": "1980-01-01", "gioiTinh": "NAM", "hoDanId": {{idHo12}}, "quanHe": "CHU_HO", "ngayGhiNhan": "{{homNay}}"}',
    tests=[st(409),ma('QUAN_HE_XUNG_DOT')])
req("AC-007C Sửa hồ sơ: ghi nhật ký, giữ lịch sử cư trú","PUT","/api/v1/nhan-khau/{{idNk}}",'tkBqt',
    body='{"hoTen": "{{tenNk}} Sửa", "ngaySinh": "1995-04-12", "gioiTinh": "NAM", "soDinhDanh": "{{cccd}}", "ngheNghiep": "Kỹ sư"}',
    tests=[st(200),"pm.test('Lịch sử cư trú giữ nguyên', () => pm.expect("+J+".lichSuCuTru.length).to.eql(1));",
           "pm.test('Nhật ký có trước → sau', () => pm.expect("+J+".nhatKy[0].noiDung).to.include('→'));"])
req("AC-007C Sửa kèm đổi hộ qua form hồ sơ -> 400","PUT","/api/v1/nhan-khau/{{idNk}}",'tkBqt',
    body='{"hoTen": "x", "ngaySinh": "1995-04-12", "gioiTinh": "NAM", "hoDanId": 1}',tests=[st(400)])
req("AC-NFR-001A Tài khoản chỉ xem thêm nhân khẩu -> 403","POST","/api/v1/nhan-khau",'tkXem',
    body='{"hoTen": "Không quyền", "ngaySinh": "1990-01-01", "gioiTinh": "NU", "hoDanId": {{idHo12}}, "quanHe": "CON", "ngayGhiNhan": "{{homNay}}"}',tests=[st(403)])
req("Phân quyền: tài khoản chỉ có quyền phí xem nhân khẩu -> 403","GET","/api/v1/nhan-khau",'tkPhi',tests=[st(403)])
# US-008
req("AC-008C Dữ liệu demo: HD001 ngày 31/10/2026 có NK00003","GET","/api/v1/ho-dan/{{idHo1}}/nhan-khau?ngay=2026-10-31",'tkXem',
    tests=[st(200),"pm.test('Có NK00003', () => pm.expect("+J+".thanhVien.map(x=>x.maNhanKhau)).to.include('NK00003'));"])
req("AC-008C Dữ liệu demo: HD001 ngày 01/11/2026 không còn NK00003","GET","/api/v1/ho-dan/{{idHo1}}/nhan-khau?ngay=2026-11-01",'tkXem',
    tests=[st(200),"pm.test('Không còn NK00003', () => pm.expect("+J+".thanhVien.map(x=>x.maNhanKhau)).to.not.include('NK00003'));"])
req("AC-008B Chuyển đi đúng ngày bắt đầu cư trú -> 409","POST","/api/v1/bien-dong",'tkBqt',
    body='{"nhanKhauId": {{idNk}}, "loai": "CHUYEN_DI", "ngayHieuLuc": "{{homNay}}", "lyDo": "Thử ngày sai"}',
    tests=[st(409),ma('KHOANG_CU_TRU_XUNG_DOT'),"pm.test('Lỗi dưới trường ngày', () => pm.expect("+J+".loi_truong.ngayHieuLuc).to.be.a('string'));"])
req("AC-008B Chuyển đến hộ khác khi chưa chuyển đi -> 409","POST","/api/v1/bien-dong",'tkBqt',
    body='{"nhanKhauId": {{idNk}}, "loai": "CHUYEN_DEN", "ngayHieuLuc": "{{ngayMai}}", "hoDanMoiId": {{idHo11}}, "quanHeMoi": "CON", "lyDo": "Thử"}',
    tests=[st(409),ma('KHOANG_CU_TRU_XUNG_DOT')])
req("AC-008A Chuyển đi khỏi HD012 từ ngày mai","POST","/api/v1/bien-dong",'tkBqt',
    body='{"nhanKhauId": {{idNk}}, "loai": "CHUYEN_DI", "ngayHieuLuc": "{{ngayMai}}", "lyDo": "Chuyển sang hộ HD011"}',
    tests=[st(201),"pm.test('Hộ cũ HD012', () => pm.expect("+J+".maHoCu).to.eql('HD012'));"])
req("AC-008A Hôm nay (D-1) vẫn thuộc HD012","GET","/api/v1/ho-dan/{{idHo12}}/nhan-khau?ngay={{homNay}}",'tkXem',
    tests=[st(200),"pm.test('Còn trong hộ', () => pm.expect("+J+".thanhVien.map(x=>x.nhanKhauId)).to.include(pm.collectionVariables.get('idNk')*1));"])
req("AC-008A Ngày mai (D) không còn thuộc HD012","GET","/api/v1/ho-dan/{{idHo12}}/nhan-khau?ngay={{ngayMai}}",'tkXem',
    tests=[st(200),"pm.test('Không còn trong hộ', () => pm.expect("+J+".thanhVien.map(x=>x.nhanKhauId)).to.not.include(pm.collectionVariables.get('idNk')*1));"])
req("AC-008B Chuyển đến với ngày trước ngày chuyển đi -> 409","POST","/api/v1/bien-dong",'tkBqt',
    body='{"nhanKhauId": {{idNk}}, "loai": "CHUYEN_DEN", "ngayHieuLuc": "{{homNay}}", "hoDanMoiId": {{idHo11}}, "quanHeMoi": "CON", "lyDo": "Thử"}',
    tests=[st(409),ma('KHOANG_CU_TRU_XUNG_DOT')])
req("AC-008B Chuyển đến làm chủ hộ khi hộ đã có chủ hộ -> 409","POST","/api/v1/bien-dong",'tkBqt',
    body='{"nhanKhauId": {{idNk}}, "loai": "CHUYEN_DEN", "ngayHieuLuc": "{{ngayMai}}", "hoDanMoiId": {{idHo11}}, "quanHeMoi": "CHU_HO", "lyDo": "Thử"}',
    tests=[st(409),ma('QUAN_HE_XUNG_DOT')])
req("AC-008C Chuyển đến HD011 từ ngày mai","POST","/api/v1/bien-dong",'tkBqt',
    body='{"nhanKhauId": {{idNk}}, "loai": "CHUYEN_DEN", "ngayHieuLuc": "{{ngayMai}}", "hoDanMoiId": {{idHo11}}, "quanHeMoi": "ANH_CHI_EM", "lyDo": "Về ở cùng anh chị"}',
    tests=[st(201)])
req("AC-008C HD011 hôm nay chưa có, ngày mai có","GET","/api/v1/ho-dan/{{idHo11}}/nhan-khau?ngay={{ngayMai}}",'tkXem',
    tests=[st(200),"pm.test('Có trong HD011 từ D', () => pm.expect("+J+".thanhVien.map(x=>x.nhanKhauId)).to.include(pm.collectionVariables.get('idNk')*1));"])
req("AC-008C HD011 hôm nay chưa có nhân khẩu này","GET","/api/v1/ho-dan/{{idHo11}}/nhan-khau?ngay={{homNay}}",'tkXem',
    tests=[st(200),"pm.test('Chưa có trước D', () => pm.expect("+J+".thanhVien.map(x=>x.nhanKhauId)).to.not.include(pm.collectionVariables.get('idNk')*1));"])
req("US-008 Sổ biến động của nhân khẩu có 3 dòng","GET","/api/v1/bien-dong?nhanKhauId={{idNk}}",'tkXem',
    tests=[st(200),"pm.test('3 biến động', () => pm.expect("+J+".tongSo).to.eql(3));"])
req("US-008 Tài khoản chỉ xem ghi biến động -> 403","POST","/api/v1/bien-dong",'tkXem',
    body='{"nhanKhauId": {{idNk}}, "loai": "CHUYEN_DI", "ngayHieuLuc": "2030-01-01", "lyDo": "x"}',tests=[st(403)])
# US-009
req("AC-009B Ngày kết thúc trước ngày bắt đầu -> 400","POST","/api/v1/tam-tru-tam-vang",'tkBqt',
    body='{"nhanKhauId": {{idNk2}}, "loai": "TAM_VANG", "tuNgay": "{{ngayMai}}", "denNgay": "{{homNay}}", "diaChi": "Huế", "lyDo": "Thử"}',
    tests=[st(400),ma('NGAY_KET_THUC_KHONG_HOP_LE'),"pm.test('Lỗi dưới trường denNgay', () => pm.expect("+J+".loi_truong.denNgay).to.be.a('string'));"])
req("AC-009A Ghi tạm vắng từ hôm nay, chưa có ngày kết thúc","POST","/api/v1/tam-tru-tam-vang",'tkBqt',
    body='{"nhanKhauId": {{idNk2}}, "loai": "TAM_VANG", "tuNgay": "{{homNay}}", "diaChi": "Huế", "lyDo": "Về quê cùng ông bà"}',
    tests=[st(201),setv('idTtv',J+".id"),"pm.test('Đang hiệu lực', () => pm.expect("+J+".trangThai).to.eql('DANG_HIEU_LUC'));"])
req("AC-009B Khoảng chồng với tạm vắng đang mở -> 409","POST","/api/v1/tam-tru-tam-vang",'tkBqt',
    body='{"nhanKhauId": {{idNk2}}, "loai": "TAM_TRU", "tuNgay": "{{ngayMai}}", "diaChi": "Huế", "lyDo": "Thử"}',
    tests=[st(409),ma('KHOANG_CU_TRU_XUNG_DOT')])
req("AC-009C Kết thúc tạm vắng (không xóa)","PUT","/api/v1/tam-tru-tam-vang/{{idTtv}}/ket-thuc",'tkBqt',
    body='{"denNgay": "{{ngayMai}}"}',tests=[st(200),"pm.test('Có ngày kết thúc', () => pm.expect("+J+".denNgay).to.eql(pm.collectionVariables.get('ngayMai')));"])
req("AC-009C Lịch sử còn bản ghi, hồ sơ gốc còn","GET","/api/v1/nhan-khau/{{idNk2}}",'tkXem',
    tests=[st(200),"pm.test('Còn 1 bản ghi tạm vắng', () => pm.expect("+J+".tamTruTamVang.length).to.eql(1));"])
req("AC-009C Dữ liệu demo: tạm vắng đã kết thúc vẫn hiện trong lịch sử","GET","/api/v1/tam-tru-tam-vang?loai=TAM_VANG&size=100",'tkXem',
    tests=[st(200),"pm.test('Có bản ghi Đã kết thúc', () => pm.expect("+J+".items.some(x=>x.trangThai==='DA_KET_THUC')).to.be.true);"])
req("US-009 Tài khoản chỉ xem ghi tạm trú -> 403","POST","/api/v1/tam-tru-tam-vang",'tkXem',
    body='{"nhanKhauId": {{idNk2}}, "loai": "TAM_TRU", "tuNgay": "2030-01-01", "diaChi": "x", "lyDo": "x"}',tests=[st(403)])
# US-011
req("US-011 Danh sách loại phí (2 loại, có giá áp dụng)","GET","/api/v1/loai-phi",'tkPhi',
    tests=[st(200),"pm.test('2 loại phí', () => pm.expect("+J+".length).to.eql(2));",
           "pm.test('Đã có đơn giá áp dụng', () => pm.expect("+J+".every(x=>x.donGiaApDung>0)).to.be.true);",
           setv('idDichVu',J+".find(x=>x.ma==='PHI_DICH_VU').id"),setv('idQuanLy',J+".find(x=>x.ma==='PHI_QUAN_LY').id"),
           setv('giaQuanLyNay',J+".find(x=>x.ma==='PHI_QUAN_LY').donGiaApDung")])
req("Chuẩn bị: tháng bắt đầu cho phiên bản mới của phí quản lý","GET","/api/v1/bieu-phi?loaiPhiId={{idQuanLy}}",'tkPhi',
    tests=[st(200),"const p=n=>String(n).padStart(2,'0'); const t=new Date(); let d=new Date(t.getFullYear(), t.getMonth()+1, 1);",
           "pm.response.json().forEach(b=>{ const x=new Date(b.tuNgay+'T00:00:00'); const s=new Date(x.getFullYear(), x.getMonth()+1, 1); if (s>d) d=s; });",
           "pm.collectionVariables.set('tuThangMoi', `${d.getFullYear()}-${p(d.getMonth()+1)}-01`);"])
req("AC-011B Đơn giá âm -> 400","POST","/api/v1/bieu-phi",'tkPhi',body='{"loaiPhiId": {{idQuanLy}}, "donGia": -100, "tuNgay": "{{tuThangMoi}}"}',
    tests=[st(400),"pm.test('Thông báo MH-01', () => pm.expect("+J+".loi_truong.donGia).to.eql('Đơn giá phải là số lớn hơn 0.'));"])
req("AC-011B Thiếu đơn giá -> 400","POST","/api/v1/bieu-phi",'tkPhi',body='{"loaiPhiId": {{idQuanLy}}, "tuNgay": "{{tuThangMoi}}"}',
    tests=[st(400),"pm.test('loi_truong.donGia', () => pm.expect("+J+".loi_truong.donGia).to.be.a('string'));"])
req("AC-011B Ngày bắt đầu không phải ngày 1 -> 400","POST","/api/v1/bieu-phi",'tkPhi',body='{"loaiPhiId": {{idQuanLy}}, "donGia": 7500, "tuNgay": "2030-01-15"}',
    tests=[st(400),"pm.test('loi_truong.tuNgay', () => pm.expect("+J+".loi_truong.tuNgay).to.be.a('string'));"])
req("AC-011B Giai đoạn chồng với phiên bản 01/2027 của phí dịch vụ -> 409","POST","/api/v1/bieu-phi",'tkPhi',
    body='{"loaiPhiId": {{idDichVu}}, "donGia": 6000, "tuNgay": "2027-01-01"}',tests=[st(409),ma('BIEU_PHI_CHONG_GIAI_DOAN')])
req("AC-011A/C Thêm giá mới cho phí quản lý từ tháng sau","POST","/api/v1/bieu-phi",'tkPhi',
    body='{"loaiPhiId": {{idQuanLy}}, "donGia": 7500.50, "tuNgay": "{{tuThangMoi}}", "ghiChu": "Kiểm thử Postman"}',
    tests=[st(201),setv('idBpMoi',J+".id"),"pm.test('Sắp áp dụng', () => pm.expect("+J+".trangThai).to.eql('SAP_AP_DUNG'));"])
req("AC-011C Hôm nay vẫn tính giá cũ","GET","/api/v1/bieu-phi/xem-truoc?loaiPhiId={{idQuanLy}}&dienTich=80&ngay={{homNay}}",'tkPhi',
    tests=[st(200),"pm.test('Đơn giá kỳ hiện tại không đổi', () => pm.expect("+J+".donGia).to.eql(pm.collectionVariables.get('giaQuanLyNay')*1));"])
req("AC-011A Từ tháng mới tính giá mới, HALF_UP về đồng","GET","/api/v1/bieu-phi/xem-truoc?loaiPhiId={{idQuanLy}}&dienTich=80.55&ngay={{tuThangMoi}}",'tkPhi',
    tests=[st(200),"pm.test('80.55 × 7500.50 = 604165.275 → 604165', () => pm.expect("+J+".soTien).to.eql(604165));"])
req("AC-011C Không có API sửa giá phiên bản đã lưu -> 405","PUT","/api/v1/bieu-phi/{{idBpMoi}}",'tkPhi',body='{"donGia": 1}',tests=[st(405)])
req("Phân quyền: bqt01 (không có quyền phí) xem biểu phí -> 403","GET","/api/v1/loai-phi",'tkBqt',tests=[st(403)])
req("Phân quyền: xem01 xem được biểu phí","GET","/api/v1/bieu-phi",'tkXem',tests=[st(200)])
req("Phân quyền: xem01 thêm biểu phí -> 403","POST","/api/v1/bieu-phi",'tkXem',body='{"loaiPhiId": {{idQuanLy}}, "donGia": 9000, "tuNgay": "2040-01-01"}',tests=[st(403)])
# US-012
req("AC-012A Tạo đợt đóng góp: mã riêng, tự nguyện","POST","/api/v1/dot-dong-gop",'tkPhi',
    body='{"ten": "Quỹ vì người nghèo (Postman)", "mucDich": "Hỗ trợ hộ khó khăn dịp Tết", "tuNgay": "{{homNay}}", "denNgay": "{{ngayMai}}"}',
    tests=[st(201),setv('idDot',J+".id"),"pm.test('Mã DOT-năm-số', () => pm.expect("+J+".maDot).to.match(/^DOT-\\d{4}-\\d{2,}$/));",
           "pm.test('Tự nguyện, đang mở', () => { pm.expect("+J+".laTuNguyen).to.be.true; pm.expect("+J+".trangThaiHienThi).to.eql('DANG_MO'); });"])
req("AC-012A Thiếu tên -> 400 theo MH-02","POST","/api/v1/dot-dong-gop",'tkPhi',body='{"ten": "", "mucDich": "x", "tuNgay": "{{homNay}}", "denNgay": "{{homNay}}"}',
    tests=[st(400),"pm.test('Thông báo MH-02', () => pm.expect("+J+".loi_truong.ten).to.eql('Vui lòng nhập tên đợt đóng góp tự nguyện.'));"])
req("AC-012A Ngày kết thúc nhỏ hơn ngày bắt đầu -> 400","POST","/api/v1/dot-dong-gop",'tkPhi',body='{"ten": "x", "mucDich": "x", "tuNgay": "{{ngayMai}}", "denNgay": "{{homNay}}"}',
    tests=[st(400),"pm.test('loi_truong.denNgay', () => pm.expect("+J+".loi_truong.denNgay).to.eql('Ngày kết thúc không được nhỏ hơn ngày bắt đầu.'));"])
req("AC-012B Đợt mới không sinh nợ cho hộ nào","GET","/api/v1/dot-dong-gop/{{idDot}}",'tkPhi',
    tests=[st(200),"pm.test('0 hộ, 0 đồng', () => { pm.expect("+J+".soHoThamGia).to.eql(0); pm.expect("+J+".tongDaNhan).to.eql(0); });"])
req("Chuẩn bị: tìm đợt demo DOT-2026-01 (đã có giao dịch)","GET","/api/v1/dot-dong-gop?tuKhoa=DOT-2026-01",'tkPhi',
    tests=[st(200),setv('idDotCu',J+".items[0].id"),"pm.test('Không được xóa', () => pm.expect("+J+".items[0].duocXoa).to.be.false);"])
req("AC-012C Xóa đợt đã có giao dịch -> 409","DELETE","/api/v1/dot-dong-gop/{{idDotCu}}",'tkPhi',tests=[st(409),ma('DOT_DA_CO_GIAO_DICH')])
req("AC-012C Kết thúc đợt","PUT","/api/v1/dot-dong-gop/{{idDot}}/ket-thuc",'tkPhi',
    tests=[st(200),"pm.test('Đã kết thúc, ngừng nhận', () => { pm.expect("+J+".trangThai).to.eql('DA_KET_THUC'); pm.expect("+J+".nhanDongGop).to.be.false; });"])
req("AC-012C Đợt chưa có giao dịch xóa được","DELETE","/api/v1/dot-dong-gop/{{idDot}}",'tkPhi',tests=[st(204)])
req("Phân quyền: bqt01 tạo đợt -> 403","POST","/api/v1/dot-dong-gop",'tkBqt',body='{"ten": "x", "mucDich": "x", "tuNgay": "{{homNay}}", "denNgay": "{{homNay}}"}',tests=[st(403)])
req("Phân quyền: xem01 kết thúc đợt -> 403","PUT","/api/v1/dot-dong-gop/{{idDotCu}}/ket-thuc",'tkXem',tests=[st(403)])
c={"info":{"name":"BlueMoon Sprint 2 – kiểm thử API US-007, 008, 009, 011, 012",
  "description":"Chạy tuần tự trên CSDL đã nạp schema/seed Sprint 1 rồi schema/seed Sprint 2. Ngày tính theo ngày chạy; chạy lại nhiều lần được. Mật khẩu là mật khẩu demo của seed, không phải bí mật thật. Hồi quy Sprint 1: chạy thêm BlueMoon_Sprint1.postman_collection.json.",
  "schema":"https://schema.getpostman.com/json/collection/v2.1.0/collection.json"},
  "variable":[{"key":"baseUrl","value":"http://localhost:8080"},{"key":"matKhauDemo","value":"BlueMoon@2026"}],
  "item":items}
json.dump(c,open(sys.argv[1],'w'),ensure_ascii=False,indent=1)
print(len(items))
