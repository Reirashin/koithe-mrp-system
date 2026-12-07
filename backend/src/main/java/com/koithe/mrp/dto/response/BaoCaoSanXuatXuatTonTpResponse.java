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
@Schema(description = "Báo cáo sản lượng sản xuất - xuất - tồn thành phẩm trong kỳ")
public class BaoCaoSanXuatXuatTonTpResponse {

    @Schema(description = "Loại kỳ báo cáo (THANG, QUY, NAM)", example = "THANG")
    private String loaiKy;

    @Schema(description = "Nhãn kỳ báo cáo hiển thị", example = "Tháng 12/2026")
    private String nhanKy;

    @Schema(description = "Mốc bắt đầu kỳ (>=)", example = "2026-12-01T00:00:00")
    private LocalDateTime tuNgay;

    @Schema(description = "Mốc kết thúc kỳ (<)", example = "2027-01-01T00:00:00")
    private LocalDateTime denNgay;

    @Schema(description = "Tổng số món thành phẩm", example = "3")
    private int tongSoMatHang;

    @Schema(description = "Tổng số đơn vị thành phẩm hoàn thành sản xuất trong kỳ", example = "50")
    private Integer tongLySanXuatTrongKy;

    @Schema(description = "Tổng số đơn vị thành phẩm đã duyệt xuất trong kỳ", example = "50")
    private Integer tongLyXuatTrongKy;

    @Schema(description = "Tổng số đơn vị thành phẩm tồn cuối kỳ", example = "45")
    private Integer tongLyTonCuoiKy;

    @Schema(description = "Tổng doanh thu ước tính từ lượng xuất trong kỳ (VNĐ)", example = "2250000.00")
    private BigDecimal tongDoanhThuUocTinh;

    @Schema(description = "Tổng giá trị thành phẩm tồn cuối kỳ (VNĐ)", example = "1880000.00")
    private BigDecimal tongGiaTriTonCuoiKy;

    @Schema(description = "Bảng chi tiết sản xuất - xuất - tồn từng thành phẩm")
    private List<ChiTietSanXuatXuatTonTpResponse> chiTiet;
}
