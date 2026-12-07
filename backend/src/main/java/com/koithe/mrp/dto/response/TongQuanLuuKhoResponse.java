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
@Schema(description = "Tổng quan tình hình lưu kho hiện tại của nguyên vật liệu và thành phẩm")
public class TongQuanLuuKhoResponse {

    @Schema(description = "Tổng số mặt hàng nguyên vật liệu đang quản lý", example = "6")
    private Integer tongSoMatHangNVL;

    @Schema(description = "Tổng giá trị tồn kho nguyên vật liệu hiện tại ước tính (VNĐ)", example = "7560000.00")
    private BigDecimal tongGiaTriTonKhoNVL;

    @Schema(description = "Số mặt hàng nguyên vật liệu đang hết hàng (slTon = 0)", example = "0")
    private Integer soMatHangNvlHetHang;

    @Schema(description = "Tổng số món thành phẩm đang quản lý", example = "3")
    private Integer tongSoMatHangTP;

    @Schema(description = "Tổng số đơn vị thành phẩm đang tồn kho hiện tại", example = "45")
    private Integer tongSoLyThanhPhamTon;

    @Schema(description = "Tổng giá trị thành phẩm đang lưu kho theo giá bán (VNĐ)", example = "1880000.00")
    private BigDecimal tongGiaTriTonKhoTP;

    @Schema(description = "Số món thành phẩm đang hết hàng (slTon = 0)", example = "0")
    private Integer soMatHangTpHetHang;
}
