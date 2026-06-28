package movie;

import java.util.*;

public class Theater {
    private String id;
    private String name;
    private List<Seat> seats;

    public Theater(String id, String name, int numberOfSeats) {
        this.id = id;
        this.name = name;
        this.seats = new ArrayList<>();

        for (int i = 1; i <= numberOfSeats; i++) {
            seats.add(new Seat(String.valueOf(i)));
        }
    }

    public String getId() {
        return id;
    }

    public List<Seat> getSeats() {
        return seats;
    }
}