
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MovieDAO {

    public void displayMovies() {

        String sql = "SELECT movie_id, title, genre, ticket_price, available_seats FROM Movies";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== MOVIES FROM DATABASE =====");

            while (rs.next()) {
                System.out.println("Movie ID: " + rs.getInt("movie_id"));
                System.out.println("Title: " + rs.getString("title"));
                System.out.println("Genre: " + rs.getString("genre"));
                System.out.println("Ticket Price: Rs. " + rs.getDouble("ticket_price"));
                System.out.println("Available Seats: " + rs.getInt("available_seats"));
                System.out.println("--------------------------");
            }

        } catch (SQLException e) {
            System.out.println("Could not retrieve movies from database.");
            System.out.println(e.getMessage());
        }
    }
    
    public boolean updateSeats(int movieId, int tickets) {

        String sql = "UPDATE Movies " +
                     "SET available_seats = available_seats - ? " +
                     "WHERE movie_id = ? AND available_seats >= ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, tickets);
            ps.setInt(2, movieId);
            ps.setInt(3, tickets);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println("Could not update seats.");
            System.out.println(e.getMessage());
            return false;
        }
    }

    public Movie getMovieById(int movieId) {

        String sql = "SELECT movie_id, title, genre, ticket_price, available_seats " +
                     "FROM Movies WHERE movie_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, movieId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Movie(
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getDouble("ticket_price")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Could not retrieve movie.");
            System.out.println(e.getMessage());
        }

        return null;
    }

}

    