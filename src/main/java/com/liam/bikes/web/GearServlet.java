package com.liam.bikes.web;

import com.liam.bikes.dao.DataAccessException;
import com.liam.bikes.model.Gear;
import com.liam.bikes.model.Json;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** GET /api/gear */
@WebServlet(name = "GearServlet", urlPatterns = "/api/gear")
public class GearServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Api.json(resp, 200, Json.array(Api.service(getServletContext()).listGear(), Gear::toJson));
        } catch (DataAccessException e) {
            getServletContext().log("gear failed", e);
            Api.error(resp, 503, "Gear is temporarily unavailable.");
        }
    }
}
