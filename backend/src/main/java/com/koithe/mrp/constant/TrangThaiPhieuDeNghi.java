package com.koithe.mrp.constant;

import java.util.Set;

public final class TrangThaiPhieuDeNghi {

    public static final String CHO_DUYET = "ChoDuyet";
    public static final String DA_DUYET = "DaDuyet";
    public static final String TU_CHOI = "TuChoi";

    public static final Set<String> TAT_CA = Set.of(CHO_DUYET, DA_DUYET, TU_CHOI);

    private TrangThaiPhieuDeNghi() {
    }

    public static boolean laTrangThaiHopLe(String trangThai) {
        return trangThai != null && TAT_CA.contains(trangThai);
    }
}
