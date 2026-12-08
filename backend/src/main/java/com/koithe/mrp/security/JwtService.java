package com.koithe.mrp.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    private final String jwtSecret;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationMs) {
        this.jwtSecret = jwtSecret;
        this.expirationMs = expirationMs;
    }

    public String taoToken(CustomUserDetails userDetails) {
        Date hienTai = new Date();
        Date hetHan = new Date(hienTai.getTime() + expirationMs);

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("maND", userDetails.getMaND())
                .claim("vaiTro", userDetails.getVaiTro())
                .claim("hoTen", userDetails.getHoTen())
                .issuedAt(hienTai)
                .expiration(hetHan)
                .signWith(layKhoaKy())
                .compact();
    }

    public String layTenDangNhap(String token) {
        return giaiMaClaims(token).getSubject();
    }

    public boolean tokenHopLe(String token, UserDetails userDetails) {
        Claims claims = giaiMaClaims(token);
        String tenDangNhap = claims.getSubject();
        Date hetHan = claims.getExpiration();
        return tenDangNhap != null
                && tenDangNhap.equals(userDetails.getUsername())
                && hetHan != null
                && hetHan.after(new Date());
    }

    public long layThoiGianHetHanMs() {
        return expirationMs;
    }

    private Claims giaiMaClaims(String token) {
        return Jwts.parser()
                .verifyWith(layKhoaKy())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey layKhoaKy() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }
}
