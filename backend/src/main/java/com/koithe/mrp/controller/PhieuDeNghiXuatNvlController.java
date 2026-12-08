package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.DuyetPhieuRequest;
import com.koithe.mrp.dto.request.TaoPhieuDeNghiXuatNvlRequest;
import com.koithe.mrp.dto.request.TuChoiPhieuRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.PhieuDeNghiXuatNvlResponse;
import com.koithe.mrp.service.PhieuDeNghiXuatNvlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/phieu-de-nghi-xuat-nvl")
@RequiredArgsConstructor
@Tag(name = "Phiếu đề nghị xuất NVL", description = "UC 3 & UC 4: API đề nghị cấp phát và phê duyệt xuất kho nguyên vật liệu theo lệnh sản xuất")
public class PhieuDeNghiXuatNvlController {

    private final PhieuDeNghiXuatNvlService phieuDeNghiXuatNvlService;

    @GetMapping
    @Operation(summary = "Lấy danh sách phiếu đề nghị xuất NVL", description = "Trả về danh sách phiếu đề nghị xuất NVL (mới nhất trước); hỗ trợ lọc theo trạng thái và mã lệnh sản xuất.")
    public ResponseEntity<ApiResponse<List<PhieuDeNghiXuatNvlResponse>>> layDanhSach(
            @Parameter(description = "Trạng thái cần lọc (ChoDuyet, DaDuyet, TuChoi)")
            @RequestParam(required = false) String trangThai,
            @Parameter(description = "Mã lệnh sản xuất cần lọc", example = "LSX01")
            @RequestParam(required = false) String maLSX) {
        List<PhieuDeNghiXuatNvlResponse> danhSach = phieuDeNghiXuatNvlService.layDanhSach(trangThai, maLSX);
        return ResponseEntity.ok(ApiResponse.thanhCong(danhSach, "Lấy danh sách phiếu đề nghị xuất NVL thành công"));
    }

    @GetMapping("/{maPdnNvl}")
    @Operation(summary = "Xem chi tiết phiếu đề nghị xuất NVL", description = "Lấy chi tiết phiếu đề nghị xuất NVL kèm đối chiếu tồn kho lưu trữ hiện tại của từng nguyên vật liệu.")
    public ResponseEntity<ApiResponse<PhieuDeNghiXuatNvlResponse>> layChiTiet(
            @Parameter(description = "Mã phiếu đề nghị xuất NVL", example = "PDN_NVL01")
            @PathVariable String maPdnNvl) {
        PhieuDeNghiXuatNvlResponse response = phieuDeNghiXuatNvlService.layChiTiet(maPdnNvl);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy chi tiết phiếu đề nghị xuất NVL thành công"));
    }

    @PostMapping
    @Operation(summary = "Lập phiếu đề nghị xuất NVL", description = "Nhân viên lập phiếu xin xuất NVL từ kho lưu trữ cho lệnh sản xuất đang ở ChoTiepNhan; tồn kho chưa biến động.")
    public ResponseEntity<ApiResponse<PhieuDeNghiXuatNvlResponse>> taoPhieu(
            @Valid @RequestBody TaoPhieuDeNghiXuatNvlRequest request) {
        PhieuDeNghiXuatNvlResponse response = phieuDeNghiXuatNvlService.taoPhieu(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.taoMoi(response, "Lập phiếu đề nghị xuất NVL thành công"));
    }

    @PutMapping("/{maPdnNvl}/duyet")
    @Operation(summary = "Phê duyệt phiếu xuất kho NVL", description = "Quản lý duyệt phiếu: kiểm tra đủ tồn kho lưu trữ, trừ slTon NVL và chuyển Lệnh sản xuất liên quan sang DangSanXuat.")
    public ResponseEntity<ApiResponse<PhieuDeNghiXuatNvlResponse>> duyetPhieu(
            @Parameter(description = "Mã phiếu đề nghị xuất NVL", example = "PDN_NVL01")
            @PathVariable String maPdnNvl,
            @Valid @RequestBody(required = false) DuyetPhieuRequest request) {
        PhieuDeNghiXuatNvlResponse response = phieuDeNghiXuatNvlService.duyetPhieu(maPdnNvl, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Phê duyệt xuất kho NVL thành công"));
    }

    @PutMapping("/{maPdnNvl}/tu-choi")
    @Operation(summary = "Từ chối phiếu xuất kho NVL", description = "Quản lý từ chối phiếu đề nghị kèm lý do; tồn kho NVL và trạng thái Lệnh sản xuất giữ nguyên.")
    public ResponseEntity<ApiResponse<PhieuDeNghiXuatNvlResponse>> tuChoiPhieu(
            @Parameter(description = "Mã phiếu đề nghị xuất NVL", example = "PDN_NVL01")
            @PathVariable String maPdnNvl,
            @Valid @RequestBody TuChoiPhieuRequest request) {
        PhieuDeNghiXuatNvlResponse response = phieuDeNghiXuatNvlService.tuChoiPhieu(maPdnNvl, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Đã từ chối phiếu đề nghị xuất NVL"));
    }
}
