package utils;

import model.Train;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class SampleData {

    private static final String[] NAMES = {"Shatabdi Express", "Rajdhani Express", "Intercity Express",
            "Superfast Express", "Garib Rath", "Double Decker", "Jan Shatabdi"};

    public static List<Train> trainsFor(String source, String destination) {
        Random r = new Random((source + "|" + destination).toLowerCase().hashCode());
        List<Train> list = new ArrayList<>();
        int hour = 4 + r.nextInt(3);
        for (int i = 0; i < 5; i++) {
            int dep = hour * 60 + r.nextInt(4) * 15;
            int dur = 150 + r.nextInt(600);
            int arr = dep + dur;
            String departure = String.format("%02d:%02d", dep / 60, dep % 60);
            String arrival = String.format("%02d:%02d", (arr / 60) % 24, arr % 60) + (arr >= 1440 ? " (+1)" : "");
            int fare = (int) (Math.round((200 + dur * 1.4) / 5) * 5);
            list.add(new Train(String.valueOf(11000 + r.nextInt(11999)),
                    NAMES[(i + r.nextInt(NAMES.length)) % NAMES.length],
                    departure, arrival, (dur / 60) + "h " + (dur % 60) + "m", fare));
            hour += 3 + r.nextInt(2);
        }
        return list;
    }

    // Seats already taken on a train for a date (8 rows x A,B,C,D)
    public static Set<String> bookedSeats(String trainNumber, String date) {
        Random r = new Random((trainNumber + date).hashCode());
        Set<String> set = new HashSet<>();
        while (set.size() < 9) {
            set.add((1 + r.nextInt(8)) + "" + (char) ('A' + r.nextInt(4)));
        }
        return set;
    }
}