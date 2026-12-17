public class Claim { // one claim: who wants the item and when they asked
    // the claim data, and next links it to the claim after it in the queue
    String claimerName;
    String contact;
    int itemId;
    String date;
    String identifyingDetails; // what only the owner would know
    boolean verified; //did staff confirm ownership
    Claim next;

    Claim(String claimerName, String contact, int itemId, String date, String identifyingDetails) {
        this.claimerName = claimerName;
        this.contact = contact;
        this.itemId = itemId;
        this.date = date;
        this.identifyingDetails = identifyingDetails;
        this.verified = false; //not verified yet
    }

}
