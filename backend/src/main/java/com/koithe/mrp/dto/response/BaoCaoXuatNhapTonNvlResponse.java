package com.koithe.mrp.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Báo cáo xuất - nhập - tồn kho nguyên vật liệu trong kỳ")
public class BaoCaoXuatNhapTonNvlResponse {

    @Schema(description = "Loại kỳ báo cáo (THANG, QUY, NAM)", example = "THANG")
    private String loaiKy;

    @Schema(description = "Nhãn kỳ báo cáo hiển thị", example = "Tháng 12/2026")
    private String nhanKy;

    @Schema(description = "Mốc bắt đầu kỳ (>=)", example = "2026-12-01T00:00:00")
    private LocalDateTime tuNgay;

    @Schema(description = "Mốc kết thúc kỳ (<)", example = "2027-01-01T00:00:00")
    private LocalDateTime denNgay;

    @Schema(description = "Tổng số mặt hàng nguyên vật liệu", example = "6")
    private int tongSoMatHang;

    @Schema(description = "Tổng giá trị tiền nhập kho NVL trong kỳ (VNĐ)", example = "3400000.00")
    private BigDecimal tongGiaTriNhapTrongKy;

    @Schema(description = "Tổng giá trị tồn kho cuối kỳ ước tính (VNĐ)", example = "7560000.00")
    private BigDecimal tongGiaTriTonCuoiKy;

    @Schema(description = "Bảng chi tiết xuất - nhập - tồn từng nguyên vật liệu")
    private List<ChiTietXuatNhapTonNvlResponse> chiTiet;
}
