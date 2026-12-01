package com.chinaconnect.account;

/**
 * Trạng thái đăng nhập do NGƯỜI VẬN HÀNH ghi nhận sau khi tự kiểm tra trong hồ sơ trình duyệt riêng.
 * Ứng dụng không đăng nhập hộ và không đọc cookie, nên không tự biết trạng thái thật.
 */
public enum ConnectionStatus { UNKNOWN, CONNECTED, NEEDS_LOGIN, NEEDS_VERIFICATION }
