import java.util.Date;

public class Listing {
    int listingId;
    Phone phone;
    double startPrice;
    double buyNowPrice;
    Date endDate;
    String status;

    void publish() {
        status = "Active";
        System.out.println("Listing published!");
    }

    void close() {
        status = "Closed";
        System.out.println("Listing closed!");
    }
}
