package com.campus.errand.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 启动完成后在日志中打印可直接在浏览器打开的演示地址。
 * 前端构建产物由后端根路径托管，接口仍为 /api/**。
 */
@Slf4j
@Component
public class StartupUrlLogger implements ApplicationListener<WebServerInitializedEvent> {

    @Override
    public void onApplicationEvent(WebServerInitializedEvent event) {
        int port = event.getWebServer().getPort();
        log.info("============================================================");
        log.info("演示入口（后端已托管前端）: http://localhost:{}/", port);
        log.info("接口地址: http://localhost:{}/api", port);
        log.info("接口文档: http://localhost:{}/swagger-ui.html", port);
        log.info("示例账号: stu001 / runner001 / admin，密码 123456");
        log.info("============================================================");
    }
}
