package com.koithe.mrp.controller;

import com.koithe.mrp.dto.request.DuyetPhieuRequest;
import com.koithe.mrp.dto.request.TaoPhieuDeNghiXuatTpRequest;
import com.koithe.mrp.dto.request.TuChoiPhieuRequest;
import com.koithe.mrp.dto.response.ApiResponse;
import com.koithe.mrp.dto.response.PhieuDeNghiXuatTpResponse;
import com.koithe.mrp.service.PhieuDeNghiXuatTpService;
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
@RequestMapping("/api/phieu-de-nghi-xuat-tp")
@RequiredArgsConstructor
@Tag(name = "Phiếu đề nghị xuất Thành phẩm", description = "UC 6 & UC 7: API đề nghị và phê duyệt xuất kho thành phẩm (đơn tiệc / bàn giao ca)")
public class PhieuDeNghiXuatTpController {

    private final PhieuDeNghiXuatTpService phieuDeNghiXuatTpService;

    @GetMapping
    @Operation(summary = "Lấy danh sách phiếu đề nghị xuất TP", description = "Trả về danh sách phiếu đề nghị xuất thành phẩm (mới nhất trước); hỗ trợ lọc theo trạng thái.")
    public ResponseEntity<ApiResponse<List<PhieuDeNghiXuatTpResponse>>> layDanhSach(
            @Parameter(description = "Trạng thái cần lọc (ChoDuyet, DaDuyet, TuChoi)")
            @RequestParam(required = false) String trangThai) {
        List<PhieuDeNghiXuatTpResponse> danhSach = phieuDeNghiXuatTpService.layDanhSach(trangThai);
        return ResponseEntity.ok(ApiResponse.thanhCong(danhSach, "Lấy danh sách phiếu đề nghị xuất thành phẩm thành công"));
    }

    @GetMapping("/{maPdnTp}")
    @Operation(summary = "Xem chi tiết phiếu đề nghị xuất TP", description = "Lấy chi tiết phiếu đề nghị xuất thành phẩm kèm đối chiếu tồn kho khả dụng hiện tại.")
    public ResponseEntity<ApiResponse<PhieuDeNghiXuatTpResponse>> layChiTiet(
            @Parameter(description = "Mã phiếu đề nghị xuất thành phẩm", example = "PDN_TP01")
            @PathVariable String maPdnTp) {
        PhieuDeNghiXuatTpResponse response = phieuDeNghiXuatTpService.layChiTiet(maPdnTp);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Lấy chi tiết phiếu đề nghị xuất thành phẩm thành công"));
    }

    @PostMapping
    @Operation(summary = "Lập phiếu đề nghị xuất TP (UC 6)", description = "Nhân viên lập phiếu xin xuất kho thành phẩm; kiểm tra tồn kho khả dụng, trạng thái ChoDuyet và chưa trừ tồn kho.")
    public ResponseEntity<ApiResponse<PhieuDeNghiXuatTpResponse>> taoPhieu(
            @Valid @RequestBody TaoPhieuDeNghiXuatTpRequest request) {
        PhieuDeNghiXuatTpResponse response = phieuDeNghiXuatTpService.taoPhieu(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.taoMoi(response, "Lập phiếu đề nghị xuất thành phẩm thành công"));
    }

    @PutMapping("/{maPdnTp}/duyet")
    @Operation(summary = "Phê duyệt xuất kho TP (UC 7)", description = "Quản lý phê duyệt xuất kho thành phẩm: kiểm tra lại tồn kho và thực hiện trừ slTon của Thành phẩm.")
    public ResponseEntity<ApiResponse<PhieuDeNghiXuatTpResponse>> duyetPhieu(
            @Parameter(description = "Mã phiếu đề nghị xuất thành phẩm", example = "PDN_TP01")
            @PathVariable String maPdnTp,
            @Valid @RequestBody(required = false) DuyetPhieuRequest request) {
        PhieuDeNghiXuatTpResponse response = phieuDeNghiXuatTpService.duyetPhieu(maPdnTp, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Phê duyệt xuất kho thành phẩm thành công"));
    }

    @PutMapping("/{maPdnTp}/tu-choi")
    @Operation(summary = "Từ chối xuất kho TP (UC 7)", description = "Quản lý từ chối phiếu đề nghị xuất thành phẩm kèm lý do; tồn kho thành phẩm giữ nguyên.")
    public ResponseEntity<ApiResponse<PhieuDeNghiXuatTpResponse>> tuChoiPhieu(
            @Parameter(description = "Mã phiếu đề nghị xuất thành phẩm", example = "PDN_TP01")
            @PathVariable String maPdnTp,
            @Valid @RequestBody TuChoiPhieuRequest request) {
        PhieuDeNghiXuatTpResponse response = phieuDeNghiXuatTpService.tuChoiPhieu(maPdnTp, request);
        return ResponseEntity.ok(ApiResponse.thanhCong(response, "Đã từ chối phiếu đề nghị xuất thành phẩm"));
    }
}
