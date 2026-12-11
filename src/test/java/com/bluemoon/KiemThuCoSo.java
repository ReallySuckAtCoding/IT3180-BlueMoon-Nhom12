package com.bluemoon;

import com.bluemoon.model.*;
import com.bluemoon.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Dữ liệu dùng chung cho các ca kiểm thử AC: mỗi ca bắt đầu từ CSDL sạch. */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class KiemThuCoSo {

    protected static final String MK = "BlueMoon@2026";

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper om;
    @Autowired protected PasswordEncoder encoder;
    @Autowired protected NguoiDungRepository nguoiDungRepo;
    @Autowired protected CanHoRepository canHoRepo;
    @Autowired protected DienTichCanHoRepository dienTichRepo;
    @Autowired protected HoDanRepository hoDanRepo;
    @Autowired protected NhatKyHoatDongRepository nhatKyRepo;

    @BeforeEach
    void datLai() {
        hoDanRepo.deleteAll();
        dienTichRepo.deleteAll();
        canHoRepo.deleteAll();
        nhatKyRepo.deleteAll();
        nguoiDungRepo.deleteAll();
        taoNguoiDung("admin", VaiTro.QUAN_TRI, TrangThaiTaiKhoan.HOAT_DONG, Set.of());
        taoNguoiDung("bqt01", VaiTro.THANH_VIEN_BQT, TrangThaiTaiKhoan.HOAT_DONG, Set.of(Quyen.HO_DAN_XEM, Quyen.HO_DAN_SUA));
        taoNguoiDung("xem01", VaiTro.THANH_VIEN_BQT, TrangThaiTaiKhoan.HOAT_DONG, Set.of(Quyen.HO_DAN_XEM));
        taoNguoiDung("cho01", null, TrangThaiTaiKhoan.CHO_DUYET, Set.of());
        taoNguoiDung("khoa01", VaiTro.THANH_VIEN_BQT, TrangThaiTaiKhoan.KHOA, Set.of(Quyen.HO_DAN_XEM));
        NguoiDung tc = taoNguoiDung("tuchoi01", null, TrangThaiTaiKhoan.TU_CHOI, Set.of());
        tc.setLyDoTuChoi("Không thuộc BQT");
        nguoiDungRepo.save(tc);
    }

    protected NguoiDung taoNguoiDung(String ten, VaiTro vt, TrangThaiTaiKhoan tt, Set<Quyen> quyen) {
        NguoiDung n = new NguoiDung();
        n.setTenDangNhap(ten);
        n.setHoTen("Người dùng " + ten);
        n.setMatKhau(encoder.encode(MK));
        n.setVaiTro(vt);
        n.setTrangThai(tt);
        n.getDanhSachQuyen().addAll(quyen);
        return nguoiDungRepo.save(n);
    }

    protected CanHo taoCanHo(String ma, String dienTich) {
        CanHo c = new CanHo();
        c.setMaCanHo(ma);
        c.setToaNha("Tòa A");
        c.setTang(1);
        c = canHoRepo.save(c);
        DienTichCanHo d = new DienTichCanHo();
        d.setCanHo(c);
        d.setDienTich(new BigDecimal(dienTich));
        d.setTuNgay(LocalDate.of(2026, 1, 1));
        dienTichRepo.save(d);
        return c;
    }

    protected Long id(String ten) {
        return nguoiDungRepo.findByTenDangNhap(ten).orElseThrow().getId();
    }

    protected String dangNhap(String ten) throws Exception {
        return dangNhap(ten, MK);
    }

    protected String dangNhap(String ten, String mk) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/dang-nhap").contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(java.util.Map.of("tenDangNhap", ten, "matKhau", mk))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return om.readTree(body).get("token").asText();
    }

    protected ResultActions goi(MockHttpServletRequestBuilder req, String token, Object body) throws Exception {
        if (token != null) req.header("Authorization", "Bearer " + token);
        if (body != null) {
            req.contentType(MediaType.APPLICATION_JSON)
                    .content(body instanceof String s ? s : om.writeValueAsString(body));
        }
        return mvc.perform(req);
    }

    protected JsonNode json(ResultActions r) throws Exception {
        return om.readTree(r.andReturn().getResponse().getContentAsString());
    }

    protected static MockHttpServletRequestBuilder GET(String url) { return get(url); }
    protected static MockHttpServletRequestBuilder POST(String url) { return post(url); }
    protected static MockHttpServletRequestBuilder PUT(String url) { return put(url); }
    protected static MockHttpServletRequestBuilder DELETE(String url) { return delete(url); }
}
