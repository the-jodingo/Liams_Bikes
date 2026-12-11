package com.liam.bikes.web;

import com.liam.bikes.dao.DataAccessException;
import com.liam.bikes.model.Bike;
import com.liam.bikes.model.Json;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** GET /api/bikes?category=ROAD|MOUNTAIN|ALL */
@WebServlet(name = "BikeServlet", urlPatterns = "/api/bikes")
public class BikeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Api.json(resp, 200, Json.array(Api.service(getServletContext()).listBikes(req.getParameter("category")), Bike::toJson));
        } catch (DataAccessException e) {
            getServletContext().log("bikes failed", e);
            Api.error(resp, 503, "Bikes are temporarily unavailable.");
        }
    }
}
