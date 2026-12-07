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
@Schema(description = "Chi tiết sản lượng sản xuất - xuất - tồn của một thành phẩm trong kỳ")
public class ChiTietSanXuatXuatTonTpResponse {

    @Schema(description = "Mã thành phẩm", example = "TP01")
    private String maTP;

    @Schema(description = "Tên thành phẩm", example = "Trà sữa Hoàng Kim")
    private String tenTP;

    @Schema(description = "Đơn vị tính", example = "ly")
    private String dvt;

    @Schema(description = "Số lượng tồn đầu kỳ", example = "10")
    private Integer tonDauKy;

    @Schema(description = "Tổng sản lượng hoàn thành sản xuất trong kỳ (theo NgayHT)", example = "50")
    private Integer slSanXuatTrongKy;

    @Schema(description = "Tổng số lượng xuất bán/tiệc đã duyệt trong kỳ (theo NgayDuyet)", example = "50")
    private Integer slXuatTrongKy;

    @Schema(description = "Số lượng tồn cuối kỳ", example = "10")
    private Integer tonCuoiKy;

    @Schema(description = "Giá bán định mức (VNĐ)", example = "45000.00")
    private BigDecimal giaBan;

    @Schema(description = "Doanh thu ước tính từ lượng xuất trong kỳ (VNĐ)", example = "2250000.00")
    private BigDecimal doanhThuUocTinhTrongKy;

    @Schema(description = "Giá trị tồn cuối kỳ ước tính theo giá bán (VNĐ)", example = "450000.00")
    private BigDecimal giaTriTonCuoiKy;
}
