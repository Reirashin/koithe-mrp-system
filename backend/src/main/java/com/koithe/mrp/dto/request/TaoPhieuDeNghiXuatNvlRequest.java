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
@Schema(description = "Dữ liệu lập phiếu đề nghị xuất kho nguyên vật liệu (UC 3)")
public class TaoPhieuDeNghiXuatNvlRequest {

    @NotBlank(message = "Mã lệnh sản xuất không được để trống")
    @Size(max = 20, message = "Mã lệnh sản xuất không được vượt quá 20 ký tự")
    @Schema(description = "Mã lệnh sản xuất liên quan", example = "LSX01")
    private String maLSX;

    @NotBlank(message = "Mã người lập phiếu không được để trống")
    @Size(max = 20, message = "Mã người lập phiếu không được vượt quá 20 ký tự")
    @Schema(description = "Mã nhân viên phụ trách lập đề nghị", example = "ND03")
    private String maNguoiLap;

    @NotEmpty(message = "Danh sách nguyên vật liệu đề nghị xuất không được để trống")
    @Valid
    @Schema(description = "Danh sách chi tiết nguyên vật liệu cần xuất")
    private List<ChiTietPhieuDeNghiXuatNvlRequest> chiTiet;
}
