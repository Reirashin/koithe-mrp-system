package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.NhaCungCap;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin nhà cung cấp trả về cho client")
public class NhaCungCapResponse {

    @Schema(description = "Mã nhà cung cấp", example = "NCC01")
    private String maNCC;

    @Schema(description = "Tên nhà cung cấp", example = "Công ty TNHH Nguyên Liệu Trà Đài Loan")
    private String tenNCC;

    @Schema(description = "Địa chỉ", example = "Quận 7, TP.HCM")
    private String diaChi;

    @Schema(description = "Số điện thoại", example = "02838112233")
    private String sdt;

    @Schema(description = "Email liên hệ", example = "sales@tradailoan.vn")
    private String email;

    public static NhaCungCapResponse fromEntity(NhaCungCap entity) {
        return NhaCungCapResponse.builder()
                .maNCC(entity.getMaNCC())
                .tenNCC(entity.getTenNCC())
                .diaChi(entity.getDiaChi())
                .sdt(entity.getSdt())
                .email(entity.getEmail())
                .build();
    }
}
