package com.liam.bikes.dao;

import com.liam.bikes.model.Gear;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class JdbcGearDao implements GearDao {
    private final DataSource ds;

    public JdbcGearDao(DataSource ds) { this.ds = ds; }

    @Override
    public List<Gear> findAll() {
        String sql = "SELECT id, name, description, price_per_day, image FROM gear ORDER BY price_per_day DESC";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Gear> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new Gear(rs.getInt("id"), rs.getString("name"), rs.getString("description"),
                    rs.getBigDecimal("price_per_day"), rs.getString("image")));
            }
            return out;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load gear", e);
        }
    }
}
