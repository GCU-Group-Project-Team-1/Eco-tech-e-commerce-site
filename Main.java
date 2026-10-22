import java.util.Date;

// Main Class
public class Main {
    public static void main(String[] args) {

        // Create a Phone
        Phone phone1 = new Phone();

        phone1.productId = 101;
        phone1.brand = "Apple";
        phone1.model = "iPhone 13";
        phone1.condition = "Excellent";
        phone1.conditionScore = 9;
        phone1.countryOfManufacture = "China";
        phone1.isRefurbished = true;

        // Create a Listing
        Listing listing1 = new Listing();

        listing1.listingId = 201;
        listing1.phone = phone1;
        listing1.startPrice = 200.00;
        listing1.buyNowPrice = 250.00;
        listing1.endDate = new Date();

        listing1.publish();

        // Create Sustainability Score
        SustainabilityScore score1 = new SustainabilityScore();

        score1.carbonFootprint = 25.5;
        score1.recycledContent = 60;
        score1.repairability = 8;

        score1.calculate();

        // Display Phone Details
        System.out.println("----- PHONE DETAILS -----");
        System.out.println("Product ID: " + listing1.phone.productId);
        System.out.println("Brand: " + listing1.phone.brand);
        System.out.println("Model: " + listing1.phone.model);
        System.out.println("Condition: " + listing1.phone.condition);
        System.out.println("Condition Score: " + listing1.phone.conditionScore);
        System.out.println("Country: " + listing1.phone.countryOfManufacture);
        System.out.println("Refurbished: " + listing1.phone.isRefurbished);

        // Display Listing Details
        System.out.println("----- LISTING DETAILS -----");
        System.out.println("Listing ID: " + listing1.listingId);
        System.out.println("Starting Price: £" + listing1.startPrice);
        System.out.println("Buy Now Price: £" + listing1.buyNowPrice);
        System.out.println("Status: " + listing1.status);

        // Display Sustainability Details
        System.out.println("----- SUSTAINABILITY -----");
        System.out.println("Carbon Footprint: " + score1.carbonFootprint);
        System.out.println("Recycled Content: " + score1.recycledContent + "%");
        System.out.println("Repairability: " + score1.repairability);
        System.out.println("Sustainability Grade: " + score1.grade);
    }
}
