# HƯỚNG DẪN & QUY TẮC DỰ ÁN MRP KOI THÉ

## 1. Tổng quan & Kiến trúc
- **Mục tiêu:** Hệ thống Quản trị Sản xuất & Kho (MRP) cho chi nhánh KOI Thé (kịch bản đơn hàng tiệc theo lô 50 ly).
- **Cấu trúc Monorepo:**
  - `database/`: Script PostgreSQL chuẩn hóa 13 bảng (`schema.sql`, `seeds.sql`).
  - `backend/`: Java 21, Spring Boot, Spring Data JPA (`ddl-auto=validate`), Springdoc OpenAPI, chạy trên cổng `8081`.
  - `frontend/`: Dự kiến React + Vite (hiện chưa triển khai).
- **Phân tầng Backend:** `Controller -> Service -> Repository -> Entity`, giao tiếp qua RESTful API.

## 2. Quy ước đặt tên (100% Tiếng Việt không dấu)
- Toàn bộ định danh nghiệp vụ (tên bảng, Entity, Repository, DTO, Service, Controller, thuộc tính, tham số truy vấn và URL endpoint) phải dùng **tiếng Việt không dấu** theo chuẩn PascalCase / camelCase / kebab-case (VD: `/api/nguyen-vat-lieu`, `ThanhPhamService`, `maNCC`, `tuKhoa`).

## 3. Nguyên tắc kỹ thuật cốt lõi
- **Sinh mã tự động:** Dùng PostgreSQL `SEQUENCE` (`seq_nvl`, `seq_tp`, `seq_ncc`...) định dạng `%02d`. Phải kiểm tra trùng tên (không phân biệt hoa-thường) **trước** khi gọi `nextval` để tránh lãng phí số thứ tự.
- **Bảo vệ tồn kho (`slTon`):** Tuyệt đối không nhận/cập nhật `slTon` qua API quản lý danh mục. `slTon` chỉ thay đổi thông qua các chứng từ nghiệp vụ (nhập kho, hoàn thành sản xuất, duyệt xuất kho).
- **DTO & Response chuẩn:** Không trả trực tiếp `@Entity` ra Controller. Mọi Request DTO dùng `@Valid`; mọi response (thành công và lỗi) đều bọc trong `ApiResponse<T>` và xử lý lỗi tập trung tại `GlobalExceptionHandler`.
- **Chặn xóa 2 lớp (`409 Conflict`):** Khi xóa danh mục, Lớp 1 kiểm tra các bảng đang tham chiếu ở Service và ném `ResourceInUseException` kèm lý do chi tiết; Lớp 2 gọi `delete` + `flush()` để kích hoạt `ON DELETE RESTRICT` tại PostgreSQL.
- **Chuẩn hóa dữ liệu:** `dvt` luôn `trim().toLowerCase()`; các trường chuỗi tùy chọn nếu rỗng (`isBlank()`) chuyển về `null`.
- **Đồng bộ Database:** Do `ddl-auto=validate`, mọi thay đổi cấu trúc bảng hoặc sequence phải cập nhật đầy đủ vào `database/schema.sql` và `database/seeds.sql`.

## 4. Quy trình làm việc & Tài liệu
- Tham khảo lộ trình chi tiết tại `backend/docs/implenment_plan/v0/overall_plan.md` và các file `phase_*.md` tương ứng trước khi triển khai.
- **Quản lý phát sinh:** Khi phát hiện giới hạn hoặc điểm cải tiến ngoài phạm vi phase hiện tại, không tự ý mở rộng làm đứt mạch kế hoạch — ghi nhận vào `backend/docs/implenment_plan/known_issue/known_issue_phase_<n>.md` để xử lý sau baseline.
- **Kiểm thử & Tài liệu API:** Cập nhật `backend/postman/mrp_koithe.postman_collection.json` mỗi khi hoàn thành cụm API mới.
- **Git:** Dùng Conventional Commits (`feat(...)`, `fix(...)`, `chore(...)`).
