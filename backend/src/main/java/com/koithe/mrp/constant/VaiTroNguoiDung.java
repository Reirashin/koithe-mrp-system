package com.koithe.mrp.constant;

import java.util.Set;

public final class VaiTroNguoiDung {

    public static final String ADMIN = "Admin";
    public static final String QUAN_LY = "QuanLy";
    public static final String NHAN_VIEN = "NhanVien";

    public static final Set<String> TAT_CA = Set.of(ADMIN, QUAN_LY, NHAN_VIEN);

    private VaiTroNguoiDung() {
    }

    public static boolean laVaiTroHopLe(String vaiTro) {
        return vaiTro != null && TAT_CA.contains(vaiTro);
    }

    public static boolean laQuanLyHoacAdmin(String vaiTro) {
        return QUAN_LY.equals(vaiTro) || ADMIN.equals(vaiTro);
    }
}
