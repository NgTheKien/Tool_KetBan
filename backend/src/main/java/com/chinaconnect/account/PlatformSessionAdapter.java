package com.chinaconnect.account;

/**
 * Điểm tích hợp kiểm tra phiên đăng nhập với nền tảng.
 * Facebook không cung cấp API hợp lệ để kiểm tra phiên của một tài khoản cá nhân từ máy chủ,
 * nên bản 1.0 chỉ có ManualSessionAdapter: trả về NOT_INTEGRATED và để người vận hành tự ghi nhận.
 */
public interface PlatformSessionAdapter {
    enum Result { NOT_INTEGRATED, CONNECTED, NEEDS_LOGIN, NEEDS_VERIFICATION }

    boolean supports(Platform platform);

    Result check(Account account);
}
