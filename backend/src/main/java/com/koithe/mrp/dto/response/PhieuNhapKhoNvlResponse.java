package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.PhieuNhapKhoNVL;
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
@Schema(description = "Thông tin đầy đủ một phiếu nhập kho nguyên vật liệu")
public class PhieuNhapKhoNvlResponse {

    @Schema(description = "Mã phiếu nhập kho", example = "PN01")
    private String maPN;

    @Schema(description = "Thời điểm lập phiếu", example = "2026-11-20T08:30:00")
    private LocalDateTime ngayLap;

    @Schema(description = "Tổng giá trị phiếu nhập (VNĐ)", example = "3400000.00")
    private BigDecimal tongTien;

    @Schema(description = "Mã nhà cung cấp", example = "NCC01")
    private String maNCC;

    @Schema(description = "Tên nhà cung cấp", example = "Công ty TNHH Nguyên Liệu Trà Đài Loan")
    private String tenNCC;

    @Schema(description = "Mã người lập phiếu", example = "ND02")
    private String maNguoiLap;

    @Schema(description = "Họ tên người lập phiếu", example = "Trần Quốc Huy")
    private String tenNguoiLap;

    @Schema(description = "Danh sách chi tiết nguyên vật liệu nhập kho")
    private List<ChiTietPhieuNhapNvlResponse> chiTiet;

    public static PhieuNhapKhoNvlResponse of(PhieuNhapKhoNVL phieu, List<ChiTietPhieuNhapNvlResponse> chiTiet) {
        return PhieuNhapKhoNvlResponse.builder()
                .maPN(phieu.getMaPN())
                .ngayLap(phieu.getNgayLap())
                .tongTien(phieu.getTongTien())
                .maNCC(phieu.getNhaCungCap().getMaNCC())
                .tenNCC(phieu.getNhaCungCap().getTenNCC())
                .maNguoiLap(phieu.getNguoiLap().getMaND())
                .tenNguoiLap(phieu.getNguoiLap().getHoTen())
                .chiTiet(chiTiet)
                .build();
    }
}
