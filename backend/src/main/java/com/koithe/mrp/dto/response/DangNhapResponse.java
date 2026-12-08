package com.koithe.mrp.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Kết quả đăng nhập trả về JWT Access Token và thông tin tài khoản")
public class DangNhapResponse {

    @Schema(description = "JWT Access Token dùng cho header Authorization: Bearer <token>")
    private String accessToken;

    @Schema(description = "Loại token", example = "Bearer")
    private String tokenType;

    @Schema(description = "Thời gian hết hạn của token (mili-giây)", example = "86400000")
    private long expiresIn;

    @Schema(description = "Thông tin tài khoản đã đăng nhập")
    private NguoiDungResponse nguoiDung;
}
