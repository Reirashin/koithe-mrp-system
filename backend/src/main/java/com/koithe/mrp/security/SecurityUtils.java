package com.koithe.mrp.security;

import com.koithe.mrp.exception.BusinessRuleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    @Value("${app.security.enabled:true}")
    private boolean securityEnabled;

    public String layMaNguoiDungHienTaiHoacNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
            return userDetails.getMaND();
        }
        return null;
    }

    /**
     * Khi bật Security: tự động lấy mã người dùng từ JWT và chặn giả mạo nếu body gửi khác người đăng nhập.
     * Khi tắt Security (dev mode): yêu cầu và đọc trực tiếp từ JSON body như Phase 4.
     */
    public String xacDinhMaNguoiThucHien(String maGuiTrongBody, String tenTruong) {
        String maBody = (maGuiTrongBody == null || maGuiTrongBody.isBlank()) ? null : maGuiTrongBody.trim();

        if (!securityEnabled) {
            if (maBody == null) {
                throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                        "Trường '" + tenTruong + "' không được để trống khi tắt chế độ bảo mật.");
            }
            return maBody;
        }

        String maDangNhap = layMaNguoiDungHienTaiHoacNull();
        if (maDangNhap == null) {
            throw new BusinessRuleException(HttpStatus.UNAUTHORIZED,
                    "Không xác định được phiên đăng nhập hiện tại. Vui lòng đăng nhập với Bearer Token.");
        }

        if (maBody != null && !maBody.equals(maDangNhap)) {
            throw new BusinessRuleException(HttpStatus.FORBIDDEN,
                    "Không được phép thực hiện thao tác thay cho tài khoản '" + maBody + "'.");
        }
        return maDangNhap;
    }
}
