package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin 1 nguyên vật liệu trong công thức định mức BOM")
public class ThemNguyenLieuBomRequest {

    @NotBlank(message = "Mã nguyên vật liệu không được để trống")
    @Size(max = 20, message = "Mã nguyên vật liệu không được vượt quá 20 ký tự")
    @Schema(description = "Mã nguyên vật liệu", example = "NVL01")
    private String maNVL;

    @NotNull(message = "Số lượng cần dùng không được để trống")
    @Positive(message = "Số lượng cần dùng phải lớn hơn 0")
    @Digits(integer = 9, fraction = 3, message = "Số lượng cần dùng tối đa 9 chữ số phần nguyên và 3 chữ số thập phân")
    @Schema(description = "Số lượng nguyên vật liệu cần dùng cho 1 đơn vị thành phẩm", example = "15.000")
    private BigDecimal slCanDung;
}
