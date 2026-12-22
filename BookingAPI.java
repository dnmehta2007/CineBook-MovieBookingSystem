
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
public class BookingAPI {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        Path frontend = Path.of("frontend").toAbsolutePath();

        // Test endpoint
        server.createContext("/api/test", exchange -> {
            send(exchange, 200,
                "text/plain; charset=UTF-8",
                "CineBook API is running!");
        });

        // Load real movies from MySQL
        server.createContext("/api/movies", exchange -> {

            if (!exchange.getRequestMethod().equals("GET")) {
                send(exchange, 405, "application/json",
                    "{\"error\":\"Method not allowed\"}");
                return;
            }

            String sql =
                "SELECT movie_id, title, genre, ticket_price, " +
                "available_seats FROM Movies";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                StringBuilder json = new StringBuilder("[");
                boolean first = true;

                while (rs.next()) {
                    if (!first) {
                        json.append(",");
                    }

                    json.append("{")
                        .append("\"movie_id\":")
                        .append(rs.getInt("movie_id"))
                        .append(",\"title\":\"")
                        .append(jsonEscape(rs.getString("title")))
                        .append("\",\"genre\":\"")
                        .append(jsonEscape(rs.getString("genre")))
                        .append("\",\"ticket_price\":")
                        .append(rs.getDouble("ticket_price"))
                        .append(",\"available_seats\":")
                        .append(rs.getInt("available_seats"))
                        .append("}");

                    first = false;
                }

                json.append("]");

                send(exchange, 200, "application/json; charset=UTF-8",
                    json.toString());

            } catch (SQLException e) {
                e.printStackTrace();

                send(exchange, 500, "application/json",
                    "{\"error\":\"Could not load movies from database\"}");
            }
        });

        // Load individual seats for a selected movie
        server.createContext("/api/seats", exchange -> {

            if (!exchange.getRequestMethod().equals("GET")) {
                send(exchange, 405, "application/json",
                    "{\"error\":\"Method not allowed\"}");
                return;
            }

            try {
                String query = exchange.getRequestURI().getRawQuery();
                Map<String, String> params =
                    parseForm(query == null ? "" : query);

                int movieId = Integer.parseInt(
                    params.getOrDefault("movieId", "")
                );

                String sql =
                    "SELECT seat_id, seat_number, seat_status " +
                    "FROM MovieSeats WHERE movie_id = ? " +
                    "ORDER BY LEFT(seat_number, 1), " +
                    "CAST(SUBSTRING(seat_number, 2) AS UNSIGNED)";

                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, movieId);

                    try (ResultSet rs = ps.executeQuery()) {
                        StringBuilder json = new StringBuilder("[");
                        boolean first = true;

                        while (rs.next()) {
                            if (!first) {
                                json.append(",");
                            }

                            json.append("{")
                                .append("\"seat_id\":")
                                .append(rs.getInt("seat_id"))
                                .append(",\"seat_number\":\"")
                                .append(jsonEscape(
                                    rs.getString("seat_number")))
                                .append("\",\"seat_status\":\"")
                                .append(jsonEscape(
                                    rs.getString("seat_status")))
                                .append("\"}");

                            first = false;
                        }

                        json.append("]");

                        send(exchange, 200,
                            "application/json; charset=UTF-8",
                            json.toString());
                    }
                }

            } catch (NumberFormatException e) {
                send(exchange, 400, "application/json",
                    "{\"error\":\"Provide a valid movieId\"}");

            } catch (SQLException e) {
                e.printStackTrace();
                send(exchange, 500, "application/json",
                    "{\"error\":\"Could not load seats from database\"}");
            }
        });


        // Save a real booking to MySQL
        server.createContext("/api/bookings", exchange -> {

            if (!exchange.getRequestMethod().equals("POST")) {
                send(exchange, 405, "application/json",
                    "{\"error\":\"Use POST to create a booking\"}");
                return;
            }

            try {
                String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
                );

                Map<String, String> data = parseForm(body);

                String name = data.getOrDefault("customerName", "").trim();
                String phone = data.getOrDefault("phone", "").trim();
                String payment = data.getOrDefault("payment", "");

                int movieId = Integer.parseInt(data.get("movieId"));
                int tickets = Integer.parseInt(data.get("tickets"));
String seatsRaw = data.getOrDefault("seats", "");
String[] seatNumbers = seatsRaw.split(",");

Set<String> uniqueSeats = new HashSet<>(Arrays.asList(seatNumbers));

if (seatsRaw.isBlank()
        || seatNumbers.length != tickets
        || uniqueSeats.size() != tickets) {
    send(exchange, 400, "application/json",
        "{\"error\":\"Select exactly one unique seat per ticket\"}");
    return;
}

for (String seat : seatNumbers) {
    if (!seat.matches("[A-E](10|[1-9])")) {
        send(exchange, 400, "application/json",
            "{\"error\":\"Invalid seat number\"}");
        return;
    }
}
                if (name.isEmpty() || !phone.matches("\\d{10}")
                        || tickets < 1 || tickets > 10) {
                    send(exchange, 400, "application/json",
                        "{\"error\":\"Invalid booking details\"}");
                    return;
                }

                if (!payment.equals("UPI")
                        && !payment.equals("Credit/Debit Card")
                        && !payment.equals("Cash")) {
                    send(exchange, 400, "application/json",
                        "{\"error\":\"Invalid payment method\"}");
                    return;
                }

                try (Connection con = DBConnection.getConnection()) {

                    con.setAutoCommit(false);

                    try {
                        String movieSQL =
                            "SELECT title, ticket_price FROM Movies " +
                            "WHERE movie_id = ?";

                        String title;
                        double price;

                        try (PreparedStatement ps =
                                con.prepareStatement(movieSQL)) {
                            ps.setInt(1, movieId);

                            try (ResultSet rs = ps.executeQuery()) {
                                if (!rs.next()) {
                                    throw new IllegalArgumentException(
                                        "Movie not found"
                                    );
                                }

                                title = rs.getString("title");
                                price = rs.getDouble("ticket_price");
                            }
                        }

                        // Reserve seats only if enough are available.
                        // Reserve the exact selected seats.
String reserveSQL =
    "UPDATE MovieSeats SET seat_status = 'Booked' " +
    "WHERE movie_id = ? AND seat_number = ? " +
    "AND seat_status = 'Available'";

try (PreparedStatement ps = con.prepareStatement(reserveSQL)) {
    for (String seat : seatNumbers) {
        ps.setInt(1, movieId);
        ps.setString(2, seat);

        if (ps.executeUpdate() != 1) {
            throw new IllegalArgumentException(
                "Seat " + seat + " is unavailable. Please choose another."
            );
        }
    }
}

// Update the movie's remaining seat count.
String countSQL =
    "UPDATE Movies SET available_seats = available_seats - ? " +
    "WHERE movie_id = ? AND available_seats >= ?";

try (PreparedStatement ps = con.prepareStatement(countSQL)) {
    ps.setInt(1, tickets);
    ps.setInt(2, movieId);
    ps.setInt(3, tickets);

    if (ps.executeUpdate() != 1) {
        throw new IllegalArgumentException("Not enough seats available");
    }
}

                        int customerId = nextId(
                            con, "Customers", "customer_id"
                        );
                        int bookingId = nextId(
                            con, "Bookings", "booking_id"
                        );
                        int paymentId = nextId(
                            con, "Payments", "payment_id"
                        );

                        double total = tickets * price;

                        String customerSQL =
                            "INSERT INTO Customers " +
                            "(customer_id, name, phone) VALUES (?, ?, ?)";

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
                            "number_of_tickets, total_amount) " +
                            "VALUES (?, ?, ?, ?, ?)";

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
                            "payment_method, payment_status) " +
                            "VALUES (?, ?, ?, ?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(paymentSQL)) {
                            ps.setInt(1, paymentId);
                            ps.setInt(2, bookingId);
                            ps.setDouble(3, total);
                            ps.setString(4, payment);
                            ps.setString(5, "Successful");
                            ps.executeUpdate();
                        }
// Link each selected seat to this booking.
String findSeatSQL =
    "SELECT seat_id FROM MovieSeats " +
    "WHERE movie_id = ? AND seat_number = ?";

String linkSeatSQL =
    "INSERT INTO BookingSeats (booking_id, seat_id) VALUES (?, ?)";

try (PreparedStatement findSeat = con.prepareStatement(findSeatSQL);
     PreparedStatement linkSeat = con.prepareStatement(linkSeatSQL)) {

    for (String seat : seatNumbers) {
        findSeat.setInt(1, movieId);
        findSeat.setString(2, seat);

        try (ResultSet rs = findSeat.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("Seat not found: " + seat);
            }

            linkSeat.setInt(1, bookingId);
            linkSeat.setInt(2, rs.getInt("seat_id"));
            linkSeat.executeUpdate();
        }
    }
}

                        con.commit();

                        String response =
                            "{\"message\":\"Booking confirmed\"," +
                            "\"bookingId\":" + bookingId + "," +
                            "\"movie\":\"" + jsonEscape(title) + "\"," +
                            "\"tickets\":" + tickets + "," +
                            "\"total\":" + total + "," +
                            "\"payment\":\"" + jsonEscape(payment) + "\"}";

                        send(exchange, 201, "application/json; charset=UTF-8",
                            response);

                    } catch (Exception e) {
                        con.rollback();

                        int status = e instanceof IllegalArgumentException
                            ? 400 : 500;

                        String message = e instanceof IllegalArgumentException
                            ? e.getMessage()
                            : "Booking could not be saved";

                        if (status == 500) {
                            e.printStackTrace();
                        }

                        send(exchange, status, "application/json; charset=UTF-8",
                            "{\"error\":\"" + jsonEscape(message) + "\"}");

                    } finally {
                        con.setAutoCommit(true);
                    }
                }

            } catch (NumberFormatException | NullPointerException e) {
                send(exchange, 400, "application/json",
                    "{\"error\":\"Missing or invalid booking fields\"}");

            } catch (SQLException e) {
                e.printStackTrace();

                send(exchange, 500, "application/json",
                    "{\"error\":\"Database connection or SQL error\"}");

            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        // Serve index.html, CSS and JavaScript
        server.createContext("/", exchange -> {
            String requestPath = exchange.getRequestURI().getPath();

            if (requestPath.equals("/")) {
                requestPath = "/index.html";
            }

            Path file = frontend.resolve(
                requestPath.substring(1)
            ).normalize();

            if (!file.startsWith(frontend)
                    || !Files.isRegularFile(file)) {
                send(exchange, 404, "text/plain; charset=UTF-8",
                    "404 Not Found");
                return;
            }

            String contentType =
                requestPath.endsWith(".css")
                    ? "text/css; charset=UTF-8"
                    : requestPath.endsWith(".js")
                        ? "application/javascript; charset=UTF-8"
                        : "text/html; charset=UTF-8";

            byte[] response = Files.readAllBytes(file);

            exchange.getResponseHeaders().set(
                "Content-Type", contentType
            );

            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream out = exchange.getResponseBody()) {
                out.write(response);
            }
        });

        // Register every endpoint before starting the server.
        server.start();

        System.out.println("CineBook website: http://localhost:8080");
        System.out.println("Movies API: http://localhost:8080/api/movies");
    }

    private static int nextId(
            Connection con, String table, String column)
            throws SQLException {

        String sql = "SELECT COALESCE(MAX(" + column + "), 0) + 1 FROM "
            + table;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> values = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                : "";

            values.put(key, value);
        }

        return values;
    }

    private static String jsonEscape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    private static void send(
            HttpExchange exchange, int status,
            String contentType, String message) throws IOException {

        byte[] response = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", contentType
        );

        exchange.sendResponseHeaders(status, response.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(response);
        }
    }
}
