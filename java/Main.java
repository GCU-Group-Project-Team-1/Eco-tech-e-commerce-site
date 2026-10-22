
import java.util.Date;

public class Main {
    public static void main(String[] args) {

        // Create a phone
        Phone phone1 = new Phone();
        phone1.productId = 101;
        phone1.brand = "Apple";
        phone1.model = "iPhone 13";
        phone1.condition = "Excellent";
        phone1.conditionScore = 9;
        phone1.countryOfManufacture = "China";
        phone1.isRefurbished = true;

        // Create a listing
        Listing listing1 = new Listing();
        listing1.listingId = 201;
        listing1.phone = phone1;
        listing1.startPrice = 200.00;
        listing1.buyNowPrice = 250.00;
        listing1.endDate = new Date();
        listing1.publish();

        // Calculate sustainability grade
        SustainabilityScore score1 = new SustainabilityScore();
        score1.carbonFootprint = 25.5;
        score1.recycledContent = 60;
        score1.repairability = 8;
        score1.calculate();

        // Display results
        System.out.println("----- PHONE DETAILS -----");
        System.out.println("Brand: " + phone1.brand);
        System.out.println("Model: " + phone1.model);
        System.out.println("Condition: " + phone1.condition);

        System.out.println("----- LISTING DETAILS -----");
        System.out.println("Starting Price: £" + listing1.startPrice);
        System.out.println("Buy Now Price: £" + listing1.buyNowPrice);
        System.out.println("Status: " + listing1.status);

        System.out.println("----- SUSTAINABILITY -----");
        System.out.println("Carbon Footprint: " + score1.carbonFootprint);
        System.out.println("Recycled Content: " + score1.recycledContent + "%");
        System.out.println("Repairability: " + score1.repairability);
        System.out.println("Grade: " + score1.grade);
    }
}
