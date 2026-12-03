package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.ThanhPham;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Công thức định mức BOM đầy đủ của một thành phẩm")
public class CongThucBomResponse {

    @Schema(description = "Mã thành phẩm", example = "TP01")
    private String maTP;

    @Schema(description = "Tên thành phẩm", example = "Trà sữa Hoàng Kim")
    private String tenTP;

    @Schema(description = "Đơn vị tính của thành phẩm", example = "ly")
    private String dvt;

    @Schema(description = "Danh sách nguyên vật liệu cấu thành 1 đơn vị thành phẩm")
    private List<ChiTietCongThucBomResponse> danhSachNguyenLieu;

    public static CongThucBomResponse of(ThanhPham thanhPham, List<ChiTietCongThucBomResponse> danhSachNguyenLieu) {
        return CongThucBomResponse.builder()
                .maTP(thanhPham.getMaTP())
                .tenTP(thanhPham.getTenTP())
                .dvt(thanhPham.getDvt())
                .danhSachNguyenLieu(danhSachNguyenLieu)
                .build();
    }
}
