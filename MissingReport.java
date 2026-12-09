public class MissingReport {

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

    public String toString() {
        return personName + " (" + contact + ") lost: " + description
                + " | around " + dateLost + " | " + locationLost;
    }

}
