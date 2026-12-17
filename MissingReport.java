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
public class MissingReport { // a report from a student about something they lost

    // what the student lost and how to reach them
    String personName;
    String contact;
    String description;
    String dateLost;
    String locationLost;

    MissingReport(String personName, String contact, String description,
                  String dateLost, String locationLost) {
        this.personName = personName;
        this.contact = contact;
        this.description = description;
        this.dateLost = dateLost;
        this.locationLost = locationLost;
    }

    // one line of the report, used when we print the list
    public String toString() {
        return personName + " (" + contact + ") lost: " + description
                + " | around " + dateLost + " | " + locationLost;
    }

}
