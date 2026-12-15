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
def co(ten, bieuThuc): return f"pm.test('{ten}', () => pm.expect({bieuThuc}).to.be.true);"
# ------------------------------------------------------------------ Đăng nhập + biến ngày
for u,k in [('admin','tkAdmin'),('bqt01','tkBqt'),('xem01','tkXem'),('phi01','tkPhi'),('thu01','tkThu')]:
    req(f"S-0 Đăng nhập {u}","POST","/api/v1/auth/dang-nhap",body='{"tenDangNhap": "%s", "matKhau": "{{matKhauDemo}}"}'%u,tests=[st(200),setv(k,J+".token")])
NGAY=["const p=n=>String(n).padStart(2,'0'); const f=d=>`${d.getFullYear()}-${p(d.getMonth()+1)}-${p(d.getDate())}`;",
      "const t=new Date(); const s=new Date(t.getFullYear(), t.getMonth()+1, 1); const h=new Date(t); h.setDate(t.getDate()+20); const q=new Date(t); q.setDate(t.getDate()-1); const x=new Date(t); x.setDate(t.getDate()+10);",
      "pm.collectionVariables.set('thangSau', `${s.getFullYear()}-${p(s.getMonth()+1)}`); pm.collectionVariables.set('maThangSau', `${s.getFullYear()}${p(s.getMonth()+1)}`);",
      "pm.collectionVariables.set('hanNop', f(h)); pm.collectionVariables.set('homQua', f(q)); pm.collectionVariables.set('homNay', f(t)); pm.collectionVariables.set('sau10', f(x));",
      "pm.collectionVariables.set('mt1', 'PM-' + Date.now() + '-A'); pm.collectionVariables.set('mt2', 'PM-' + Date.now() + '-B');"]
req("Danh mục quyền có THU_TIEN (5 quyền)","GET","/api/v1/danh-muc/phan-quyen",'tkAdmin',pre=NGAY,
    tests=[st(200),"pm.test('5 quyền, có THU_TIEN', () => { pm.expect("+J+".quyen.length).to.eql(5); pm.expect(JSON.stringify("+J+".quyen)).to.include('THU_TIEN'); });"])
# ------------------------------------------------------------------ US-013
req("Phân quyền: thu01 lập dự thảo -> 403","POST","/api/v1/ky-thu/{{thangSau}}/du-thao",'tkThu',tests=[st(403)])
req("Phân quyền: xem01 lập dự thảo -> 403","POST","/api/v1/ky-thu/{{thangSau}}/du-thao",'tkXem',tests=[st(403)])
req("Kỳ sai định dạng 2026-13 -> 400","POST","/api/v1/ky-thu/2026-13/du-thao",'tkPhi',tests=[st(400),ma('DU_LIEU_KHONG_HOP_LE')])
req("Kỳ quá xa (2099-01) -> 400","POST","/api/v1/ky-thu/2099-01/du-thao",'tkPhi',tests=[st(400),"pm.test('loi_truong.thang', () => pm.expect("+J+".loi_truong.thang).to.include('tháng kế tiếp'));"])
BK1="pm.response.json().bangKe.find(b=>b.maHo==='HD001')"
req("AC-013A/B Lập dự thảo kỳ tháng sau: 20 hộ hợp lệ, HD030 vào danh sách lỗi","POST","/api/v1/ky-thu/{{thangSau}}/du-thao",'tkPhi',
    tests=[st(200),"pm.test('20 dự thảo', () => pm.expect("+J+".soDuThao).to.eql(20));",
           "pm.test('Hộ lỗi HD030 thiếu diện tích', () => { const l="+J+".hoLoi; pm.expect(l.length).to.eql(1); pm.expect(l[0].maHo).to.eql('HD030'); pm.expect(l[0].lyDo[0]).to.include('Thiếu diện tích'); });",
           "pm.test('Thông báo MH-03', () => pm.expect("+J+".thongBao).to.include('Đã lập xong bảng kê dự thảo cho kỳ').and.include('Phát hiện 1 hộ thiếu dữ liệu'));",
           "pm.test('HD001: 2 dòng, tổng = tổng các dòng đã làm tròn', () => { const b="+BK1+"; pm.expect(b.dong.length).to.eql(2); pm.expect(b.tongTien).to.eql(b.dong[0].soTien+b.dong[1].soTien); });",
           "if (pm.collectionVariables.get('thangSau')==='2027-01') pm.test('AC-011C/013A: kỳ 01/2027 dùng đơn giá 5.500 → HD001 66,2 m² = 364.100 + 463.400 = 827.500', () => { const b="+BK1+"; pm.expect(b.dong[0].donGia).to.eql(5500); pm.expect(b.tongTien).to.eql(827500); });",
           setv('idBk1',BK1+".id"),setv('tongBk1',BK1+".tongTien"),setv('idBk2',J+".bangKe.find(b=>b.maHo==='HD002').id")])
req("AC-013C Lập lại dự thảo: không sinh bảng kê trùng, cùng id","POST","/api/v1/ky-thu/{{thangSau}}/du-thao",'tkPhi',
    tests=[st(200),"pm.test('Vẫn 20 bảng kê, HD001 giữ id', () => { pm.expect("+J+".bangKe.length).to.eql(20); pm.expect("+BK1+".id).to.eql(pm.collectionVariables.get('idBk1')*1); });"])
# ------------------------------------------------------------------ US-014
req("AC-014B Phát hành thiếu hạn nộp -> 400","POST","/api/v1/ky-thu/{{thangSau}}/phat-hanh",'tkPhi',body='{}',
    tests=[st(400),"pm.test('Thông báo MH-04', () => pm.expect("+J+".loi_truong.hanNop).to.eql('Vui lòng chọn ngày hạn nộp tiền trước khi phát hành.'));"])
req("AC-014B Hạn nộp trước hôm nay -> 400","POST","/api/v1/ky-thu/{{thangSau}}/phat-hanh",'tkPhi',body='{"hanNop": "{{homQua}}"}',tests=[st(400),ma('DU_LIEU_KHONG_HOP_LE')])
req("Phân quyền: thu01 phát hành -> 403","POST","/api/v1/ky-thu/{{thangSau}}/phat-hanh",'tkThu',body='{"hanNop": "{{hanNop}}"}',tests=[st(403)])
req("AC-014A Phát hành 20 bảng kê, chặn 1 hộ lỗi","POST","/api/v1/ky-thu/{{thangSau}}/phat-hanh",'tkPhi',body='{"hanNop": "{{hanNop}}"}',
    tests=[st(200),"pm.test('20 phát hành, 1 bị chặn', () => { pm.expect("+J+".soPhatHanh).to.eql(20); pm.expect("+J+".hoBiChan.length).to.eql(1); });",
           "pm.test('Thông báo', () => pm.expect("+J+".thongBao).to.include('Đã phát hành thành công 20 thông báo thu phí kỳ'));"])
req("AC-014C Xem lại thông báo HD001: mã BK, hạn nộp, số tiền giữ nguyên","GET","/api/v1/bang-ke/{{idBk1}}",'tkXem',
    tests=[st(200),"pm.test('Mã BK-yyyyMM-HD001', () => pm.expect("+J+".maBangKe).to.eql('BK-'+pm.collectionVariables.get('maThangSau')+'-HD001'));",
           "pm.test('Chưa nộp, hạn nộp đúng', () => { pm.expect("+J+".trangThaiHienThi).to.eql('CHUA_NOP'); pm.expect("+J+".hanNop).to.eql(pm.collectionVariables.get('hanNop')); });",
           "pm.test('Số tiền không đổi', () => pm.expect("+J+".tongTien).to.eql(pm.collectionVariables.get('tongBk1')*1));"])
req("AC-014C Phát hành lần 2 -> 409 (không còn dự thảo)","POST","/api/v1/ky-thu/{{thangSau}}/phat-hanh",'tkPhi',body='{"hanNop": "{{hanNop}}"}',tests=[st(409),ma('KHONG_CO_BANG_KE_HOP_LE')])
req("AC-013C Lập dự thảo sau phát hành: bảng kê đã phát hành giữ nguyên","POST","/api/v1/ky-thu/{{thangSau}}/du-thao",'tkPhi',
    tests=[st(200),"pm.test('0 dự thảo, 20 đã phát hành', () => { pm.expect("+J+".soDuThao).to.eql(0); pm.expect("+J+".soDaPhatHanh).to.eql(20); });"])
# ------------------------------------------------------------------ US-015
req("AC-015B Thu 500.000 -> 400 SO_TIEN_KHONG_KHOP","POST","/api/v1/thu-phi",'tkThu',
    body='{"bangKeId": {{idBk1}}, "soTien": 500000, "hinhThuc": "TIEN_MAT", "maThaoTac": "PM-SAI-{{mt1}}"}',
    tests=[st(400),ma('SO_TIEN_KHONG_KHOP'),"pm.test('Thông báo MH-05', () => pm.expect("+J+".thong_bao).to.include('Số tiền thực nhận phải bằng đúng tổng số tiền phải thu của bảng kê').and.include('chưa hỗ trợ thu một phần hoặc thu thừa'));"])
req("AC-015B Thu thừa 1 đồng -> 400","POST","/api/v1/thu-phi",'tkThu',
    body='{"bangKeId": {{idBk1}}, "soTien": {{tongBk1}}1, "hinhThuc": "TIEN_MAT", "maThaoTac": "PM-THUA-{{mt1}}"}',tests=[st(400),ma('SO_TIEN_KHONG_KHOP')])
req("MH-05 Thiếu hình thức thanh toán -> 400","POST","/api/v1/thu-phi",'tkThu',
    body='{"bangKeId": {{idBk1}}, "soTien": {{tongBk1}}, "maThaoTac": "PM-HT-{{mt1}}"}',
    tests=[st(400),"pm.test('loi_truong.hinhThuc', () => pm.expect("+J+".loi_truong.hinhThuc).to.eql('Vui lòng chọn hình thức thanh toán.'));"])
req("Phân quyền: phi01 (không có THU_TIEN) thu tiền -> 403","POST","/api/v1/thu-phi",'tkPhi',
    body='{"bangKeId": {{idBk1}}, "soTien": {{tongBk1}}, "hinhThuc": "TIEN_MAT", "maThaoTac": "PM-Q-{{mt1}}"}',tests=[st(403)])
req("AC-015A Thu đủ một lần → 201, phiếu thu PT, giao dịch GD","POST","/api/v1/thu-phi",'tkThu',
    body='{"bangKeId": {{idBk1}}, "soTien": {{tongBk1}}, "hinhThuc": "CHUYEN_KHOAN", "nguoiNop": "Nguyễn Văn An", "maThaoTac": "{{mt1}}"}',
    tests=[st(201),setv('soPhieu1',J+".soPhieu"),
           "pm.test('Số phiếu và mã giao dịch', () => { pm.expect("+J+".soPhieu).to.match(/^PT-\\d{6}-\\d{5}$/); pm.expect("+J+".maGiaoDich).to.match(/^GD-\\d{6}-\\d{5}$/); });",
           "pm.test('Phiếu bắt buộc, 2 dòng, đúng tổng', () => { pm.expect("+J+".loai).to.eql('BAT_BUOC'); pm.expect("+J+".chiTiet.length).to.eql(2); pm.expect("+J+".tongTien).to.eql(pm.collectionVariables.get('tongBk1')*1); });",
           "pm.test('Có số tiền bằng chữ', () => pm.expect("+J+".tongTienBangChu).to.match(/đồng$/));"])
req("AC-015A Bảng kê HD001 đã nộp, còn thiếu 0","GET","/api/v1/bang-ke/{{idBk1}}",'tkThu',
    tests=[st(200),"pm.test('DA_NOP, còn thiếu 0, có số phiếu', () => { pm.expect("+J+".trangThai).to.eql('DA_NOP'); pm.expect("+J+".conThieu).to.eql(0); pm.expect("+J+".soPhieu).to.eql(pm.collectionVariables.get('soPhieu1')); });"])
req("AC-015C Gửi lặp cùng mã thao tác → 200, trả phiếu cũ","POST","/api/v1/thu-phi",'tkThu',
    body='{"bangKeId": {{idBk1}}, "soTien": {{tongBk1}}, "hinhThuc": "CHUYEN_KHOAN", "nguoiNop": "Nguyễn Văn An", "maThaoTac": "{{mt1}}"}',
    tests=[st(200),"pm.test('Cùng số phiếu, đánh dấu ghi trước', () => { pm.expect("+J+".soPhieu).to.eql(pm.collectionVariables.get('soPhieu1')); pm.expect("+J+".daGhiTruoc).to.be.true; });"])
req("AC-015C Thu lại bảng kê đã nộp bằng mã mới → 409","POST","/api/v1/thu-phi",'tkThu',
    body='{"bangKeId": {{idBk1}}, "soTien": {{tongBk1}}, "hinhThuc": "TIEN_MAT", "maThaoTac": "PM-LAN2-{{mt1}}"}',
    tests=[st(409),ma('BANG_KE_DA_NOP'),"pm.test('Thông báo nêu mã phiếu cũ', () => pm.expect("+J+".thong_bao).to.include(pm.collectionVariables.get('soPhieu1')).and.include('Không tạo giao dịch trùng lặp'));"])
req("NFR-012 Mã thao tác đã dùng cho bảng kê khác → 409","POST","/api/v1/thu-phi",'tkThu',
    body='{"bangKeId": {{idBk2}}, "soTien": 1, "hinhThuc": "TIEN_MAT", "maThaoTac": "{{mt1}}"}',tests=[st(409),ma('MA_THAO_TAC_DA_DUNG')])
req("MH-07 Xem phiếu thu (KHOAN_THU_XEM)","GET","/api/v1/phieu-thu/{{soPhieu1}}",'tkXem',
    tests=[st(200),"pm.test('Nguồn là bảng kê HD001', () => pm.expect("+J+".nguon).to.eql('BK-'+pm.collectionVariables.get('maThangSau')+'-HD001'));"])
req("Phân quyền: bqt01 xem phiếu thu -> 403","GET","/api/v1/phieu-thu/{{soPhieu1}}",'tkBqt',tests=[st(403)])
req("Dữ liệu demo: kỳ 11/2026 có bảng kê HD002 đã nộp, phiếu PT-202611-00001","GET","/api/v1/bang-ke?thang=2026-11&trangThai=DA_NOP",'tkThu',
    tests=[st(200),"pm.test('Có PT-202611-00001', () => pm.expect("+J+".items.map(x=>x.soPhieu)).to.include('PT-202611-00001'));"])
req("Lọc bảng kê trạng thái sai -> 400","GET","/api/v1/bang-ke?trangThai=ABC",'tkThu',tests=[st(400)])
# ------------------------------------------------------------------ US-016
req("Chuẩn bị: tạo đợt đóng góp đang mở","POST","/api/v1/dot-dong-gop",'tkPhi',
    body='{"ten": "Quỹ Postman Sprint 3", "mucDich": "Kiểm thử ghi nhận đóng góp", "tuNgay": "{{homNay}}", "denNgay": "{{sau10}}"}',tests=[st(201),setv('idDot',J+".id")])
req("Chuẩn bị: tìm hộ HD001, HD002","GET","/api/v1/ho-dan?tuKhoa=HD00&size=5",'tkAdmin',
    tests=[st(200),setv('idHo1',J+".items.find(h=>h.maHo==='HD001').id"),setv('idHo2',J+".items.find(h=>h.maHo==='HD002').id")])
req("AC-016A Ghi nhận 100.000 đ → 201, phiếu tự nguyện","POST","/api/v1/dong-gop",'tkThu',
    body='{"dotDongGopId": {{idDot}}, "hoDanId": {{idHo1}}, "soTien": 100000, "hinhThuc": "TIEN_MAT", "nguoiNop": "Nguyễn Văn An", "maThaoTac": "{{mt2}}"}',
    tests=[st(201),setv('soPhieu2',J+".soPhieu"),"pm.test('Phiếu TU_NGUYEN 100.000', () => { pm.expect("+J+".loai).to.eql('TU_NGUYEN'); pm.expect("+J+".tongTien).to.eql(100000); pm.expect("+J+".tongTienBangChu).to.eql('Một trăm nghìn đồng'); });"])
req("AC-016C Gửi lặp cùng mã → 200, cùng phiếu","POST","/api/v1/dong-gop",'tkThu',
    body='{"dotDongGopId": {{idDot}}, "hoDanId": {{idHo1}}, "soTien": 100000, "hinhThuc": "TIEN_MAT", "maThaoTac": "{{mt2}}"}',
    tests=[st(200),"pm.test('Cùng phiếu', () => { pm.expect("+J+".soPhieu).to.eql(pm.collectionVariables.get('soPhieu2')); pm.expect("+J+".daGhiTruoc).to.be.true; });"])
for ten,so in [("0 đ","0"),("-5 đ","-5"),("1000,5 đ","1000.5")]:
    req(f"AC-016C Số tiền {ten} -> 400","POST","/api/v1/dong-gop",'tkThu',
        body='{"dotDongGopId": {{idDot}}, "hoDanId": {{idHo1}}, "soTien": %s, "hinhThuc": "TIEN_MAT", "maThaoTac": "PM-SO-%s-{{mt2}}"}'%(so,so.replace('.','').replace('-','am')),
        tests=[st(400),"pm.test('loi_truong.soTien', () => pm.expect("+J+".loi_truong.soTien).to.be.a('string'));"])
req("MH-06 Thiếu hộ -> 400","POST","/api/v1/dong-gop",'tkThu',
    body='{"dotDongGopId": {{idDot}}, "soTien": 10000, "hinhThuc": "TIEN_MAT", "maThaoTac": "PM-HO-{{mt2}}"}',
    tests=[st(400),"pm.test('Vui lòng chọn hộ', () => pm.expect("+J+".loi_truong.hoDanId).to.eql('Vui lòng chọn hộ gia đình đóng góp.'));"])
req("Phân quyền: phi01 ghi nhận đóng góp -> 403","POST","/api/v1/dong-gop",'tkPhi',
    body='{"dotDongGopId": {{idDot}}, "hoDanId": {{idHo1}}, "soTien": 10000, "hinhThuc": "TIEN_MAT", "maThaoTac": "PM-Q-{{mt2}}"}',tests=[st(403)])
req("AC-016B HD001 đã đóng góp 1 lần","GET","/api/v1/dot-dong-gop/{{idDot}}/ho?tuKhoa=HD001",'tkThu',
    tests=[st(200),"pm.test('DA_DONG_GOP, 1 lần, 100.000', () => { const h="+J+".items[0]; pm.expect(h.trangThai).to.eql('DA_DONG_GOP'); pm.expect(h.soLan).to.eql(1); pm.expect(h.tongDaDong).to.eql(100000); });"])
req("AC-016B HD002 chưa ghi nhận, không có số nợ","GET","/api/v1/dot-dong-gop/{{idDot}}/ho?tuKhoa=HD002",'tkXem',
    tests=[st(200),"pm.test('CHUA_GHI_NHAN, không có trường nợ', () => { const h="+J+".items[0]; pm.expect(h.trangThai).to.eql('CHUA_GHI_NHAN'); pm.expect(h).to.not.have.property('soNo'); pm.expect(h).to.not.have.property('conThieu'); });"])
req("AC-016A Tổng đợt tăng 100.000, 1 hộ tham gia","GET","/api/v1/dot-dong-gop/{{idDot}}",'tkPhi',
    tests=[st(200),"pm.test('Tổng và số hộ', () => { pm.expect("+J+".tongDaNhan).to.eql(100000); pm.expect("+J+".soHoThamGia).to.eql(1); });"])
req("AC-016D Kết thúc đợt","PUT","/api/v1/dot-dong-gop/{{idDot}}/ket-thuc",'tkPhi',tests=[st(200)])
req("AC-016D Ghi nhận sau khi kết thúc -> 409","POST","/api/v1/dong-gop",'tkThu',
    body='{"dotDongGopId": {{idDot}}, "hoDanId": {{idHo2}}, "soTien": 50000, "hinhThuc": "TIEN_MAT", "maThaoTac": "PM-KT-{{mt2}}"}',
    tests=[st(409),ma('DOT_DA_KET_THUC'),"pm.test('Thông báo MH-06', () => pm.expect("+J+".thong_bao).to.eql('Đợt vận động này đã kết thúc, hệ thống ngừng tiếp nhận đóng góp bổ sung.'));"])
req("AC-012C Đợt đã có giao dịch không xóa được","DELETE","/api/v1/dot-dong-gop/{{idDot}}",'tkPhi',tests=[st(409),ma('DOT_DA_CO_GIAO_DICH')])
c={"info":{"name":"BlueMoon Sprint 3 – kiểm thử API US-013, 014, 015, 016 + quyền THU_TIEN",
  "description":"Chạy MỘT lần trên CSDL vừa nạp 6 script (schema/seed Sprint 1, 2, 3); kỳ kiểm thử = tháng kế tiếp tháng chạy. Chạy lại cần nạp lại CSDL (kỳ đã phát hành không phát hành lại được – đúng nghiệp vụ). Mật khẩu là mật khẩu demo của seed, không phải bí mật thật.",
  "schema":"https://schema.getpostman.com/json/collection/v2.1.0/collection.json"},
  "variable":[{"key":"baseUrl","value":"http://localhost:8080"},{"key":"matKhauDemo","value":"BlueMoon@2026"}],
  "item":items}
json.dump(c,open(sys.argv[1],'w'),ensure_ascii=False,indent=1)
print(len(items))
