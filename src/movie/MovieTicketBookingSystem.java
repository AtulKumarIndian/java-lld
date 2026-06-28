package movie;

import java.time.LocalDateTime;
import java.util.*;

public class MovieTicketBookingSystem {

    private Map<String, Movie> movies = new HashMap<>();
    private Map<String, Theater> theaters = new HashMap<>();
    private Map<String, Show> shows = new HashMap<>();
    private Map<String, Booking> bookings = new HashMap<>();
    private Map<String, User> users = new HashMap<>();

    // ---------------- ADD MOVIE ----------------

    public Movie addMovie(String movieName) {

        String movieId = UUID.randomUUID().toString();

        Movie movie = new Movie(movieId, movieName);

        movies.put(movieId, movie);

        return movie;
    }

    // ---------------- ADD THEATER ----------------

    public Theater addTheater(String theaterName,
                              int numberOfSeats) {

        String theaterId = UUID.randomUUID().toString();

        Theater theater = new Theater(
                theaterId,
                theaterName,
                numberOfSeats
        );

        theaters.put(theaterId, theater);

        return theater;
    }

    // ---------------- ADD USER ----------------

    public User addUser(String name) {

        String userId = UUID.randomUUID().toString();

        User user = new User(userId, name);

        users.put(userId, user);

        return user;
    }

    // ---------------- CREATE SHOW ----------------

    public Show createShow(String movieId,
                           String theaterId,
                           LocalDateTime startTime) {

        Movie movie = movies.get(movieId);
        Theater theater = theaters.get(theaterId);

        if (movie == null || theater == null) {
            throw new RuntimeException("Invalid movie/theater");
        }

        String showId = UUID.randomUUID().toString();

        Show show = new Show(
                showId,
                movie,
                theater,
                startTime
        );

        shows.put(showId, show);

        return show;
    }

    // ---------------- VIEW AVAILABLE SEATS ----------------

    public List<String> viewAvailableSeats(String showId) {

        Show show = shows.get(showId);

        List<String> availableSeats = new ArrayList<>();

        for (ShowSeat seat : show.getShowSeats().values()) {

            if (seat.getStatus() == SeatStatus.AVAILABLE) {
                availableSeats.add(
                        seat.getSeat().getSeatId()
                );
            }
        }

        return availableSeats;
    }

    // ---------------- BOOK SEATS ----------------

    public Booking bookSeats(String userId,
                             String showId,
                             List<String> seatIds) {

        User user = users.get(userId);
        Show show = shows.get(showId);

        List<ShowSeat> bookedSeats = new ArrayList<>();

        synchronized (show) {

            for (String seatId : seatIds) {

                ShowSeat showSeat =
                        show.getShowSeats().get(seatId);

                if (showSeat == null) {
                    continue;
                }

                if (showSeat.getStatus()
                        == SeatStatus.AVAILABLE) {

                    showSeat.book();
                    bookedSeats.add(showSeat);

                } else {

                    System.out.println(
                            "Seat already booked: " + seatId
                    );
                }
            }
        }

        if (bookedSeats.isEmpty()) {
            throw new RuntimeException(
                    "No seats could be booked"
            );
        }

        String bookingId =
                UUID.randomUUID().toString();

        Booking booking = new Booking(
                bookingId,
                user,
                show,
                bookedSeats
        );

        bookings.put(bookingId, booking);

        return booking;
    }

    // ---------------- CANCEL BOOKING ----------------

    public boolean cancelBooking(String bookingId) {

        Booking booking = bookings.get(bookingId);

        if (booking == null) {
            return false;
        }

        for (ShowSeat seat : booking.getBookedSeats()) {
            seat.release();
        }

        bookings.remove(bookingId);

        return true;
    }
}
