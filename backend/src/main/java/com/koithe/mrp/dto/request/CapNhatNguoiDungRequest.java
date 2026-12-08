package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "Dữ liệu cập nhật thông tin và phân quyền tài khoản (không cho phép sửa maND và tenDangNhap)")
public class CapNhatNguoiDungRequest {

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 100, message = "Họ và tên không được vượt quá 100 ký tự")
    @Schema(description = "Họ và tên nhân sự", example = "Nguyễn Mỹ Linh")
    private String hoTen;

    @NotBlank(message = "Vai trò không được để trống")
    @Schema(description = "Vai trò hệ thống (Admin, QuanLy, NhanVien)", example = "QuanLy")
    private String vaiTro;

    @Size(max = 15, message = "Số điện thoại không được vượt quá 15 ký tự")
    @Pattern(regexp = "^$|^[0-9+\\-\\s().]{8,15}$", message = "Số điện thoại phải từ 8 đến 15 ký tự và chỉ chứa chữ số hoặc ký tự + - ( )")
    @Schema(description = "Số điện thoại liên hệ", example = "0901000099")
    private String sdt;
}
