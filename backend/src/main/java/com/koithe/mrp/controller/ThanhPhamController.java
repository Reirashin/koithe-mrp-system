package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.CapNhatThanhPhamRequest;
import com.koithe.mrp.dto.request.TaoThanhPhamRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.ThanhPhamResponse;
import com.koithe.mrp.service.ThanhPhamService;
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
@RequestMapping("/api/thanh-pham")
@RequiredArgsConstructor
@Tag(name = "Thành phẩm", description = "API quản lý danh mục món nước thành phẩm")
public class ThanhPhamController {

    private final ThanhPhamService thanhPhamService;

    @GetMapping
    @Operation(summary = "Lấy danh sách thành phẩm", description = "Trả về danh sách thành phẩm kèm tồn kho hiện tại; hỗ trợ lọc theo từ khóa mã hoặc tên.")
    public ResponseEntity<ApiResponse<List<ThanhPhamResponse>>> layDanhSach(
            @Parameter(description = "Từ khóa tìm kiếm theo mã hoặc tên thành phẩm")
            @RequestParam(required = false) String tuKhoa) {
        List<ThanhPhamResponse> danhSach = thanhPhamService.layDanhSach(tuKhoa);
        return ResponseEntity.ok(ApiResponse.thanhCong(danhSach, "Lấy danh sách thành phẩm thành công"));
    }

    @GetMapping("/{maTP}")
    @Operation(summary = "Xem chi tiết thành phẩm", description = "Lấy thông tin chi tiết 1 thành phẩm theo mã.")
    public ResponseEntity<ApiResponse<ThanhPhamResponse>> layChiTiet(
            @Parameter(description = "Mã thành phẩm", example = "TP01")
            @PathVariable String maTP) {
        ThanhPhamResponse response = thanhPhamService.layChiTiet(maTP);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy chi tiết thành phẩm thành công"));
    }

    @PostMapping
    @Operation(summary = "Tạo mới thành phẩm", description = "Tự động sinh mã kế tiếp từ seq_tp, chuẩn hóa đơn vị tính chữ thường, slTon mặc định bằng 0.")
    public ResponseEntity<ApiResponse<ThanhPhamResponse>> taoMoi(
            @Valid @RequestBody TaoThanhPhamRequest request) {
        ThanhPhamResponse response = thanhPhamService.taoMoi(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.taoMoi(response, "Tạo mới thành phẩm thành công"));
    }

    @PutMapping("/{maTP}")
    @Operation(summary = "Cập nhật thành phẩm", description = "Cập nhật tên, đơn vị tính, giá bán; khóa hoàn toàn trường slTon.")
    public ResponseEntity<ApiResponse<ThanhPhamResponse>> capNhat(
            @Parameter(description = "Mã thành phẩm", example = "TP01")
            @PathVariable String maTP,
            @Valid @RequestBody CapNhatThanhPhamRequest request) {
        ThanhPhamResponse response = thanhPhamService.capNhat(maTP, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Cập nhật thành phẩm thành công"));
    }

    @DeleteMapping("/{maTP}")
    @Operation(summary = "Xóa thành phẩm", description = "Xóa thành phẩm nếu chưa gắn với công thức BOM, lệnh sản xuất hoặc phiếu đề nghị xuất thành phẩm.")
    public ResponseEntity<ApiResponse<Void>> xoa(
            @Parameter(description = "Mã thành phẩm", example = "TP04")
            @PathVariable String maTP) {
        thanhPhamService.xoa(maTP);
        return ResponseEntity.ok(ApiResponse.thanhCong(null, "Xóa thành phẩm thành công"));
    }
}
