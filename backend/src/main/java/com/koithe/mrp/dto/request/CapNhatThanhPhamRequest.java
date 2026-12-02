package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
@Schema(description = "Dữ liệu cập nhật thành phẩm (không cho phép sửa maTP và slTon)")
public class CapNhatThanhPhamRequest {

    @NotBlank(message = "Tên thành phẩm không được để trống")
    @Size(max = 100, message = "Tên thành phẩm không được vượt quá 100 ký tự")
    @Schema(description = "Tên thành phẩm", example = "Trà ô long Macchiato đặc biệt")
    private String tenTP;

    @NotBlank(message = "Đơn vị tính không được để trống")
    @Size(max = 20, message = "Đơn vị tính không được vượt quá 20 ký tự")
    @Pattern(regexp = "^[\\p{L}\\p{N}\\s/.-]+$", message = "Đơn vị tính chỉ được chứa chữ cái, chữ số và ký tự / . -")
    @Schema(description = "Đơn vị tính (tự chuẩn hóa về chữ thường khi lưu)", example = "ly")
    private String dvt;

    @NotNull(message = "Giá bán không được để trống")
    @DecimalMin(value = "0.0", inclusive = true, message = "Giá bán phải lớn hơn hoặc bằng 0")
    @Digits(integer = 13, fraction = 2, message = "Giá bán tối đa 13 chữ số phần nguyên và 2 chữ số thập phân")
    @Schema(description = "Giá bán định mức (VNĐ)", example = "50000.00")
    private BigDecimal giaBan;
}
