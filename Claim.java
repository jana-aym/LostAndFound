/*
 * CSE111 - Data Structures Project
 * Campus Lost and Found
 * Group 11
 * Team members:
 * 1. Jana Ayman Mohammed Hussein Hamza - 25100109
 * 2. Abdallah Tarek Mohamed Gomaa - 25102321
 * 3. Karim Emad Abdelmjeed Mahmoud Eldfrawy - 25102326
 * 4. Aisha Baher Ahmed El-Shazly - 25100272
 * 5. Firas Ommran Ahmed Mohamed El-Sayed - 25102434
 * 6. Youssef Mahmoud Hamed Behery - 25102327
 */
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
