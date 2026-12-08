package com.koithe.mrp.service;

import com.koithe.mrp.dto.request.ChiTietPhieuNhapNvlRequest;
import com.koithe.mrp.dto.request.TaoPhieuNhapKhoNvlRequest;
import com.koithe.mrp.dto.response.ChiTietPhieuNhapNvlResponse;
import com.koithe.mrp.dto.response.PhieuNhapKhoNvlResponse;
import com.koithe.mrp.entity.CtPhieuNhapKhoNvl;
import com.koithe.mrp.entity.CtPhieuNhapKhoNvlId;
import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.entity.NguyenVatLieu;
import com.koithe.mrp.entity.NhaCungCap;
import com.koithe.mrp.entity.PhieuNhapKhoNVL;
import com.koithe.mrp.exception.DuplicateResourceException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.CtPhieuNhapKhoNvlRepository;
import com.koithe.mrp.repository.NguyenVatLieuRepository;
import com.koithe.mrp.repository.NhaCungCapRepository;
import com.koithe.mrp.repository.PhieuNhapKhoNvlRepository;
import com.koithe.mrp.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PhieuNhapKhoNvlService {

    private final PhieuNhapKhoNvlRepository phieuNhapRepo;
    private final CtPhieuNhapKhoNvlRepository ctPhieuNhapRepo;
    private final NhaCungCapRepository nhaCungCapRepo;
    private final NguyenVatLieuRepository nguyenVatLieuRepo;
    private final NguoiDungService nguoiDungService;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<PhieuNhapKhoNvlResponse> layDanhSach() {
        List<PhieuNhapKhoNVL> danhSachPhieu = phieuNhapRepo.layTatCaKemThongTin();
        if (danhSachPhieu.isEmpty()) {
            return List.of();
        }

        List<String> danhSachMaPN = danhSachPhieu.stream()
                .map(PhieuNhapKhoNVL::getMaPN)
                .toList();

        Map<String, List<ChiTietPhieuNhapNvlResponse>> mapChiTiet = ctPhieuNhapRepo
                .layTheoDanhSachMaPN(danhSachMaPN)
                .stream()
                .collect(Collectors.groupingBy(
                        ct -> ct.getId().getMaPN(),
                        Collectors.mapping(ChiTietPhieuNhapNvlResponse::fromEntity, Collectors.toList())
                ));

        return danhSachPhieu.stream()
                .map(phieu -> PhieuNhapKhoNvlResponse.of(
                        phieu, mapChiTiet.getOrDefault(phieu.getMaPN(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public PhieuNhapKhoNvlResponse layChiTiet(String maPN) {
        String maChuanHoa = maPN.trim();
        PhieuNhapKhoNVL phieu = phieuNhapRepo.layChiTietTheoMa(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phiếu nhập kho với mã: " + maChuanHoa));

        List<ChiTietPhieuNhapNvlResponse> chiTiet = ctPhieuNhapRepo
                .layTheoDanhSachMaPN(List.of(phieu.getMaPN()))
                .stream()
                .map(ChiTietPhieuNhapNvlResponse::fromEntity)
                .toList();

        return PhieuNhapKhoNvlResponse.of(phieu, chiTiet);
    }

    @Transactional
    public PhieuNhapKhoNvlResponse taoPhieuNhap(TaoPhieuNhapKhoNvlRequest request) {
        String maNCC = request.getMaNCC().trim();
        NhaCungCap nhaCungCap = nhaCungCapRepo.findById(maNCC)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp với mã: " + maNCC));

        String maNguoiLap = securityUtils.xacDinhMaNguoiThucHien(request.getMaNguoiLap(), "maNguoiLap");
        NguoiDung nguoiLap = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiLap);
        nguoiDungService.kiemTraQuyenQuanLy(nguoiLap, "lập phiếu nhập kho NVL");

        // Chặn trùng mã NVL ngay trong cùng phiếu nhập
        Set<String> tapMaNVL = new LinkedHashSet<>();
        for (ChiTietPhieuNhapNvlRequest dong : request.getChiTiet()) {
            String maNVL = dong.getMaNVL().trim();
            if (!tapMaNVL.add(maNVL)) {
                throw new DuplicateResourceException("Phiếu nhập kho chứa nguyên vật liệu bị trùng: " + maNVL);
            }
        }

        // Khóa bi quan theo thứ tự mã tăng dần để chống Race Condition khi cộng tồn kho
        Map<String, NguyenVatLieu> mapNVL = nguyenVatLieuRepo.layVaKhoaTheoDanhSachMa(tapMaNVL)
                .stream()
                .collect(Collectors.toMap(NguyenVatLieu::getMaNVL, Function.identity()));

        for (String maNVL : tapMaNVL) {
            if (!mapNVL.containsKey(maNVL)) {
                throw new ResourceNotFoundException("Không tìm thấy nguyên vật liệu với mã: " + maNVL);
            }
        }

        BigDecimal tongTien = BigDecimal.ZERO;
        for (ChiTietPhieuNhapNvlRequest dong : request.getChiTiet()) {
            BigDecimal thanhTien = dong.getSlNhap().multiply(dong.getDonGiaNhap());
            tongTien = tongTien.add(thanhTien);
        }
        tongTien = tongTien.setScale(2, RoundingMode.HALF_UP);

        String maPN = String.format("PN%02d", phieuNhapRepo.laySoThuTuTiepTheo());
        PhieuNhapKhoNVL phieuMoi = PhieuNhapKhoNVL.builder()
                .maPN(maPN)
                .ngayLap(LocalDateTime.now())
                .tongTien(tongTien)
                .nhaCungCap(nhaCungCap)
                .nguoiLap(nguoiLap)
                .build();
        phieuNhapRepo.save(phieuMoi);

        List<CtPhieuNhapKhoNvl> danhSachChiTiet = new ArrayList<>();
        List<NguyenVatLieu> nvlCanCapNhat = new ArrayList<>();
        for (ChiTietPhieuNhapNvlRequest dong : request.getChiTiet()) {
            String maNVL = dong.getMaNVL().trim();
            NguyenVatLieu nvl = mapNVL.get(maNVL);

            // Cộng tồn kho và cập nhật đơn giá nhập gần nhất theo quy ước đã chốt
            nvl.setSlTon(nvl.getSlTon().add(dong.getSlNhap()));
            nvl.setDonGiaNhap(dong.getDonGiaNhap());
            nvlCanCapNhat.add(nvl);

            CtPhieuNhapKhoNvl ct = CtPhieuNhapKhoNvl.builder()
                    .id(new CtPhieuNhapKhoNvlId(maPN, maNVL))
                    .phieuNhapKhoNVL(phieuMoi)
                    .nguyenVatLieu(nvl)
                    .slNhap(dong.getSlNhap())
                    .donGiaNhap(dong.getDonGiaNhap())
                    .build();
            danhSachChiTiet.add(ct);
        }

        nguyenVatLieuRepo.saveAll(nvlCanCapNhat);
        ctPhieuNhapRepo.saveAll(danhSachChiTiet);
        ctPhieuNhapRepo.flush();

        List<ChiTietPhieuNhapNvlResponse> chiTietResponse = danhSachChiTiet.stream()
                .map(ChiTietPhieuNhapNvlResponse::fromEntity)
                .toList();
        return PhieuNhapKhoNvlResponse.of(phieuMoi, chiTietResponse);
    }
}
