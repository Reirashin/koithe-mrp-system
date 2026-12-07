package com.koithe.mrp.dto.response;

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
@Schema(description = "Thống kê tổng quan lưu kho hiện tại và chuỗi biến động định kỳ theo Tháng / Quý / Năm")
public class ThongKeLuuKhoDinhKyResponse {

    @Schema(description = "Loại kỳ thống kê (THANG, QUY, NAM)", example = "QUY")
    private String loaiKy;

    @Schema(description = "Năm thống kê (áp dụng cho THANG và QUY)", example = "2026")
    private Integer nam;

    @Schema(description = "Năm bắt đầu (áp dụng cho loại kỳ NAM)", example = "2024")
    private Integer tuNam;

    @Schema(description = "Năm kết thúc (áp dụng cho loại kỳ NAM)", example = "2026")
    private Integer denNam;

    @Schema(description = "Số liệu tổng quan tình hình lưu kho tại thời điểm hiện tại")
    private TongQuanLuuKhoResponse tongQuanHienTai;

    @Schema(description = "Chuỗi số liệu gom nhóm theo từng mốc thời gian")
    private List<MocThongKeLuuKhoResponse> thongKeTheoKy;
}
