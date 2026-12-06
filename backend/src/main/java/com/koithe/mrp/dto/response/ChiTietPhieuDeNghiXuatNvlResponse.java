package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvl;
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
@Schema(description = "Chi tiết một nguyên vật liệu trong phiếu đề nghị xuất kho NVL")
public class ChiTietPhieuDeNghiXuatNvlResponse {

    @Schema(description = "Mã nguyên vật liệu", example = "NVL01")
    private String maNVL;

    @Schema(description = "Tên nguyên vật liệu", example = "Trà đen Ceylon")
    private String tenNVL;

    @Schema(description = "Đơn vị tính", example = "g")
    private String dvt;

    @Schema(description = "Số lượng đề nghị xuất", example = "750.000")
    private BigDecimal slXuat;

    @Schema(description = "Số lượng tồn kho lưu trữ hiện tại", example = "5000.000")
    private BigDecimal slTonHienTai;

    @Schema(description = "Cờ kiểm tra kho lưu trữ hiện có đủ xuất dòng này hay không", example = "true")
    private boolean duTonKho;

    public static ChiTietPhieuDeNghiXuatNvlResponse fromEntity(CtPhieuDeNghiXuatNvl entity) {
        NguyenVatLieu nvl = entity.getNguyenVatLieu();
        BigDecimal slTon = nvl.getSlTon();
        boolean duTon = slTon.compareTo(entity.getSlXuat()) >= 0;
        return ChiTietPhieuDeNghiXuatNvlResponse.builder()
                .maNVL(nvl.getMaNVL())
                .tenNVL(nvl.getTenNVL())
                .dvt(nvl.getDvt())
                .slXuat(entity.getSlXuat())
                .slTonHienTai(slTon)
                .duTonKho(duTon)
                .build();
    }
}
