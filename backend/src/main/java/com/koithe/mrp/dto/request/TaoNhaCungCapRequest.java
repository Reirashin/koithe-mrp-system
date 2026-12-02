package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu tạo mới nhà cung cấp (mã NCC tự động sinh)")
public class TaoNhaCungCapRequest {

    @NotBlank(message = "Tên nhà cung cấp không được để trống")
    @Size(max = 150, message = "Tên nhà cung cấp không được vượt quá 150 ký tự")
    @Schema(description = "Tên nhà cung cấp", example = "Công ty TNHH Nông Sản Đà Lạt")
    private String tenNCC;

    @Size(max = 255, message = "Địa chỉ không được vượt quá 255 ký tự")
    @Schema(description = "Địa chỉ nhà cung cấp", example = "Quận Tân Bình, TP.HCM")
    private String diaChi;

    @Size(max = 15, message = "Số điện thoại không được vượt quá 15 ký tự")
    @Pattern(regexp = "^$|^[0-9+\\-\\s().]{8,15}$", message = "Số điện thoại phải từ 8 đến 15 ký tự và chỉ chứa chữ số hoặc ký tự + - ( )")
    @Schema(description = "Số điện thoại liên hệ", example = "0909123456")
    private String sdt;

    @Email(message = "Email không đúng định dạng")
    @Size(max = 100, message = "Email không được vượt quá 100 ký tự")
    @Schema(description = "Email liên hệ", example = "contact@nongsandalat.vn")
    private String email;
}
