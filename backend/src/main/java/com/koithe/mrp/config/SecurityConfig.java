package com.koithe.mrp.config;

import com.koithe.mrp.constant.VaiTroNguoiDung;
import com.koithe.mrp.security.CustomAccessDeniedHandler;
import com.koithe.mrp.security.JwtAuthenticationEntryPoint;
import com.koithe.mrp.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;

    @Value("${app.security.enabled:true}")
    private boolean securityEnabled;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                );

        if (!securityEnabled) {
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
            return http.build();
        }

        String admin = VaiTroNguoiDung.ADMIN;
        String quanLy = VaiTroNguoiDung.QUAN_LY;
        String nhanVien = VaiTroNguoiDung.NHAN_VIEN;

        http.authorizeHttpRequests(auth -> auth
                // Public endpoints: Đăng nhập & Swagger UI
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()

                // Cá nhân đang đăng nhập
                .requestMatchers("/api/auth/me", "/api/auth/change-password").authenticated()

                // Người dùng: Admin & QuanLy được tra cứu; chỉ Admin được thêm/sửa/phân quyền/xóa
                .requestMatchers(HttpMethod.GET, "/api/nguoi-dung", "/api/nguoi-dung/**").hasAnyRole(admin, quanLy)
                .requestMatchers("/api/nguoi-dung/**").hasRole(admin)

                // Danh mục & Định mức BOM: Tất cả tài khoản được xem; QuanLy/Admin được sửa đổi
                .requestMatchers(HttpMethod.GET,
                        "/api/nguyen-vat-lieu/**",
                        "/api/thanh-pham/**",
                        "/api/nha-cung-cap/**",
                        "/api/cong-thuc-bom/**"
                ).authenticated()
                .requestMatchers(
                        "/api/nguyen-vat-lieu/**",
                        "/api/thanh-pham/**",
                        "/api/nha-cung-cap/**",
                        "/api/cong-thuc-bom/**"
                ).hasAnyRole(quanLy, admin)

                // Phiếu nhập kho NVL: Chỉ QuanLy & Admin
                .requestMatchers("/api/phieu-nhap-kho-nvl/**").hasAnyRole(quanLy, admin)

                // Lệnh sản xuất
                .requestMatchers(HttpMethod.GET, "/api/lenh-san-xuat/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/lenh-san-xuat").hasAnyRole(quanLy, admin)
                .requestMatchers(HttpMethod.PUT, "/api/lenh-san-xuat/*/huy").hasAnyRole(quanLy, admin)
                .requestMatchers(HttpMethod.PUT,
                        "/api/lenh-san-xuat/*/bat-dau",
                        "/api/lenh-san-xuat/*/hoan-thanh"
                ).hasRole(nhanVien)

                // Phiếu đề nghị xuất NVL & Xuất Thành phẩm
                .requestMatchers(HttpMethod.GET,
                        "/api/phieu-de-nghi-xuat-nvl/**",
                        "/api/phieu-de-nghi-xuat-tp/**"
                ).authenticated()
                .requestMatchers(HttpMethod.POST,
                        "/api/phieu-de-nghi-xuat-nvl",
                        "/api/phieu-de-nghi-xuat-tp"
                ).hasRole(nhanVien)
                .requestMatchers(HttpMethod.PUT,
                        "/api/phieu-de-nghi-xuat-nvl/*/duyet",
                        "/api/phieu-de-nghi-xuat-nvl/*/tu-choi",
                        "/api/phieu-de-nghi-xuat-tp/*/duyet",
                        "/api/phieu-de-nghi-xuat-tp/*/tu-choi"
                ).hasAnyRole(quanLy, admin)

                // Báo cáo thống kê: Chỉ QuanLy & Admin
                .requestMatchers("/api/bao-cao/**").hasAnyRole(quanLy, admin)

                // Mặc định mọi endpoint khác phải đăng nhập
                .anyRequest().authenticated()
        );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
