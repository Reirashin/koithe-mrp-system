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
@Schema(description = "Bảng tổng hợp nhu cầu nguyên vật liệu cho toàn bộ một lệnh sản xuất (UC 3)")
public class NhuCauNvlLenhSanXuatResponse {

    @Schema(description = "Mã lệnh sản xuất", example = "LSX01")
    private String maLSX;

    @Schema(description = "Trạng thái hiện tại của lệnh sản xuất", example = "ChoTiepNhan")
    private String trangThai;

    @Schema(description = "Cờ đánh dấu kho lưu trữ có đủ toàn bộ NVL để đáp ứng lệnh hay không", example = "true")
    private boolean duNguyenVatLieu;

    @Schema(description = "Danh sách nhu cầu từng nguyên vật liệu đã cộng gộp")
    private List<ChiTietNhuCauNvlLenhResponse> chiTietNhuCau;
}
