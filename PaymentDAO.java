
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PaymentDAO {

    public boolean savePayment(Payment payment, int bookingId) {

        String sql = "INSERT INTO Payments " +
                "(payment_id, booking_id, amount, payment_method, payment_status) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, payment.getPaymentId());
            ps.setInt(2, bookingId);
            ps.setDouble(3, payment.getAmount());
            ps.setString(4, payment.getPaymentMethod());
            ps.setString(5, payment.getPaymentStatus());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Could not save payment.");
            System.out.println(e.getMessage());
            return false;
        }
    }
}
