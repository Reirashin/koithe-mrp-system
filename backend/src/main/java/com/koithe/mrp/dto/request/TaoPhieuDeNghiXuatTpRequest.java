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
@Schema(description = "Dữ liệu lập phiếu đề nghị xuất kho thành phẩm (UC 6)")
public class TaoPhieuDeNghiXuatTpRequest {

    @NotBlank(message = "Mã người lập phiếu không được để trống")
    @Size(max = 20, message = "Mã người lập phiếu không được vượt quá 20 ký tự")
    @Schema(description = "Mã nhân viên lập đề nghị xuất bán/bàn giao (vai trò NhanVien)", example = "ND03")
    private String maNguoiLap;

    @NotEmpty(message = "Danh sách thành phẩm đề nghị xuất không được để trống")
    @Valid
    @Schema(description = "Danh sách chi tiết thành phẩm đề nghị xuất")
    private List<ChiTietPhieuDeNghiXuatTpRequest> chiTiet;
}
