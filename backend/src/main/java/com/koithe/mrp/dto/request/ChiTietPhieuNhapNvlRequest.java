package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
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
@Schema(description = "Chi tiết một nguyên vật liệu trong phiếu nhập kho")
public class ChiTietPhieuNhapNvlRequest {

    @NotBlank(message = "Mã nguyên vật liệu không được để trống")
    @Size(max = 20, message = "Mã nguyên vật liệu không được vượt quá 20 ký tự")
    @Schema(description = "Mã nguyên vật liệu", example = "NVL01")
    private String maNVL;

    @NotNull(message = "Số lượng nhập không được để trống")
    @Positive(message = "Số lượng nhập phải lớn hơn 0")
    @Digits(integer = 9, fraction = 3, message = "Số lượng nhập tối đa 9 chữ số phần nguyên và 3 chữ số thập phân")
    @Schema(description = "Số lượng thực nhập vào kho", example = "2000.000")
    private BigDecimal slNhap;

    @NotNull(message = "Đơn giá nhập không được để trống")
    @DecimalMin(value = "0.0", inclusive = true, message = "Đơn giá nhập phải lớn hơn hoặc bằng 0")
    @Digits(integer = 13, fraction = 2, message = "Đơn giá nhập tối đa 13 chữ số phần nguyên và 2 chữ số thập phân")
    @Schema(description = "Đơn giá nhập tại thời điểm lập phiếu (VNĐ)", example = "330.00")
    private BigDecimal donGiaNhap;
}
