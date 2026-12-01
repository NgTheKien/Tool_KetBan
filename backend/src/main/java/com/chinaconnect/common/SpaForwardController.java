package com.chinaconnect.common;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Khi frontend được đóng gói chung với backend: mọi đường dẫn giao diện (không phải /api, không có dấu chấm) trả về index.html. */
@Controller
public class SpaForwardController {
    @GetMapping({"/", "/{path:[^.]*}", "/{path:^(?!api$)[^.]*}/**"})
    public String forward() {
        return "forward:/index.html";
    }
}
