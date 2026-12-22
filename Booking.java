
public class Booking {

    private int bookingId;
    private Customer customer;
    private Movie movie;
    private int numberOfTickets;
    private double totalAmount;

    public Booking(int bookingId, Customer customer, Movie movie, int numberOfTickets) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.movie = movie;
        this.numberOfTickets = numberOfTickets;
    }

    
public void calculateTotal() {
    totalAmount = numberOfTickets * movie.getTicketPrice();
}


    
    
public void displayBooking() {
    System.out.println("\n===== BOOKING RECEIPT =====");
    System.out.println("Booking ID: " + bookingId);
    System.out.println("Customer Name: " + customer.getName());
    System.out.println("Movie: " + movie.getTitle());
    System.out.println("Number of Tickets: " + numberOfTickets);
    System.out.println("Ticket Price: Rs. " + movie.getTicketPrice());
    System.out.println("Total Amount: Rs. " + totalAmount);
}

 
public int getBookingId() {
    return bookingId;
}

public Customer getCustomer() {
    return customer;
}

public Movie getMovie() {
    return movie;
}

public int getNumberOfTickets() {
    return numberOfTickets;
}

public double getTotalAmount() {
    return totalAmount;
}
   
}
