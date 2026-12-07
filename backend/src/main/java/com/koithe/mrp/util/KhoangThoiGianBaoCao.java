package com.koithe.mrp.util;

import com.koithe.mrp.constant.LoaiKyBaoCao;
import com.koithe.mrp.exception.BusinessRuleException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class KhoangThoiGianBaoCao {

    private static final int NAM_TOI_THIEU = 2000;
    private static final int NAM_TOI_DA = 2100;

    private final String loaiKy;
    private final String nhanKy;
    private final LocalDateTime tuNgay;
    private final LocalDateTime denNgay;

    /**
     * Quy đổi tham số lọc kỳ (THANG / QUY / NAM) thành khoảng nửa mở [tuNgay, denNgay).
     */
    public static KhoangThoiGianBaoCao tuThamSo(String loaiKy, Integer nam, Integer thang, Integer quy) {
        String loaiKyChuan = LoaiKyBaoCao.chuanHoa(loaiKy);
        kiemTraNamHopLe(nam, "nam");

        return switch (loaiKyChuan) {
            case LoaiKyBaoCao.THANG -> {
                if (thang == null || thang < 1 || thang > 12) {
                    throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                            "Khi chọn loại kỳ THANG, bắt buộc truyền 'thang' từ 1 đến 12.");
                }
                LocalDateTime tuNgay = LocalDateTime.of(nam, thang, 1, 0, 0);
                yield new KhoangThoiGianBaoCao(
                        loaiKyChuan,
                        "Tháng " + thang + "/" + nam,
                        tuNgay,
                        tuNgay.plusMonths(1)
                );
            }
            case LoaiKyBaoCao.QUY -> {
                if (quy == null || quy < 1 || quy > 4) {
                    throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                            "Khi chọn loại kỳ QUY, bắt buộc truyền 'quy' từ 1 đến 4.");
                }
                int thangDauQuy = (quy - 1) * 3 + 1;
                LocalDateTime tuNgay = LocalDateTime.of(nam, thangDauQuy, 1, 0, 0);
                yield new KhoangThoiGianBaoCao(
                        loaiKyChuan,
                        "Quý " + quy + "/" + nam,
                        tuNgay,
                        tuNgay.plusMonths(3)
                );
            }
            case LoaiKyBaoCao.NAM -> {
                LocalDateTime tuNgay = LocalDateTime.of(nam, 1, 1, 0, 0);
                yield new KhoangThoiGianBaoCao(
                        loaiKyChuan,
                        "Năm " + nam,
                        tuNgay,
                        tuNgay.plusYears(1)
                );
            }
            default -> throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Loại kỳ báo cáo không hợp lệ: " + loaiKy);
        };
    }

    public static void kiemTraNamHopLe(Integer nam, String tenThamSo) {
        if (nam == null || nam < NAM_TOI_THIEU || nam > NAM_TOI_DA) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Tham số '" + tenThamSo + "' phải nằm trong khoảng từ "
                            + NAM_TOI_THIEU + " đến " + NAM_TOI_DA + ".");
        }
    }
}
