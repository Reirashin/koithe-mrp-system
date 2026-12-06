package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.CtPhieuNhapKhoNvl;
import com.koithe.mrp.entity.NguyenVatLieu;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Chi tiết một dòng nguyên vật liệu trong phiếu nhập kho")
public class ChiTietPhieuNhapNvlResponse {

    @Schema(description = "Mã nguyên vật liệu", example = "NVL01")
    private String maNVL;

    @Schema(description = "Tên nguyên vật liệu", example = "Trà đen Ceylon")
    private String tenNVL;

    @Schema(description = "Đơn vị tính", example = "g")
    private String dvt;

    @Schema(description = "Số lượng nhập", example = "2000.000")
    private BigDecimal slNhap;

    @Schema(description = "Đơn giá nhập (VNĐ)", example = "330.00")
    private BigDecimal donGiaNhap;

    @Schema(description = "Thành tiền dòng nhập (VNĐ)", example = "660000.00")
    private BigDecimal thanhTien;

    public static ChiTietPhieuNhapNvlResponse fromEntity(CtPhieuNhapKhoNvl entity) {
        NguyenVatLieu nvl = entity.getNguyenVatLieu();
        BigDecimal thanhTien = entity.getSlNhap()
                .multiply(entity.getDonGiaNhap())
                .setScale(2, RoundingMode.HALF_UP);
        return ChiTietPhieuNhapNvlResponse.builder()
                .maNVL(nvl.getMaNVL())
                .tenNVL(nvl.getTenNVL())
                .dvt(nvl.getDvt())
                .slNhap(entity.getSlNhap())
                .donGiaNhap(entity.getDonGiaNhap())
                .thanhTien(thanhTien)
                .build();
    }
}
