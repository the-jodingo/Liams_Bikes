package com.liam.bikes.web;

import com.liam.bikes.dao.DataAccessException;
import com.liam.bikes.model.Booking;
import com.liam.bikes.service.RentalException;
import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** POST /api/bookings (form fields: bikeId, name, email, start, end) */
@WebServlet(name = "BookingServlet", urlPatterns = "/api/bookings")
public class BookingServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            Booking b = Api.service(getServletContext()).book(
                req.getParameter("bikeId"), req.getParameter("name"), req.getParameter("email"),
                req.getParameter("start"), req.getParameter("end"));
            Api.json(resp, 201, b.toJson());
        } catch (RentalException e) {
            Api.error(resp, e.getStatus(), e.getMessage());
        } catch (DataAccessException e) {
            getServletContext().log("booking failed", e);
            Api.error(resp, 503, "Bookings are temporarily unavailable. Please try again shortly.");
        }
    }
}
