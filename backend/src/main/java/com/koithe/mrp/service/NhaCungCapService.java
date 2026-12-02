package com.koithe.mrp.service;

import com.koithe.mrp.dto.request.CapNhatNhaCungCapRequest;
import com.koithe.mrp.dto.request.TaoNhaCungCapRequest;
import com.koithe.mrp.dto.response.NhaCungCapResponse;
import com.koithe.mrp.entity.NhaCungCap;
import com.koithe.mrp.exception.DuplicateResourceException;
import com.koithe.mrp.exception.ResourceInUseException;
import com.koithe.mrp.exception.ResourceNotFoundException;
import com.koithe.mrp.repository.NhaCungCapRepository;
import com.koithe.mrp.repository.PhieuNhapKhoNvlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class NhaCungCapService {

    private final NhaCungCapRepository nhaCungCapRepo;
    private final PhieuNhapKhoNvlRepository phieuNhapKhoNvlRepo;

    @Transactional(readOnly = true)
    public List<NhaCungCapResponse> layDanhSach(String tuKhoa) {
        List<NhaCungCap> danhSach = (tuKhoa == null || tuKhoa.isBlank())
                ? nhaCungCapRepo.layTatCaSapXep()
                : nhaCungCapRepo.timKiemTheoTuKhoa(tuKhoa.trim());

        return danhSach.stream()
                .map(NhaCungCapResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public NhaCungCapResponse layChiTiet(String maNCC) {
        NhaCungCap entity = timTheoMaHoacBaoLoi(maNCC);
        return NhaCungCapResponse.fromEntity(entity);
    }

    @Transactional
    public NhaCungCapResponse taoMoi(TaoNhaCungCapRequest request) {
        String tenChuanHoa = request.getTenNCC().trim();

        // Kiểm tra trùng tên trước khi gọi sequence để tránh lãng phí số thứ tự
        if (nhaCungCapRepo.tonTaiTenNCC(tenChuanHoa)) {
            throw new DuplicateResourceException("Nhà cung cấp '" + tenChuanHoa + "' đã tồn tại trong hệ thống");
        }

        Long soThuTu = nhaCungCapRepo.laySoThuTuTiepTheo();
        String maMoi = String.format("NCC%02d", soThuTu);

        String emailChuanHoa = chuanHoaChuoiTuyChon(request.getEmail());
        NhaCungCap entity = NhaCungCap.builder()
                .maNCC(maMoi)
                .tenNCC(tenChuanHoa)
                .diaChi(chuanHoaChuoiTuyChon(request.getDiaChi()))
                .sdt(chuanHoaChuoiTuyChon(request.getSdt()))
                .email(emailChuanHoa != null ? emailChuanHoa.toLowerCase(Locale.ROOT) : null)
                .build();

        NhaCungCap daLuu = nhaCungCapRepo.save(entity);
        return NhaCungCapResponse.fromEntity(daLuu);
    }

    @Transactional
    public NhaCungCapResponse capNhat(String maNCC, CapNhatNhaCungCapRequest request) {
        NhaCungCap entity = timTheoMaHoacBaoLoi(maNCC);
        String tenChuanHoa = request.getTenNCC().trim();

        if (nhaCungCapRepo.tonTaiTenNCCKhacMa(tenChuanHoa, entity.getMaNCC())) {
            throw new DuplicateResourceException("Nhà cung cấp '" + tenChuanHoa + "' đã tồn tại trong hệ thống");
        }

        String emailChuanHoa = chuanHoaChuoiTuyChon(request.getEmail());
        entity.setTenNCC(tenChuanHoa);
        entity.setDiaChi(chuanHoaChuoiTuyChon(request.getDiaChi()));
        entity.setSdt(chuanHoaChuoiTuyChon(request.getSdt()));
        entity.setEmail(emailChuanHoa != null ? emailChuanHoa.toLowerCase(Locale.ROOT) : null);

        NhaCungCap daLuu = nhaCungCapRepo.save(entity);
        return NhaCungCapResponse.fromEntity(daLuu);
    }

    @Transactional
    public void xoa(String maNCC) {
        NhaCungCap entity = timTheoMaHoacBaoLoi(maNCC);
        String maChuanHoa = entity.getMaNCC();

        // Lớp 1 (Service): Kiểm tra trước chứng từ nhập kho đang tham chiếu để trả thông báo nghiệp vụ chi tiết
        if (phieuNhapKhoNvlRepo.existsByNhaCungCapMaNCC(maChuanHoa)) {
            throw new ResourceInUseException(
                    "Không thể xóa nhà cung cấp '" + entity.getTenNCC()
                            + "' vì đã phát sinh phiếu nhập kho NVL.");
        }

        nhaCungCapRepo.delete(entity);
        // Lớp 2 (DB): Flush ngay để kích hoạt kiểm tra ON DELETE RESTRICT của PostgreSQL (trả 409 qua GlobalExceptionHandler)
        nhaCungCapRepo.flush();
    }

    private NhaCungCap timTheoMaHoacBaoLoi(String maNCC) {
        String maChuanHoa = maNCC.trim();
        return nhaCungCapRepo.findById(maChuanHoa)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhà cung cấp với mã: " + maChuanHoa));
    }

    private String chuanHoaChuoiTuyChon(String giaTri) {
        return (giaTri == null || giaTri.isBlank()) ? null : giaTri.trim();
    }
}
