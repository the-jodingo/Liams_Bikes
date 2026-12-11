package com.liam.bikes.web;

import com.liam.bikes.dao.DataAccessException;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** GET /api/health : proves web -> service -> database all work (used by the Jenkins smoke test). */
@WebServlet(name = "HealthServlet", urlPatterns = "/api/health")
public class HealthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int n = Api.service(getServletContext()).bikeCount();
            Api.json(resp, 200, "{\"status\":\"UP\",\"bikes\":" + n + "}");
        } catch (DataAccessException e) {
            getServletContext().log("health check failed", e);
            Api.json(resp, 503, "{\"status\":\"DOWN\"}");
        }
    }
}
