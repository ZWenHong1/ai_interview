package org.example.ai_interview.docs;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/*
 * API Workbench 入口控制器。
 *
 * CTO 视角：
 * 接口文档是研发、测试、产品和后续企业客户共同使用的契约入口。
 * 这里不承载业务逻辑，只负责把短路径 /api-docs 跳转到静态工作台页面。
 */
@Controller
public class ApiDocsController {

    /*
     * 打开内置接口测试工作台。
     *
     * @return 静态页面跳转地址
     */
    @GetMapping("/api-docs")
    public String apiDocs() {
        /* 统一入口使用短路径，真实页面放在 static 目录，便于前端资源独立维护。 */
        return "redirect:/api-docs/index.html";
    }
}
