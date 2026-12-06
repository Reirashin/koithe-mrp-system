package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.LenhSanXuat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Thông tin đầy đủ một lệnh sản xuất")
public class LenhSanXuatResponse {

    @Schema(description = "Mã lệnh sản xuất", example = "LSX01")
    private String maLSX;

    @Schema(description = "Thời điểm lập lệnh", example = "2026-11-20T09:00:00")
    private LocalDateTime ngayLap;

    @Schema(description = "Thời điểm hoàn thành (null nếu chưa hoàn thành)", example = "null")
    private LocalDateTime ngayHT;

    @Schema(description = "Trạng thái lệnh sản xuất", example = "ChoTiepNhan")
    private String trangThai;

    @Schema(description = "Mã người lập lệnh", example = "ND02")
    private String maNguoiLap;

    @Schema(description = "Họ tên người lập lệnh", example = "Trần Quốc Huy")
    private String tenNguoiLap;

    @Schema(description = "Mã nhân viên phụ trách", example = "ND03")
    private String maNguoiPhuTrach;

    @Schema(description = "Họ tên nhân viên phụ trách", example = "Vũ Tấn Phát")
    private String tenNguoiPhuTrach;

    @Schema(description = "Danh sách chi tiết thành phẩm cần sản xuất")
    private List<ChiTietLenhSanXuatResponse> chiTiet;

    public static LenhSanXuatResponse of(LenhSanXuat lsx, List<ChiTietLenhSanXuatResponse> chiTiet) {
        return LenhSanXuatResponse.builder()
                .maLSX(lsx.getMaLSX())
                .ngayLap(lsx.getNgayLap())
                .ngayHT(lsx.getNgayHT())
                .trangThai(lsx.getTrangThai())
                .maNguoiLap(lsx.getNguoiLap().getMaND())
                .tenNguoiLap(lsx.getNguoiLap().getHoTen())
                .maNguoiPhuTrach(lsx.getNguoiPhuTrach().getMaND())
                .tenNguoiPhuTrach(lsx.getNguoiPhuTrach().getHoTen())
                .chiTiet(chiTiet)
                .build();
    }
}
