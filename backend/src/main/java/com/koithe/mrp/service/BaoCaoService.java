package com.koithe.mrp.service;

import com.koithe.mrp.constant.LoaiKyBaoCao;
import com.koithe.mrp.dto.response.BaoCaoSanXuatXuatTonTpResponse;
import com.koithe.mrp.dto.response.BaoCaoXuatNhapTonNvlResponse;
import com.koithe.mrp.dto.response.ChiTietSanXuatXuatTonTpResponse;
import com.koithe.mrp.dto.response.ChiTietXuatNhapTonNvlResponse;
import com.koithe.mrp.dto.response.MocThongKeLuuKhoResponse;
import com.koithe.mrp.dto.response.ThongKeLuuKhoDinhKyResponse;
import com.koithe.mrp.dto.response.TongQuanLuuKhoResponse;
import com.koithe.mrp.entity.NguyenVatLieu;
import com.koithe.mrp.entity.ThanhPham;
import com.koithe.mrp.exception.BusinessRuleException;
import com.koithe.mrp.repository.CtLenhSanXuatRepository;
import com.koithe.mrp.repository.CtPhieuDeNghiXuatNvlRepository;
import com.koithe.mrp.repository.CtPhieuDeNghiXuatTpRepository;
import com.koithe.mrp.repository.CtPhieuNhapKhoNvlRepository;
import com.koithe.mrp.repository.NguyenVatLieuRepository;
import com.koithe.mrp.repository.ThanhPhamRepository;
import com.koithe.mrp.repository.projection.ThongKeTheoMocProjection;
import com.koithe.mrp.repository.projection.TongHopNhapNvlProjection;
import com.koithe.mrp.repository.projection.TongHopSanXuatTpProjection;
import com.koithe.mrp.repository.projection.TongHopXuatNvlProjection;
import com.koithe.mrp.repository.projection.TongHopXuatTpProjection;
import com.koithe.mrp.util.KhoangThoiGianBaoCao;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BaoCaoService {

    private final NguyenVatLieuRepository nguyenVatLieuRepo;
    private final ThanhPhamRepository thanhPhamRepo;
    private final CtPhieuNhapKhoNvlRepository ctPhieuNhapRepo;
    private final CtPhieuDeNghiXuatNvlRepository ctPhieuXuatNvlRepo;
    private final CtLenhSanXuatRepository ctLenhSanXuatRepo;
    private final CtPhieuDeNghiXuatTpRepository ctPhieuXuatTpRepo;

    @Transactional(readOnly = true)
    public BaoCaoXuatNhapTonNvlResponse baoCaoXuatNhapTonNvl(
            String loaiKy, Integer nam, Integer thang, Integer quy) {
        KhoangThoiGianBaoCao ky = KhoangThoiGianBaoCao.tuThamSo(loaiKy, nam, thang, quy);

        List<NguyenVatLieu> danhSachNvl = nguyenVatLieuRepo.layTatCaSapXep();
        Map<String, TongHopNhapNvlProjection> mapNhap = ctPhieuNhapRepo
                .tongHopNhapTheoKy(ky.getTuNgay(), ky.getDenNgay())
                .stream()
                .collect(Collectors.toMap(TongHopNhapNvlProjection::getMaNVL, Function.identity()));
        Map<String, TongHopXuatNvlProjection> mapXuat = ctPhieuXuatNvlRepo
                .tongHopXuatDaDuyetTheoKy(ky.getTuNgay(), ky.getDenNgay())
                .stream()
                .collect(Collectors.toMap(TongHopXuatNvlProjection::getMaNVL, Function.identity()));

        List<ChiTietXuatNhapTonNvlResponse> chiTiet = new ArrayList<>();
        BigDecimal tongGiaTriNhap = BigDecimal.ZERO;
        BigDecimal tongGiaTriTonCuoi = BigDecimal.ZERO;

        for (NguyenVatLieu nvl : danhSachNvl) {
            TongHopNhapNvlProjection nhap = mapNhap.get(nvl.getMaNVL());
            TongHopXuatNvlProjection xuat = mapXuat.get(nvl.getMaNVL());

            BigDecimal slNhapTrongKy = chuanHoaSoLuong(nhap != null ? nhap.getSlNhapTrongKy() : null);
            BigDecimal giaTriNhapTrongKy = chuanHoaTien(nhap != null ? nhap.getGiaTriNhapTrongKy() : null);
            BigDecimal slNhapSauKy = chuanHoaSoLuong(nhap != null ? nhap.getSlNhapSauKy() : null);

            BigDecimal slXuatTrongKy = chuanHoaSoLuong(xuat != null ? xuat.getSlXuatTrongKy() : null);
            BigDecimal slXuatSauKy = chuanHoaSoLuong(xuat != null ? xuat.getSlXuatSauKy() : null);

            // Công thức truy ngược từ tồn kho hiện tại về tồn cuối kỳ và tồn đầu kỳ
            BigDecimal tonCuoiKy = nvl.getSlTon()
                    .subtract(slNhapSauKy)
                    .add(slXuatSauKy)
                    .setScale(3, RoundingMode.HALF_UP);
            BigDecimal tonDauKy = tonCuoiKy
                    .subtract(slNhapTrongKy)
                    .add(slXuatTrongKy)
                    .setScale(3, RoundingMode.HALF_UP);

            BigDecimal giaTriTonCuoiKy = tonCuoiKy
                    .multiply(nvl.getDonGiaNhap())
                    .setScale(2, RoundingMode.HALF_UP);

            tongGiaTriNhap = tongGiaTriNhap.add(giaTriNhapTrongKy);
            tongGiaTriTonCuoi = tongGiaTriTonCuoi.add(giaTriTonCuoiKy);

            chiTiet.add(ChiTietXuatNhapTonNvlResponse.builder()
                    .maNVL(nvl.getMaNVL())
                    .tenNVL(nvl.getTenNVL())
                    .dvt(nvl.getDvt())
                    .tonDauKy(tonDauKy)
                    .slNhapTrongKy(slNhapTrongKy)
                    .giaTriNhapTrongKy(giaTriNhapTrongKy)
                    .slXuatTrongKy(slXuatTrongKy)
                    .tonCuoiKy(tonCuoiKy)
                    .donGiaHienTai(nvl.getDonGiaNhap())
                    .giaTriTonCuoiKy(giaTriTonCuoiKy)
                    .build());
        }

        return BaoCaoXuatNhapTonNvlResponse.builder()
                .loaiKy(ky.getLoaiKy())
                .nhanKy(ky.getNhanKy())
                .tuNgay(ky.getTuNgay())
                .denNgay(ky.getDenNgay())
                .tongSoMatHang(chiTiet.size())
                .tongGiaTriNhapTrongKy(tongGiaTriNhap.setScale(2, RoundingMode.HALF_UP))
                .tongGiaTriTonCuoiKy(tongGiaTriTonCuoi.setScale(2, RoundingMode.HALF_UP))
                .chiTiet(chiTiet)
                .build();
    }

    @Transactional(readOnly = true)
    public BaoCaoSanXuatXuatTonTpResponse baoCaoSanXuatXuatTonTp(
            String loaiKy, Integer nam, Integer thang, Integer quy) {
        KhoangThoiGianBaoCao ky = KhoangThoiGianBaoCao.tuThamSo(loaiKy, nam, thang, quy);

        List<ThanhPham> danhSachTp = thanhPhamRepo.layTatCaSapXep();
        Map<String, TongHopSanXuatTpProjection> mapSanXuat = ctLenhSanXuatRepo
                .tongHopSanXuatHoanThanhTheoKy(ky.getTuNgay(), ky.getDenNgay())
                .stream()
                .collect(Collectors.toMap(TongHopSanXuatTpProjection::getMaTP, Function.identity()));
        Map<String, TongHopXuatTpProjection> mapXuat = ctPhieuXuatTpRepo
                .tongHopXuatDaDuyetTheoKy(ky.getTuNgay(), ky.getDenNgay())
                .stream()
                .collect(Collectors.toMap(TongHopXuatTpProjection::getMaTP, Function.identity()));

        List<ChiTietSanXuatXuatTonTpResponse> chiTiet = new ArrayList<>();
        int tongLySanXuat = 0;
        int tongLyXuat = 0;
        int tongLyTonCuoi = 0;
        BigDecimal tongDoanhThu = BigDecimal.ZERO;
        BigDecimal tongGiaTriTonCuoi = BigDecimal.ZERO;

        for (ThanhPham tp : danhSachTp) {
            TongHopSanXuatTpProjection sx = mapSanXuat.get(tp.getMaTP());
            TongHopXuatTpProjection xuat = mapXuat.get(tp.getMaTP());

            int slSanXuatTrongKy = giaTriHoacKhong(sx != null ? sx.getSlSanXuatTrongKy() : null);
            int slSanXuatSauKy = giaTriHoacKhong(sx != null ? sx.getSlSanXuatSauKy() : null);
            int slXuatTrongKy = giaTriHoacKhong(xuat != null ? xuat.getSlXuatTrongKy() : null);
            int slXuatSauKy = giaTriHoacKhong(xuat != null ? xuat.getSlXuatSauKy() : null);

            int tonCuoiKy = tp.getSlTon() - slSanXuatSauKy + slXuatSauKy;
            int tonDauKy = tonCuoiKy - slSanXuatTrongKy + slXuatTrongKy;

            BigDecimal doanhThuTrongKy = tp.getGiaBan()
                    .multiply(BigDecimal.valueOf(slXuatTrongKy))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal giaTriTonCuoiKy = tp.getGiaBan()
                    .multiply(BigDecimal.valueOf(tonCuoiKy))
                    .setScale(2, RoundingMode.HALF_UP);

            tongLySanXuat += slSanXuatTrongKy;
            tongLyXuat += slXuatTrongKy;
            tongLyTonCuoi += tonCuoiKy;
            tongDoanhThu = tongDoanhThu.add(doanhThuTrongKy);
            tongGiaTriTonCuoi = tongGiaTriTonCuoi.add(giaTriTonCuoiKy);

            chiTiet.add(ChiTietSanXuatXuatTonTpResponse.builder()
                    .maTP(tp.getMaTP())
                    .tenTP(tp.getTenTP())
                    .dvt(tp.getDvt())
                    .tonDauKy(tonDauKy)
                    .slSanXuatTrongKy(slSanXuatTrongKy)
                    .slXuatTrongKy(slXuatTrongKy)
                    .tonCuoiKy(tonCuoiKy)
                    .giaBan(tp.getGiaBan())
                    .doanhThuUocTinhTrongKy(doanhThuTrongKy)
                    .giaTriTonCuoiKy(giaTriTonCuoiKy)
                    .build());
        }

        return BaoCaoSanXuatXuatTonTpResponse.builder()
                .loaiKy(ky.getLoaiKy())
                .nhanKy(ky.getNhanKy())
                .tuNgay(ky.getTuNgay())
                .denNgay(ky.getDenNgay())
                .tongSoMatHang(chiTiet.size())
                .tongLySanXuatTrongKy(tongLySanXuat)
                .tongLyXuatTrongKy(tongLyXuat)
                .tongLyTonCuoiKy(tongLyTonCuoi)
                .tongDoanhThuUocTinh(tongDoanhThu.setScale(2, RoundingMode.HALF_UP))
                .tongGiaTriTonCuoiKy(tongGiaTriTonCuoi.setScale(2, RoundingMode.HALF_UP))
                .chiTiet(chiTiet)
                .build();
    }

    @Transactional(readOnly = true)
    public ThongKeLuuKhoDinhKyResponse thongKeLuuKhoDinhKy(
            String loaiKy, Integer nam, Integer tuNam, Integer denNam) {
        String loaiKyChuan = LoaiKyBaoCao.chuanHoa(loaiKy);

        int mocBatDau;
        int mocKetThuc;
        Integer namApDung = null;
        Integer tuNamApDung = null;
        Integer denNamApDung = null;
        LocalDateTime tuNgay;
        LocalDateTime denNgay;

        if (LoaiKyBaoCao.NAM.equals(loaiKyChuan)) {
            int namHienTai = LocalDate.now().getYear();
            if (tuNam == null && denNam == null) {
                if (nam != null) {
                    tuNamApDung = nam;
                    denNamApDung = nam;
                } else {
                    denNamApDung = namHienTai;
                    tuNamApDung = namHienTai - 2;
                }
            } else {
                denNamApDung = denNam != null ? denNam : namHienTai;
                tuNamApDung = tuNam != null ? tuNam : denNamApDung - 2;
            }
            KhoangThoiGianBaoCao.kiemTraNamHopLe(tuNamApDung, "tuNam");
            KhoangThoiGianBaoCao.kiemTraNamHopLe(denNamApDung, "denNam");
            if (tuNamApDung > denNamApDung) {
                throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                        "Tham số 'tuNam' không được lớn hơn 'denNam'.");
            }
            if (denNamApDung - tuNamApDung > 20) {
                throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                        "Khoảng thống kê theo năm tối đa là 20 năm.");
            }
            mocBatDau = tuNamApDung;
            mocKetThuc = denNamApDung;
            tuNgay = LocalDateTime.of(tuNamApDung, 1, 1, 0, 0);
            denNgay = LocalDateTime.of(denNamApDung + 1, 1, 1, 0, 0);
        } else {
            KhoangThoiGianBaoCao.kiemTraNamHopLe(nam, "nam");
            namApDung = nam;
            mocBatDau = 1;
            mocKetThuc = LoaiKyBaoCao.THANG.equals(loaiKyChuan) ? 12 : 4;
            tuNgay = LocalDateTime.of(nam, 1, 1, 0, 0);
            denNgay = tuNgay.plusYears(1);
        }

        TongQuanLuuKhoResponse tongQuanHienTai = tinhTongQuanLuuKhoHienTai();

        Map<Integer, ThongKeTheoMocProjection> mapNhapNvl = chuyenSangMap(
                ctPhieuNhapRepo.thongKeNhapNvlTheoMoc(loaiKyChuan, tuNgay, denNgay));
        Map<Integer, ThongKeTheoMocProjection> mapXuatNvl = chuyenSangMap(
                ctPhieuXuatNvlRepo.thongKeXuatNvlTheoMoc(loaiKyChuan, tuNgay, denNgay));
        Map<Integer, ThongKeTheoMocProjection> mapSanXuatTp = chuyenSangMap(
                ctLenhSanXuatRepo.thongKeSanXuatTheoMoc(loaiKyChuan, tuNgay, denNgay));
        Map<Integer, ThongKeTheoMocProjection> mapXuatTp = chuyenSangMap(
                ctPhieuXuatTpRepo.thongKeXuatTpTheoMoc(loaiKyChuan, tuNgay, denNgay));

        List<MocThongKeLuuKhoResponse> thongKeTheoKy = new ArrayList<>();
        for (int moc = mocBatDau; moc <= mocKetThuc; moc++) {
            ThongKeTheoMocProjection nhapNvl = mapNhapNvl.get(moc);
            ThongKeTheoMocProjection xuatNvl = mapXuatNvl.get(moc);
            ThongKeTheoMocProjection sxTp = mapSanXuatTp.get(moc);
            ThongKeTheoMocProjection xuatTp = mapXuatTp.get(moc);

            thongKeTheoKy.add(MocThongKeLuuKhoResponse.builder()
                    .mocThoiGian(taoNhanMoc(loaiKyChuan, namApDung, moc))
                    .soPhieuNhapNVL(nhapNvl != null ? nhapNvl.getSoChungTu() : 0L)
                    .tongSLNhapNVL(chuanHoaSoLuong(nhapNvl != null ? nhapNvl.getTongSoLuong() : null))
                    .tongGiaTriNhapNVL(chuanHoaTien(nhapNvl != null ? nhapNvl.getTongGiaTri() : null))
                    .soPhieuXuatNVL(xuatNvl != null ? xuatNvl.getSoChungTu() : 0L)
                    .tongSLXuatNVL(chuanHoaSoLuong(xuatNvl != null ? xuatNvl.getTongSoLuong() : null))
                    .soLenhHoanThanh(sxTp != null ? sxTp.getSoChungTu() : 0L)
                    .tongLySanXuatTP(sxTp != null && sxTp.getTongSoLuong() != null ? sxTp.getTongSoLuong().intValue() : 0)
                    .soPhieuXuatTP(xuatTp != null ? xuatTp.getSoChungTu() : 0L)
                    .tongLyXuatTP(xuatTp != null && xuatTp.getTongSoLuong() != null ? xuatTp.getTongSoLuong().intValue() : 0)
                    .build());
        }

        return ThongKeLuuKhoDinhKyResponse.builder()
                .loaiKy(loaiKyChuan)
                .nam(namApDung)
                .tuNam(tuNamApDung)
                .denNam(denNamApDung)
                .tongQuanHienTai(tongQuanHienTai)
                .thongKeTheoKy(thongKeTheoKy)
                .build();
    }

    private TongQuanLuuKhoResponse tinhTongQuanLuuKhoHienTai() {
        List<NguyenVatLieu> danhSachNvl = nguyenVatLieuRepo.layTatCaSapXep();
        BigDecimal tongGiaTriNvl = BigDecimal.ZERO;
        int soNvlHetHang = 0;

        for (NguyenVatLieu nvl : danhSachNvl) {
            if (nvl.getSlTon().compareTo(BigDecimal.ZERO) == 0) {
                soNvlHetHang++;
            }
            tongGiaTriNvl = tongGiaTriNvl.add(nvl.getSlTon().multiply(nvl.getDonGiaNhap()));
        }

        List<ThanhPham> danhSachTp = thanhPhamRepo.layTatCaSapXep();
        int tongLyTpTon = 0;
        int soTpHetHang = 0;
        BigDecimal tongGiaTriTp = BigDecimal.ZERO;

        for (ThanhPham tp : danhSachTp) {
            if (tp.getSlTon() == 0) {
                soTpHetHang++;
            }
            tongLyTpTon += tp.getSlTon();
            tongGiaTriTp = tongGiaTriTp.add(tp.getGiaBan().multiply(BigDecimal.valueOf(tp.getSlTon())));
        }

        return TongQuanLuuKhoResponse.builder()
                .tongSoMatHangNVL(danhSachNvl.size())
                .tongGiaTriTonKhoNVL(tongGiaTriNvl.setScale(2, RoundingMode.HALF_UP))
                .soMatHangNvlHetHang(soNvlHetHang)
                .tongSoMatHangTP(danhSachTp.size())
                .tongSoLyThanhPhamTon(tongLyTpTon)
                .tongGiaTriTonKhoTP(tongGiaTriTp.setScale(2, RoundingMode.HALF_UP))
                .soMatHangTpHetHang(soTpHetHang)
                .build();
    }

    private Map<Integer, ThongKeTheoMocProjection> chuyenSangMap(List<ThongKeTheoMocProjection> danhSach) {
        return danhSach.stream()
                .collect(Collectors.toMap(ThongKeTheoMocProjection::getMocSo, Function.identity()));
    }

    private String taoNhanMoc(String loaiKy, Integer nam, int moc) {
        return switch (loaiKy) {
            case LoaiKyBaoCao.THANG -> "Tháng " + moc + "/" + nam;
            case LoaiKyBaoCao.QUY -> "Quý " + moc + "/" + nam;
            default -> "Năm " + moc;
        };
    }

    private BigDecimal chuanHoaSoLuong(BigDecimal giaTri) {
        return giaTri != null ? giaTri.setScale(3, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
    }

    private BigDecimal chuanHoaTien(BigDecimal giaTri) {
        return giaTri != null ? giaTri.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private int giaTriHoacKhong(Integer giaTri) {
        return giaTri != null ? giaTri : 0;
    }
}
