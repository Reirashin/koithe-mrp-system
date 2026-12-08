package com.koithe.mrp.service;

import com.koithe.mrp.constant.VaiTroNguoiDung;
import com.koithe.mrp.dto.request.CapNhatNguoiDungRequest;
import com.koithe.mrp.dto.request.DatLaiMatKhauRequest;
import com.koithe.mrp.dto.request.TaoNguoiDungRequest;
import com.koithe.mrp.dto.response.NguoiDungResponse;
import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.exception.BusinessRuleException;
import com.koithe.mrp.exception.DuplicateResourceException;
import com.koithe.mrp.exception.ResourceInUseException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.LenhSanXuatRepository;
import com.koithe.mrp.repository.NguoiDungRepository;
import com.koithe.mrp.repository.PhieuDeNghiXuatNvlRepository;
import com.koithe.mrp.repository.PhieuDeNghiXuatTpRepository;
import com.koithe.mrp.repository.PhieuNhapKhoNvlRepository;
import com.koithe.mrp.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NguoiDungService {

    private final NguoiDungRepository nguoiDungRepo;
    private final PhieuNhapKhoNvlRepository phieuNhapKhoNvlRepo;
    private final LenhSanXuatRepository lenhSanXuatRepo;
    private final PhieuDeNghiXuatNvlRepository phieuDeNghiXuatNvlRepo;
    private final PhieuDeNghiXuatTpRepository phieuDeNghiXuatTpRepo;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUtils securityUtils;

    @Transactional(readOnly = true)
    public List<NguoiDungResponse> layDanhSach(String vaiTro) {
        List<NguoiDung> danhSach;
        if (vaiTro == null || vaiTro.isBlank()) {
            danhSach = nguoiDungRepo.layTatCaSapXep();
        } else {
            String vaiTroChuan = chuanHoaVaiTro(vaiTro.trim());
            danhSach = nguoiDungRepo.layTheoVaiTro(vaiTroChuan);
        }

        return danhSach.stream()
                .map(NguoiDungResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public NguoiDungResponse layChiTiet(String maND) {
        return NguoiDungResponse.fromEntity(timNguoiDungHoacBaoLoi(maND));
    }

    @Transactional
    public NguoiDungResponse taoMoi(TaoNguoiDungRequest request) {
        String tenDangNhap = request.getTenDangNhap().trim();
        String vaiTroChuan = chuanHoaVaiTro(request.getVaiTro().trim());
        String hoTen = request.getHoTen().trim();
        String sdtChuan = chuanHoaChuoiTuyChon(request.getSdt());

        // Kiểm tra trùng tên đăng nhập trước khi gọi sequence để tránh lãng phí mã ND
        if (nguoiDungRepo.existsByTenDangNhapIgnoreCase(tenDangNhap)) {
            throw new DuplicateResourceException("Tên đăng nhập '" + tenDangNhap + "' đã tồn tại trong hệ thống.");
        }

        Long stt = nguoiDungRepo.laySoThuTuTiepTheo();
        String maND = String.format("ND%02d", stt);

        NguoiDung nguoiDung = NguoiDung.builder()
                .maND(maND)
                .tenDangNhap(tenDangNhap)
                .matKhauHash(passwordEncoder.encode(request.getMatKhau()))
                .hoTen(hoTen)
                .vaiTro(vaiTroChuan)
                .sdt(sdtChuan)
                .build();

        return NguoiDungResponse.fromEntity(nguoiDungRepo.save(nguoiDung));
    }

    @Transactional
    public NguoiDungResponse capNhat(String maND, CapNhatNguoiDungRequest request) {
        NguoiDung nguoiDung = timNguoiDungHoacBaoLoi(maND);
        String vaiTroChuan = chuanHoaVaiTro(request.getVaiTro().trim());

        String maNguoiDungHienTai = securityUtils.layMaNguoiDungHienTaiHoacNull();
        if (maNguoiDungHienTai != null
                && maNguoiDungHienTai.equals(nguoiDung.getMaND())
                && !VaiTroNguoiDung.ADMIN.equals(vaiTroChuan)) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Admin không thể tự hạ vai trò tài khoản của chính mình.");
        }

        nguoiDung.setHoTen(request.getHoTen().trim());
        nguoiDung.setVaiTro(vaiTroChuan);
        nguoiDung.setSdt(chuanHoaChuoiTuyChon(request.getSdt()));

        return NguoiDungResponse.fromEntity(nguoiDungRepo.save(nguoiDung));
    }

    @Transactional
    public void datLaiMatKhau(String maND, DatLaiMatKhauRequest request) {
        NguoiDung nguoiDung = timNguoiDungHoacBaoLoi(maND);
        nguoiDung.setMatKhauHash(passwordEncoder.encode(request.getMatKhauMoi()));
        nguoiDungRepo.save(nguoiDung);
    }

    @Transactional
    public void xoa(String maND) {
        NguoiDung nguoiDung = timNguoiDungHoacBaoLoi(maND);

        String maNguoiDungHienTai = securityUtils.layMaNguoiDungHienTaiHoacNull();
        if (maNguoiDungHienTai != null && maNguoiDungHienTai.equals(nguoiDung.getMaND())) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Không thể tự xóa tài khoản đang đăng nhập.");
        }

        // Lớp 1: Kiểm tra các bảng chứng từ đang tham chiếu đến người dùng
        List<String> bangThamChieu = new ArrayList<>();
        if (phieuNhapKhoNvlRepo.existsByNguoiLapMaND(nguoiDung.getMaND())) {
            bangThamChieu.add("phiếu nhập kho NVL");
        }
        if (lenhSanXuatRepo.existsByNguoiLapMaNDOrNguoiPhuTrachMaND(nguoiDung.getMaND(), nguoiDung.getMaND())) {
            bangThamChieu.add("lệnh sản xuất");
        }
        if (phieuDeNghiXuatNvlRepo.existsByNguoiLapMaNDOrNguoiDuyetMaND(nguoiDung.getMaND(), nguoiDung.getMaND())) {
            bangThamChieu.add("phiếu đề nghị xuất NVL");
        }
        if (phieuDeNghiXuatTpRepo.existsByNguoiLapMaNDOrNguoiDuyetMaND(nguoiDung.getMaND(), nguoiDung.getMaND())) {
            bangThamChieu.add("phiếu đề nghị xuất thành phẩm");
        }

        if (!bangThamChieu.isEmpty()) {
            throw new ResourceInUseException("Không thể xóa người dùng '" + nguoiDung.getHoTen()
                    + "' (" + nguoiDung.getMaND() + ") vì đang được tham chiếu bởi: "
                    + String.join(", ", bangThamChieu) + ".");
        }

        // Lớp 2: Xóa và flush ngay để kích hoạt ràng buộc ON DELETE RESTRICT ở PostgreSQL nếu có
        nguoiDungRepo.delete(nguoiDung);
        nguoiDungRepo.flush();
    }

    @Transactional(readOnly = true)
    public NguoiDung timNguoiDungHoacBaoLoi(String maND) {
        String maChuanHoa = maND.trim();
        return nguoiDungRepo.findById(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với mã: " + maChuanHoa));
    }

    public void kiemTraQuyenQuanLy(NguoiDung nguoiDung, String hanhDong) {
        if (!VaiTroNguoiDung.laQuanLyHoacAdmin(nguoiDung.getVaiTro())) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN,
                    "Tài khoản '" + nguoiDung.getHoTen() + "' (vai trò " + nguoiDung.getVaiTro()
                            + ") không có quyền " + hanhDong + ". Chỉ Quản lý hoặc Admin mới được thực hiện.");
        }
    }

    private String chuanHoaVaiTro(String vaiTro) {
        for (String giaTriHopLe : VaiTroNguoiDung.TAT_CA) {
            if (giaTriHopLe.equalsIgnoreCase(vaiTro)) {
                return giaTriHopLe;
            }
        }
        throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                "Vai trò không hợp lệ: '" + vaiTro + "'. Các giá trị hợp lệ gồm: Admin, QuanLy, NhanVien.");
    }

    private String chuanHoaChuoiTuyChon(String giaTri) {
        return (giaTri == null || giaTri.isBlank()) ? null : giaTri.trim();
    }
}
