import movie.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        MovieTicketBookingSystem system =
                new MovieTicketBookingSystem();

        Movie movie =
                system.addMovie("Inception");

        Theater theater =
                system.addTheater("PVR", 10);

        User user1 =
                system.addUser("Atul");

        User user2 =
                system.addUser("Rahul");

        Show show =
                system.createShow(
                        movie.getId(),
                        theater.getId(),
                        LocalDateTime.now()
                );

        System.out.println(
                system.viewAvailableSeats(show.getId())
        );

        Booking booking1 =
                system.bookSeats(
                        user1.getId(),
                        show.getId(),
                        Arrays.asList("2", "3")
                );

        System.out.println(
               "Aval seats now " +  system.viewAvailableSeats(show.getId())
        );

        Booking booking2 =
                system.bookSeats(
                        user2.getId(),
                        show.getId(),
                        Arrays.asList("3", "4")
                );

        System.out.println(
                system.viewAvailableSeats(show.getId())
        );

        system.cancelBooking(
                booking1.getBookingId()
        );

        System.out.println(
                system.viewAvailableSeats(show.getId())
        );
    }
}
