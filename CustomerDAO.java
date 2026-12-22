
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CustomerDAO {

    public boolean saveCustomer(Customer customer) {

        String sql = "INSERT INTO Customers (customer_id, name, phone) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customer.getCustomerId());
            ps.setString(2, customer.getName());
            ps.setString(3, customer.getPhoneNumber());

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Could not save customer.");
            System.out.println(e.getMessage());
            return false;
        }
    }
}
