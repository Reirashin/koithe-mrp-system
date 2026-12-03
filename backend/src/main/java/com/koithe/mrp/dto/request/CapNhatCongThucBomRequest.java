package com.koithe.mrp.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dữ liệu thiết lập hoặc cập nhật trọn bộ công thức định mức BOM cho 1 thành phẩm")
public class CapNhatCongThucBomRequest {

    @NotEmpty(message = "Danh sách nguyên liệu trong công thức BOM không được để trống")
    @Valid
    @Schema(description = "Danh sách nguyên vật liệu cấu thành 1 đơn vị thành phẩm")
    private List<ThemNguyenLieuBomRequest> danhSachNguyenLieu;
}
