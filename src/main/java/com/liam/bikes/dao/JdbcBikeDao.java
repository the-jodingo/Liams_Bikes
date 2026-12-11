package com.liam.bikes.dao;

import com.liam.bikes.model.Bike;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

public class JdbcBikeDao implements BikeDao {
    private static final String COLS = "id, name, category, frame, gears, price_per_day, description, image";
    private final DataSource ds;

    public JdbcBikeDao(DataSource ds) { this.ds = ds; }

    @Override
    public List<Bike> findAll() {
        String sql = "SELECT " + COLS + " FROM bikes WHERE active = 1 ORDER BY category, price_per_day";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Bike> out = new ArrayList<>();
            while (rs.next()) out.add(map(rs));
            return out;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load bikes", e);
        }
    }

    @Override
    public Optional<Bike> findById(int id) {
        String sql = "SELECT " + COLS + " FROM bikes WHERE id = ? AND active = 1";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load bike " + id, e);
        }
    }

    @Override
    public int count() {
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM bikes WHERE active = 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Could not count bikes", e);
        }
    }

    private static Bike map(ResultSet rs) throws SQLException {
        return new Bike(rs.getInt("id"), rs.getString("name"), rs.getString("category"), rs.getString("frame"),
            rs.getInt("gears"), rs.getBigDecimal("price_per_day"), rs.getString("description"), rs.getString("image"));
    }
}
