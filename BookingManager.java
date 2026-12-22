
import java.util.ArrayList;

public class BookingManager {

    private ArrayList<Booking> bookings = new ArrayList<>();

    public void addBooking(Booking booking) {
        bookings.add(booking);
        System.out.println("Booking added to booking history.");
    }

    public void displayBookingHistory() {
        System.out.println("\n===== BOOKING HISTORY =====");

        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Booking booking : bookings) {
            booking.displayBooking();
        }
    }
    
public int getTotalBookings() {
    return bookings.size();
}

}
