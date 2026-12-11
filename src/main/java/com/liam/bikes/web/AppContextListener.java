package com.liam.bikes.web;

import com.liam.bikes.dao.Database;
import com.liam.bikes.dao.JdbcBikeDao;
import com.liam.bikes.dao.JdbcBookingDao;
import com.liam.bikes.dao.JdbcGearDao;
import com.liam.bikes.service.RentalService;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import javax.sql.DataSource;

/** Wires the three tiers together once at startup. */
@WebListener
public class AppContextListener implements ServletContextListener {
    public static final String SERVICE = "rentalService";

    @Override
    public void contextInitialized(ServletContextEvent e) {
        DataSource ds = Database.lookup();
        e.getServletContext().setAttribute(SERVICE,
            new RentalService(new JdbcBikeDao(ds), new JdbcGearDao(ds), new JdbcBookingDao(ds)));
        e.getServletContext().log("Liam's Bike Rentals started");
    }
}
