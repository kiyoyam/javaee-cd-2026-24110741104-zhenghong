package com.campus.errand.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Vue3 前端入口（history 路由）转发。
 *
 * 后端在根路径托管 frontend 构建产物，接口位于 /api/**；
 * 浏览器刷新 /tasks、/wallet 等前端路由时转发到 index.html，由 Vue Router 接管。
 */
@Controller
public class SpaController {

    @GetMapping({
            "/",
            "/login",
            "/workbench",
            "/tasks",
            "/publish",
            "/task/{id}",
            "/my/published",
            "/my/accepted",
            "/evaluations",
            "/wallet",
            "/admin"
    })
    public String index() {
        return "forward:/index.html";
    }
}
