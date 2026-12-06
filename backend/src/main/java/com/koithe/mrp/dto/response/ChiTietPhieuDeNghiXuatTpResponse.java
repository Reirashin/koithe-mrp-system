package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.CtPhieuDeNghiXuatTp;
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
@Schema(description = "Chi tiết một thành phẩm trong phiếu đề nghị xuất kho thành phẩm")
public class ChiTietPhieuDeNghiXuatTpResponse {

    @Schema(description = "Mã thành phẩm", example = "TP01")
    private String maTP;

    @Schema(description = "Tên thành phẩm", example = "Trà sữa Hoàng Kim")
    private String tenTP;

    @Schema(description = "Đơn vị tính", example = "ly")
    private String dvt;

    @Schema(description = "Số lượng đề nghị xuất", example = "50")
    private Integer slXuat;

    @Schema(description = "Số lượng tồn kho thành phẩm hiện tại", example = "60")
    private Integer slTonHienTai;

    @Schema(description = "Cờ kiểm tra tồn kho hiện tại có đủ xuất dòng này hay không", example = "true")
    private boolean duTonKho;

    public static ChiTietPhieuDeNghiXuatTpResponse fromEntity(CtPhieuDeNghiXuatTp entity) {
        ThanhPham tp = entity.getThanhPham();
        Integer slTon = tp.getSlTon();
        boolean duTon = slTon >= entity.getSlXuat();
        return ChiTietPhieuDeNghiXuatTpResponse.builder()
                .maTP(tp.getMaTP())
                .tenTP(tp.getTenTP())
                .dvt(tp.getDvt())
                .slXuat(entity.getSlXuat())
                .slTonHienTai(slTon)
                .duTonKho(duTon)
                .build();
    }
}
