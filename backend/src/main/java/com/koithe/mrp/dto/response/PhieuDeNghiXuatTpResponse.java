package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.entity.PhieuDeNghiXuatTP;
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
@Schema(description = "Thông tin đầy đủ một phiếu đề nghị xuất kho thành phẩm")
public class PhieuDeNghiXuatTpResponse {

    @Schema(description = "Mã phiếu đề nghị xuất thành phẩm", example = "PDN_TP01")
    private String maPdnTp;

    @Schema(description = "Thời điểm lập phiếu", example = "2026-12-05T15:00:00")
    private LocalDateTime ngayLap;

    @Schema(description = "Thời điểm duyệt hoặc từ chối (null nếu đang chờ duyệt)", example = "null")
    private LocalDateTime ngayDuyet;

    @Schema(description = "Trạng thái phiếu", example = "ChoDuyet")
    private String trangThai;

    @Schema(description = "Lý do từ chối (null nếu không bị từ chối)", example = "null")
    private String lyDoTuChoi;

    @Schema(description = "Mã người lập phiếu", example = "ND03")
    private String maNguoiLap;

    @Schema(description = "Họ tên người lập phiếu", example = "Vũ Tấn Phát")
    private String tenNguoiLap;

    @Schema(description = "Mã người duyệt (null nếu chưa xử lý)", example = "ND02")
    private String maNguoiDuyet;

    @Schema(description = "Họ tên người duyệt (null nếu chưa xử lý)", example = "Trần Quốc Huy")
    private String tenNguoiDuyet;

    @Schema(description = "Danh sách chi tiết thành phẩm đề nghị xuất")
    private List<ChiTietPhieuDeNghiXuatTpResponse> chiTiet;

    public static PhieuDeNghiXuatTpResponse of(
            PhieuDeNghiXuatTP phieu,
            List<ChiTietPhieuDeNghiXuatTpResponse> chiTiet) {
        NguoiDung nguoiLap = phieu.getNguoiLap();
        NguoiDung nguoiDuyet = phieu.getNguoiDuyet();

        return PhieuDeNghiXuatTpResponse.builder()
                .maPdnTp(phieu.getMaPdnTp())
                .ngayLap(phieu.getNgayLap())
                .ngayDuyet(phieu.getNgayDuyet())
                .trangThai(phieu.getTrangThai())
                .lyDoTuChoi(phieu.getLyDoTuChoi())
                .maNguoiLap(nguoiLap.getMaND())
                .tenNguoiLap(nguoiLap.getHoTen())
                .maNguoiDuyet(nguoiDuyet != null ? nguoiDuyet.getMaND() : null)
                .tenNguoiDuyet(nguoiDuyet != null ? nguoiDuyet.getHoTen() : null)
                .chiTiet(chiTiet)
                .build();
    }
}
