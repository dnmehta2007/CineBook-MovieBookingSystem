
public class Movie {

    private int movieId;
    private String title;
    private String genre;
    private double ticketPrice;
    private int availableSeats = 50;

    public Movie(int movieId, String title, String genre, double ticketPrice) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.ticketPrice = ticketPrice;
    }

    public void displayMovie() {
        System.out.println("Movie ID: " + movieId);
        System.out.println("Title: " + title);
        System.out.println("Genre: " + genre);
        System.out.println("Ticket Price: Rs. " + ticketPrice);
        System.out.println("Available Seats: " + availableSeats);
        System.out.println("--------------------------");
    }
    
public double getTicketPrice() {
    return ticketPrice;
}

public int getAvailableSeats() {
    return availableSeats;
}

public boolean bookSeats(int numberOfTickets) {
    if (numberOfTickets > 0 && numberOfTickets <= availableSeats) {
        availableSeats -= numberOfTickets;
        return true;
    }

    return false;
}

public String getTitle() {
    return title;
}
public int getMovieId() {
    return movieId;
}

}
