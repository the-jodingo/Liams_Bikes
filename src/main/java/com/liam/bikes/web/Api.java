package com.liam.bikes.web;

import com.liam.bikes.model.Json;
import com.liam.bikes.service.RentalService;
import java.io.IOException;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletResponse;

final class Api {
    private Api() {}

    static RentalService service(ServletContext ctx) {
        return (RentalService) ctx.getAttribute(AppContextListener.SERVICE);
    }

    static void json(HttpServletResponse resp, int status, String body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.getWriter().write(body);
    }

    static void error(HttpServletResponse resp, int status, String message) throws IOException {
        json(resp, status, "{\"error\":" + Json.q(message) + "}");
    }
}
