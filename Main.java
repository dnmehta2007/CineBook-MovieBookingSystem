
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        MovieDAO movieDAO = new MovieDAO();
       
        int bookingId = getNextId("Bookings", "booking_id");
int customerId = getNextId("Customers", "customer_id");
int paymentId = getNextId("Payments", "payment_id");

        while (true) {
            System.out.println("\n===== MOVIE TICKET BOOKING SYSTEM =====");
            System.out.println("1. View Movies");
            System.out.println("2. Book Tickets");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();

            if (choice == 1) {
                movieDAO.displayMovies();

            } else if (choice == 2) {

                movieDAO.displayMovies();

                System.out.print("Enter Movie ID: ");
                int movieId = sc.nextInt();

                Movie movie = movieDAO.getMovieById(movieId);

                if (movie == null) {
                    System.out.println("Invalid Movie ID!");
                    continue;
                }

                sc.nextLine();
                System.out.print("Enter your name: ");
                String name = sc.nextLine();

                System.out.print("Enter your phone number: ");
                String phone = sc.nextLine();

                System.out.print("Enter number of tickets: ");
                int tickets = sc.nextInt();

                if (tickets <= 0) {
                    System.out.println("Invalid number of tickets!");
                    continue;
                }

                System.out.println("1. UPI");
                System.out.println("2. Credit/Debit Card");
                System.out.println("3. Cash");
                System.out.print("Choose payment method: ");

                int paymentChoice = sc.nextInt();

                String method;

                if (paymentChoice == 1) {
                    method = "UPI";
                } else if (paymentChoice == 2) {
                    method = "Credit/Debit Card";
                } else if (paymentChoice == 3) {
                    method = "Cash";
                } else {
                    System.out.println("Invalid payment method!");
                    continue;
                }

                double total = tickets * movie.getTicketPrice();

                try (Connection con = DBConnection.getConnection()) {

                    con.setAutoCommit(false);

                    try {
                        String seatSQL =
                            "UPDATE Movies SET available_seats = available_seats - ? " +
                            "WHERE movie_id = ? AND available_seats >= ?";

                        try (PreparedStatement ps =
                                con.prepareStatement(seatSQL)) {
                            ps.setInt(1, tickets);
                            ps.setInt(2, movieId);
                            ps.setInt(3, tickets);

                            if (ps.executeUpdate() != 1) {
                                throw new SQLException(
                                    "Not enough seats available!"
                                );
                            }
                        }

                        String customerSQL =
                            "INSERT INTO Customers (customer_id, name, phone) " +
                            "VALUES (?, ?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(customerSQL)) {
                            ps.setInt(1, customerId);
                            ps.setString(2, name);
                            ps.setString(3, phone);
                            ps.executeUpdate();
                        }

                        String bookingSQL =
                            "INSERT INTO Bookings " +
                            "(booking_id, customer_id, movie_id, " +
                            "number_of_tickets, total_amount) VALUES (?, ?, ?, ?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(bookingSQL)) {
                            ps.setInt(1, bookingId);
                            ps.setInt(2, customerId);
                            ps.setInt(3, movieId);
                            ps.setInt(4, tickets);
                            ps.setDouble(5, total);
                            ps.executeUpdate();
                        }

                        String paymentSQL =
                            "INSERT INTO Payments " +
                            "(payment_id, booking_id, amount, " +
                            "payment_method, payment_status) VALUES (?, ?, ?, ?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(paymentSQL)) {
                            ps.setInt(1, paymentId);
                            ps.setInt(2, bookingId);
                            ps.setDouble(3, total);
                            ps.setString(4, method);
                            ps.setString(5, "Successful");
                            ps.executeUpdate();
                        }

                        con.commit();

                        System.out.println("\n===== BOOKING CONFIRMED =====");
                        System.out.println("Booking ID: " + bookingId);
                        System.out.println("Customer: " + name);
                        System.out.println("Movie: " + movie.getTitle());
                        System.out.println("Tickets: " + tickets);
                        System.out.println("Total: Rs. " + total);
                        System.out.println("Payment: " + method);
                        System.out.println("Status: Successful");

                        bookingId++;
                        customerId++;
                        paymentId++;

                    } catch (SQLException e) {
                        con.rollback();
                        System.out.println("Booking failed: " + e.getMessage());
                        System.out.println("No booking changes were saved.");
                    } finally {
                        con.setAutoCommit(true);
                    }

                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                }

            } else if (choice == 3) {
                System.out.println("Thank you for using Movie Ticket Booking System!");
                break;

            } else {
                System.out.println("Invalid choice!");
            }
        }

        sc.close();
    }
    private static int getNextId(String table, String column) {
    String sql = "SELECT COALESCE(MAX(" + column + "), 0) + 1 FROM " + table;

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         java.sql.ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (SQLException e) {
        System.out.println("Could not generate ID: " + e.getMessage());
    }

    return -1;
}
}
