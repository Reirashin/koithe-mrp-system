package com.koithe.mrp.service;

import com.koithe.mrp.constant.VaiTroNguoiDung;
import com.koithe.mrp.dto.response.NguoiDungResponse;
import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.exception.BusinessRuleException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NguoiDungService {

    private final NguoiDungRepository nguoiDungRepo;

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
}
