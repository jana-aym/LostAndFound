public class Claim {
    String claimerName;
    String contact;
    int itemId;
    String date;
    boolean verified; //did staff confirm ownership
    Claim next;

    Claim(String claimerName, String contact, int itemId, String date) {
        this.claimerName = claimerName;
        this.contact = contact;
        this.itemId = itemId;
        this.date = date;
        this.verified = false; //not verified yet
    }

}
