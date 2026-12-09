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
