package com.chinaconnect.account;

import org.springframework.stereotype.Component;

@Component
public class ManualSessionAdapter implements PlatformSessionAdapter {
    @Override
    public boolean supports(Platform platform) { return true; }

    @Override
    public Result check(Account account) { return Result.NOT_INTEGRATED; }
}
