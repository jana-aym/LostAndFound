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
