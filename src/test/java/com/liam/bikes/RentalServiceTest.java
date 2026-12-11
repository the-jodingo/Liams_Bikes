package com.liam.bikes;

import static org.junit.Assert.*;

import com.liam.bikes.dao.BikeDao;
import com.liam.bikes.dao.BookingDao;
import com.liam.bikes.dao.GearDao;
import com.liam.bikes.model.Bike;
import com.liam.bikes.model.Booking;
import com.liam.bikes.model.Gear;
import com.liam.bikes.service.RentalException;
import com.liam.bikes.service.RentalService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;

public class RentalServiceTest {

    private RentalService service;

    @Before
    public void setUp() {
        final List<Bike> bikes = Arrays.asList(
            new Bike(1, "Velocita R1", "ROAD", "Carbon", 22, new BigDecimal("45.00"), "d", "img/a.svg"),
            new Bike(2, "Ridgeback", "MOUNTAIN", "Alloy", 12, new BigDecimal("40.00"), "d", "img/b.svg"));

        BikeDao bikeDao = new BikeDao() {
            public List<Bike> findAll() { return bikes; }
            public Optional<Bike> findById(int id) { return bikes.stream().filter(b -> b.getId() == id).findFirst(); }
            public int count() { return bikes.size(); }
        };
        GearDao gearDao = () -> Collections.<Gear>emptyList();
        BookingDao bookingDao = new BookingDao() {
            private final List<Booking> saved = new ArrayList<>();
            public boolean insertIfAvailable(Booking b) {
                for (Booking o : saved) {
                    if (o.getBikeId() == b.getBikeId()
                        && !o.getStartDate().isAfter(b.getEndDate()) && !o.getEndDate().isBefore(b.getStartDate())) return false;
                }
                b.setId(saved.size() + 1L);
                saved.add(b);
                return true;
            }
        };
        Clock clock = Clock.fixed(Instant.parse("2026-06-01T10:00:00Z"), ZoneOffset.UTC);
        service = new RentalService(bikeDao, gearDao, bookingDao, clock);
    }

    @Test public void priceIsDaysTimesDailyRate() throws Exception {
        Booking b = service.book("1", "Ava Rider", "ava@example.com", "2026-06-10", "2026-06-12");
        assertEquals(3, b.getDays());
        assertEquals(new BigDecimal("135.00"), b.getTotalPrice());
        assertEquals("CONFIRMED", b.getStatus());
        assertTrue(b.getId() > 0);
    }

    @Test public void sameDayRentalCountsAsOneDay() throws Exception {
        assertEquals(1, service.book("2", "Ben", "ben@example.com", "2026-06-01", "2026-06-01").getDays());
    }

    @Test public void overlappingDatesAreRejectedWith409() throws Exception {
        service.book("1", "Ava Rider", "ava@example.com", "2026-06-10", "2026-06-12");
        try {
            service.book("1", "Zed", "zed@example.com", "2026-06-12", "2026-06-13");
            fail("expected conflict");
        } catch (RentalException e) { assertEquals(409, e.getStatus()); }
    }

    @Test public void otherBikeSameDatesIsFine() throws Exception {
        service.book("1", "Ava Rider", "ava@example.com", "2026-06-10", "2026-06-12");
        assertNotNull(service.book("2", "Zed", "zed@example.com", "2026-06-10", "2026-06-12"));
    }

    @Test public void pastStartIsRejected() { assertBad("1", "Ava", "a@b.co", "2026-05-31", "2026-06-02"); }
    @Test public void endBeforeStartIsRejected() { assertBad("1", "Ava", "a@b.co", "2026-06-10", "2026-06-09"); }
    @Test public void overFourteenDaysIsRejected() { assertBad("1", "Ava", "a@b.co", "2026-06-10", "2026-06-24"); }
    @Test public void badEmailIsRejected() { assertBad("1", "Ava", "not-an-email", "2026-06-10", "2026-06-11"); }
    @Test public void shortNameIsRejected() { assertBad("1", "A", "a@b.co", "2026-06-10", "2026-06-11"); }
    @Test public void badDateFormatIsRejected() { assertBad("1", "Ava", "a@b.co", "10/06/2026", "2026-06-11"); }
    @Test public void nonNumericBikeIsRejected() { assertBad("x", "Ava", "a@b.co", "2026-06-10", "2026-06-11"); }

    @Test public void unknownBikeIs404() {
        try {
            service.book("99", "Ava", "a@b.co", "2026-06-10", "2026-06-11");
            fail("expected not found");
        } catch (RentalException e) { assertEquals(404, e.getStatus()); }
    }

    @Test public void categoryFilterWorks() {
        assertEquals(1, service.listBikes("road").size());
        assertEquals(2, service.listBikes("ALL").size());
        assertEquals(2, service.listBikes(null).size());
    }

    private void assertBad(String bike, String name, String email, String s, String e) {
        try {
            service.book(bike, name, email, s, e);
            fail("expected 400");
        } catch (RentalException ex) { assertEquals(400, ex.getStatus()); }
    }
}
