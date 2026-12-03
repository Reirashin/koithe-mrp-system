package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.CongThucBom;
import com.koithe.mrp.entity.NguyenVatLieu;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Chi tiết một nguyên vật liệu trong công thức định mức BOM")
public class ChiTietCongThucBomResponse {

    @Schema(description = "Mã nguyên vật liệu", example = "NVL01")
    private String maNVL;

    @Schema(description = "Tên nguyên vật liệu", example = "Trà đen Ceylon")
    private String tenNVL;

    @Schema(description = "Đơn vị tính", example = "g")
    private String dvt;

    @Schema(description = "Định mức tiêu hao cho 1 đơn vị thành phẩm", example = "15.000")
    private BigDecimal slCanDung;

    @Schema(description = "Số lượng tồn kho hiện tại của nguyên vật liệu", example = "5000.000")
    private BigDecimal slTon;

    public static ChiTietCongThucBomResponse fromEntity(CongThucBom entity) {
        NguyenVatLieu nvl = entity.getNguyenVatLieu();
        return ChiTietCongThucBomResponse.builder()
                .maNVL(nvl.getMaNVL())
                .tenNVL(nvl.getTenNVL())
                .dvt(nvl.getDvt())
                .slCanDung(entity.getSlCanDung())
                .slTon(nvl.getSlTon())
                .build();
    }
}
