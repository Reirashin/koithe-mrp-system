package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Chi tiết một thành phẩm trong phiếu đề nghị xuất kho thành phẩm")
public class ChiTietPhieuDeNghiXuatTpRequest {

    @NotBlank(message = "Mã thành phẩm không được để trống")
    @Size(max = 20, message = "Mã thành phẩm không được vượt quá 20 ký tự")
    @Schema(description = "Mã thành phẩm", example = "TP01")
    private String maTP;

    @NotNull(message = "Số lượng đề nghị xuất không được để trống")
    @Positive(message = "Số lượng đề nghị xuất phải lớn hơn 0")
    @Schema(description = "Số lượng thành phẩm cần xuất bán/bàn giao", example = "50")
    private Integer slXuat;
}
