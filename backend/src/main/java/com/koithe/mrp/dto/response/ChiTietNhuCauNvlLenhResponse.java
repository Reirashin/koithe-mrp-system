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
@Schema(description = "Tổng hợp nhu cầu và tồn kho cho một nguyên vật liệu trong lệnh sản xuất")
public class ChiTietNhuCauNvlLenhResponse {

    @Schema(description = "Mã nguyên vật liệu", example = "NVL01")
    private String maNVL;

    @Schema(description = "Tên nguyên vật liệu", example = "Trà đen Ceylon")
    private String tenNVL;

    @Schema(description = "Đơn vị tính", example = "g")
    private String dvt;

    @Schema(description = "Tổng số lượng cần dùng (đã cộng gộp theo BOM của toàn bộ lệnh)", example = "750.000")
    private BigDecimal tongSLCanDung;

    @Schema(description = "Số lượng tồn kho lưu trữ hiện tại", example = "5000.000")
    private BigDecimal slTonHienTai;

    @Schema(description = "Số lượng còn thiếu (0 nếu đủ tồn kho)", example = "0.000")
    private BigDecimal slThieu;

    @Schema(description = "Cờ đánh dấu đủ tồn kho hay không", example = "true")
    private boolean duTonKho;
}
