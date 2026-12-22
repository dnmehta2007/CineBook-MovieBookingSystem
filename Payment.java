
public class Payment {

    private int paymentId;
    private int bookingId;
    private double amount;
    private String paymentMethod;
    private String paymentStatus;

    public Payment(int paymentId, int bookingId, double amount,
                   String paymentMethod) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "Successful";
    }

    public void displayPayment() {
        System.out.println("\n===== PAYMENT DETAILS =====");
        System.out.println("Payment ID: " + paymentId);
        System.out.println("Booking ID: " + bookingId);
        System.out.println("Amount Paid: Rs. " + amount);
        System.out.println("Payment Method: " + paymentMethod);
        System.out.println("Payment Status: " + paymentStatus);
    }
    
public int getPaymentId() {
    return paymentId;
}

public double getAmount() {
    return amount;
}

public String getPaymentMethod() {
    return paymentMethod;
}

public String getPaymentStatus() {
    return paymentStatus;
}

}
