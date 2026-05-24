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
