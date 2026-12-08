package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.HuyLenhSanXuatRequest;
import com.koithe.mrp.dto.request.TaoLenhSanXuatRequest;
import com.koithe.mrp.dto.request.XacNhanNhanVienLenhRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.LenhSanXuatResponse;
import com.koithe.mrp.dto.response.NhuCauNvlLenhSanXuatResponse;
import com.koithe.mrp.service.LenhSanXuatService;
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
@RequestMapping("/api/lenh-san-xuat")
@RequiredArgsConstructor
@Tag(name = "Lệnh sản xuất", description = "UC 2 & UC 3: API khởi tạo, tra cứu lệnh sản xuất và tính nhu cầu NVL theo BOM")
public class LenhSanXuatController {

    private final LenhSanXuatService lenhSanXuatService;

    @GetMapping
    @Operation(summary = "Lấy danh sách lệnh sản xuất", description = "Trả về danh sách lệnh sản xuất (mới nhất trước); hỗ trợ lọc theo trạng thái và mã nhân viên phụ trách.")
    public ResponseEntity<ApiResponse<List<LenhSanXuatResponse>>> layDanhSach(
            @Parameter(description = "Trạng thái cần lọc (ChoTiepNhan, DangSanXuat, DaHoanThanh, DaHuy)")
            @RequestParam(required = false) String trangThai,
            @Parameter(description = "Mã nhân viên phụ trách cần lọc", example = "ND03")
            @RequestParam(required = false) String maNguoiPhuTrach) {
        List<LenhSanXuatResponse> danhSach = lenhSanXuatService.layDanhSach(trangThai, maNguoiPhuTrach);
        return ResponseEntity.ok(ApiResponse.thanhCong(danhSach, "Lấy danh sách lệnh sản xuất thành công"));
    }

    @GetMapping("/{maLSX}")
    @Operation(summary = "Xem chi tiết lệnh sản xuất", description = "Lấy thông tin lệnh sản xuất và danh sách món thành phẩm cần làm.")
    public ResponseEntity<ApiResponse<LenhSanXuatResponse>> layChiTiet(
            @Parameter(description = "Mã lệnh sản xuất", example = "LSX01")
            @PathVariable String maLSX) {
        LenhSanXuatResponse response = lenhSanXuatService.layChiTiet(maLSX);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy chi tiết lệnh sản xuất thành công"));
    }

    @GetMapping("/{maLSX}/nhu-cau-nvl")
    @Operation(summary = "Tính nhu cầu NVL cho lệnh sản xuất", description = "Nhân số lượng cần sản xuất với định mức BOM, cộng gộp theo từng NVL và đối chiếu tồn kho lưu trữ hiện tại.")
    public ResponseEntity<ApiResponse<NhuCauNvlLenhSanXuatResponse>> tinhNhuCauNvl(
            @Parameter(description = "Mã lệnh sản xuất", example = "LSX01")
            @PathVariable String maLSX) {
        NhuCauNvlLenhSanXuatResponse response = lenhSanXuatService.tinhNhuCauNvl(maLSX);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Tính toán nhu cầu nguyên vật liệu cho lệnh sản xuất thành công"));
    }

    @PostMapping
    @Operation(summary = "Tạo lệnh sản xuất mới", description = "Quản lý tạo lệnh sản xuất giao cho nhân viên pha chế; trạng thái ban đầu là ChoTiepNhan, chưa làm biến động tồn kho.")
    public ResponseEntity<ApiResponse<LenhSanXuatResponse>> taoLenh(
            @Valid @RequestBody TaoLenhSanXuatRequest request) {
        LenhSanXuatResponse response = lenhSanXuatService.taoLenh(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.taoMoi(response, "Tạo lệnh sản xuất mới thành công"));
    }

    @PutMapping("/{maLSX}/bat-dau")
    @Operation(summary = "Bắt đầu sản xuất (Nhánh đủ NVL tại quầy)", description = "Nhân viên phụ trách xác nhận tiếp nhận và bắt đầu pha chế ngay (không cần xin xuất kho lưu trữ), chuyển trạng thái lệnh từ ChoTiepNhan sang DangSanXuat.")
    public ResponseEntity<ApiResponse<LenhSanXuatResponse>> batDauSanXuat(
            @Parameter(description = "Mã lệnh sản xuất", example = "LSX01")
            @PathVariable String maLSX,
            @Valid @RequestBody(required = false) XacNhanNhanVienLenhRequest request) {
        LenhSanXuatResponse response = lenhSanXuatService.batDauSanXuat(maLSX, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Đã tiếp nhận và chuyển lệnh sang trạng thái đang sản xuất"));
    }

    @PutMapping("/{maLSX}/hoan-thanh")
    @Operation(summary = "Xác nhận hoàn thành sản xuất (UC 5)", description = "Nhân viên phụ trách nghiệm thu mẻ sản xuất hoàn tất: gán NgayHT, chuyển DaHoanThanh và tự động cộng slTon cho Thành phẩm theo đúng SLCanSX.")
    public ResponseEntity<ApiResponse<LenhSanXuatResponse>> hoanThanhSanXuat(
            @Parameter(description = "Mã lệnh sản xuất", example = "LSX01")
            @PathVariable String maLSX,
            @Valid @RequestBody(required = false) XacNhanNhanVienLenhRequest request) {
        LenhSanXuatResponse response = lenhSanXuatService.hoanThanhSanXuat(maLSX, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Xác nhận hoàn thành sản xuất và cộng tồn kho thành phẩm thành công"));
    }

    @PutMapping("/{maLSX}/huy")
    @Operation(summary = "Hủy lệnh sản xuất", description = "Quản lý hủy lệnh sản xuất khi còn ở trạng thái ChoTiepNhan và chưa có phiếu đề nghị xuất NVL chờ duyệt.")
    public ResponseEntity<ApiResponse<LenhSanXuatResponse>> huyLenh(
            @Parameter(description = "Mã lệnh sản xuất", example = "LSX02")
            @PathVariable String maLSX,
            @Valid @RequestBody(required = false) HuyLenhSanXuatRequest request) {
        LenhSanXuatResponse response = lenhSanXuatService.huyLenh(maLSX, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Đã hủy lệnh sản xuất thành công"));
    }
}
