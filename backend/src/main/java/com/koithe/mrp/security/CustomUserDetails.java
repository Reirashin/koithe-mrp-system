package com.koithe.mrp.security;

import com.koithe.mrp.entity.NguoiDung;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final String maND;
    private final String tenDangNhap;
    private final String matKhauHash;
    private final String hoTen;
    private final String vaiTro;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(NguoiDung nguoiDung) {
        this.maND = nguoiDung.getMaND();
        this.tenDangNhap = nguoiDung.getTenDangNhap();
        this.matKhauHash = nguoiDung.getMatKhauHash();
        this.hoTen = nguoiDung.getHoTen();
        this.vaiTro = nguoiDung.getVaiTro();
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + nguoiDung.getVaiTro()));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return matKhauHash;
    }

    @Override
    public String getUsername() {
        return tenDangNhap;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
