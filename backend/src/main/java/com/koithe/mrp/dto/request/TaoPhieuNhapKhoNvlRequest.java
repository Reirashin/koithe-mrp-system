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
@Schema(description = "Dữ liệu lập phiếu nhập kho nguyên vật liệu (UC 1)")
public class TaoPhieuNhapKhoNvlRequest {

    @NotBlank(message = "Mã nhà cung cấp không được để trống")
    @Size(max = 20, message = "Mã nhà cung cấp không được vượt quá 20 ký tự")
    @Schema(description = "Mã nhà cung cấp", example = "NCC01")
    private String maNCC;

    @NotBlank(message = "Mã người lập phiếu không được để trống")
    @Size(max = 20, message = "Mã người lập không được vượt quá 20 ký tự")
    @Schema(description = "Mã người lập phiếu (vai trò QuanLy hoặc Admin)", example = "ND02")
    private String maNguoiLap;

    @NotEmpty(message = "Danh sách nguyên vật liệu nhập kho không được để trống")
    @Valid
    @Schema(description = "Danh sách chi tiết nguyên vật liệu nhập kho")
    private List<ChiTietPhieuNhapNvlRequest> chiTiet;
}
