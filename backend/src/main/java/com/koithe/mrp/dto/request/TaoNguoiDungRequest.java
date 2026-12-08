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
@Schema(description = "Dữ liệu tạo mới tài khoản người dùng (chỉ Admin thực hiện, mã ND tự động sinh)")
public class TaoNguoiDungRequest {

    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 3, max = 50, message = "Tên đăng nhập phải từ 3 đến 50 ký tự")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Tên đăng nhập chỉ được chứa chữ cái, chữ số và ký tự . _ -")
    @Schema(description = "Tên đăng nhập duy nhất", example = "linh.nv")
    private String tenDangNhap;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 6, max = 100, message = "Mật khẩu phải từ 6 đến 100 ký tự")
    @Schema(description = "Mật khẩu khởi tạo (tự động băm bằng BCrypt)", example = "123456")
    private String matKhau;

    @NotBlank(message = "Họ và tên không được để trống")
    @Size(max = 100, message = "Họ và tên không được vượt quá 100 ký tự")
    @Schema(description = "Họ và tên nhân sự", example = "Nguyễn Mỹ Linh")
    private String hoTen;

    @NotBlank(message = "Vai trò không được để trống")
    @Schema(description = "Vai trò hệ thống (Admin, QuanLy, NhanVien)", example = "NhanVien")
    private String vaiTro;

    @Size(max = 15, message = "Số điện thoại không được vượt quá 15 ký tự")
    @Pattern(regexp = "^$|^[0-9+\\-\\s().]{8,15}$", message = "Số điện thoại phải từ 8 đến 15 ký tự và chỉ chứa chữ số hoặc ký tự + - ( )")
    @Schema(description = "Số điện thoại liên hệ", example = "0901000004")
    private String sdt;
}
