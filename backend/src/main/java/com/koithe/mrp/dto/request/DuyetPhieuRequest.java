package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu quản lý phê duyệt phiếu đề nghị xuất kho")
public class DuyetPhieuRequest {

    @Size(max = 20, message = "Mã người duyệt không được vượt quá 20 ký tự")
    @Schema(description = "Mã quản lý phê duyệt phiếu (tự động lấy từ JWT khi bật bảo mật)", example = "ND02")
    private String maNguoiDuyet;
}
