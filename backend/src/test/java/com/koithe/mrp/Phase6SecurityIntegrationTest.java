package com.koithe.mrp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Phase6SecurityIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private HttpResponse<String> send(String method, String path, String token, Object body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path));

        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }

        if (body != null) {
            String json = objectMapper.writeValueAsString(body);
            builder.header("Content-Type", "application/json");
            builder.method(method, HttpRequest.BodyPublishers.ofString(json));
        } else {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        return httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    private String login(String tenDangNhap, String matKhau) throws Exception {
        HttpResponse<String> resp = send("POST", "/api/auth/login", null,
                Map.of("tenDangNhap", tenDangNhap, "matKhau", matKhau));
        assertEquals(200, resp.statusCode(), "Đăng nhập thất bại cho " + tenDangNhap + ": " + resp.body());
        JsonNode root = objectMapper.readTree(resp.body());
        String token = root.path("data").path("accessToken").asString();
        assertFalse(token.isBlank());
        return token;
    }

    @Test
    void kiemThuToanBoLuongBaoMatVaPhanQuyenPhase6() throws Exception {
        String createdMaND = null;
        try {
            // 1. Public Swagger & chặn request chưa đăng nhập -> 401 ApiResponse
            HttpResponse<String> docsResp = send("GET", "/v3/api-docs", null, null);
            assertEquals(200, docsResp.statusCode());

            HttpResponse<String> unauthResp = send("GET", "/api/nguoi-dung", null, null);
            assertEquals(401, unauthResp.statusCode());
            assertEquals(401, objectMapper.readTree(unauthResp.body()).path("status").asInt());

            // 2. Đăng nhập sai mật khẩu -> 401
            HttpResponse<String> badLogin = send("POST", "/api/auth/login", null,
                    Map.of("tenDangNhap", "admin", "matKhau", "sai_mk"));
            assertEquals(401, badLogin.statusCode());

            // 3. Đăng nhập 3 vai trò
            String adminToken = login("admin", "123456");
            String qlToken = login("huy.ql", "123456");
            String nvToken = login("phat.nv", "123456");

            // 4. GET /api/auth/me & PUT /api/auth/change-password
            HttpResponse<String> meResp = send("GET", "/api/auth/me", adminToken, null);
            assertEquals(200, meResp.statusCode());
            JsonNode meData = objectMapper.readTree(meResp.body()).path("data");
            assertEquals("ND01", meData.path("maND").asString());
            assertEquals("Admin", meData.path("vaiTro").asString());

            HttpResponse<String> chgResp = send("PUT", "/api/auth/change-password", nvToken,
                    Map.of("matKhauCu", "123456", "matKhauMoi", "654321"));
            assertEquals(200, chgResp.statusCode());

            String nvNewToken = login("phat.nv", "654321");
            HttpResponse<String> revertResp = send("PUT", "/api/auth/change-password", nvNewToken,
                    Map.of("matKhauCu", "654321", "matKhauMoi", "123456"));
            assertEquals(200, revertResp.statusCode());

            // 5. Ma trận phân quyền (Admin kế thừa toàn bộ quyền QuanLy)
            String baoCaoUrl = "/api/bao-cao/xuat-nhap-ton-nvl?loaiKy=THANG&nam=2026&thang=12";
            assertEquals(403, send("GET", baoCaoUrl, nvToken, null).statusCode());
            assertEquals(403, send("POST", "/api/phieu-nhap-kho-nvl", nvToken, Map.of(
                    "maNCC", "NCC01",
                    "chiTiet", List.of(Map.of("maNVL", "NVL01", "slNhap", 1, "donGiaNhap", 100))
            )).statusCode());
            assertEquals(403, send("POST", "/api/nguoi-dung", qlToken, Map.of(
                    "tenDangNhap", "blocked.user",
                    "matKhau", "123456",
                    "hoTen", "Blocked",
                    "vaiTro", "NhanVien"
            )).statusCode());
            assertEquals(200, send("GET", baoCaoUrl, qlToken, null).statusCode());
            assertEquals(200, send("GET", baoCaoUrl, adminToken, null).statusCode());

            // Kiểm chứng Admin (ND01) gọi tạo lệnh KHÔNG cần gửi maNguoiLap trong body -> qua được bước xác thực quyền & rút danh tính JWT (chạm 404 do TP99 không tồn tại)
            assertEquals(404, send("POST", "/api/lenh-san-xuat", adminToken, Map.of(
                    "maNguoiPhuTrach", "ND03",
                    "chiTiet", List.of(Map.of("maTP", "TP99", "slCanSX", 1))
            )).statusCode());

            // 6. Chống giả mạo danh tính trong body (Admin ND01 gửi maNguoiLap = ND02 -> 403)
            HttpResponse<String> spoofResp = send("POST", "/api/phieu-nhap-kho-nvl", adminToken, Map.of(
                    "maNCC", "NCC01",
                    "maNguoiLap", "ND02",
                    "chiTiet", List.of(Map.of("maNVL", "NVL01", "slNhap", 1, "donGiaNhap", 100))
            ));
            assertEquals(403, spoofResp.statusCode());

            // 7. CRUD Người dùng (Admin) & chặn xóa 2 lớp + chặn tự xóa/tự hạ quyền
            HttpResponse<String> dupResp = send("POST", "/api/nguoi-dung", adminToken, Map.of(
                    "tenDangNhap", "admin",
                    "matKhau", "123456",
                    "hoTen", "Trùng",
                    "vaiTro", "NhanVien"
            ));
            assertEquals(409, dupResp.statusCode());

            HttpResponse<String> createResp = send("POST", "/api/nguoi-dung", adminToken, Map.of(
                    "tenDangNhap", "test.p6",
                    "matKhau", "123456",
                    "hoTen", "Nhân Viên Kiểm Thử",
                    "vaiTro", "NhanVien",
                    "sdt", ""
            ));
            assertEquals(201, createResp.statusCode());
            JsonNode createdData = objectMapper.readTree(createResp.body()).path("data");
            createdMaND = createdData.path("maND").asString();
            assertNotNull(createdMaND);
            assertTrue(createdData.path("sdt").isNull());

            HttpResponse<String> updResp = send("PUT", "/api/nguoi-dung/" + createdMaND, adminToken, Map.of(
                    "hoTen", "Quản Lý Kiểm Thử",
                    "vaiTro", "QuanLy",
                    "sdt", "0909888777"
            ));
            assertEquals(200, updResp.statusCode());
            assertEquals("QuanLy", objectMapper.readTree(updResp.body()).path("data").path("vaiTro").asString());

            HttpResponse<String> resetResp = send("PUT", "/api/nguoi-dung/" + createdMaND + "/dat-lai-mat-khau",
                    adminToken, Map.of("matKhauMoi", "654321"));
            assertEquals(200, resetResp.statusCode());
            login("test.p6", "654321");

            // Tự hạ quyền & tự xóa chính mình -> 400
            assertEquals(400, send("PUT", "/api/nguoi-dung/ND01", adminToken, Map.of(
                    "hoTen", "Admin",
                    "vaiTro", "NhanVien",
                    "sdt", ""
            )).statusCode());
            assertEquals(400, send("DELETE", "/api/nguoi-dung/ND01", adminToken, null).statusCode());

            // Chặn xóa 2 lớp với người dùng đã có chứng từ (ND02) -> 409
            assertEquals(409, send("DELETE", "/api/nguoi-dung/ND02", adminToken, null).statusCode());

            // Xóa tài khoản sạch vừa tạo -> 200
            assertEquals(200, send("DELETE", "/api/nguoi-dung/" + createdMaND, adminToken, null).statusCode());
            createdMaND = null;
        } finally {
            if (createdMaND != null) {
                jdbcTemplate.update("DELETE FROM NguoiDung WHERE MaND = ?", createdMaND);
            }
            jdbcTemplate.update("DELETE FROM NguoiDung WHERE TenDangNhap = ?", "test.p6");
            jdbcTemplate.execute(
                    "SELECT setval('seq_nd', COALESCE((SELECT MAX(CAST(SUBSTRING(MaND FROM 3) AS INT)) FROM NguoiDung WHERE MaND ~ '^ND[0-9]+$'), 0))"
            );
        }
    }
}
