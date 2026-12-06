package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.TaoPhieuNhapKhoNvlRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.PhieuNhapKhoNvlResponse;
import com.koithe.mrp.service.PhieuNhapKhoNvlService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/phieu-nhap-kho-nvl")
@RequiredArgsConstructor
@Tag(name = "Phiếu nhập kho NVL", description = "UC 1: API lập phiếu nhập kho nguyên vật liệu và tăng tồn kho lưu trữ")
public class PhieuNhapKhoNvlController {

    private final PhieuNhapKhoNvlService phieuNhapKhoNvlService;

    @GetMapping
    @Operation(summary = "Lấy danh sách phiếu nhập kho NVL", description = "Trả về toàn bộ phiếu nhập kho nguyên vật liệu theo thứ tự mới nhất trước.")
    public ResponseEntity<ApiResponse<List<PhieuNhapKhoNvlResponse>>> layDanhSach() {
        List<PhieuNhapKhoNvlResponse> danhSach = phieuNhapKhoNvlService.layDanhSach();
        return ResponseEntity.ok(ApiResponse.thanhCong(danhSach, "Lấy danh sách phiếu nhập kho NVL thành công"));
    }

    @GetMapping("/{maPN}")
    @Operation(summary = "Xem chi tiết phiếu nhập kho NVL", description = "Lấy thông tin phiếu nhập kho và chi tiết các nguyên vật liệu đã nhập.")
    public ResponseEntity<ApiResponse<PhieuNhapKhoNvlResponse>> layChiTiet(
            @Parameter(description = "Mã phiếu nhập kho", example = "PN01")
            @PathVariable String maPN) {
        PhieuNhapKhoNvlResponse response = phieuNhapKhoNvlService.layChiTiet(maPN);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy chi tiết phiếu nhập kho NVL thành công"));
    }

    @PostMapping
    @Operation(summary = "Lập phiếu nhập kho NVL", description = "Ghi nhận phiếu nhập kho từ nhà cung cấp, tự tính tổng tiền, cộng slTon và cập nhật đơn giá nhập mới nhất.")
    public ResponseEntity<ApiResponse<PhieuNhapKhoNvlResponse>> taoPhieuNhap(
            @Valid @RequestBody TaoPhieuNhapKhoNvlRequest request) {
        PhieuNhapKhoNvlResponse response = phieuNhapKhoNvlService.taoPhieuNhap(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.taoMoi(response, "Lập phiếu nhập kho NVL thành công"));
    }
}
