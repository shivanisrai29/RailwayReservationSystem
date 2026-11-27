package model;

import java.util.List;

public class Booking {

    public final String pnr, trainNumber, trainName, source, destination,
            date, departure, arrival;
    public final List<String[]> passengers;   // each one: {seat, name, age, gender}
    public final int total;
    public String status = "CONFIRMED";       // becomes CANCELLED when cancelled

    public Booking(String pnr, String trainNumber, String trainName, String source,
                   String destination, String date, String departure, String arrival,
                   List<String[]> passengers, int total) {
        this.pnr = pnr;
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.date = date;
        this.departure = departure;
        this.arrival = arrival;
        this.passengers = passengers;
        this.total = total;
    }

    public String seatList() {
        StringBuilder sb = new StringBuilder();
        for (String[] p : passengers) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(p[0]);
        }
        return sb.toString();
    }
}