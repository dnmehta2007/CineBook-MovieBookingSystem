
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class BookingDAO {

    public boolean saveBooking(Booking booking) {

        String sql = "INSERT INTO Bookings " +
                "(booking_id, customer_id, movie_id, number_of_tickets, total_amount) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, booking.getBookingId());
            ps.setInt(2, booking.getCustomer().getCustomerId());
            ps.setInt(3, booking.getMovie().getMovieId());
            ps.setInt(4, booking.getNumberOfTickets());
            ps.setDouble(5, booking.getTotalAmount());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Could not save booking.");
            System.out.println(e.getMessage());
            return false;
        }
    }
}
