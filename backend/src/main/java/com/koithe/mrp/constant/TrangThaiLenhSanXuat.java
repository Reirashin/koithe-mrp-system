package com.koithe.mrp.constant;

import java.util.Set;

public final class TrangThaiLenhSanXuat {

    public static final String CHO_TIEP_NHAN = "ChoTiepNhan";
    public static final String DANG_SAN_XUAT = "DangSanXuat";
    public static final String DA_HOAN_THANH = "DaHoanThanh";
    public static final String DA_HUY = "DaHuy";

    public static final Set<String> TAT_CA = Set.of(
            CHO_TIEP_NHAN, DANG_SAN_XUAT, DA_HOAN_THANH, DA_HUY
    );

    private TrangThaiLenhSanXuat() {
    }

    public static boolean laTrangThaiHopLe(String trangThai) {
        return trangThai != null && TAT_CA.contains(trangThai);
    }
}
