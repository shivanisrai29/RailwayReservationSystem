package utils;

import model.Booking;
import model.Train;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Session {

    // Logged-in user
    public static int userId;
    public static String fullName = "", username = "", email = "";

    // Journey chosen so far
    public static String source, destination, date;
    public static Train train;
    public static List<String> seats = new ArrayList<>();
    public static int total;
    public static Booking lastBooking;

    // TEMPORARY demo storage. The backend phase replaces these two.
    public static final List<Booking> bookings = new ArrayList<>();
    public static final Map<String, String[]> accounts = new HashMap<>();   // username -> {password, name, email}

    static {
        accounts.put("demo", new String[]{"demo123", "Demo Passenger", "demo@example.com"});
    }
}