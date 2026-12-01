# Báo cáo kiểm thử — Phase 1

## Kết quả thực tế
**Chưa chạy bất kỳ bài test nào.** Máy viết code không có Maven, Node, MySQL, Docker. Không có kết quả build, không có số đo hiệu năng.

## Đã kiểm tra bằng cách đọc code
- Cân ngoặc mọi tệp Java/TS/TSX (tự động).
- Đối chiếu tên bảng/cột trong `V1__init_schema.sql` với `@Table` / `@Column` của entity (tự động, không thấy thiếu). Kiểm tra kiểu cột đầy đủ do Hibernate làm trong integration test (`ddl-auto=validate`); khi chạy thật mặc định tắt (`JPA_DDL_AUTO=none`) để khác biệt kiểu nhỏ không chặn khởi động.
- Mọi thao tác ghi đều trong `@Transactional`; `AuditService.record` bắt buộc có giao dịch (MANDATORY).

## Bài test đã viết (chạy bằng `mvn test`)
| Tệp | Nội dung |
|---|---|
| SettingKeyTest | kiểm tra giá trị cài đặt, khoá lạ |
| AccountServiceTest (9 bài) | giới hạn số tài khoản, trùng tên, chặn mở phiên khi tạm dừng hệ thống / cần xác minh, mở lại phiên đóng phiên cũ, phiên quá hạn bị đóng khi tiếp tục, đánh dấu hết hạn, kiểm tra trả NOT_INTEGRATED, sửa với version cũ |
| UserServiceTest | mật khẩu ngắn, không hạ quyền ADMIN cuối cùng, không tự khoá |
| ApiIntegrationTest (cần Docker) | chưa đăng nhập → 401, sai mật khẩu → 401, thiếu CSRF → 403, vòng đời tài khoản + phiên + tạm dừng hệ thống, cài đặt ngoài giới hạn → 409 |

## Danh sách kiểm tra thủ công (mục 18 của yêu cầu)
| # | Chức năng | Phase 1 |
|---|---|---|
| 1 | Đăng nhập | Có — cần chạy thử |
| 2 | Thêm / quản lý tài khoản | Có — cần chạy thử |
| 3 | Mở / đóng phiên | Có — cần chạy thử |
| 14 | Xoá dữ liệu (tài khoản) | Có — cần chạy thử |
| 15 | Pause / Resume hệ thống | Có — cần chạy thử |
| 4–13 | Tìm nhóm, phân loại, theo dõi, thông báo, người quan tâm, chiến dịch, thống kê, CSV | Phase 2–5 |
