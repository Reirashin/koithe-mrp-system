package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.CapNhatNguoiDungRequest;
import com.koithe.mrp.dto.request.DatLaiMatKhauRequest;
import com.koithe.mrp.dto.request.TaoNguoiDungRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.NguoiDungResponse;
import com.koithe.mrp.service.NguoiDungService;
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

    @PostMapping
    @Operation(summary = "Tạo tài khoản người dùng mới", description = "Admin tạo tài khoản nhân sự mới với mật khẩu được mã hóa BCrypt và mã ND sinh tự động.")
    public ResponseEntity<ApiResponse<NguoiDungResponse>> taoMoi(
            @Valid @RequestBody TaoNguoiDungRequest request) {
        NguoiDungResponse response = nguoiDungService.taoMoi(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.taoMoi(response, "Tạo tài khoản người dùng thành công"));
    }

    @PutMapping("/{maND}")
    @Operation(summary = "Cập nhật thông tin người dùng", description = "Admin cập nhật họ tên, vai trò, số điện thoại của người dùng; không cho phép Admin tự hạ vai trò chính mình.")
    public ResponseEntity<ApiResponse<NguoiDungResponse>> capNhat(
            @Parameter(description = "Mã người dùng", example = "ND03")
            @PathVariable String maND,
            @Valid @RequestBody CapNhatNguoiDungRequest request) {
        NguoiDungResponse response = nguoiDungService.capNhat(maND, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Cập nhật thông tin người dùng thành công"));
    }

    @PutMapping("/{maND}/dat-lai-mat-khau")
    @Operation(summary = "Đặt lại mật khẩu người dùng", description = "Admin đặt lại mật khẩu mới cho tài khoản (mã hóa BCrypt).")
    public ResponseEntity<ApiResponse<Void>> datLaiMatKhau(
            @Parameter(description = "Mã người dùng", example = "ND03")
            @PathVariable String maND,
            @Valid @RequestBody DatLaiMatKhauRequest request) {
        nguoiDungService.datLaiMatKhau(maND, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(null, "Đặt lại mật khẩu người dùng thành công"));
    }

    @DeleteMapping("/{maND}")
    @Operation(summary = "Xóa người dùng", description = "Admin xóa tài khoản chưa từng tham gia lập/duyệt/phụ trách chứng từ; chặn tự xóa chính mình và bảo vệ khóa ngoại 2 lớp (409 Conflict).")
    public ResponseEntity<ApiResponse<Void>> xoa(
            @Parameter(description = "Mã người dùng", example = "ND04")
            @PathVariable String maND) {
        nguoiDungService.xoa(maND);
        return ResponseEntity.ok(ApiResponse.thanhCong(null, "Xóa người dùng thành công"));
    }
}
