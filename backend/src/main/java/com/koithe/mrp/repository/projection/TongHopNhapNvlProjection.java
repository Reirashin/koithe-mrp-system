package com.koithe.mrp.repository.projection;

import java.math.BigDecimal;

public interface TongHopNhapNvlProjection {
    String getMaNVL();
    BigDecimal getSlNhapTrongKy();
    BigDecimal getGiaTriNhapTrongKy();
    BigDecimal getSlNhapSauKy();
}
