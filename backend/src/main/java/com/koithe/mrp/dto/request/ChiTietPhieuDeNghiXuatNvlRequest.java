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
@Schema(description = "Chi tiết một nguyên vật liệu cần đề nghị xuất kho")
public class ChiTietPhieuDeNghiXuatNvlRequest {

    @NotBlank(message = "Mã nguyên vật liệu không được để trống")
    @Size(max = 20, message = "Mã nguyên vật liệu không được vượt quá 20 ký tự")
    @Schema(description = "Mã nguyên vật liệu", example = "NVL01")
    private String maNVL;

    @NotNull(message = "Số lượng đề nghị xuất không được để trống")
    @Positive(message = "Số lượng đề nghị xuất phải lớn hơn 0")
    @Digits(integer = 9, fraction = 3, message = "Số lượng đề nghị xuất tối đa 9 chữ số phần nguyên và 3 chữ số thập phân")
    @Schema(description = "Số lượng đề nghị xuất từ kho lưu trữ", example = "750.000")
    private BigDecimal slXuat;
}
