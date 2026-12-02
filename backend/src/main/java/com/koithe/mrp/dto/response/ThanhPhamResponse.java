package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.ThanhPham;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin thành phẩm trả về cho client")
public class ThanhPhamResponse {

    @Schema(description = "Mã thành phẩm", example = "TP01")
    private String maTP;

    @Schema(description = "Tên thành phẩm", example = "Trà sữa Hoàng Kim")
    private String tenTP;

    @Schema(description = "Đơn vị tính", example = "ly")
    private String dvt;

    @Schema(description = "Số lượng tồn kho hiện tại", example = "10")
    private Integer slTon;

    @Schema(description = "Giá bán định mức (VNĐ)", example = "45000.00")
    private BigDecimal giaBan;

    public static ThanhPhamResponse fromEntity(ThanhPham entity) {
        return ThanhPhamResponse.builder()
                .maTP(entity.getMaTP())
                .tenTP(entity.getTenTP())
                .dvt(entity.getDvt())
                .slTon(entity.getSlTon())
                .giaBan(entity.getGiaBan())
                .build();
    }
}
