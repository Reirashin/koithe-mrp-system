package com.koithe.mrp.controller;

import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.NguoiDungResponse;
import com.koithe.mrp.service.NguoiDungService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/nguoi-dung")
@RequiredArgsConstructor
@Tag(name = "Người dùng", description = "API tra cứu danh sách nhân sự phục vụ giao lệnh sản xuất và xử lý chứng từ")
public class NguoiDungController {

    private final NguoiDungService nguoiDungService;

    @GetMapping
    @Operation(summary = "Lấy danh sách nhân sự", description = "Trả về danh sách người dùng (ẩn mật khẩu); hỗ trợ lọc theo vai trò (Admin, QuanLy, NhanVien).")
    public ResponseEntity<ApiResponse<List<NguoiDungResponse>>> layDanhSach(
            @Parameter(description = "Vai trò cần lọc (Admin, QuanLy, NhanVien)", example = "NhanVien")
            @RequestParam(required = false) String vaiTro) {
        List<NguoiDungResponse> danhSach = nguoiDungService.layDanhSach(vaiTro);
        return ResponseEntity.ok(ApiResponse.thanhCong(danhSach, "Lấy danh sách người dùng thành công"));
    }

    @GetMapping("/{maND}")
    @Operation(summary = "Xem chi tiết người dùng", description = "Lấy thông tin chi tiết 1 nhân sự theo mã (ẩn mật khẩu).")
    public ResponseEntity<ApiResponse<NguoiDungResponse>> layChiTiet(
            @Parameter(description = "Mã người dùng", example = "ND03")
            @PathVariable String maND) {
        NguoiDungResponse response = nguoiDungService.layChiTiet(maND);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy chi tiết người dùng thành công"));
    }
}
