package com.liam.bikes.service;

import com.liam.bikes.dao.BikeDao;
import com.liam.bikes.dao.BookingDao;
import com.liam.bikes.dao.GearDao;
import com.liam.bikes.model.Bike;
import com.liam.bikes.model.Booking;
import com.liam.bikes.model.Gear;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** All business rules live here, independent of HTTP and JDBC. */
public class RentalService {
    public static final int MAX_DAYS = 14;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final BikeDao bikes;
    private final GearDao gear;
    private final BookingDao bookings;
    private final Clock clock;

    public RentalService(BikeDao bikes, GearDao gear, BookingDao bookings) {
        this(bikes, gear, bookings, Clock.systemDefaultZone());
    }

    public RentalService(BikeDao bikes, GearDao gear, BookingDao bookings, Clock clock) {
        this.bikes = bikes; this.gear = gear; this.bookings = bookings; this.clock = clock;
    }

    public List<Bike> listBikes(String category) {
        List<Bike> all = bikes.findAll();
        if (category == null || category.trim().isEmpty() || "ALL".equalsIgnoreCase(category.trim())) return all;
        String cat = category.trim().toUpperCase(Locale.ROOT);
        return all.stream().filter(b -> b.getCategory().equalsIgnoreCase(cat)).collect(Collectors.toList());
    }

    public List<Gear> listGear() { return gear.findAll(); }

    public int bikeCount() { return bikes.count(); }

    public Booking book(String bikeIdStr, String name, String email, String startStr, String endStr)
            throws RentalException {
        int bikeId;
        try {
            bikeId = Integer.parseInt(trim(bikeIdStr));
        } catch (NumberFormatException e) {
            throw RentalException.badRequest("Please choose a valid bike.");
        }
        String n = trim(name);
        if (n.length() < 2 || n.length() > 80) throw RentalException.badRequest("Please enter your name (2-80 characters).");
        String em = trim(email).toLowerCase(Locale.ROOT);
        if (em.length() > 120 || !EMAIL.matcher(em).matches()) throw RentalException.badRequest("Please enter a valid e-mail address.");

        LocalDate start = parseDate(startStr), end = parseDate(endStr);
        if (start.isBefore(LocalDate.now(clock))) throw RentalException.badRequest("Start date cannot be in the past.");
        if (end.isBefore(start)) throw RentalException.badRequest("End date must be on or after the start date.");
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        if (days > MAX_DAYS) throw RentalException.badRequest("Rentals are limited to " + MAX_DAYS + " days.");

        Bike bike = bikes.findById(bikeId).orElseThrow(() -> RentalException.notFound("That bike does not exist."));

        Booking b = new Booking();
        b.setBikeId(bike.getId());
        b.setBikeName(bike.getName());
        b.setCustomerName(n);
        b.setEmail(em);
        b.setStartDate(start);
        b.setEndDate(end);
        b.setDays((int) days);
        b.setTotalPrice(bike.getPricePerDay().multiply(BigDecimal.valueOf(days)));
        b.setStatus("CONFIRMED");

        if (!bookings.insertIfAvailable(b)) {
            throw RentalException.conflict("Sorry, that bike is already booked for some of those dates.");
        }
        return b;
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }

    private static LocalDate parseDate(String s) throws RentalException {
        try {
            return LocalDate.parse(trim(s));
        } catch (DateTimeParseException e) {
            throw RentalException.badRequest("Dates must look like 2026-07-15.");
        }
    }
}
