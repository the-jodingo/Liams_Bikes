package com.liam.bikes.model;

import java.math.BigDecimal;

public class Bike {
    private final int id, gears;
    private final String name, category, frame, description, image;
    private final BigDecimal pricePerDay;

    public Bike(int id, String name, String category, String frame, int gears,
                BigDecimal pricePerDay, String description, String image) {
        this.id = id; this.name = name; this.category = category; this.frame = frame;
        this.gears = gears; this.pricePerDay = pricePerDay; this.description = description; this.image = image;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getFrame() { return frame; }
    public int getGears() { return gears; }
    public BigDecimal getPricePerDay() { return pricePerDay; }
    public String getDescription() { return description; }
    public String getImage() { return image; }

    public String toJson() {
        return "{\"id\":" + id + ",\"name\":" + Json.q(name) + ",\"category\":" + Json.q(category)
            + ",\"frame\":" + Json.q(frame) + ",\"gears\":" + gears
            + ",\"pricePerDay\":" + pricePerDay.toPlainString()
            + ",\"description\":" + Json.q(description) + ",\"image\":" + Json.q(image) + "}";
    }
}
