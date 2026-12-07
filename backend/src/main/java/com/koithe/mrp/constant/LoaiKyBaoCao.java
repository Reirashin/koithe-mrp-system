package com.koithe.mrp.constant;

import com.koithe.mrp.exception.BusinessRuleException;
import org.springframework.http.HttpStatus;

import java.util.Set;

public final class LoaiKyBaoCao {

    public static final String THANG = "THANG";
    public static final String QUY = "QUY";
    public static final String NAM = "NAM";

    public static final Set<String> TAT_CA = Set.of(THANG, QUY, NAM);

    private LoaiKyBaoCao() {
    }

    public static String chuanHoa(String loaiKy) {
        if (loaiKy == null || loaiKy.isBlank()) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Loại kỳ báo cáo không được để trống. Các giá trị hợp lệ gồm: THANG, QUY, NAM.");
        }
        String giaTri = loaiKy.trim().toUpperCase();
        if (!TAT_CA.contains(giaTri)) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Loại kỳ báo cáo không hợp lệ: '" + loaiKy
                            + "'. Các giá trị hợp lệ gồm: THANG, QUY, NAM.");
        }
        return giaTri;
    }
}
