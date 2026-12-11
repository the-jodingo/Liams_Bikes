package com.liam.bikes.dao;

import com.liam.bikes.model.Booking;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;

public class JdbcBookingDao implements BookingDao {
    private final DataSource ds;

    public JdbcBookingDao(DataSource ds) { this.ds = ds; }

    @Override
    public boolean insertIfAvailable(Booking b) {
        try (Connection c = ds.getConnection()) {
            boolean oldAuto = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                boolean ok = lockCheckInsert(c, b);
                if (ok) c.commit(); else c.rollback();
                return ok;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(oldAuto);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not save booking", e);
        }
    }

    /** Row-lock the bike so two customers cannot grab the same dates concurrently. */
    private boolean lockCheckInsert(Connection c, Booking b) throws SQLException {
        try (PreparedStatement lock = c.prepareStatement("SELECT id FROM bikes WHERE id = ? FOR UPDATE")) {
            lock.setInt(1, b.getBikeId());
            try (ResultSet rs = lock.executeQuery()) {
                if (!rs.next()) throw new DataAccessException("Bike not found: " + b.getBikeId(), null);
            }
        }
        String overlap = "SELECT COUNT(*) FROM bookings WHERE bike_id = ? AND status = 'CONFIRMED' "
                       + "AND start_date <= ? AND end_date >= ?";
        try (PreparedStatement chk = c.prepareStatement(overlap)) {
            chk.setInt(1, b.getBikeId());
            chk.setDate(2, Date.valueOf(b.getEndDate()));
            chk.setDate(3, Date.valueOf(b.getStartDate()));
            try (ResultSet rs = chk.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) return false;
            }
        }
        String ins = "INSERT INTO bookings (bike_id, customer_name, email, start_date, end_date, total_price, status) "
                   + "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, b.getBikeId());
            ps.setString(2, b.getCustomerName());
            ps.setString(3, b.getEmail());
            ps.setDate(4, Date.valueOf(b.getStartDate()));
            ps.setDate(5, Date.valueOf(b.getEndDate()));
            ps.setBigDecimal(6, b.getTotalPrice());
            ps.setString(7, b.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) b.setId(keys.getLong(1));
            }
        }
        return true;
    }
}
