package com.bluemoon.service;

import java.math.BigDecimal;

/** Đọc số tiền VNĐ thành chữ tiếng Việt cho phiếu thu (MH-07). Ví dụ 960000 → "Chín trăm sáu mươi nghìn đồng". */
public final class DocSoTien {
    private static final String[] SO = {"không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"};
    private static final String[] DON_VI = {"", " nghìn", " triệu", " tỷ"};

    private DocSoTien() {
    }

    public static String doc(BigDecimal soTien) {
        long n = soTien.setScale(0, java.math.RoundingMode.HALF_UP).longValueExact();
        if (n == 0) return "Không đồng";
        if (n < 0) throw new IllegalArgumentException("Số tiền âm");
        StringBuilder kq = new StringBuilder();
        // tách thành nhóm 3 chữ số từ phải sang trái; quá 999 tỷ thì nhóm "tỷ" đọc đệ quy
        long ty = n / 1_000_000_000L;
        long conLai = n % 1_000_000_000L;
        if (ty > 0) {
            kq.append(docNhieuNhom(ty, false)).append(" tỷ");
        }
        if (conLai > 0) {
            if (kq.length() > 0) kq.append(' ');
            kq.append(docNhieuNhom(conLai, ty > 0));
        }
        String s = kq.toString().trim().replaceAll("\\s+", " ");
        return Character.toUpperCase(s.charAt(0)) + s.substring(1) + " đồng";
    }

    /** Đọc số < 1 tỷ (hoặc phần "tỷ" bất kỳ) theo nhóm nghìn, triệu. */
    private static String docNhieuNhom(long n, boolean coPhiaTruoc) {
        int[] nhom = new int[4];
        int i = 0;
        while (n > 0) {
            nhom[i++] = (int) (n % 1000);
            n /= 1000;
        }
        StringBuilder kq = new StringBuilder();
        boolean daCo = coPhiaTruoc;
        for (int k = i - 1; k >= 0; k--) {
            if (nhom[k] == 0) continue;
            if (kq.length() > 0) kq.append(' ');
            kq.append(docBaSo(nhom[k], daCo)).append(DON_VI[k]);
            daCo = true;
        }
        return kq.toString();
    }

    /** Đọc 1..999; daCo = đã có nhóm đứng trước nên phải đọc đủ "không trăm", "linh". */
    private static String docBaSo(int n, boolean daCo) {
        int tram = n / 100, chuc = (n / 10) % 10, dv = n % 10;
        StringBuilder s = new StringBuilder();
        if (tram > 0 || daCo) {
            s.append(SO[tram]).append(" trăm");
        }
        if (chuc == 0) {
            if (dv > 0) {
                if (s.length() > 0) s.append(" linh");
                s.append(' ').append(SO[dv]);
            }
        } else if (chuc == 1) {
            s.append(" mười");
            if (dv == 5) s.append(" lăm");
            else if (dv > 0) s.append(' ').append(SO[dv]);
        } else {
            s.append(' ').append(SO[chuc]).append(" mươi");
            if (dv == 1) s.append(" mốt");
            else if (dv == 4) s.append(" tư");
            else if (dv == 5) s.append(" lăm");
            else if (dv > 0) s.append(' ').append(SO[dv]);
        }
        return s.toString().trim();
    }
}
