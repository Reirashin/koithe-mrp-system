package com.koithe.mrp.dto.response;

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
@Schema(description = "Chi tiết biến động xuất - nhập - tồn của một nguyên vật liệu trong kỳ")
public class ChiTietXuatNhapTonNvlResponse {

    @Schema(description = "Mã nguyên vật liệu", example = "NVL01")
    private String maNVL;

    @Schema(description = "Tên nguyên vật liệu", example = "Trà đen Ceylon")
    private String tenNVL;

    @Schema(description = "Đơn vị tính", example = "g")
    private String dvt;

    @Schema(description = "Số lượng tồn đầu kỳ", example = "0.000")
    private BigDecimal tonDauKy;

    @Schema(description = "Tổng số lượng nhập kho trong kỳ", example = "5000.000")
    private BigDecimal slNhapTrongKy;

    @Schema(description = "Tổng giá trị nhập kho trong kỳ (VNĐ)", example = "1600000.00")
    private BigDecimal giaTriNhapTrongKy;

    @Schema(description = "Tổng số lượng xuất sản xuất đã duyệt trong kỳ", example = "750.000")
    private BigDecimal slXuatTrongKy;

    @Schema(description = "Số lượng tồn cuối kỳ", example = "4250.000")
    private BigDecimal tonCuoiKy;

    @Schema(description = "Đơn giá nhập tham chiếu hiện tại (VNĐ)", example = "320.00")
    private BigDecimal donGiaHienTai;

    @Schema(description = "Giá trị tồn cuối kỳ ước tính theo đơn giá hiện tại (VNĐ)", example = "1360000.00")
    private BigDecimal giaTriTonCuoiKy;
}
