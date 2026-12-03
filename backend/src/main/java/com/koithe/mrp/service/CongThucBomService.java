package com.koithe.mrp.service;

import com.koithe.mrp.dto.request.CapNhatCongThucBomRequest;
import com.koithe.mrp.dto.request.ThemNguyenLieuBomRequest;
import com.koithe.mrp.dto.response.ChiTietCongThucBomResponse;
import com.koithe.mrp.dto.response.ChiTietNhuCauNvlResponse;
import com.koithe.mrp.dto.response.CongThucBomResponse;
import com.koithe.mrp.dto.response.NhuCauNguyenVatLieuResponse;
import com.koithe.mrp.entity.CongThucBom;
import com.koithe.mrp.entity.CongThucBomId;
import com.koithe.mrp.entity.NguyenVatLieu;
import com.koithe.mrp.entity.ThanhPham;
import com.koithe.mrp.exception.DuplicateResourceException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.CongThucBomRepository;
import com.koithe.mrp.repository.NguyenVatLieuRepository;
import com.koithe.mrp.repository.ThanhPhamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CongThucBomService {

    private final CongThucBomRepository congThucBomRepo;
    private final ThanhPhamRepository thanhPhamRepo;
    private final NguyenVatLieuRepository nguyenVatLieuRepo;

    @Transactional(readOnly = true)
    public CongThucBomResponse layCongThuc(String maTP) {
        ThanhPham thanhPham = timThanhPhamHoacBaoLoi(maTP);
        List<ChiTietCongThucBomResponse> chiTiet = congThucBomRepo.layCongThucKemNvl(thanhPham.getMaTP())
                .stream()
                .map(ChiTietCongThucBomResponse::fromEntity)
                .toList();
        return CongThucBomResponse.of(thanhPham, chiTiet);
    }

    @Transactional
    public CongThucBomResponse capNhatCongThuc(String maTP, CapNhatCongThucBomRequest request) {
        ThanhPham thanhPham = timThanhPhamHoacBaoLoi(maTP);
        String maTPChuanHoa = thanhPham.getMaTP();

        // Kiểm tra trùng mã NVL ngay trong danh sách gửi lên
        Set<String> tapMaNVL = new LinkedHashSet<>();
        for (ThemNguyenLieuBomRequest item : request.getDanhSachNguyenLieu()) {
            String maNVL = item.getMaNVL().trim();
            if (!tapMaNVL.add(maNVL)) {
                throw new DuplicateResourceException(
                        "Danh sách công thức chứa nguyên vật liệu bị trùng: " + maNVL);
            }
        }

        // Nạp một lần toàn bộ NVL để tránh N+1 query và kiểm tra tồn tại
        Map<String, NguyenVatLieu> mapNVL = nguyenVatLieuRepo.findAllById(tapMaNVL)
                .stream()
                .collect(Collectors.toMap(NguyenVatLieu::getMaNVL, Function.identity()));

        for (String maNVL : tapMaNVL) {
            if (!mapNVL.containsKey(maNVL)) {
                throw new ResourceNotFoundException("Không tìm thấy nguyên vật liệu với mã: " + maNVL);
            }
        }

        // Xóa công thức cũ và flush trước khi chèn bộ công thức mới để tránh xung đột khóa chính
        congThucBomRepo.xoaTatCaTheoMaTP(maTPChuanHoa);
        congThucBomRepo.flush();

        List<CongThucBom> danhSachMoi = new ArrayList<>();
        for (ThemNguyenLieuBomRequest item : request.getDanhSachNguyenLieu()) {
            String maNVL = item.getMaNVL().trim();
            NguyenVatLieu nvl = mapNVL.get(maNVL);
            CongThucBom bom = CongThucBom.builder()
                    .id(new CongThucBomId(maTPChuanHoa, maNVL))
                    .thanhPham(thanhPham)
                    .nguyenVatLieu(nvl)
                    .slCanDung(item.getSlCanDung())
                    .build();
            danhSachMoi.add(bom);
        }

        List<CongThucBom> daLuu = congThucBomRepo.saveAll(danhSachMoi);
        congThucBomRepo.flush();

        List<ChiTietCongThucBomResponse> chiTiet = daLuu.stream()
                .sorted(Comparator.comparing(b -> b.getId().getMaNVL()))
                .map(ChiTietCongThucBomResponse::fromEntity)
                .toList();
        return CongThucBomResponse.of(thanhPham, chiTiet);
    }

    @Transactional
    public CongThucBomResponse themNguyenLieu(String maTP, ThemNguyenLieuBomRequest request) {
        ThanhPham thanhPham = timThanhPhamHoacBaoLoi(maTP);
        String maNVL = request.getMaNVL().trim();
        NguyenVatLieu nguyenVatLieu = timNguyenVatLieuHoacBaoLoi(maNVL);

        CongThucBomId id = new CongThucBomId(thanhPham.getMaTP(), nguyenVatLieu.getMaNVL());
        if (congThucBomRepo.existsById(id)) {
            throw new DuplicateResourceException(
                    "Nguyên vật liệu '" + nguyenVatLieu.getTenNVL() + "' đã có trong công thức của thành phẩm '"
                            + thanhPham.getTenTP() + "'.");
        }

        CongThucBom moi = CongThucBom.builder()
                .id(id)
                .thanhPham(thanhPham)
                .nguyenVatLieu(nguyenVatLieu)
                .slCanDung(request.getSlCanDung())
                .build();
        congThucBomRepo.save(moi);
        congThucBomRepo.flush();

        return layCongThuc(thanhPham.getMaTP());
    }

    @Transactional
    public void xoaNguyenLieu(String maTP, String maNVL) {
        ThanhPham thanhPham = timThanhPhamHoacBaoLoi(maTP);
        String maNVLChuanHoa = maNVL.trim();

        CongThucBomId id = new CongThucBomId(thanhPham.getMaTP(), maNVLChuanHoa);
        CongThucBom entity = congThucBomRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy nguyên vật liệu '" + maNVLChuanHoa
                                + "' trong công thức của thành phẩm '" + thanhPham.getMaTP() + "'."));

        congThucBomRepo.delete(entity);
        congThucBomRepo.flush();
    }

    @Transactional(readOnly = true)
    public NhuCauNguyenVatLieuResponse tinhNhuCau(String maTP, Integer soLuong) {
        ThanhPham thanhPham = timThanhPhamHoacBaoLoi(maTP);
        List<CongThucBom> congThuc = congThucBomRepo.layCongThucKemNvl(thanhPham.getMaTP());

        if (congThuc.isEmpty()) {
            throw new IllegalArgumentException(
                    "Thành phẩm '" + thanhPham.getTenTP() + "' chưa được thiết lập công thức định mức (BOM).");
        }

        BigDecimal heSo = BigDecimal.valueOf(soLuong);
        List<ChiTietNhuCauNvlResponse> chiTietNhuCau = new ArrayList<>();
        boolean duTatCa = true;

        for (CongThucBom dong : congThuc) {
            NguyenVatLieu nvl = dong.getNguyenVatLieu();
            BigDecimal tongCan = dong.getSlCanDung().multiply(heSo);
            BigDecimal slTon = nvl.getSlTon();
            BigDecimal slThieu = tongCan.compareTo(slTon) > 0
                    ? tongCan.subtract(slTon)
                    : BigDecimal.ZERO;
            boolean duTon = slThieu.compareTo(BigDecimal.ZERO) == 0;
            if (!duTon) {
                duTatCa = false;
            }

            chiTietNhuCau.add(ChiTietNhuCauNvlResponse.builder()
                    .maNVL(nvl.getMaNVL())
                    .tenNVL(nvl.getTenNVL())
                    .dvt(nvl.getDvt())
                    .slCanDungMotDonVi(dong.getSlCanDung())
                    .tongSLCanDung(tongCan)
                    .slTonHienTai(slTon)
                    .slThieu(slThieu)
                    .duTonKho(duTon)
                    .build());
        }

        return NhuCauNguyenVatLieuResponse.builder()
                .maTP(thanhPham.getMaTP())
                .tenTP(thanhPham.getTenTP())
                .soLuongSanXuat(soLuong)
                .duNguyenVatLieu(duTatCa)
                .chiTietNhuCau(chiTietNhuCau)
                .build();
    }

    private ThanhPham timThanhPhamHoacBaoLoi(String maTP) {
        String maChuanHoa = maTP.trim();
        return thanhPhamRepo.findById(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành phẩm với mã: " + maChuanHoa));
    }

    private NguyenVatLieu timNguyenVatLieuHoacBaoLoi(String maNVL) {
        String maChuanHoa = maNVL.trim();
        return nguyenVatLieuRepo.findById(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên vật liệu với mã: " + maChuanHoa));
    }
}
