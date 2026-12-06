package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.CtLenhSanXuat;
import com.koithe.mrp.entity.ThanhPham;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Chi tiết một món thành phẩm cần sản xuất trong lệnh")
public class ChiTietLenhSanXuatResponse {

    @Schema(description = "Mã thành phẩm", example = "TP01")
    private String maTP;

    @Schema(description = "Tên thành phẩm", example = "Trà sữa Hoàng Kim")
    private String tenTP;

    @Schema(description = "Đơn vị tính", example = "ly")
    private String dvt;

    @Schema(description = "Số lượng cần sản xuất", example = "50")
    private Integer slCanSX;

    @Schema(description = "Số lượng tồn kho thành phẩm hiện tại", example = "10")
    private Integer slTonHienTai;

    public static ChiTietLenhSanXuatResponse fromEntity(CtLenhSanXuat entity) {
        ThanhPham tp = entity.getThanhPham();
        return ChiTietLenhSanXuatResponse.builder()
                .maTP(tp.getMaTP())
                .tenTP(tp.getTenTP())
                .dvt(tp.getDvt())
                .slCanSX(entity.getSlCanSX())
                .slTonHienTai(tp.getSlTon())
                .build();
    }
}
