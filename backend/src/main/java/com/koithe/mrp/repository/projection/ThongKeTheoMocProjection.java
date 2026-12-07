package com.koithe.mrp.repository.projection;

import java.math.BigDecimal;

public interface ThongKeTheoMocProjection {
    Integer getMocSo();
    Long getSoChungTu();
    BigDecimal getTongSoLuong();
    BigDecimal getTongGiaTri();
}
