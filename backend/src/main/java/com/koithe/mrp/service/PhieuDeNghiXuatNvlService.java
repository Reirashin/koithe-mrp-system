package com.koithe.mrp.service;

import com.koithe.mrp.constant.TrangThaiLenhSanXuat;
import com.koithe.mrp.constant.TrangThaiPhieuDeNghi;
import com.koithe.mrp.dto.request.ChiTietPhieuDeNghiXuatNvlRequest;
import com.koithe.mrp.dto.request.DuyetPhieuRequest;
import com.koithe.mrp.dto.request.TaoPhieuDeNghiXuatNvlRequest;
import com.koithe.mrp.dto.request.TuChoiPhieuRequest;
import com.koithe.mrp.dto.response.ChiTietPhieuDeNghiXuatNvlResponse;
import com.koithe.mrp.dto.response.PhieuDeNghiXuatNvlResponse;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvl;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvlId;
import com.koithe.mrp.entity.LenhSanXuat;
import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.entity.NguyenVatLieu;
import com.koithe.mrp.entity.PhieuDeNghiXuatNVL;
import com.koithe.mrp.exception.BusinessRuleException;
import com.koithe.mrp.exception.DuplicateResourceException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.CtPhieuDeNghiXuatNvlRepository;
import com.koithe.mrp.repository.LenhSanXuatRepository;
import com.koithe.mrp.repository.NguyenVatLieuRepository;
import com.koithe.mrp.repository.PhieuDeNghiXuatNvlRepository;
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
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PhieuDeNghiXuatNvlService {

    private final PhieuDeNghiXuatNvlRepository phieuDeNghiRepo;
    private final CtPhieuDeNghiXuatNvlRepository ctPhieuDeNghiRepo;
    private final LenhSanXuatRepository lenhSanXuatRepo;
    private final NguyenVatLieuRepository nguyenVatLieuRepo;
    private final NguoiDungService nguoiDungService;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<PhieuDeNghiXuatNvlResponse> layDanhSach(String trangThai, String maLSX) {
        String trangThaiChuan = (trangThai == null || trangThai.isBlank())
                ? null
                : chuanHoaTrangThai(trangThai.trim());
        String maLenhChuan = (maLSX == null || maLSX.isBlank())
                ? null
                : maLSX.trim();

        List<PhieuDeNghiXuatNVL> danhSach = phieuDeNghiRepo.locDanhSach(trangThaiChuan, maLenhChuan);
        if (danhSach.isEmpty()) {
            return List.of();
        }

        List<String> danhSachMaPhieu = danhSach.stream()
                .map(PhieuDeNghiXuatNVL::getMaPdnNvl)
                .toList();

        Map<String, List<ChiTietPhieuDeNghiXuatNvlResponse>> mapChiTiet = ctPhieuDeNghiRepo
                .layTheoDanhSachMaPhieu(danhSachMaPhieu)
                .stream()
                .collect(Collectors.groupingBy(
                        ct -> ct.getId().getMaPdnNvl(),
                        Collectors.mapping(ChiTietPhieuDeNghiXuatNvlResponse::fromEntity, Collectors.toList())
                ));

        return danhSach.stream()
                .map(phieu -> PhieuDeNghiXuatNvlResponse.of(
                        phieu, mapChiTiet.getOrDefault(phieu.getMaPdnNvl(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public PhieuDeNghiXuatNvlResponse layChiTiet(String maPdnNvl) {
        String maChuanHoa = maPdnNvl.trim();
        PhieuDeNghiXuatNVL phieu = phieuDeNghiRepo.layChiTietTheoMa(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy phiếu đề nghị xuất NVL với mã: " + maChuanHoa));

        List<ChiTietPhieuDeNghiXuatNvlResponse> chiTiet = ctPhieuDeNghiRepo
                .layTheoDanhSachMaPhieu(List.of(phieu.getMaPdnNvl()))
                .stream()
                .map(ChiTietPhieuDeNghiXuatNvlResponse::fromEntity)
                .toList();

        return PhieuDeNghiXuatNvlResponse.of(phieu, chiTiet);
    }

    @Transactional
    public PhieuDeNghiXuatNvlResponse taoPhieu(TaoPhieuDeNghiXuatNvlRequest request) {
        String maLSX = request.getMaLSX().trim();
        LenhSanXuat lenhSanXuat = lenhSanXuatRepo.layVaKhoaTheoMa(maLSX)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lệnh sản xuất với mã: " + maLSX));

        if (!TrangThaiLenhSanXuat.CHO_TIEP_NHAN.equals(lenhSanXuat.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + maLSX + "' đang ở trạng thái '" + lenhSanXuat.getTrangThai()
                            + "', chỉ được lập đề nghị xuất NVL khi lệnh đang ở trạng thái ChoTiepNhan.");
        }

        String maNguoiLap = securityUtils.xacDinhMaNguoiThucHien(request.getMaNguoiLap(), "maNguoiLap");
        NguoiDung nguoiLap = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiLap);
        if (!lenhSanXuat.getNguoiPhuTrach().getMaND().equals(nguoiLap.getMaND())) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN,
                    "Chỉ nhân viên phụ trách '" + lenhSanXuat.getNguoiPhuTrach().getHoTen()
                            + "' (" + lenhSanXuat.getNguoiPhuTrach().getMaND()
                            + ") mới được lập phiếu đề nghị xuất NVL cho lệnh '" + maLSX + "'.");
        }

        if (phieuDeNghiRepo.existsByLenhSanXuatMaLSXAndTrangThai(maLSX, TrangThaiPhieuDeNghi.CHO_DUYET)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + maLSX + "' đã có một phiếu đề nghị xuất NVL đang chờ duyệt.");
        }

        Set<String> tapMaNVL = new LinkedHashSet<>();
        for (ChiTietPhieuDeNghiXuatNvlRequest dong : request.getChiTiet()) {
            String maNVL = dong.getMaNVL().trim();
            if (!tapMaNVL.add(maNVL)) {
                throw new DuplicateResourceException("Phiếu đề nghị xuất chứa nguyên vật liệu bị trùng: " + maNVL);
            }
        }

        Map<String, NguyenVatLieu> mapNVL = nguyenVatLieuRepo.findAllById(tapMaNVL)
                .stream()
                .collect(Collectors.toMap(NguyenVatLieu::getMaNVL, Function.identity()));

        for (String maNVL : tapMaNVL) {
            if (!mapNVL.containsKey(maNVL)) {
                throw new ResourceNotFoundException("Không tìm thấy nguyên vật liệu với mã: " + maNVL);
            }
        }

        String maPdnNvl = String.format("PDN_NVL%02d", phieuDeNghiRepo.laySoThuTuTiepTheo());
        PhieuDeNghiXuatNVL phieuMoi = PhieuDeNghiXuatNVL.builder()
                .maPdnNvl(maPdnNvl)
                .ngayLap(LocalDateTime.now())
                .ngayDuyet(null)
                .trangThai(TrangThaiPhieuDeNghi.CHO_DUYET)
                .lyDoTuChoi(null)
                .lenhSanXuat(lenhSanXuat)
                .nguoiLap(nguoiLap)
                .nguoiDuyet(null)
                .build();
        phieuDeNghiRepo.save(phieuMoi);

        List<CtPhieuDeNghiXuatNvl> danhSachChiTiet = new ArrayList<>();
        for (ChiTietPhieuDeNghiXuatNvlRequest dong : request.getChiTiet()) {
            String maNVL = dong.getMaNVL().trim();
            CtPhieuDeNghiXuatNvl ct = CtPhieuDeNghiXuatNvl.builder()
                    .id(new CtPhieuDeNghiXuatNvlId(maPdnNvl, maNVL))
                    .phieuDeNghiXuatNVL(phieuMoi)
                    .nguyenVatLieu(mapNVL.get(maNVL))
                    .slXuat(dong.getSlXuat())
                    .build();
            danhSachChiTiet.add(ct);
        }

        ctPhieuDeNghiRepo.saveAll(danhSachChiTiet);
        ctPhieuDeNghiRepo.flush();

        return layChiTiet(maPdnNvl);
    }

    @Transactional
    public PhieuDeNghiXuatNvlResponse duyetPhieu(String maPdnNvl, DuyetPhieuRequest request) {
        PhieuDeNghiXuatNVL phieu = timVaKhoaPhieuHoacBaoLoi(maPdnNvl);

        if (!TrangThaiPhieuDeNghi.CHO_DUYET.equals(phieu.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Phiếu đề nghị xuất NVL '" + phieu.getMaPdnNvl() + "' đang ở trạng thái '"
                            + phieu.getTrangThai() + "', không thể phê duyệt lại.");
        }

        String maGuiTrongBody = request != null ? request.getMaNguoiDuyet() : null;
        String maNguoiDuyet = securityUtils.xacDinhMaNguoiThucHien(maGuiTrongBody, "maNguoiDuyet");
        NguoiDung nguoiDuyet = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiDuyet);
        nguoiDungService.kiemTraQuyenQuanLy(nguoiDuyet, "phê duyệt phiếu xuất kho NVL");

        String maLSX = phieu.getLenhSanXuat().getMaLSX();
        LenhSanXuat lenhSanXuat = lenhSanXuatRepo.layVaKhoaTheoMa(maLSX)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lệnh sản xuất với mã: " + maLSX));

        if (!TrangThaiLenhSanXuat.CHO_TIEP_NHAN.equals(lenhSanXuat.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Lệnh sản xuất '" + maLSX + "' hiện ở trạng thái '" + lenhSanXuat.getTrangThai()
                            + "', không còn ở ChoTiepNhan để xuất kho cấp phát.");
        }

        List<CtPhieuDeNghiXuatNvl> chiTietPhieu = ctPhieuDeNghiRepo.layTheoDanhSachMaPhieu(List.of(phieu.getMaPdnNvl()));
        Set<String> tapMaNVL = chiTietPhieu.stream()
                .map(ct -> ct.getId().getMaNVL())
                .collect(Collectors.toCollection(TreeSet::new));

        Map<String, NguyenVatLieu> mapNVL = nguyenVatLieuRepo.layVaKhoaTheoDanhSachMa(tapMaNVL)
                .stream()
                .collect(Collectors.toMap(NguyenVatLieu::getMaNVL, Function.identity()));

        // Kiểm tra tồn kho lưu trữ đủ trước khi thực hiện trừ kho
        List<NguyenVatLieu> nvlCapNhat = new ArrayList<>();
        for (CtPhieuDeNghiXuatNvl ct : chiTietPhieu) {
            NguyenVatLieu nvl = mapNVL.get(ct.getId().getMaNVL());
            BigDecimal slTon = nvl.getSlTon();
            BigDecimal slXuat = ct.getSlXuat();

            if (slTon.compareTo(slXuat) < 0) {
                throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                        "Không đủ tồn kho cho nguyên vật liệu '" + nvl.getTenNVL()
                                + "' (cần xuất: " + slXuat + " " + nvl.getDvt()
                                + ", tồn kho hiện tại: " + slTon + " " + nvl.getDvt() + ").");
            }

            nvl.setSlTon(slTon.subtract(slXuat));
            nvlCapNhat.add(nvl);
        }

        nguyenVatLieuRepo.saveAll(nvlCapNhat);

        phieu.setTrangThai(TrangThaiPhieuDeNghi.DA_DUYET);
        phieu.setNgayDuyet(LocalDateTime.now());
        phieu.setNguoiDuyet(nguoiDuyet);
        phieu.setLyDoTuChoi(null);
        phieuDeNghiRepo.save(phieu);

        lenhSanXuat.setTrangThai(TrangThaiLenhSanXuat.DANG_SAN_XUAT);
        lenhSanXuatRepo.save(lenhSanXuat);

        phieuDeNghiRepo.flush();
        return layChiTiet(phieu.getMaPdnNvl());
    }

    @Transactional
    public PhieuDeNghiXuatNvlResponse tuChoiPhieu(String maPdnNvl, TuChoiPhieuRequest request) {
        PhieuDeNghiXuatNVL phieu = timVaKhoaPhieuHoacBaoLoi(maPdnNvl);

        if (!TrangThaiPhieuDeNghi.CHO_DUYET.equals(phieu.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Phiếu đề nghị xuất NVL '" + phieu.getMaPdnNvl() + "' đang ở trạng thái '"
                            + phieu.getTrangThai() + "', không thể từ chối.");
        }

        String maNguoiDuyet = securityUtils.xacDinhMaNguoiThucHien(request.getMaNguoiDuyet(), "maNguoiDuyet");
        NguoiDung nguoiDuyet = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiDuyet);
        nguoiDungService.kiemTraQuyenQuanLy(nguoiDuyet, "từ chối phiếu xuất kho NVL");

        phieu.setTrangThai(TrangThaiPhieuDeNghi.TU_CHOI);
        phieu.setNgayDuyet(LocalDateTime.now());
        phieu.setNguoiDuyet(nguoiDuyet);
        phieu.setLyDoTuChoi(request.getLyDoTuChoi().trim());

        phieuDeNghiRepo.save(phieu);
        phieuDeNghiRepo.flush();
        return layChiTiet(phieu.getMaPdnNvl());
    }

    private PhieuDeNghiXuatNVL timVaKhoaPhieuHoacBaoLoi(String maPdnNvl) {
        String maChuanHoa = maPdnNvl.trim();
        return phieuDeNghiRepo.layVaKhoaTheoMa(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy phiếu đề nghị xuất NVL với mã: " + maChuanHoa));
    }

    private String chuanHoaTrangThai(String trangThai) {
        for (String hopLe : TrangThaiPhieuDeNghi.TAT_CA) {
            if (hopLe.equalsIgnoreCase(trangThai)) {
                return hopLe;
            }
        }
        throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                "Trạng thái phiếu đề nghị không hợp lệ: '" + trangThai
                        + "'. Các giá trị hợp lệ gồm: ChoDuyet, DaDuyet, TuChoi.");
    }
}
