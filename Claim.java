public class Claim { // one claim on one item (a node of the queue)
    String claimerName; // who says the item is theirs
    String contact; // how to reach them
    int itemId; // which item they are claiming
    String date; // when they made the claim
    boolean verified; //did staff confirm ownership
    Claim next; // the link to the claim after this one in the queue

    Claim(String claimerName, String contact, int itemId, String date) { // the constructor
        this.claimerName = claimerName; // this.field = parameter
        this.contact = contact;
        this.itemId = itemId;
        this.date = date;
        this.verified = false; //not verified yet
    }

}
