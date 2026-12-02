package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.CapNhatNhaCungCapRequest;
import com.koithe.mrp.dto.request.TaoNhaCungCapRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.NhaCungCapResponse;
import com.koithe.mrp.service.NhaCungCapService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

import java.util.List;

@RestController
@RequestMapping("/api/nha-cung-cap")
@RequiredArgsConstructor
@Tag(name = "Nhà cung cấp", description = "API quản lý danh mục đối tác cung ứng nguyên vật liệu")
public class NhaCungCapController {

    private final NhaCungCapService nhaCungCapService;

    @GetMapping
    @Operation(summary = "Lấy danh sách nhà cung cấp", description = "Trả về danh sách nhà cung cấp; hỗ trợ lọc theo từ khóa mã, tên hoặc số điện thoại.")
    public ResponseEntity<ApiResponse<List<NhaCungCapResponse>>> layDanhSach(
            @Parameter(description = "Từ khóa tìm kiếm theo mã, tên hoặc số điện thoại NCC")
            @RequestParam(required = false) String tuKhoa) {
        List<NhaCungCapResponse> danhSach = nhaCungCapService.layDanhSach(tuKhoa);
        return ResponseEntity.ok(ApiResponse.thanhCong(danhSach, "Lấy danh sách nhà cung cấp thành công"));
    }

    @GetMapping("/{maNCC}")
    @Operation(summary = "Xem chi tiết nhà cung cấp", description = "Lấy thông tin chi tiết 1 nhà cung cấp theo mã.")
    public ResponseEntity<ApiResponse<NhaCungCapResponse>> layChiTiet(
            @Parameter(description = "Mã nhà cung cấp", example = "NCC01")
            @PathVariable String maNCC) {
        NhaCungCapResponse response = nhaCungCapService.layChiTiet(maNCC);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy chi tiết nhà cung cấp thành công"));
    }

    @PostMapping
    @Operation(summary = "Tạo mới nhà cung cấp", description = "Tự động sinh mã kế tiếp từ seq_ncc, kiểm tra trùng tên và định dạng số điện thoại/email.")
    public ResponseEntity<ApiResponse<NhaCungCapResponse>> taoMoi(
            @Valid @RequestBody TaoNhaCungCapRequest request) {
        NhaCungCapResponse response = nhaCungCapService.taoMoi(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.taoMoi(response, "Tạo mới nhà cung cấp thành công"));
    }

    @PutMapping("/{maNCC}")
    @Operation(summary = "Cập nhật nhà cung cấp", description = "Cập nhật tên, địa chỉ, số điện thoại, email của nhà cung cấp.")
    public ResponseEntity<ApiResponse<NhaCungCapResponse>> capNhat(
            @Parameter(description = "Mã nhà cung cấp", example = "NCC01")
            @PathVariable String maNCC,
            @Valid @RequestBody CapNhatNhaCungCapRequest request) {
        NhaCungCapResponse response = nhaCungCapService.capNhat(maNCC, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Cập nhật nhà cung cấp thành công"));
    }

    @DeleteMapping("/{maNCC}")
    @Operation(summary = "Xóa nhà cung cấp", description = "Xóa nhà cung cấp nếu chưa phát sinh phiếu nhập kho NVL.")
    public ResponseEntity<ApiResponse<Void>> xoa(
            @Parameter(description = "Mã nhà cung cấp", example = "NCC03")
            @PathVariable String maNCC) {
        nhaCungCapService.xoa(maNCC);
        return ResponseEntity.ok(ApiResponse.thanhCong(null, "Xóa nhà cung cấp thành công"));
    }
}
