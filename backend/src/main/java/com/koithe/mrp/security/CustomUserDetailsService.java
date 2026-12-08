package com.koithe.mrp.security;

import com.koithe.mrp.entity.NguoiDung;
import com.koithe.mrp.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final NguoiDungRepository nguoiDungRepo;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String tenDangNhap = username == null ? "" : username.trim();
        NguoiDung nguoiDung = nguoiDungRepo.findByTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Không tìm thấy tài khoản với tên đăng nhập: " + tenDangNhap));
        return new CustomUserDetails(nguoiDung);
    }
}
