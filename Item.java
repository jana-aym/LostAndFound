public class Item {

    int id;
    String description;
    String category;
    String dateFound;       // year-month-day
    String locationFound;
    String status;

    Item(int id, String description, String category,
         String dateFound, String locationFound) {
        this.id = id;
        this.description = description;
        this.category = category;
        this.dateFound = dateFound;
        this.locationFound = locationFound;
        this.status = "stored"; //every new item starts as stored
    }

    public String toString() {
        return "#" + id + " | " + description + " | " + category
                + " | " + dateFound + " | " + locationFound + " | " + status;
    }


}
