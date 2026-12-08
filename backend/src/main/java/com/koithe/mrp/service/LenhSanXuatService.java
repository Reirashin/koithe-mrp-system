package com.koithe.mrp.service;

import com.koithe.mrp.constant.TrangThaiLenhSanXuat;
import com.koithe.mrp.constant.TrangThaiPhieuDeNghi;
import com.koithe.mrp.constant.VaiTroNguoiDung;
import com.koithe.mrp.dto.request.ChiTietLenhSanXuatRequest;
import com.koithe.mrp.dto.request.HuyLenhSanXuatRequest;
import com.koithe.mrp.dto.request.TaoLenhSanXuatRequest;
import com.koithe.mrp.dto.request.XacNhanNhanVienLenhRequest;
import com.koithe.mrp.dto.response.ChiTietLenhSanXuatResponse;
import com.koithe.mrp.dto.response.ChiTietNhuCauNvlLenhResponse;
import com.koithe.mrp.dto.response.LenhSanXuatResponse;
import com.koithe.mrp.dto.response.NhuCauNvlLenhSanXuatResponse;
import com.koithe.mrp.entity.CongThucBom;
import com.koithe.mrp.entity.CtLenhSanXuat;
import com.koithe.mrp.entity.CtLenhSanXuatId;
import com.koithe.mrp.entity.LenhSanXuat;
import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.entity.NguyenVatLieu;
import com.koithe.mrp.entity.ThanhPham;
import com.koithe.mrp.exception.BusinessRuleException;
import com.koithe.mrp.exception.DuplicateResourceException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.CongThucBomRepository;
import com.koithe.mrp.repository.CtLenhSanXuatRepository;
import com.koithe.mrp.repository.LenhSanXuatRepository;
import com.koithe.mrp.repository.PhieuDeNghiXuatNvlRepository;
import com.koithe.mrp.repository.ThanhPhamRepository;
import com.koithe.mrp.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LenhSanXuatService {

    private final LenhSanXuatRepository lenhSanXuatRepo;
    private final CtLenhSanXuatRepository ctLenhSanXuatRepo;
    private final ThanhPhamRepository thanhPhamRepo;
    private final CongThucBomRepository congThucBomRepo;
    private final PhieuDeNghiXuatNvlRepository phieuDeNghiXuatNvlRepo;
    private final NguoiDungService nguoiDungService;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<LenhSanXuatResponse> layDanhSach(String trangThai, String maNguoiPhuTrach) {
        String trangThaiChuan = (trangThai == null || trangThai.isBlank())
                ? null
                : chuanHoaTrangThai(trangThai.trim());
        String maNhanVienChuan = (maNguoiPhuTrach == null || maNguoiPhuTrach.isBlank())
                ? null
                : maNguoiPhuTrach.trim();

        List<LenhSanXuat> danhSachLenh = lenhSanXuatRepo.locDanhSach(trangThaiChuan, maNhanVienChuan);
        if (danhSachLenh.isEmpty()) {
            return List.of();
        }

        List<String> danhSachMaLSX = danhSachLenh.stream()
                .map(LenhSanXuat::getMaLSX)
                .toList();

        Map<String, List<ChiTietLenhSanXuatResponse>> mapChiTiet = ctLenhSanXuatRepo
                .layTheoDanhSachMaLSX(danhSachMaLSX)
                .stream()
                .collect(Collectors.groupingBy(
                        ct -> ct.getId().getMaLSX(),
                        Collectors.mapping(ChiTietLenhSanXuatResponse::fromEntity, Collectors.toList())
                ));

        return danhSachLenh.stream()
                .map(lsx -> LenhSanXuatResponse.of(
                        lsx, mapChiTiet.getOrDefault(lsx.getMaLSX(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public LenhSanXuatResponse layChiTiet(String maLSX) {
        LenhSanXuat lsx = timLenhHoacBaoLoi(maLSX);
        List<ChiTietLenhSanXuatResponse> chiTiet = ctLenhSanXuatRepo
                .layTheoDanhSachMaLSX(List.of(lsx.getMaLSX()))
                .stream()
                .map(ChiTietLenhSanXuatResponse::fromEntity)
                .toList();
        return LenhSanXuatResponse.of(lsx, chiTiet);
    }

    @Transactional(readOnly = true)
    public NhuCauNvlLenhSanXuatResponse tinhNhuCauNvl(String maLSX) {
        LenhSanXuat lsx = timLenhHoacBaoLoi(maLSX);
        List<CtLenhSanXuat> danhSachMon = ctLenhSanXuatRepo.layTheoDanhSachMaLSX(List.of(lsx.getMaLSX()));
        if (danhSachMon.isEmpty()) {
            throw new BusinessRuleException("Lệnh sản xuất '" + lsx.getMaLSX() + "' chưa có chi tiết thành phẩm.");
        }

        List<String> danhSachMaTP = danhSachMon.stream()
                .map(ct -> ct.getId().getMaTP())
                .toList();

        Map<String, List<CongThucBom>> bomTheoMon = congThucBomRepo
                .layCongThucTheoDanhSachMaTP(danhSachMaTP)
                .stream()
                .collect(Collectors.groupingBy(b -> b.getId().getMaTP()));

        // Cộng gộp tổng nhu cầu theo từng mã NVL (sắp xếp theo maNVL tăng dần bằng TreeMap)
        Map<String, BigDecimal> tongCanTheoMaNVL = new TreeMap<>();
        Map<String, NguyenVatLieu> nvlMap = new TreeMap<>();

        for (CtLenhSanXuat ct : danhSachMon) {
            String maTP = ct.getId().getMaTP();
            List<CongThucBom> bomMon = bomTheoMon.getOrDefault(maTP, List.of());
            if (bomMon.isEmpty()) {
                throw new BusinessRuleException(
                        "Thành phẩm '" + ct.getThanhPham().getTenTP() + "' chưa được thiết lập công thức định mức (BOM).");
            }

            BigDecimal heSo = BigDecimal.valueOf(ct.getSlCanSX());
            for (CongThucBom dongBom : bomMon) {
                NguyenVatLieu nvl = dongBom.getNguyenVatLieu();
                String maNVL = nvl.getMaNVL();
                BigDecimal luongCan = dongBom.getSlCanDung().multiply(heSo);

                tongCanTheoMaNVL.merge(maNVL, luongCan, BigDecimal::add);
                nvlMap.putIfAbsent(maNVL, nvl);
            }
        }

        List<ChiTietNhuCauNvlLenhResponse> chiTietNhuCau = new ArrayList<>();
        boolean duTatCa = true;

        for (Map.Entry<String, BigDecimal> entry : tongCanTheoMaNVL.entrySet()) {
            String maNVL = entry.getKey();
            BigDecimal tongCan = entry.getValue();
            NguyenVatLieu nvl = nvlMap.get(maNVL);
            BigDecimal slTon = nvl.getSlTon();
            BigDecimal slThieu = tongCan.compareTo(slTon) > 0
                    ? tongCan.subtract(slTon)
                    : BigDecimal.ZERO;
            boolean duTon = slThieu.compareTo(BigDecimal.ZERO) == 0;
            if (!duTon) {
                duTatCa = false;
            }

            chiTietNhuCau.add(ChiTietNhuCauNvlLenhResponse.builder()
                    .maNVL(maNVL)
                    .tenNVL(nvl.getTenNVL())
                    .dvt(nvl.getDvt())
                    .tongSLCanDung(tongCan)
                    .slTonHienTai(slTon)
                    .slThieu(slThieu)
                    .duTonKho(duTon)
                    .build());
        }

        return NhuCauNvlLenhSanXuatResponse.builder()
                .maLSX(lsx.getMaLSX())
                .trangThai(lsx.getTrangThai())
                .duNguyenVatLieu(duTatCa)
                .chiTietNhuCau(chiTietNhuCau)
                .build();
    }

    @Transactional
    public LenhSanXuatResponse taoLenh(TaoLenhSanXuatRequest request) {
        String maNguoiLap = securityUtils.xacDinhMaNguoiThucHien(request.getMaNguoiLap(), "maNguoiLap");
        NguoiDung nguoiLap = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiLap);
        nguoiDungService.kiemTraQuyenQuanLy(nguoiLap, "tạo lệnh sản xuất");

        NguoiDung nguoiPhuTrach = nguoiDungService.timNguoiDungHoacBaoLoi(request.getMaNguoiPhuTrach());
        if (!VaiTroNguoiDung.NHAN_VIEN.equals(nguoiPhuTrach.getVaiTro())) {
            throw new BusinessRuleException(
                    "Người phụ trách thực hiện lệnh sản xuất phải có vai trò Nhân viên ("
                            + VaiTroNguoiDung.NHAN_VIEN + ").");
        }

        // Chặn trùng mã thành phẩm ngay trong cùng lệnh sản xuất
        Set<String> tapMaTP = new LinkedHashSet<>();
        for (ChiTietLenhSanXuatRequest dong : request.getChiTiet()) {
            String maTP = dong.getMaTP().trim();
            if (!tapMaTP.add(maTP)) {
                throw new DuplicateResourceException("Lệnh sản xuất chứa thành phẩm bị trùng: " + maTP);
            }
        }

        Map<String, ThanhPham> mapTP = thanhPhamRepo.findAllById(tapMaTP)
                .stream()
                .collect(Collectors.toMap(ThanhPham::getMaTP, Function.identity()));

        for (String maTP : tapMaTP) {
            if (!mapTP.containsKey(maTP)) {
                throw new ResourceNotFoundException("Không tìm thấy thành phẩm với mã: " + maTP);
            }
        }

        // Chặn tạo lệnh cho món chưa có công thức định mức BOM
        Set<String> maTPCoBom = congThucBomRepo.layCongThucTheoDanhSachMaTP(tapMaTP)
                .stream()
                .map(b -> b.getId().getMaTP())
                .collect(Collectors.toSet());

        for (String maTP : tapMaTP) {
            if (!maTPCoBom.contains(maTP)) {
                throw new BusinessRuleException(
                        "Không thể tạo lệnh sản xuất vì thành phẩm '"
                                + mapTP.get(maTP).getTenTP() + "' (" + maTP + ") chưa có công thức định mức (BOM).");
            }
        }

        String maLSX = String.format("LSX%02d", lenhSanXuatRepo.laySoThuTuTiepTheo());
        LenhSanXuat lenhMoi = LenhSanXuat.builder()
                .maLSX(maLSX)
                .ngayLap(LocalDateTime.now())
                .ngayHT(null)
                .trangThai(TrangThaiLenhSanXuat.CHO_TIEP_NHAN)
                .nguoiLap(nguoiLap)
                .nguoiPhuTrach(nguoiPhuTrach)
                .build();
        lenhSanXuatRepo.save(lenhMoi);

        List<CtLenhSanXuat> danhSachChiTiet = new ArrayList<>();
        for (ChiTietLenhSanXuatRequest dong : request.getChiTiet()) {
            String maTP = dong.getMaTP().trim();
            CtLenhSanXuat ct = CtLenhSanXuat.builder()
                    .id(new CtLenhSanXuatId(maLSX, maTP))
                    .lenhSanXuat(lenhMoi)
                    .thanhPham(mapTP.get(maTP))
                    .slCanSX(dong.getSlCanSX())
                    .build();
            danhSachChiTiet.add(ct);
        }

        ctLenhSanXuatRepo.saveAll(danhSachChiTiet);
        ctLenhSanXuatRepo.flush();

        List<ChiTietLenhSanXuatResponse> chiTietResponse = danhSachChiTiet.stream()
                .map(ChiTietLenhSanXuatResponse::fromEntity)
                .toList();
        return LenhSanXuatResponse.of(lenhMoi, chiTietResponse);
    }

    @Transactional
    public LenhSanXuatResponse batDauSanXuat(String maLSX, XacNhanNhanVienLenhRequest request) {
        LenhSanXuat lsx = timVaKhoaLenhHoacBaoLoi(maLSX);

        if (!TrangThaiLenhSanXuat.CHO_TIEP_NHAN.equals(lsx.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + lsx.getMaLSX() + "' đang ở trạng thái '" + lsx.getTrangThai()
                            + "', chỉ lệnh ở trạng thái ChoTiepNhan mới có thể bắt đầu sản xuất.");
        }

        String maGuiTrongBody = request != null ? request.getMaNguoiThucHien() : null;
        String maNguoiThucHien = securityUtils.xacDinhMaNguoiThucHien(maGuiTrongBody, "maNguoiThucHien");
        NguoiDung nguoiThucHien = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiThucHien);
        if (!lsx.getNguoiPhuTrach().getMaND().equals(nguoiThucHien.getMaND())) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN,
                    "Chỉ nhân viên phụ trách '" + lsx.getNguoiPhuTrach().getHoTen()
                            + "' (" + lsx.getNguoiPhuTrach().getMaND() + ") mới được phép tiếp nhận bắt đầu lệnh này.");
        }

        if (phieuDeNghiXuatNvlRepo.existsByLenhSanXuatMaLSXAndTrangThai(
                lsx.getMaLSX(), TrangThaiPhieuDeNghi.CHO_DUYET)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + lsx.getMaLSX()
                            + "' đang có phiếu đề nghị xuất kho NVL chờ duyệt, không thể tự chuyển sang đang sản xuất.");
        }

        lsx.setTrangThai(TrangThaiLenhSanXuat.DANG_SAN_XUAT);
        lenhSanXuatRepo.save(lsx);
        lenhSanXuatRepo.flush();

        return layChiTiet(lsx.getMaLSX());
    }

    @Transactional
    public LenhSanXuatResponse hoanThanhSanXuat(String maLSX, XacNhanNhanVienLenhRequest request) {
        LenhSanXuat lsx = timVaKhoaLenhHoacBaoLoi(maLSX);

        if (!TrangThaiLenhSanXuat.DANG_SAN_XUAT.equals(lsx.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + lsx.getMaLSX() + "' đang ở trạng thái '" + lsx.getTrangThai()
                            + "', chỉ lệnh đang sản xuất (DangSanXuat) mới có thể xác nhận hoàn thành.");
        }

        String maGuiTrongBody = request != null ? request.getMaNguoiThucHien() : null;
        String maNguoiThucHien = securityUtils.xacDinhMaNguoiThucHien(maGuiTrongBody, "maNguoiThucHien");
        NguoiDung nguoiThucHien = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiThucHien);
        if (!lsx.getNguoiPhuTrach().getMaND().equals(nguoiThucHien.getMaND())) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN,
                    "Chỉ nhân viên phụ trách '" + lsx.getNguoiPhuTrach().getHoTen()
                            + "' (" + lsx.getNguoiPhuTrach().getMaND() + ") mới được phép nghiệm thu hoàn thành lệnh này.");
        }

        if (phieuDeNghiXuatNvlRepo.existsByLenhSanXuatMaLSXAndTrangThai(
                lsx.getMaLSX(), TrangThaiPhieuDeNghi.CHO_DUYET)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + lsx.getMaLSX() + "' vẫn còn phiếu đề nghị xuất kho NVL đang chờ duyệt.");
        }

        List<CtLenhSanXuat> danhSachMon = ctLenhSanXuatRepo.layTheoDanhSachMaLSX(List.of(lsx.getMaLSX()));
        Set<String> tapMaTP = danhSachMon.stream()
                .map(ct -> ct.getId().getMaTP())
                .collect(Collectors.toCollection(TreeSet::new));

        Map<String, ThanhPham> mapTP = thanhPhamRepo.layVaKhoaTheoDanhSachMa(tapMaTP)
                .stream()
                .collect(Collectors.toMap(ThanhPham::getMaTP, Function.identity()));

        List<ThanhPham> tpCapNhat = new ArrayList<>();
        for (CtLenhSanXuat ct : danhSachMon) {
            ThanhPham tp = mapTP.get(ct.getId().getMaTP());
            tp.setSlTon(tp.getSlTon() + ct.getSlCanSX());
            tpCapNhat.add(tp);
        }

        thanhPhamRepo.saveAll(tpCapNhat);

        lsx.setTrangThai(TrangThaiLenhSanXuat.DA_HOAN_THANH);
        lsx.setNgayHT(LocalDateTime.now());
        lenhSanXuatRepo.save(lsx);
        lenhSanXuatRepo.flush();

        return layChiTiet(lsx.getMaLSX());
    }

    @Transactional
    public LenhSanXuatResponse huyLenh(String maLSX, HuyLenhSanXuatRequest request) {
        LenhSanXuat lsx = timVaKhoaLenhHoacBaoLoi(maLSX);

        if (!TrangThaiLenhSanXuat.CHO_TIEP_NHAN.equals(lsx.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + lsx.getMaLSX() + "' đang ở trạng thái '" + lsx.getTrangThai()
                            + "', chỉ lệnh chưa thực hiện (ChoTiepNhan) mới được phép hủy.");
        }

        String maGuiTrongBody = request != null ? request.getMaNguoiHuy() : null;
        String maNguoiHuy = securityUtils.xacDinhMaNguoiThucHien(maGuiTrongBody, "maNguoiHuy");
        NguoiDung nguoiHuy = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiHuy);
        nguoiDungService.kiemTraQuyenQuanLy(nguoiHuy, "hủy lệnh sản xuất");

        if (phieuDeNghiXuatNvlRepo.existsByLenhSanXuatMaLSXAndTrangThai(
                lsx.getMaLSX(), TrangThaiPhieuDeNghi.CHO_DUYET)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + lsx.getMaLSX()
                            + "' đang có phiếu đề nghị xuất NVL chờ duyệt, vui lòng xử lý phiếu trước khi hủy lệnh.");
        }

        lsx.setTrangThai(TrangThaiLenhSanXuat.DA_HUY);
        lenhSanXuatRepo.save(lsx);
        lenhSanXuatRepo.flush();

        return layChiTiet(lsx.getMaLSX());
    }

    private LenhSanXuat timLenhHoacBaoLoi(String maLSX) {
        String maChuanHoa = maLSX.trim();
        return lenhSanXuatRepo.layChiTietTheoMa(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lệnh sản xuất với mã: " + maChuanHoa));
    }

    private LenhSanXuat timVaKhoaLenhHoacBaoLoi(String maLSX) {
        String maChuanHoa = maLSX.trim();
        return lenhSanXuatRepo.layVaKhoaTheoMa(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lệnh sản xuất với mã: " + maChuanHoa));
    }

    private String chuanHoaTrangThai(String trangThai) {
        for (String hopLe : TrangThaiLenhSanXuat.TAT_CA) {
            if (hopLe.equalsIgnoreCase(trangThai)) {
                return hopLe;
            }
        }
        throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                "Trạng thái lệnh sản xuất không hợp lệ: '" + trangThai
                        + "'. Các giá trị hợp lệ gồm: ChoTiepNhan, DangSanXuat, DaHoanThanh, DaHuy.");
    }
}
