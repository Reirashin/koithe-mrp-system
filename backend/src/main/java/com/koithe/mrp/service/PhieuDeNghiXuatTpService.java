package com.koithe.mrp.service;

import com.koithe.mrp.constant.TrangThaiPhieuDeNghi;
import com.koithe.mrp.constant.VaiTroNguoiDung;
import com.koithe.mrp.dto.request.ChiTietPhieuDeNghiXuatTpRequest;
import com.koithe.mrp.dto.request.DuyetPhieuRequest;
import com.koithe.mrp.dto.request.TaoPhieuDeNghiXuatTpRequest;
import com.koithe.mrp.dto.request.TuChoiPhieuRequest;
import com.koithe.mrp.dto.response.ChiTietPhieuDeNghiXuatTpResponse;
import com.koithe.mrp.dto.response.PhieuDeNghiXuatTpResponse;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatTp;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatTpId;
import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.entity.PhieuDeNghiXuatTP;
import com.koithe.mrp.entity.ThanhPham;
import com.koithe.mrp.exception.BusinessRuleException;
import com.koithe.mrp.exception.DuplicateResourceException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.CtPhieuDeNghiXuatTpRepository;
import com.koithe.mrp.repository.PhieuDeNghiXuatTpRepository;
import com.koithe.mrp.repository.ThanhPhamRepository;
import com.koithe.mrp.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class PhieuDeNghiXuatTpService {

    private final PhieuDeNghiXuatTpRepository phieuDeNghiRepo;
    private final CtPhieuDeNghiXuatTpRepository ctPhieuDeNghiRepo;
    private final ThanhPhamRepository thanhPhamRepo;
    private final NguoiDungService nguoiDungService;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<PhieuDeNghiXuatTpResponse> layDanhSach(String trangThai) {
        String trangThaiChuan = (trangThai == null || trangThai.isBlank())
                ? null
                : chuanHoaTrangThai(trangThai.trim());

        List<PhieuDeNghiXuatTP> danhSach = phieuDeNghiRepo.locDanhSach(trangThaiChuan);
        if (danhSach.isEmpty()) {
            return List.of();
        }

        List<String> danhSachMaPhieu = danhSach.stream()
                .map(PhieuDeNghiXuatTP::getMaPdnTp)
                .toList();

        Map<String, List<ChiTietPhieuDeNghiXuatTpResponse>> mapChiTiet = ctPhieuDeNghiRepo
                .layTheoDanhSachMaPhieu(danhSachMaPhieu)
                .stream()
                .collect(Collectors.groupingBy(
                        ct -> ct.getId().getMaPdnTp(),
                        Collectors.mapping(ChiTietPhieuDeNghiXuatTpResponse::fromEntity, Collectors.toList())
                ));

        return danhSach.stream()
                .map(phieu -> PhieuDeNghiXuatTpResponse.of(
                        phieu, mapChiTiet.getOrDefault(phieu.getMaPdnTp(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public PhieuDeNghiXuatTpResponse layChiTiet(String maPdnTp) {
        String maChuanHoa = maPdnTp.trim();
        PhieuDeNghiXuatTP phieu = phieuDeNghiRepo.layChiTietTheoMa(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy phiếu đề nghị xuất thành phẩm với mã: " + maChuanHoa));

        List<ChiTietPhieuDeNghiXuatTpResponse> chiTiet = ctPhieuDeNghiRepo
                .layTheoDanhSachMaPhieu(List.of(phieu.getMaPdnTp()))
                .stream()
                .map(ChiTietPhieuDeNghiXuatTpResponse::fromEntity)
                .toList();

        return PhieuDeNghiXuatTpResponse.of(phieu, chiTiet);
    }

    @Transactional
    public PhieuDeNghiXuatTpResponse taoPhieu(TaoPhieuDeNghiXuatTpRequest request) {
        String maNguoiLap = securityUtils.xacDinhMaNguoiThucHien(request.getMaNguoiLap(), "maNguoiLap");
        NguoiDung nguoiLap = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiLap);
        if (!VaiTroNguoiDung.NHAN_VIEN.equals(nguoiLap.getVaiTro())) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản vai trò Nhân viên (NhanVien) mới được lập phiếu đề nghị xuất thành phẩm.");
        }

        Set<String> tapMaTP = new LinkedHashSet<>();
        for (ChiTietPhieuDeNghiXuatTpRequest dong : request.getChiTiet()) {
            String maTP = dong.getMaTP().trim();
            if (!tapMaTP.add(maTP)) {
                throw new DuplicateResourceException("Phiếu đề nghị xuất chứa thành phẩm bị trùng: " + maTP);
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

        // Kiểm tra tồn kho khả dụng ngay khi lập đề nghị (UC 6); chưa trừ tồn kho
        for (ChiTietPhieuDeNghiXuatTpRequest dong : request.getChiTiet()) {
            ThanhPham tp = mapTP.get(dong.getMaTP().trim());
            if (dong.getSlXuat() > tp.getSlTon()) {
                throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                        "Số lượng đề nghị xuất vượt quá tồn kho khả dụng của thành phẩm '" + tp.getTenTP()
                                + "' (đề nghị: " + dong.getSlXuat() + " " + tp.getDvt()
                                + ", tồn kho hiện tại: " + tp.getSlTon() + " " + tp.getDvt() + ").");
            }
        }

        String maPdnTp = String.format("PDN_TP%02d", phieuDeNghiRepo.laySoThuTuTiepTheo());
        PhieuDeNghiXuatTP phieuMoi = PhieuDeNghiXuatTP.builder()
                .maPdnTp(maPdnTp)
                .ngayLap(LocalDateTime.now())
                .ngayDuyet(null)
                .trangThai(TrangThaiPhieuDeNghi.CHO_DUYET)
                .lyDoTuChoi(null)
                .nguoiLap(nguoiLap)
                .nguoiDuyet(null)
                .build();
        phieuDeNghiRepo.save(phieuMoi);

        List<CtPhieuDeNghiXuatTp> danhSachChiTiet = new ArrayList<>();
        for (ChiTietPhieuDeNghiXuatTpRequest dong : request.getChiTiet()) {
            String maTP = dong.getMaTP().trim();
            CtPhieuDeNghiXuatTp ct = CtPhieuDeNghiXuatTp.builder()
                    .id(new CtPhieuDeNghiXuatTpId(maPdnTp, maTP))
                    .phieuDeNghiXuatTP(phieuMoi)
                    .thanhPham(mapTP.get(maTP))
                    .slXuat(dong.getSlXuat())
                    .build();
            danhSachChiTiet.add(ct);
        }

        ctPhieuDeNghiRepo.saveAll(danhSachChiTiet);
        ctPhieuDeNghiRepo.flush();

        return layChiTiet(maPdnTp);
    }

    @Transactional
    public PhieuDeNghiXuatTpResponse duyetPhieu(String maPdnTp, DuyetPhieuRequest request) {
        PhieuDeNghiXuatTP phieu = timVaKhoaPhieuHoacBaoLoi(maPdnTp);

        if (!TrangThaiPhieuDeNghi.CHO_DUYET.equals(phieu.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Phiếu đề nghị xuất thành phẩm '" + phieu.getMaPdnTp() + "' đang ở trạng thái '"
                            + phieu.getTrangThai() + "', không thể phê duyệt lại.");
        }

        String maGuiTrongBody = request != null ? request.getMaNguoiDuyet() : null;
        String maNguoiDuyet = securityUtils.xacDinhMaNguoiThucHien(maGuiTrongBody, "maNguoiDuyet");
        NguoiDung nguoiDuyet = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiDuyet);
        nguoiDungService.kiemTraQuyenQuanLy(nguoiDuyet, "phê duyệt phiếu xuất kho thành phẩm");

        List<CtPhieuDeNghiXuatTp> chiTietPhieu = ctPhieuDeNghiRepo.layTheoDanhSachMaPhieu(List.of(phieu.getMaPdnTp()));
        Set<String> tapMaTP = chiTietPhieu.stream()
                .map(ct -> ct.getId().getMaTP())
                .collect(Collectors.toCollection(TreeSet::new));

        Map<String, ThanhPham> mapTP = thanhPhamRepo.layVaKhoaTheoDanhSachMa(tapMaTP)
                .stream()
                .collect(Collectors.toMap(ThanhPham::getMaTP, Function.identity()));

        List<ThanhPham> tpCapNhat = new ArrayList<>();
        for (CtPhieuDeNghiXuatTp ct : chiTietPhieu) {
            ThanhPham tp = mapTP.get(ct.getId().getMaTP());
            Integer slTon = tp.getSlTon();
            Integer slXuat = ct.getSlXuat();

            if (slTon < slXuat) {
                throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                        "Không đủ tồn kho thành phẩm '" + tp.getTenTP()
                                + "' để xuất (cần xuất: " + slXuat + " " + tp.getDvt()
                                + ", tồn kho hiện tại: " + slTon + " " + tp.getDvt() + ").");
            }

            tp.setSlTon(slTon - slXuat);
            tpCapNhat.add(tp);
        }

        thanhPhamRepo.saveAll(tpCapNhat);

        phieu.setTrangThai(TrangThaiPhieuDeNghi.DA_DUYET);
        phieu.setNgayDuyet(LocalDateTime.now());
        phieu.setNguoiDuyet(nguoiDuyet);
        phieu.setLyDoTuChoi(null);

        phieuDeNghiRepo.save(phieu);
        phieuDeNghiRepo.flush();
        return layChiTiet(phieu.getMaPdnTp());
    }

    @Transactional
    public PhieuDeNghiXuatTpResponse tuChoiPhieu(String maPdnTp, TuChoiPhieuRequest request) {
        PhieuDeNghiXuatTP phieu = timVaKhoaPhieuHoacBaoLoi(maPdnTp);

        if (!TrangThaiPhieuDeNghi.CHO_DUYET.equals(phieu.getTrangThai())) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Phiếu đề nghị xuất thành phẩm '" + phieu.getMaPdnTp() + "' đang ở trạng thái '"
                            + phieu.getTrangThai() + "', không thể từ chối.");
        }

        String maNguoiDuyet = securityUtils.xacDinhMaNguoiThucHien(request.getMaNguoiDuyet(), "maNguoiDuyet");
        NguoiDung nguoiDuyet = nguoiDungService.timNguoiDungHoacBaoLoi(maNguoiDuyet);
        nguoiDungService.kiemTraQuyenQuanLy(nguoiDuyet, "từ chối phiếu xuất kho thành phẩm");

        phieu.setTrangThai(TrangThaiPhieuDeNghi.TU_CHOI);
        phieu.setNgayDuyet(LocalDateTime.now());
        phieu.setNguoiDuyet(nguoiDuyet);
        phieu.setLyDoTuChoi(request.getLyDoTuChoi().trim());

        phieuDeNghiRepo.save(phieu);
        phieuDeNghiRepo.flush();
        return layChiTiet(phieu.getMaPdnTp());
    }

    private PhieuDeNghiXuatTP timVaKhoaPhieuHoacBaoLoi(String maPdnTp) {
        String maChuanHoa = maPdnTp.trim();
        return phieuDeNghiRepo.layVaKhoaTheoMa(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy phiếu đề nghị xuất thành phẩm với mã: " + maChuanHoa));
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
