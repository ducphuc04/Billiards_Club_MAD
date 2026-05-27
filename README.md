# Billiards Club Mobile

| Thành viên thực hiện | Mã sinh viên |
| --- | --- |
| Lê Việt Anh | B22DCCN020 |
| Tạ Quốc Bảo | B22DCCN068 |
| Trương Chiến Nguyên | B22DCCN596 |
| Nguyễn Đức Phúc | B22DCCN632 |

## Mục đích dự án

Billiards Club Mobile là hệ thống hỗ trợ quản lý hoạt động câu lạc bộ billiards, gồm ứng dụng di động cho người dùng, backend xử lý nghiệp vụ quản lý và dịch vụ AI phục vụ dự báo doanh thu.

Dự án được tổ chức theo mô hình nhiều thành phần để tách riêng giao diện người dùng, API nghiệp vụ và xử lý dự báo. Cách tổ chức này giúp từng phần có thể phát triển độc lập nhưng vẫn phục vụ chung cho bài toán quản lý câu lạc bộ billiards.

## Mục đích các thư mục con

| Thư mục | Mục đích |
| --- | --- |
| `mobile-app/` | Ứng dụng Android dành cho người dùng cuối, cung cấp giao diện thao tác với các chức năng của hệ thống billiards. |
| `billiard-management/` | Backend Spring Boot xử lý nghiệp vụ quản lý câu lạc bộ, dữ liệu, xác thực, API và tích hợp với các dịch vụ liên quan. |
| `ai-service/` | Dịch vụ AI dùng FastAPI và Prophet để cung cấp API dự báo doanh thu theo tuần, tháng hoặc năm. |

## Thành phần dữ liệu và tài nguyên

| Thành phần | Mục đích |
| --- | --- |
| `billiard-management/src/` | Mã nguồn chính của backend, gồm các lớp controller, service, repository, entity và cấu hình ứng dụng. |
| `billiard-management/postman_tests/` | Bộ sưu tập kiểm thử API bằng Postman cho backend. |
| `billiard-management/*.sql` | Script cơ sở dữ liệu và dữ liệu mẫu phục vụ backend. |
| `mobile-app/app/` | Module chính của ứng dụng Android. |
| `mobile-app/gradle/` | Cấu hình Gradle wrapper và phiên bản thư viện cho dự án Android. |
| `ai-service/models/` | Nơi lưu model AI đã serialize để dịch vụ dự báo sử dụng. |
| `ai-service/main.py` | Điểm vào chính của dịch vụ AI và các endpoint dự báo. |

## Hướng dẫn chạy dự án

### Yêu cầu môi trường

| Thành phần | Yêu cầu |
| --- | --- |
| PostgreSQL | Tạo database `billiard_db`; dữ liệu mẫu có trong `billiard-management/billiard_db.sql`. |
| Keycloak | Chạy tại `http://localhost:8080`, có realm `billiard-management` và client `mobile-client`. |
| Backend | JDK 23 và Maven Wrapper đi kèm dự án. |
| AI service | Python 3.10+ và `uv`. |
| Android | Android Studio, Android SDK 34; thiết bị hoặc emulator từ Android 7.0 (API 24) trở lên. |

### 1. Khởi tạo cơ sở dữ liệu PostgreSQL

Từ thư mục gốc của dự án, tạo database và import dữ liệu mẫu:

```powershell
createdb -U postgres billiard_db
psql -U postgres -d billiard_db -f .\billiard-management\billiard_db.sql
```

Backend mặc định kết nối đến `jdbc:postgresql://localhost:5432/billiard_db` với người dùng `postgres`. Có thể cấu hình lại bằng các biến môi trường `DB_URL`, `DB_USERNAME` và `DB_PASSWORD`.

### 2. Cấu hình Keycloak

Khởi động Keycloak ở cổng `8080`, sau đó cấu hình:

1. Tạo realm `billiard-management`.
2. Tạo client `mobile-client` và bật luồng đăng nhập bằng mật khẩu (`Direct Access Grants`).
3. Tạo người dùng phục vụ đăng nhập ứng dụng.
4. Đảm bảo bản ghi nhân viên trong database có `keycloak_id` trùng với ID người dùng trong Keycloak.

Backend dùng issuer `http://localhost:8080/realms/billiard-management`. Các nghiệp vụ tạo/cập nhật nhân viên thông qua Keycloak Admin Client còn yêu cầu cấu hình tài khoản quản trị tương ứng trong `KeycloakConfig.java`.

### 3. Chạy dịch vụ AI

Dịch vụ AI cung cấp dữ liệu dự báo cho màn hình thống kê. Trong một terminal:

```powershell
cd .\ai-service
uv sync
uv run uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

Nếu máy đã cài `make`, có thể sử dụng:

```powershell
cd .\ai-service
make install
make run
```

Kiểm tra dịch vụ:

```text
http://localhost:8000/api/v1/health
http://localhost:8000/api/v1/forecast?range=WEEKLY
```

### 4. Chạy backend Spring Boot

Trong một terminal mới tại thư mục gốc:

```powershell
cd .\billiard-management

$env:DB_URL = "jdbc:postgresql://localhost:5432/billiard_db"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "<mat-khau-postgres>"
$env:FORECAST_CLIENT_BASE_URL = "http://localhost:8000/api/v1"

# Cần thiết cho chức năng upload ảnh và tạo ảnh QR thanh toán.
$env:CLOUDINARY_CLOUD_NAME = "<cloud-name>"
$env:CLOUDINARY_API_KEY = "<api-key>"
$env:CLOUDINARY_API_SECRET = "<api-secret>"

.\mvnw.cmd spring-boot:run
```

Backend chạy tại `http://localhost:9090`. Giao diện Swagger có thể truy cập tại:

```text
http://localhost:9090/swagger-ui/index.html
```

### 5. Cấu hình và chạy ứng dụng Android

API của ứng dụng Android được cấu hình trong:

```text
mobile-app/app/src/main/java/com/example/billiard/di/NetworkModule.kt
```

Trước khi chạy local, thay giá trị `baseUrl(...)` theo môi trường:

```kotlin
// Android Emulator gọi backend chạy trên máy tính.
.baseUrl("http://10.0.2.2:9090/")

// Thiết bị thật cùng mạng Wi-Fi với máy tính.
.baseUrl("http://<IP-CUA-MAY-TINH>:9090/")
```

Mở thư mục `mobile-app/` bằng Android Studio, đồng bộ Gradle, chọn emulator hoặc thiết bị thật rồi chạy module `app`.

Có thể build APK debug từ terminal:

```powershell
cd .\mobile-app
.\gradlew.bat assembleDebug
```

APK được tạo tại:

```text
mobile-app/app/build/outputs/apk/debug/app-debug.apk
```

### Thứ tự khởi động đề xuất

1. Khởi động PostgreSQL và Keycloak.
2. Chạy `ai-service` nếu sử dụng chức năng dự báo/thống kê.
3. Chạy backend `billiard-management` tại cổng `9090`.
4. Cập nhật `baseUrl` và chạy `mobile-app`.
