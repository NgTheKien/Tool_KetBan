# China Connect 1.0.0

Nền tảng quản lý cộng đồng du học / học tiếng Trung và người quan tâm, dùng cho 2 người (dữ liệu chung).
**Không** phải công cụ spam: không tự gửi lời mời, không tự nhắn tin, không tự đăng bài, không thu thập hồ sơ thành viên.

> **Trạng thái:** Đã viết xong Phase 1 – Core Platform (đăng nhập, Tổng quan, Tài khoản, Cài đặt, schema đầy đủ).
> **Chưa build và chưa chạy lần nào**: máy dùng để viết code không có Maven, Node hay MySQL. Lần chạy đầu tiên trên máy bạn
> có thể lộ lỗi biên dịch — gửi lại log để sửa. Xem `docs/TEST-REPORT.md`.

## Cần cài trên máy
- JDK 21 (ví dụ Temurin 21), Maven 3.9+
- Node.js 20 LTS trở lên
- MySQL 8 (cài trực tiếp) **hoặc** Docker Desktop (dùng `docker-compose.yml`)

## Chạy trên máy (phát triển)
```bash
cp .env.example .env            # điền mật khẩu thật
docker compose --env-file .env up -d mysql   # hoặc tự tạo database china_connect trong MySQL

# Backend (cổng 8080) — Flyway tự tạo bảng ở lần chạy đầu
cd backend
set -a; source ../.env; set +a
mvn spring-boot:run

# Frontend (cổng 5173) — cửa sổ terminal khác
cd frontend
npm install
npm run dev
```
Mở http://localhost:5173, đăng nhập bằng `APP_ADMIN_USERNAME` / `APP_ADMIN_PASSWORD`.
Vào **Cài đặt → Người dùng** để tạo tài khoản cho người thứ hai.

## Kiểm thử
```bash
cd backend && mvn test          # unit test; integration test cần Docker đang chạy (không có Docker → bị bỏ qua)
cd frontend && npm run typecheck
```

## Đóng gói một khối (triển khai)
```bash
cd frontend && npm ci && npm run build
rm -rf ../backend/src/main/resources/static && mkdir -p ../backend/src/main/resources/static
cp -R dist/* ../backend/src/main/resources/static/
cd ../backend && mvn -DskipTests package
set -a; source ../.env; set +a
java -Xmx512m -jar target/china-connect-1.0.0.jar     # mở http://<máy>:8080
```
Chỉ mở cổng 8080 trong mạng nội bộ hoặc đặt sau HTTPS (Caddy/Nginx). Không đưa MySQL ra Internet
(`docker-compose.yml` chỉ mở MySQL ở 127.0.0.1).

## Sao lưu và khôi phục
```bash
mkdir -p backups
docker exec china-connect-mysql sh -c 'mysqldump -u root -p"$MYSQL_ROOT_PASSWORD" --single-transaction --routines china_connect' > backups/cc-$(date +%F).sql
# Khôi phục (GHI ĐÈ dữ liệu hiện tại):
docker exec -i china-connect-mysql sh -c 'mysql -u root -p"$MYSQL_ROOT_PASSWORD" china_connect' < backups/cc-YYYY-MM-DD.sql
```
Không có Docker: dùng `mysqldump` / `mysql` của máy với cùng tham số.

## Rollback
1. Sao lưu database trước mỗi lần nâng cấp (lệnh trên).
2. Chạy lại file `.jar` của bản cũ.
3. Nếu bản mới đã thêm migration Flyway, khôi phục bản sao lưu trước khi chạy bản cũ
   (Flyway không tự gỡ migration; bản cũ sẽ báo lỗi nếu thấy migration lạ).

## Tài liệu
- `docs/ARCHITECTURE.md` — kiến trúc, module, lộ trình các phase
- `docs/API.md` — danh sách API
- `docs/INTEGRATION-LIMITS.md` — Facebook cho phép / không cho phép gì
- `docs/TEST-REPORT.md` — đã kiểm tra gì, chưa kiểm tra gì
