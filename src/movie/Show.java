package movie;

import java.time.LocalDateTime;
import java.util.*;

public class Show {
    private String id;
    private Movie movie;
    private Theater theater;
    private LocalDateTime startTime;

    private Map<String, ShowSeat> showSeats;

    public Show(String id,
                Movie movie,
                Theater theater,
                LocalDateTime startTime) {

        this.id = id;
        this.movie = movie;
        this.theater = theater;
        this.startTime = startTime;

        this.showSeats = new HashMap<>();

        for (Seat seat : theater.getSeats()) {
            showSeats.put(
                    seat.getSeatId(),
                    new ShowSeat(seat)
            );
        }
    }

    public String getId() {
        return id;
    }

    public Map<String, ShowSeat> getShowSeats() {
        return showSeats;
    }
}
