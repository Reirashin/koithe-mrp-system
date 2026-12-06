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
@Schema(description = "Dữ liệu nhân viên xác nhận bắt đầu hoặc hoàn thành lệnh sản xuất")
public class XacNhanNhanVienLenhRequest {

    @NotBlank(message = "Mã nhân viên thực hiện không được để trống")
    @Size(max = 20, message = "Mã nhân viên thực hiện không được vượt quá 20 ký tự")
    @Schema(description = "Mã nhân viên pha chế được giao phụ trách lệnh", example = "ND03")
    private String maNguoiThucHien;
}
