# Kiến trúc China Connect

## Môi trường đã kiểm tra (2/12/2026)
Máy viết code: có lệnh `java` nhưng không chạy được trong sandbox; **không có** Maven, Node, npm, Docker, MySQL.
→ Code được viết theo đúng stack yêu cầu nhưng mọi bước build/test phải chạy trên máy người dùng.

## Stack
| Lớp | Công nghệ | Ghi chú |
|---|---|---|
| Frontend | React 18, TypeScript, Vite 5, Tailwind 3, react-router | Không thêm thư viện UI/biểu đồ nặng |
| Backend | Java 21, Spring Boot 3.3, Spring Security, JPA, Validation | REST, phiên cookie HttpOnly + CSRF |
| Database | MySQL 8, Flyway | 15 bảng tạo sẵn ở V1 cho mọi phase |
| Hạ tầng | Docker Compose (tuỳ chọn, chỉ MySQL) | `.env` cho mọi bí mật |

## Cấu trúc
```
china-connect/
  backend/src/main/java/com/chinaconnect/
    common/        lỗi, phân trang, entity cơ sở, đồng hồ, SPA fallback
    security/      đăng nhập, người dùng, phân quyền ADMIN / MEMBER
    audit/         nhật ký thay đổi
    settings/      cài đặt có kiểm tra giới hạn, tạm dừng toàn hệ thống
    account/       tài khoản, phiên làm việc, adapter kiểm tra phiên
    notification/  thông báo
    dashboard/     số liệu tổng quan + tài nguyên JVM
  backend/src/main/resources/db/migration/   Flyway
  frontend/src/{api,auth,components,pages}
  docs/
```
Mỗi module: Entity → Repository → Service (nghiệp vụ, giao dịch, ghi nhật ký) → Controller (chỉ nhận/trả dữ liệu).

## Quyết định chính
- **Không lưu thông tin đăng nhập mạng xã hội.** "Tài khoản" là hồ sơ quản lý: tên, nền tảng, tên hồ sơ Chrome riêng, trạng thái do người vận hành ghi nhận.
- **Phiên làm việc** = người vận hành xác nhận đang làm việc với tài khoản đó. Hết hạn sau `sessions.maxHours`, tính khi đọc → không cần tác vụ nền.
- **Kiểm tra kết nối** đi qua `PlatformSessionAdapter`. Bản 1.0 chỉ có `ManualSessionAdapter` trả về `NOT_INTEGRATED`; giao diện ghi rõ là chưa tích hợp.
- **Dashboard** đếm thẳng từ database; module chưa làm trả về `null` → giao diện hiện "Chưa có", không hiện số 0 giả.
- **Tạm dừng toàn hệ thống** (`system.paused`): ai cũng bấm dừng được, chỉ ADMIN được tiếp tục. Chặn mở / tiếp tục phiên; các worker từ Phase 3 sẽ kiểm tra cờ này.
- **Không polling**: giao diện chỉ tải khi mở trang hoặc bấm Làm mới.
- **Sửa đồng thời** (2 người dùng chung): cột `version` + kiểm tra phiên bản khi sửa tài khoản → báo "vừa được người khác sửa".

## Lộ trình
| Phase | Nội dung | Trạng thái |
|---|---|---|
| 1 Core | Dự án, schema, đăng nhập, Tổng quan, Tài khoản, Cài đặt | **Đã viết, chưa build** |
| 2 Group Discovery | Bộ từ khoá (đã có dữ liệu), mở trang tìm kiếm Facebook, tiện ích Chrome "Lưu nhóm này", chuẩn hoá URL, chống trùng, chấm điểm, CSV | Chưa làm |
| 3 Monitoring | Lịch kiểm tra URL có giới hạn tần suất, worker theo sự kiện, thông báo, dọn nhật ký cũ | Chưa làm |
| 4 Leads & Campaigns | Biểu mẫu đăng ký có đồng ý, Lead Score, phân công, chiến dịch & công việc | Chưa làm |
| 5 Analytics | Báo cáo ngày/tuần/tháng, CSV | Chưa làm |
| 6 Final audit | Bảo mật, hiệu năng, tài liệu deploy | Chưa làm |
