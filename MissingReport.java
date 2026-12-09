public class MissingReport { // one report from a person who lost something

    String personName; // who lost it
    String contact; // phone or email to reach them
    String description; // what they lost
    String dateLost; // when they lost it
    String locationLost; // where they think they lost it

    MissingReport(String personName, String contact, String description, // the constructor: fills all the fields at once
                  String dateLost, String locationLost) {
        this.personName = personName; // this.field = parameter
        this.contact = contact;
        this.description = description;
        this.dateLost = dateLost;
        this.locationLost = locationLost;
    }

    public String toString() { // the text of one report when we print it
        return personName + " (" + contact + ") lost: " + description
                + " | around " + dateLost + " | " + locationLost;
    }

}
