package com.koithe.mrp.service;

import com.koithe.mrp.dto.request.CapNhatThanhPhamRequest;
import com.koithe.mrp.dto.request.TaoThanhPhamRequest;
import com.koithe.mrp.dto.response.ThanhPhamResponse;
import com.koithe.mrp.entity.ThanhPham;
import com.koithe.mrp.exception.DuplicateResourceException;
import com.koithe.mrp.exception.ResourceInUseException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.CongThucBomRepository;
import com.koithe.mrp.repository.CtLenhSanXuatRepository;
import com.koithe.mrp.repository.CtPhieuDeNghiXuatTpRepository;
import com.koithe.mrp.repository.ThanhPhamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ThanhPhamService {

    private final ThanhPhamRepository thanhPhamRepo;
    private final CongThucBomRepository congThucBomRepo;
    private final CtLenhSanXuatRepository ctLenhSanXuatRepo;
    private final CtPhieuDeNghiXuatTpRepository ctPhieuDeNghiXuatTpRepo;

    @Transactional(readOnly = true)
    public List<ThanhPhamResponse> layDanhSach(String tuKhoa) {
        List<ThanhPham> danhSach = (tuKhoa == null || tuKhoa.isBlank())
                ? thanhPhamRepo.layTatCaSapXep()
                : thanhPhamRepo.timKiemTheoTuKhoa(tuKhoa.trim());

        return danhSach.stream()
                .map(ThanhPhamResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ThanhPhamResponse layChiTiet(String maTP) {
        ThanhPham entity = timTheoMaHoacBaoLoi(maTP);
        return ThanhPhamResponse.fromEntity(entity);
    }

    @Transactional
    public ThanhPhamResponse taoMoi(TaoThanhPhamRequest request) {
        String tenChuanHoa = request.getTenTP().trim();
        String dvtChuanHoa = request.getDvt().trim().toLowerCase(Locale.ROOT);

        // Kiểm tra trùng tên trước khi gọi sequence để tránh lãng phí số thứ tự
        if (thanhPhamRepo.tonTaiTenTP(tenChuanHoa)) {
            throw new DuplicateResourceException("Thành phẩm '" + tenChuanHoa + "' đã tồn tại trong hệ thống");
        }

        Long soThuTu = thanhPhamRepo.laySoThuTuTiepTheo();
        String maMoi = String.format("TP%02d", soThuTu);

        ThanhPham entity = ThanhPham.builder()
                .maTP(maMoi)
                .tenTP(tenChuanHoa)
                .dvt(dvtChuanHoa)
                .slTon(0)
                .giaBan(request.getGiaBan())
                .build();

        ThanhPham daLuu = thanhPhamRepo.save(entity);
        return ThanhPhamResponse.fromEntity(daLuu);
    }

    @Transactional
    public ThanhPhamResponse capNhat(String maTP, CapNhatThanhPhamRequest request) {
        ThanhPham entity = timTheoMaHoacBaoLoi(maTP);

        String tenChuanHoa = request.getTenTP().trim();
        String dvtChuanHoa = request.getDvt().trim().toLowerCase(Locale.ROOT);

        if (thanhPhamRepo.tonTaiTenTPKhacMa(tenChuanHoa, entity.getMaTP())) {
            throw new DuplicateResourceException("Thành phẩm '" + tenChuanHoa + "' đã tồn tại trong hệ thống");
        }

        // Khóa tuyệt đối trường slTon: chỉ cập nhật thông tin danh mục
        entity.setTenTP(tenChuanHoa);
        entity.setDvt(dvtChuanHoa);
        entity.setGiaBan(request.getGiaBan());

        ThanhPham daLuu = thanhPhamRepo.save(entity);
        return ThanhPhamResponse.fromEntity(daLuu);
    }

    @Transactional
    public void xoa(String maTP) {
        ThanhPham entity = timTheoMaHoacBaoLoi(maTP);
        String maChuanHoa = entity.getMaTP();

        // Lớp 1 (Service): Kiểm tra trước các bảng đang tham chiếu để trả thông báo nghiệp vụ chi tiết
        List<String> nguonDangSuDung = new ArrayList<>();
        if (congThucBomRepo.existsByIdMaTP(maChuanHoa)) {
            nguonDangSuDung.add("công thức định mức (BOM)");
        }
        if (ctLenhSanXuatRepo.existsByIdMaTP(maChuanHoa)) {
            nguonDangSuDung.add("lệnh sản xuất");
        }
        if (ctPhieuDeNghiXuatTpRepo.existsByIdMaTP(maChuanHoa)) {
            nguonDangSuDung.add("phiếu đề nghị xuất thành phẩm");
        }
        if (!nguonDangSuDung.isEmpty()) {
            throw new ResourceInUseException(
                    "Không thể xóa thành phẩm '" + entity.getTenTP()
                            + "' vì đang được sử dụng trong: " + String.join(", ", nguonDangSuDung) + ".");
        }

        thanhPhamRepo.delete(entity);
        // Lớp 2 (DB): Flush ngay để kích hoạt kiểm tra ON DELETE RESTRICT của PostgreSQL (trả 409 qua GlobalExceptionHandler)
        thanhPhamRepo.flush();
    }

    private ThanhPham timTheoMaHoacBaoLoi(String maTP) {
        String maChuanHoa = maTP.trim();
        return thanhPhamRepo.findById(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành phẩm với mã: " + maChuanHoa));
    }
}
