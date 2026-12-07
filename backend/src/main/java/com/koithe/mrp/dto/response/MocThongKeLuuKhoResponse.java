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
@Schema(description = "Số liệu biến động nhập - xuất - sản xuất tại một mốc thời gian (Tháng / Quý / Năm)")
public class MocThongKeLuuKhoResponse {

    @Schema(description = "Nhãn mốc thời gian", example = "Tháng 11/2026")
    private String mocThoiGian;

    @Schema(description = "Số lượng phiếu nhập kho NVL đã lập trong mốc", example = "1")
    private Long soPhieuNhapNVL;

    @Schema(description = "Tổng số lượng NVL đã nhập trong mốc", example = "15000.000")
    private BigDecimal tongSLNhapNVL;

    @Schema(description = "Tổng giá trị tiền nhập kho NVL trong mốc (VNĐ)", example = "3400000.00")
    private BigDecimal tongGiaTriNhapNVL;

    @Schema(description = "Số lượng phiếu xuất kho NVL đã duyệt trong mốc", example = "1")
    private Long soPhieuXuatNVL;

    @Schema(description = "Tổng số lượng NVL đã xuất sản xuất trong mốc", example = "5050.000")
    private BigDecimal tongSLXuatNVL;

    @Schema(description = "Số lệnh sản xuất đã hoàn thành trong mốc", example = "1")
    private Long soLenhHoanThanh;

    @Schema(description = "Tổng số đơn vị thành phẩm đã sản xuất hoàn thành trong mốc", example = "50")
    private Integer tongLySanXuatTP;

    @Schema(description = "Số lượng phiếu xuất thành phẩm đã duyệt trong mốc", example = "1")
    private Long soPhieuXuatTP;

    @Schema(description = "Tổng số đơn vị thành phẩm đã duyệt xuất bán trong mốc", example = "50")
    private Integer tongLyXuatTP;
}
