# Mobile AI Forecasting Service

Dịch vụ AI dự báo doanh thu sử dụng thư viện **Facebook Prophet** và **FastAPI**.

## 📋 Giới thiệu
Dự án này cung cấp API để dự báo doanh thu theo các chu kỳ:
- **WEEKLY**: Dự báo theo từng ngày trong tuần hiện tại.
- **MONTHLY**: Dự báo theo trung bình tuần trong tháng hiện tại.
- **YEARLY**: Dự báo theo trung bình tháng trong năm hiện tại.

## 🛠 Yêu cầu hệ thống
- Python 3.10+
- [uv](https://github.com/astral-sh/uv) (Công cụ quản lý gói và môi trường Python cực nhanh)

## 🚀 Cài đặt
Sử dụng Makefile để cài đặt môi trường:
```bash
make install
```
Lệnh này sẽ khởi tạo môi trường ảo và cài đặt tất cả dependencies cần thiết thông qua `uv sync`.

## 🏃 Chạy ứng dụng
Để chạy server dev với tính năng auto-reload:
```bash
make run
```
Server sẽ chạy tại: `http://localhost:8000`

## 📡 API Endpoints

### 1. Kiểm tra trạng thái hệ thống
- **URL**: `/api/v1/health`
- **Method**: `GET`
- **Trả về**: JSON xác nhận server đang hoạt động.

### 2. Lấy dự báo doanh thu
- **URL**: `/api/v1/forecast`
- **Method**: `GET`
- **Query Params**:
  - `range`: `WEEKLY`, `MONTHLY`, hoặc `YEARLY`.
- **Ví dụ**: `http://localhost:8000/api/v1/forecast?range=WEEKLY`

## 📁 Cấu trúc thư mục
- `main.py`: File chính chứa logic API và tích hợp model Prophet.
- `models/`: Thư mục chứa model đã được serialize (file `.json`).
- `Makefile`: Các lệnh tiện ích cho dự án.
- `pyproject.toml`: Cấu hình dự án và dependencies.
