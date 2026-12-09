public class Item { // one found item: only the data, no methods that do work

    int id; // the number of the item, unique, and we search by it
    String description; // what the item is (blue backpack, set of keys...)
    String category; // bag, electronics, card, keys, stationery
    String dateFound;       // year-month-day
    String locationFound; // where it was found (library, lab 3...)
    String status; // stored, claimed or disposed

    Item(int id, String description, String category, // the constructor: builds a new item from the values we pass
         String dateFound, String locationFound) { // the parameters have the same names as the fields
        this.id = id; // this.id = the field of this object, id = the parameter we got
        this.description = description; // same idea for the description
        this.category = category;
        this.dateFound = dateFound;
        this.locationFound = locationFound;
        this.status = "stored"; //every new item starts as stored
    }

    public String toString() { // called by itself when we print the object with + or println
        return "#" + id + " | " + description + " | " + category // the text of one item, columns separated by |
                + " | " + dateFound + " | " + locationFound + " | " + status; // the + here joins strings, it does not add numbers
    }


}
