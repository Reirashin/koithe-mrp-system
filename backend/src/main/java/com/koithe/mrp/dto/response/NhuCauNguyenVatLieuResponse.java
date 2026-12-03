package com.koithe.mrp.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Kết quả tính toán nhu cầu nguyên vật liệu theo số lượng thành phẩm cần sản xuất")
public class NhuCauNguyenVatLieuResponse {

    @Schema(description = "Mã thành phẩm", example = "TP01")
    private String maTP;

    @Schema(description = "Tên thành phẩm", example = "Trà sữa Hoàng Kim")
    private String tenTP;

    @Schema(description = "Số lượng thành phẩm dự kiến sản xuất", example = "50")
    private Integer soLuongSanXuat;

    @Schema(description = "Cờ đánh dấu toàn bộ nguyên vật liệu có đủ tồn kho hay không", example = "true")
    private boolean duNguyenVatLieu;

    @Schema(description = "Chi tiết nhu cầu từng nguyên vật liệu")
    private List<ChiTietNhuCauNvlResponse> chiTietNhuCau;
}
