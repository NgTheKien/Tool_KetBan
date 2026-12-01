# API (Phase 1)

Tất cả dưới `/api`, JSON. Trừ `GET /auth/csrf` và `POST /auth/login`, mọi API cần đăng nhập (cookie phiên).
Mọi request ghi (POST/PATCH/DELETE) phải có header `X-XSRF-TOKEN` = giá trị cookie `XSRF-TOKEN`.
Lỗi: `{ time, status, code, message, fields }`. Danh sách: `{ items, page, size, total, totalPages }` (size tối đa 100).

| Method | Đường dẫn | Quyền | Mô tả |
|---|---|---|---|
| GET | /auth/csrf | công khai | Nhận cookie XSRF-TOKEN |
| POST | /auth/login | công khai | `{username, password}` → người dùng |
| POST | /auth/logout | đăng nhập | Huỷ phiên |
| GET | /auth/me | đăng nhập | Người dùng hiện tại |
| GET | /users | ADMIN | Danh sách người dùng |
| POST | /users | ADMIN | `{username, password(≥10), displayName, role}` |
| PATCH | /users/{id} | ADMIN | `{displayName?, role?, enabled?}` — luôn còn ≥1 ADMIN, không tự khoá mình |
| POST | /users/me/password | đăng nhập | `{currentPassword, newPassword}` |
| GET | /accounts | đăng nhập | `q, platform, session, connection, page, size, sort=field,asc|desc` |
| GET | /accounts/{id} | đăng nhập | |
| POST | /accounts | đăng nhập | `{displayName, platform, browserProfile?, note?}` — tối đa `accounts.max` |
| PATCH | /accounts/{id} | đăng nhập | `{…, connectionStatus?, version}` — sai version → 409 STALE |
| DELETE | /accounts/{id} | ADMIN | Xoá khỏi hệ thống (kèm lịch sử phiên) |
| POST | /accounts/{id}/session/open · close · pause · resume | đăng nhập | open/resume bị chặn khi hệ thống tạm dừng hoặc tài khoản cần xác minh |
| POST | /accounts/{id}/check | đăng nhập | Trả `NOT_INTEGRATED` + hướng dẫn kiểm tra tay |
| GET | /accounts/{id}/sessions | đăng nhập | 20 phiên gần nhất |
| GET | /settings | đăng nhập | Toàn bộ cài đặt |
| PATCH | /settings | ADMIN | `{key: value}` — khoá lạ / ngoài giới hạn → 409 |
| POST | /settings/pause | đăng nhập | Tạm dừng toàn hệ thống |
| POST | /settings/resume | ADMIN | Tiếp tục |
| GET | /dashboard/summary | đăng nhập | Số liệu thật; module chưa làm = `null` |
| GET | /notifications | đăng nhập | Thông báo chung + của mình |
| POST | /notifications/{id}/read | đăng nhập | |
| GET | /audit-logs | ADMIN | Nhật ký thay đổi |
