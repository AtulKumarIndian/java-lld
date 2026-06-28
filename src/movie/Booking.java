package movie;
import java.util.*;

public class Booking {
    private String bookingId;
    private User user;
    private Show show;
    private List<ShowSeat> bookedSeats;

    public Booking(String bookingId,
                   User user,
                   Show show,
                   List<ShowSeat> bookedSeats) {

        this.bookingId = bookingId;
        this.user = user;
        this.show = show;
        this.bookedSeats = bookedSeats;
    }

    public String getBookingId() {
        return bookingId;
    }

    public List<ShowSeat> getBookedSeats() {
        return bookedSeats;
    }
}