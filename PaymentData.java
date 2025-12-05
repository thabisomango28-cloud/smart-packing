public class PaymentData {
    private static double bookingAmount = 0.0;
    private static String bookingReference = "";

    public static double getBookingAmount() {
      //  System.out.println("DEBUG PaymentData.getBookingAmount(): " + bookingAmount);
        return bookingAmount;
    }

    public static void setBookingAmount(double amount) {
      //  System.out.println("DEBUG PaymentData.setBookingAmount(): " + amount);
        bookingAmount = amount;
    }

    public static String getBookingReference() {
        return bookingReference;
    }

    public static void setBookingReference(String reference) {
        bookingReference = reference;
    }

    public static void clear() {
       // System.out.println("DEBUG PaymentData.clear()");
        bookingAmount = 0.0;
        bookingReference = "";
    }
}