public class SustainabilityScore {

    double carbonFootprint;
    double recycledContent;
    double repairability;
    String grade;

    void calculate() {
        if (repairability >= 8 && recycledContent >= 50) {
            grade = "A";
        } else if (repairability >= 5) {
            grade = "B";
        } else {
            grade = "C";
        }
    }
}
