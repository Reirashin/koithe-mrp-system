package com.koithe.mrp.dto.response;

import com.koithe.mrp.entity.LenhSanXuat;
import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.entity.PhieuDeNghiXuatNVL;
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
@Schema(description = "Thông tin đầy đủ một phiếu đề nghị xuất kho nguyên vật liệu")
public class PhieuDeNghiXuatNvlResponse {

    @Schema(description = "Mã phiếu đề nghị xuất NVL", example = "PDN_NVL01")
    private String maPdnNvl;

    @Schema(description = "Thời điểm lập phiếu", example = "2026-12-05T10:00:00")
    private LocalDateTime ngayLap;

    @Schema(description = "Thời điểm duyệt hoặc từ chối (null nếu đang chờ duyệt)", example = "null")
    private LocalDateTime ngayDuyet;

    @Schema(description = "Trạng thái phiếu", example = "ChoDuyet")
    private String trangThai;

    @Schema(description = "Lý do từ chối (null nếu không bị từ chối)", example = "null")
    private String lyDoTuChoi;

    @Schema(description = "Mã lệnh sản xuất liên quan", example = "LSX01")
    private String maLSX;

    @Schema(description = "Trạng thái hiện tại của lệnh sản xuất liên quan", example = "ChoTiepNhan")
    private String trangThaiLenhSanXuat;

    @Schema(description = "Mã người lập phiếu", example = "ND03")
    private String maNguoiLap;

    @Schema(description = "Họ tên người lập phiếu", example = "Vũ Tấn Phát")
    private String tenNguoiLap;

    @Schema(description = "Mã người duyệt (null nếu chưa xử lý)", example = "ND02")
    private String maNguoiDuyet;

    @Schema(description = "Họ tên người duyệt (null nếu chưa xử lý)", example = "Trần Quốc Huy")
    private String tenNguoiDuyet;

    @Schema(description = "Danh sách chi tiết nguyên vật liệu đề nghị xuất")
    private List<ChiTietPhieuDeNghiXuatNvlResponse> chiTiet;

    public static PhieuDeNghiXuatNvlResponse of(
            PhieuDeNghiXuatNVL phieu,
            List<ChiTietPhieuDeNghiXuatNvlResponse> chiTiet) {
        LenhSanXuat lsx = phieu.getLenhSanXuat();
        NguoiDung nguoiLap = phieu.getNguoiLap();
        NguoiDung nguoiDuyet = phieu.getNguoiDuyet();

        return PhieuDeNghiXuatNvlResponse.builder()
                .maPdnNvl(phieu.getMaPdnNvl())
                .ngayLap(phieu.getNgayLap())
                .ngayDuyet(phieu.getNgayDuyet())
                .trangThai(phieu.getTrangThai())
                .lyDoTuChoi(phieu.getLyDoTuChoi())
                .maLSX(lsx.getMaLSX())
                .trangThaiLenhSanXuat(lsx.getTrangThai())
                .maNguoiLap(nguoiLap.getMaND())
                .tenNguoiLap(nguoiLap.getHoTen())
                .maNguoiDuyet(nguoiDuyet != null ? nguoiDuyet.getMaND() : null)
                .tenNguoiDuyet(nguoiDuyet != null ? nguoiDuyet.getHoTen() : null)
                .chiTiet(chiTiet)
                .build();
    }
}
