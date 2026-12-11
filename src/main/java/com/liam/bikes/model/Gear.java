package com.liam.bikes.model;

import java.math.BigDecimal;

public class Gear {
    private final int id;
    private final String name, description, image;
    private final BigDecimal pricePerDay;

    public Gear(int id, String name, String description, BigDecimal pricePerDay, String image) {
        this.id = id; this.name = name; this.description = description;
        this.pricePerDay = pricePerDay; this.image = image;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPricePerDay() { return pricePerDay; }
    public String getImage() { return image; }

    public String toJson() {
        return "{\"id\":" + id + ",\"name\":" + Json.q(name) + ",\"description\":" + Json.q(description)
            + ",\"pricePerDay\":" + pricePerDay.toPlainString() + ",\"image\":" + Json.q(image) + "}";
    }
}
