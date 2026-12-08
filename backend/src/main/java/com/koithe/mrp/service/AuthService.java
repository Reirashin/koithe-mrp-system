package com.koithe.mrp.service;

import com.koithe.mrp.dto.request.DangNhapRequest;
import com.koithe.mrp.dto.request.DoiMatKhauRequest;
import com.koithe.mrp.dto.response.DangNhapResponse;
import com.koithe.mrp.dto.response.NguoiDungResponse;
import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.exception.BusinessRuleException;
import com.koithe.mrp.repository.NguoiDungRepository;
import com.koithe.mrp.security.CustomUserDetails;
import com.koithe.mrp.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final NguoiDungRepository nguoiDungRepo;
    private final NguoiDungService nguoiDungService;

    @Transactional(readOnly = true)
    public DangNhapResponse dangNhap(DangNhapRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getTenDangNhap().trim(),
                        request.getMatKhau()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String accessToken = jwtService.taoToken(userDetails);
        NguoiDung nguoiDung = nguoiDungService.timNguoiDungHoacBaoLoi(userDetails.getMaND());

        return DangNhapResponse.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresIn(jwtService.layThoiGianHetHanMs())
                .nguoiDung(NguoiDungResponse.fromEntity(nguoiDung))
                .build();
    }

    @Transactional(readOnly = true)
    public NguoiDungResponse layThongTinToi() {
        CustomUserDetails hienTai = layNguoiDungDangNhap();
        NguoiDung entity = nguoiDungService.timNguoiDungHoacBaoLoi(hienTai.getMaND());
        return NguoiDungResponse.fromEntity(entity);
    }

    @Transactional
    public void doiMatKhau(DoiMatKhauRequest request) {
        CustomUserDetails hienTai = layNguoiDungDangNhap();
        NguoiDung entity = nguoiDungService.timNguoiDungHoacBaoLoi(hienTai.getMaND());

        if (!passwordEncoder.matches(request.getMatKhauCu(), entity.getMatKhauHash())) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Mật khẩu hiện tại không chính xác.");
        }
        if (request.getMatKhauMoi().equals(request.getMatKhauCu())) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Mật khẩu mới phải khác mật khẩu hiện tại.");
        }

        entity.setMatKhauHash(passwordEncoder.encode(request.getMatKhauMoi()));
        nguoiDungRepo.save(entity);
    }

    private CustomUserDetails layNguoiDungDangNhap() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new BusinessRuleException(HttpStatus.UNAUTHORIZED,
                    "Không xác định được phiên đăng nhập hiện tại. Vui lòng đăng nhập với Bearer Token.");
        }
        return userDetails;
    }
}
