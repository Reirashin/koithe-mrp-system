package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu quản lý từ chối phiếu đề nghị xuất kho")
public class TuChoiPhieuRequest {

    @NotBlank(message = "Mã người duyệt không được để trống")
    @Size(max = 20, message = "Mã người duyệt không được vượt quá 20 ký tự")
    @Schema(description = "Mã quản lý từ chối phiếu (vai trò QuanLy hoặc Admin)", example = "ND02")
    private String maNguoiDuyet;

    @NotBlank(message = "Lý do từ chối không được để trống")
    @Size(max = 255, message = "Lý do từ chối không được vượt quá 255 ký tự")
    @Schema(description = "Lý do từ chối phiếu đề nghị xuất kho", example = "Số lượng đề nghị vượt quá định mức BOM cho 50 ly")
    private String lyDoTuChoi;
}
