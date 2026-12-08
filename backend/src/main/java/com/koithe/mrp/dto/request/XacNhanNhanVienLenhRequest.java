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
@Schema(description = "Dữ liệu nhân viên xác nhận bắt đầu hoặc hoàn thành lệnh sản xuất")
public class XacNhanNhanVienLenhRequest {

    @Size(max = 20, message = "Mã nhân viên thực hiện không được vượt quá 20 ký tự")
    @Schema(description = "Mã nhân viên pha chế được giao phụ trách (tự động lấy từ JWT khi bật bảo mật)", example = "ND03")
    private String maNguoiThucHien;
}
