package org.example.okanetransfert.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SwaggerPageController {

    @GetMapping({"/", "/swagger", "/swagger-ui.jsp"})
    public String swaggerPage() {
        return "swagger-ui";
    }
}
