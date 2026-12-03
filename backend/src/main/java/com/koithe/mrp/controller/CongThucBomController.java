package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.CapNhatCongThucBomRequest;
import com.koithe.mrp.dto.request.ThemNguyenLieuBomRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.CongThucBomResponse;
import com.koithe.mrp.dto.response.NhuCauNguyenVatLieuResponse;
import com.koithe.mrp.service.CongThucBomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cong-thuc-bom")
@RequiredArgsConstructor
@Tag(name = "Công thức BOM", description = "API thiết lập định mức nguyên vật liệu và tính nháp nhu cầu sản xuất")
public class CongThucBomController {

    private final CongThucBomService congThucBomService;

    @GetMapping("/{maTP}")
    @Operation(summary = "Xem công thức BOM của thành phẩm", description = "Trả về thông tin thành phẩm kèm danh sách nguyên vật liệu định mức và tồn kho hiện tại.")
    public ResponseEntity<ApiResponse<CongThucBomResponse>> layCongThuc(
            @Parameter(description = "Mã thành phẩm", example = "TP01")
            @PathVariable String maTP) {
        CongThucBomResponse response = congThucBomService.layCongThuc(maTP);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy công thức định mức BOM thành công"));
    }

    @PutMapping("/{maTP}")
    @Operation(summary = "Thiết lập hoặc cập nhật trọn bộ công thức BOM", description = "Ghi đè toàn bộ danh sách nguyên vật liệu định mức cho 1 thành phẩm trong cùng transaction.")
    public ResponseEntity<ApiResponse<CongThucBomResponse>> capNhatCongThuc(
            @Parameter(description = "Mã thành phẩm", example = "TP03")
            @PathVariable String maTP,
            @Valid @RequestBody CapNhatCongThucBomRequest request) {
        CongThucBomResponse response = congThucBomService.capNhatCongThuc(maTP, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Cập nhật công thức định mức BOM thành công"));
    }

    @PostMapping("/{maTP}/nguyen-lieu")
    @Operation(summary = "Thêm 1 nguyên liệu vào công thức BOM", description = "Bổ sung 1 nguyên vật liệu mới vào công thức hiện có của thành phẩm (chặn trùng cặp khóa MaTP - MaNVL).")
    public ResponseEntity<ApiResponse<CongThucBomResponse>> themNguyenLieu(
            @Parameter(description = "Mã thành phẩm", example = "TP03")
            @PathVariable String maTP,
            @Valid @RequestBody ThemNguyenLieuBomRequest request) {
        CongThucBomResponse response = congThucBomService.themNguyenLieu(maTP, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.taoMoi(response, "Thêm nguyên liệu vào công thức BOM thành công"));
    }

    @DeleteMapping("/{maTP}/nguyen-lieu/{maNVL}")
    @Operation(summary = "Gỡ 1 nguyên liệu khỏi công thức BOM", description = "Xóa 1 dòng nguyên liệu khỏi công thức định mức của thành phẩm.")
    public ResponseEntity<ApiResponse<Void>> xoaNguyenLieu(
            @Parameter(description = "Mã thành phẩm", example = "TP03")
            @PathVariable String maTP,
            @Parameter(description = "Mã nguyên vật liệu", example = "NVL05")
            @PathVariable String maNVL) {
        congThucBomService.xoaNguyenLieu(maTP, maNVL);
        return ResponseEntity.ok(ApiResponse.thanhCong(null, "Gỡ nguyên liệu khỏi công thức BOM thành công"));
    }

    @GetMapping("/{maTP}/tinh-nhu-cau")
    @Operation(summary = "Tính nháp nhu cầu nguyên vật liệu", description = "Quy đổi tổng nhu cầu nguyên vật liệu theo số lượng thành phẩm dự kiến sản xuất và đối chiếu tồn kho.")
    public ResponseEntity<ApiResponse<NhuCauNguyenVatLieuResponse>> tinhNhuCau(
            @Parameter(description = "Mã thành phẩm", example = "TP01")
            @PathVariable String maTP,
            @Parameter(description = "Số lượng thành phẩm dự kiến sản xuất (phải > 0)", example = "50")
            @RequestParam @Positive(message = "Số lượng sản xuất phải lớn hơn 0") Integer soLuong) {
        NhuCauNguyenVatLieuResponse response = congThucBomService.tinhNhuCau(maTP, soLuong);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Tính toán nhu cầu nguyên vật liệu thành công"));
    }
}
