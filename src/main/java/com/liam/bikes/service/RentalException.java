package com.liam.bikes.service;

/** Business-rule failure carrying the HTTP status the web tier should return. */
public class RentalException extends Exception {
    private static final long serialVersionUID = 1L;
    private final int status;

    private RentalException(int status, String message) { super(message); this.status = status; }

    public int getStatus() { return status; }

    public static RentalException badRequest(String m) { return new RentalException(400, m); }
    public static RentalException notFound(String m)   { return new RentalException(404, m); }
    public static RentalException conflict(String m)   { return new RentalException(409, m); }
}
