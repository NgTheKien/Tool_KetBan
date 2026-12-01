# Giới hạn tích hợp

## Facebook
- **Groups API đã bị gỡ**: Meta ngừng hỗ trợ trong Graph API v19.0 (23/01/2024) và gỡ khỏi mọi phiên bản sau 90 ngày, gồm cả quyền
  `publish_to_groups`, `groups_access_member_info` (nguồn: blog Meta for Developers, "Introducing Graph API v19").
  → Không có API hợp lệ để tìm nhóm, đọc thành viên hay đọc bài trong nhóm từ máy chủ.
- **Cách làm trong China Connect** (đã thống nhất với người dùng):
  - Tìm nhóm: mở trang tìm kiếm Facebook theo từ khoá; người dùng tự vào nhóm và bấm "Lưu nhóm này" (tiện ích Chrome, Phase 2)
    để lưu tên, mô tả công khai, URL.
  - Kiểm tra phiên đăng nhập: chưa tích hợp. Người vận hành tự kiểm tra trong hồ sơ Chrome riêng rồi cập nhật trạng thái.
  - Theo dõi nhóm (Phase 3): chỉ kiểm tra địa chỉ còn mở được / nội dung công khai mà người dùng tự lưu, có giới hạn tần suất.
- **Nhiều tài khoản**: các tab trong cùng một hồ sơ Chrome dùng chung đăng nhập. Mỗi tài khoản cần một hồ sơ Chrome riêng.
  Ứng dụng không sao chép cookie, không chia sẻ phiên, không tự đăng nhập.

## Không xây dựng
Gửi lời mời / nhắn tin / bình luận / đăng bài tự động, luân phiên tài khoản, vượt CAPTCHA, thu thập dữ liệu thành viên,
quét trang cá nhân để suy đoán thông tin.
