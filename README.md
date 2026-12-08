# MRP KOI Thé

A backend-first Material Requirements Planning (MRP) project applying relational database design, Spring Boot RESTful architecture, and stateless JWT security to beverage inventory and batch production workflows at a KOI Thé branch.

## Project Structure

```text
mrp_koithe/
├── AGENTS.md                           # Project rules and naming conventions
├── README.md                           # Project overview
├── database/
│   ├── schema.sql                      # PostgreSQL DDL (13 tables, sequences, constraints)
│   └── seeds.sql                       # Initial sample data (users, materials, products, BOM)
├── backend/
│   ├── pom.xml                         # Maven configuration and dependencies
│   ├── docs/                           # Implementation plans and known issues
│   ├── postman/
│   │   └── mrp_koithe.postman_collection.json  # API collection with auto-saved Bearer token
│   └── src/
│       ├── main/java/com/koithe/mrp/
│       │   ├── config/                 # Security, CORS, and OpenAPI/Swagger configuration
│       │   ├── constant/               # Document statuses and user role constants
│       │   ├── controller/             # REST controllers (/api/...)
│       │   ├── dto/                    # Validated request DTOs and ApiResponse<T> wrappers
│       │   ├── entity/                 # JPA entities mapped to the 13 PostgreSQL tables
│       │   ├── exception/              # Centralized error handling (GlobalExceptionHandler)
│       │   ├── repository/             # Spring Data JPA repositories and reporting queries
│       │   ├── security/               # JWT filter, UserDetails, and auth utilities
│       │   └── service/                # Transactional business logic
│       ├── main/resources/
│       │   └── application.properties  # Database, JPA, CORS, JWT, and security toggle config
│       └── test/java/com/koithe/mrp/   # Context and security E2E integration tests
└── frontend/                           # Placeholder for future React + Vite UI
```

## Current Baseline

- **Master Data & BOM:** CRUD APIs for raw materials, finished products, suppliers, and Bill of Materials (BOM) formulas with automatic code generation and two-layer delete protection.
- **Inventory & Production Workflows:** Transactional APIs for raw material receipts, production orders, material issue requests, and finished product dispatch with automatic stock updates.
- **Reporting:** Period-based (`THANG`, `QUY`, `NAM`) inventory movement, production output, and storage summary reports.
- **Authentication & RBAC:** Stateless JWT login, role-based access control (`Admin`, `QuanLy`, `NhanVien`), Admin user management, Postman Bearer automation, and an `app.security.enabled` toggle for future backend development.
