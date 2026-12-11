package com.liam.bikes.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Booking {
    private long id;
    private int bikeId, days;
    private String bikeName, customerName, email, status;
    private LocalDate startDate, endDate;
    private BigDecimal totalPrice;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public int getBikeId() { return bikeId; }
    public void setBikeId(int bikeId) { this.bikeId = bikeId; }
    public String getBikeName() { return bikeName; }
    public void setBikeName(String bikeName) { this.bikeName = bikeName; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getDays() { return days; }
    public void setDays(int days) { this.days = days; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /** Customer e-mail is intentionally not echoed back. */
    public String toJson() {
        return "{\"confirmation\":" + id + ",\"bikeId\":" + bikeId + ",\"bikeName\":" + Json.q(bikeName)
            + ",\"customerName\":" + Json.q(customerName)
            + ",\"startDate\":" + Json.q(startDate.toString()) + ",\"endDate\":" + Json.q(endDate.toString())
            + ",\"days\":" + days + ",\"totalPrice\":" + totalPrice.toPlainString()
            + ",\"status\":" + Json.q(status) + "}";
    }
}
