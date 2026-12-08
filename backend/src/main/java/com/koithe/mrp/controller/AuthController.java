package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.DangNhapRequest;
import com.koithe.mrp.dto.request.DoiMatKhauRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.DangNhapResponse;
import com.koithe.mrp.dto.response.NguoiDungResponse;
import com.koithe.mrp.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Xác thực (Auth)", description = "Phase 6: API đăng nhập cấp JWT Token, xem phiên hiện tại và đổi mật khẩu")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Đăng nhập hệ thống", description = "Xác thực tenDangNhap và matKhau (BCrypt), trả về JWT Access Token và thông tin tài khoản.")
    public ResponseEntity<ApiResponse<DangNhapResponse>> dangNhap(
            @Valid @RequestBody DangNhapRequest request) {
        DangNhapResponse response = authService.dangNhap(request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Đăng nhập thành công"));
    }

    @GetMapping("/me")
    @Operation(summary = "Xem thông tin tài khoản đang đăng nhập", description = "Trích xuất danh tính từ JWT Token hiện tại (phục vụ Frontend khôi phục phiên).")
    public ResponseEntity<ApiResponse<NguoiDungResponse>> layThongTinToi() {
        NguoiDungResponse response = authService.layThongTinToi();
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy thông tin tài khoản thành công"));
    }

    @PutMapping("/change-password")
    @Operation(summary = "Đổi mật khẩu cá nhân", description = "Tài khoản đang đăng nhập tự đổi mật khẩu của chính mình.")
    public ResponseEntity<ApiResponse<Void>> doiMatKhau(
            @Valid @RequestBody DoiMatKhauRequest request) {
        authService.doiMatKhau(request);
        return ResponseEntity.ok(ApiResponse.thanhCong(null, "Đổi mật khẩu thành công"));
    }
}
