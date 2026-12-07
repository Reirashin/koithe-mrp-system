package com.koithe.mrp.controller;

import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.BaoCaoSanXuatXuatTonTpResponse;
import com.koithe.mrp.dto.response.BaoCaoXuatNhapTonNvlResponse;
import com.koithe.mrp.dto.response.ThongKeLuuKhoDinhKyResponse;
import com.koithe.mrp.service.BaoCaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bao-cao")
@RequiredArgsConstructor
@Tag(name = "Báo cáo thống kê", description = "Phase 5: API báo cáo xuất - nhập - tồn và thống kê lưu kho định kỳ theo Tháng, Quý, Năm")
public class BaoCaoController {

    private final BaoCaoService baoCaoService;

    @GetMapping("/xuat-nhap-ton-nvl")
    @Operation(summary = "Báo cáo Xuất - Nhập - Tồn Nguyên vật liệu", description = "Thống kê tồn đầu kỳ, tổng nhập, tổng giá trị nhập, tổng xuất sản xuất đã duyệt và tồn cuối kỳ cho từng nguyên vật liệu.")
    public ResponseEntity<ApiResponse<BaoCaoXuatNhapTonNvlResponse>> baoCaoXuatNhapTonNvl(
            @Parameter(description = "Loại kỳ báo cáo (THANG, QUY, NAM)", example = "THANG", required = true)
            @RequestParam String loaiKy,
            @Parameter(description = "Năm báo cáo", example = "2026", required = true)
            @RequestParam Integer nam,
            @Parameter(description = "Tháng (1..12, bắt buộc khi loaiKy = THANG)", example = "12")
            @RequestParam(required = false) Integer thang,
            @Parameter(description = "Quý (1..4, bắt buộc khi loaiKy = QUY)", example = "4")
            @RequestParam(required = false) Integer quy) {
        BaoCaoXuatNhapTonNvlResponse response = baoCaoService.baoCaoXuatNhapTonNvl(loaiKy, nam, thang, quy);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy báo cáo xuất - nhập - tồn NVL thành công"));
    }

    @GetMapping("/san-xuat-xuat-ton-tp")
    @Operation(summary = "Báo cáo Sản xuất - Xuất - Tồn Thành phẩm", description = "Thống kê tồn đầu kỳ, sản lượng hoàn thành sản xuất (theo NgayHT), lượng xuất đã duyệt (theo NgayDuyet), doanh thu ước tính và tồn cuối kỳ cho từng thành phẩm.")
    public ResponseEntity<ApiResponse<BaoCaoSanXuatXuatTonTpResponse>> baoCaoSanXuatXuatTonTp(
            @Parameter(description = "Loại kỳ báo cáo (THANG, QUY, NAM)", example = "THANG", required = true)
            @RequestParam String loaiKy,
            @Parameter(description = "Năm báo cáo", example = "2026", required = true)
            @RequestParam Integer nam,
            @Parameter(description = "Tháng (1..12, bắt buộc khi loaiKy = THANG)", example = "12")
            @RequestParam(required = false) Integer thang,
            @Parameter(description = "Quý (1..4, bắt buộc khi loaiKy = QUY)", example = "4")
            @RequestParam(required = false) Integer quy) {
        BaoCaoSanXuatXuatTonTpResponse response = baoCaoService.baoCaoSanXuatXuatTonTp(loaiKy, nam, thang, quy);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy báo cáo sản xuất - xuất - tồn thành phẩm thành công"));
    }

    @GetMapping("/luu-kho-dinh-ky")
    @Operation(summary = "Thống kê tình hình lưu kho định kỳ", description = "Trả về tổng quan giá trị lưu kho hiện tại của toàn bộ NVL & Thành phẩm, kèm chuỗi số liệu gom nhóm theo 12 Tháng, 4 Quý hoặc nhiều Năm.")
    public ResponseEntity<ApiResponse<ThongKeLuuKhoDinhKyResponse>> thongKeLuuKhoDinhKy(
            @Parameter(description = "Loại kỳ thống kê (THANG, QUY, NAM)", example = "QUY", required = true)
            @RequestParam String loaiKy,
            @Parameter(description = "Năm thống kê (bắt buộc khi loaiKy là THANG hoặc QUY)", example = "2026")
            @RequestParam(required = false) Integer nam,
            @Parameter(description = "Năm bắt đầu (dùng khi loaiKy = NAM)", example = "2024")
            @RequestParam(required = false) Integer tuNam,
            @Parameter(description = "Năm kết thúc (dùng khi loaiKy = NAM)", example = "2026")
            @RequestParam(required = false) Integer denNam) {
        ThongKeLuuKhoDinhKyResponse response = baoCaoService.thongKeLuuKhoDinhKy(loaiKy, nam, tuNam, denNam);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy thống kê tình hình lưu kho định kỳ thành công"));
    }
}
