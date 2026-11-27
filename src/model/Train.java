package model;

public class Train {

    public final String number, name, departure, arrival, duration;
    public final int fare;

    public Train(String number, String name, String departure,
                 String arrival, String duration, int fare) {
        this.number = number;
        this.name = name;
        this.departure = departure;
        this.arrival = arrival;
        this.duration = duration;
        this.fare = fare;
    }
}