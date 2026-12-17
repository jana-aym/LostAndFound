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
public class Item { // one found item: only the data, no methods that do work

    // the fields of one item, the same columns as the items table
    int id;
    String description;
    String category;
    String dateFound;       // year-month-day
    String locationFound;
    String status;

    // the constructor: builds a new item from the values we pass
    Item(int id, String description, String category,
         String dateFound, String locationFound) {
        this.id = id;
        this.description = description;
        this.category = category;
        this.dateFound = dateFound;
        this.locationFound = locationFound;
        this.status = "stored"; //every new item starts as stored
    }

    // the text of one item, columns separated by |
    public String toString() {
        return "#" + id + " | " + description + " | " + category
                + " | " + dateFound + " | " + locationFound + " | " + status;
    }


}
