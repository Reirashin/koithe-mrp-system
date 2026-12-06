package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu tạo mới lệnh sản xuất (UC 2)")
public class TaoLenhSanXuatRequest {

    @NotBlank(message = "Mã người lập lệnh không được để trống")
    @Size(max = 20, message = "Mã người lập không được vượt quá 20 ký tự")
    @Schema(description = "Mã quản lý lập lệnh (vai trò QuanLy hoặc Admin)", example = "ND02")
    private String maNguoiLap;

    @NotBlank(message = "Mã nhân viên phụ trách không được để trống")
    @Size(max = 20, message = "Mã nhân viên phụ trách không được vượt quá 20 ký tự")
    @Schema(description = "Mã nhân viên pha chế phụ trách thực hiện lệnh (vai trò NhanVien)", example = "ND03")
    private String maNguoiPhuTrach;

    @NotEmpty(message = "Danh sách thành phẩm cần sản xuất không được để trống")
    @Valid
    @Schema(description = "Danh sách chi tiết thành phẩm cần sản xuất")
    private List<ChiTietLenhSanXuatRequest> chiTiet;
}
