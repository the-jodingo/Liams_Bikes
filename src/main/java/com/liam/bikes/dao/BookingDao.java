package com.liam.bikes.dao;

import com.liam.bikes.model.Booking;

public interface BookingDao {
    /**
     * Atomically checks that the bike is free for the date range and inserts the booking.
     * @return false if the bike is already booked for any day in the range
     */
    boolean insertIfAvailable(Booking booking);
}
