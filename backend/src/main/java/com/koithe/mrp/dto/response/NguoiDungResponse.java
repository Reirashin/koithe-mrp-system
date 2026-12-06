package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.NguoiDung;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin nhân sự trả về cho client (ẩn tuyệt đối mật khẩu)")
public class NguoiDungResponse {

    @Schema(description = "Mã người dùng", example = "ND03")
    private String maND;

    @Schema(description = "Tên đăng nhập", example = "phat.nv")
    private String tenDangNhap;

    @Schema(description = "Họ và tên", example = "Vũ Tấn Phát")
    private String hoTen;

    @Schema(description = "Vai trò hệ thống", example = "NhanVien")
    private String vaiTro;

    @Schema(description = "Số điện thoại liên hệ", example = "0901000003")
    private String sdt;

    public static NguoiDungResponse fromEntity(NguoiDung entity) {
        return NguoiDungResponse.builder()
                .maND(entity.getMaND())
                .tenDangNhap(entity.getTenDangNhap())
                .hoTen(entity.getHoTen())
                .vaiTro(entity.getVaiTro())
                .sdt(entity.getSdt())
                .build();
    }
}
