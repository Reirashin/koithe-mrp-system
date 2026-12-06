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
@Schema(description = "Dữ liệu quản lý hủy lệnh sản xuất khi chưa thực hiện")
public class HuyLenhSanXuatRequest {

    @NotBlank(message = "Mã người hủy lệnh không được để trống")
    @Size(max = 20, message = "Mã người hủy lệnh không được vượt quá 20 ký tự")
    @Schema(description = "Mã quản lý hoặc admin thực hiện hủy lệnh", example = "ND02")
    private String maNguoiHuy;
}
