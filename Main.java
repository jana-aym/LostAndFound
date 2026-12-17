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
import java.time.LocalDate; // used to write today's date in the history
import java.awt.*;          // window tools: BorderLayout, GridLayout, Font
import javax.swing.*;        // window parts: JFrame, JPanel, JButton, JTextArea, JOptionPane

public class Main { // builds the window and runs the action behind every button

    // one shared copy of every data structure, so all the buttons work on the same data
    static BST items = new BST();
    static ClaimQueue claims = new ClaimQueue();
    static HistoryList history = new HistoryList();

    static MissingReport[] missing = new MissingReport[100]; // fixed array, only saved and printed
    static int missingCount = 0;

    // the big text box where all the results are written (this replaces System.out.println)
    static JTextArea output = new JTextArea();

    public static void main(String[] args) {

        Database.open(); // open the database file
        if (Database.isEmpty()) { // first run, nothing saved yet
            loadSampleData();
            Database.saveSampleData(items, missing, missingCount); // copy the sample data into the database
        } else { // next runs, bring back what was saved
            missingCount = Database.loadAll(items, claims, history, missing);
        }

        // ---------- the window ----------
        JFrame frame = new JFrame("CAMPUS LOST AND FOUND");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1240, 620);
        frame.setLayout(new BorderLayout());

        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 13));
        frame.add(new JScrollPane(output), BorderLayout.CENTER);

        // ---------- the buttons (these replace the console menu) ----------
        JPanel buttons = new JPanel(new GridLayout(0, 1, 4, 4)); // a panel for the buttons: one column, 4 pixel gaps
        // addButton = create button , addButton(buttons, "text on button" , () -> method())
        // lambda: () means no parameters, -> calls the method after it, so we do not need a whole class
        addButton(buttons, "1. Add a found item", () -> addItem());
        addButton(buttons, "2. Search an item by id", () -> searchById());
        addButton(buttons, "3. Search items by category", () -> searchByCategory());
        addButton(buttons, "4. Search items by location", () -> searchByLocation());
        addButton(buttons, "5. Search items by date found", () -> searchByDate());
        addButton(buttons, "6. Search items by description", () -> searchByDescription());
        addButton(buttons, "7. Report a missing item", () -> addMissingReport());
        addButton(buttons, "8. Make a claim on an item", () -> makeClaim());
        addButton(buttons, "9. Process the next pending claim", () -> processNextClaim());
        addButton(buttons, "10. Show all items sorted by date found", () -> showByDate());
        addButton(buttons, "11. Show unclaimed items (by date or category)", () -> showUnclaimedByCategory());
        addButton(buttons, "12. Show pending claims queue", () -> show(claims.printAll()));
        addButton(buttons, "13. Show history", () -> show(history.printAll()));
        addButton(buttons, "14. Show missing-item reports", () -> showMissingReports());
        addButton(buttons, "15. Change an item's status", () -> changeStatus());
        addButton(buttons, "16. Search missing-item reports", () -> searchMissingReports());
        addButton(buttons, "17. Show processed claims", () -> showProcessedClaims());
        addButton(buttons, "Clear screen", () -> output.setText(""));
        addButton(buttons, "0. Exit", () -> System.exit(0));
        frame.add(buttons, BorderLayout.WEST);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // ---------- helpers ----------

    // makes one button and connects it to the method that runs when it is clicked
    static void addButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    // replaces System.out.println: writes one line in the text box
    static void show(String text) {
        output.append(text + "\n");
        output.setCaretPosition(output.getDocument().getLength()); // move the cursor to the end of the text, so the box scrolls down and shows the newest line
    }

    // replaces input.nextLine(): asks in a small input window, returns null if Cancel is pressed
    static String ask(String question) {
        String answer = JOptionPane.showInputDialog(null, question);
        if (answer == null) return null; // Cancel: the caller stops
        return answer.trim();
    }

    // returns -1 if cancelled, if the text is not a number, or if the number is negative
    static int readInt(String question) {
        String line = ask(question);
        if (line == null) return -1; // Cancel: the caller stops
        try {
            int value = Integer.parseInt(line);
            if (value < 0) { // an id is never negative, so this is a typing mistake
                show("  An id cannot be negative.");
                return -1;
            }
            return value;
        } catch (NumberFormatException e) { // the user typed letters
            show("  Please type a number.");
            return -1;
        }
    }

    // asks for a value that must not be empty: Cancel and an empty box both stop the action
    static String askFilled(String question) {
        String answer = ask(question);
        if (answer == null) return null;
        if (answer.equals("")) {
            show("  This cannot be empty, so nothing was saved.");
            return null;
        }
        return answer;
    }

    // ---------- 1 ----------
    static void addItem() {
        int id = readInt("Item id:");
        if (id < 0) return; // cancelled or not a number
        if (items.search(id) != null) { // the id must be free before we store anything
            show("  This id is already used.");
            return;
        }
        String description = askFilled("Description:");
        if (description == null) return;
        String category = askFilled("Category:");
        if (category == null) return;
        String date = askFilled("Date found (yyyy-mm-dd):");
        if (date == null) return;
        String location = askFilled("Location found:");
        if (location == null) return;

        items.insert(new Item(id, description, category, date, location));
        history.add("added", id, LocalDate.now().toString());
        Database.saveItem(items.search(id));
        Database.saveHistory("added", id, LocalDate.now().toString());
        show("  Item #" + id + " stored.");
    }

    // ---------- 2 ----------
    static void searchById() {
        int id = readInt("Item id:");
        if (id < 0) return;
        Item item = items.search(id);
        if (item == null) show("  No item with this id.");
        else show("  " + item);
    }

    // a search that found nothing comes back as one short message in brackets,
    // which sits two spaces in like every other line in the box
    static void showSearch(String result) {
        if (result.startsWith("(")) show("  " + result);
        else show(result);
    }

    // ---------- 3 ----------
    static void searchByCategory() {
        String category = ask("Category:");
        if (category == null) return;
        showSearch(items.printByCategory(category));
    }

    // ---------- 4 ----------
    static void searchByLocation() {
        String location = ask("Location:");
        if (location == null) return;
        showSearch(items.printByLocation(location));
    }

    // ---------- 5 ----------
    static void searchByDate() {
        String date = ask("Date (yyyy-mm-dd):");
        if (date == null) return;
        showSearch(items.printByDate(date));
    }

    // ---------- 6 ----------
    static void searchByDescription() {
        String word = ask("Word in the description:");
        if (word == null) return;
        showSearch(items.printByDescription(word));
    }

    // ---------- 7 ----------
    static void addMissingReport() {
        if (missingCount >= missing.length) { // the array is full
            show("  The missing-report list is full.");
            return;
        }
        String name = askFilled("Your name:");
        if (name == null) return;
        String contact = askFilled("Contact:");
        if (contact == null) return;
        String description = askFilled("What did you lose:");
        if (description == null) return;
        String date = askFilled("Date lost (yyyy-mm-dd):");
        if (date == null) return;
        String location = askFilled("Where:");
        if (location == null) return;

        missing[missingCount] = new MissingReport(name, contact, description, date, location);
        missingCount++;
        Database.saveMissing(missing[missingCount - 1]);
        show("  Report saved. Staff will check the stored items.");
    }

    // ---------- 8 ----------
    static void makeClaim() {
        int id = readInt("Item id you are claiming:");
        if (id < 0) return;
        Item item = items.search(id);
        if (item == null) { // the item must exist
            show("  No item with this id.");
            return;
        }
        if (!item.status.equals("stored")) { // and it must still be here, not already claimed
            show("  This item is already " + item.status + ".");
            return;
        }
        String name = askFilled("Your name:");
        if (name == null) return;
        String contact = askFilled("Contact:");
        if (contact == null) return;
        String details = askFilled("Identifying details only the owner knows:");
        if (details == null) return;

        claims.enqueue(name, contact, id, LocalDate.now().toString(), details);
        history.add("claim", id, LocalDate.now().toString());
        Database.saveClaim(name, contact, id, LocalDate.now().toString(), details);
        Database.saveHistory("claim", id, LocalDate.now().toString());
        show("  Claim added. Position in the queue: " + claims.size());
    }

    // ---------- 9 ----------
    static void processNextClaim() {
        if (claims.isEmpty()) {
            show("  (no pending claims)");
            return;
        }
        Claim c = claims.dequeue(); // always the oldest claim
        Item item = items.search(c.itemId);

        show("  Claim by " + c.claimerName + " on item #" + c.itemId);
        if (item == null) { // the item is not in the tree any more
            history.add("rejected", c.itemId, LocalDate.now().toString());
            Database.saveHistory("rejected", c.itemId, LocalDate.now().toString());
            Database.markOldestClaimProcessed("rejected", false); // close it in the file too, so a restart does not bring it back
            show("  This item no longer exists. Claim closed.");
            return;
        }
        show("  Item: " + item);

        // yes / no window
        int answer = JOptionPane.showConfirmDialog(null,
                "Was ownership verified with the identifying details?\n\nGiven: " + c.identifyingDetails,
                "Verify claim", JOptionPane.YES_NO_OPTION);
        c.verified = (answer == JOptionPane.YES_OPTION); // record the staff answer on the claim

        if (answer == JOptionPane.YES_OPTION) { // ownership confirmed
            if (!item.status.equals("stored")) { // someone already took it
                history.add("rejected", c.itemId, LocalDate.now().toString());
                Database.saveHistory("rejected", c.itemId, LocalDate.now().toString());
                Database.markOldestClaimProcessed("rejected", true); // ownership was verified, the item was gone
                show("  Item #" + c.itemId + " is already " + item.status + ". Claim rejected.");
            } else {
                item.status = "claimed"; // the item is no longer stored
                Database.updateStatus(c.itemId, "claimed");
                history.add("returned", c.itemId, LocalDate.now().toString());
                Database.saveHistory("returned", c.itemId, LocalDate.now().toString());
                Database.markOldestClaimProcessed("returned", true);
                show("  Item #" + c.itemId + " returned to " + c.claimerName + ".");
            }
        } else { // not confirmed
            history.add("rejected", c.itemId, LocalDate.now().toString());
            Database.saveHistory("rejected", c.itemId, LocalDate.now().toString());
            Database.markOldestClaimProcessed("rejected", false);
            show("  Claim rejected. Item stays stored.");
        }
    }

    // ---------- 10 ----------
    static void showByDate() {
        Item[] all = items.inOrder(); // copy of the items, already in id order
        if (all.length == 0) {
            show("  (no items yet)");
            return;
        }
        Sorting.byDateFound(all); // sort the copy, the tree itself is not touched
        show("  All items, oldest first:");
        for (int i = 0; i < all.length; i++) show("  " + all[i]);
    }

    // ---------- 11 ----------
    static void showUnclaimedByCategory() {
        Item[] all = items.inOrder();
        int unclaimed = 0;
        for (int i = 0; i < all.length; i++) { // first count how many are still stored
            if (all[i].status.equals("stored")) unclaimed++;
        }
        if (unclaimed == 0) {
            show("  (everything has been claimed or disposed)");
            return;
        }
        Item[] result = new Item[unclaimed]; // an array of exactly the right size
        int k = 0;
        for (int i = 0; i < all.length; i++) { // copy only the stored ones
            if (all[i].status.equals("stored")) {
                result[k] = all[i];
                k++;
            }
        }
        String how = ask("Sort by date found (d) or by category (c)?");
        if (how == null) return;
        if (how.equalsIgnoreCase("d")) {
            Sorting.byDateFound(result); // oldest found first
            show("  Unclaimed items, oldest found first:");
        } else {
            Sorting.byCategory(result); // category, then id
            show("  Unclaimed items, grouped by category:");
        }
        for (int i = 0; i < result.length; i++) show("  " + result[i]);
    }

    // ---------- 14 ----------
    static void showMissingReports() {
        if (missingCount == 0) {
            show("  (no missing-item reports)");
            return;
        }
        for (int i = 0; i < missingCount; i++) { // only the used places
            show("  " + (i + 1) + ") " + missing[i]);
        }
    }

    // ---------- 15 ----------
    static void changeStatus() {
        int id = readInt("Item id:");
        if (id < 0) return;
        Item item = items.search(id);
        if (item == null) {
            show("  No item with this id.");
            return;
        }
        String status = ask("New status (stored / claimed / disposed):");
        if (status == null) return;
        status = status.toLowerCase();
        if (!status.equals("stored") && !status.equals("claimed") && !status.equals("disposed")) {
            show("  Status must be stored, claimed or disposed.");
            return;
        }
        String action = status;
        if (status.equals("claimed")) { // set by hand: no claim row and no verification behind it
            action = "claimed manually";
            show("  Warning: item #" + id + " is marked claimed by hand, with no claim and no verification.");
        }
        item.status = status;
        Database.updateStatus(id, status);
        history.add(action, id, LocalDate.now().toString());
        Database.saveHistory(action, id, LocalDate.now().toString());
        show("  Item #" + id + " is now " + status + ".");
    }

    // ---------- 16 ----------
    static void searchMissingReports() {
        String word = ask("Word in the description, location or name:");
        if (word == null) return;
        if (word.trim().equals("")) {
            show("  (type a word to search for)");
            return;
        }
        String w = word.toLowerCase();
        int found = 0;
        for (int i = 0; i < missingCount; i++) {
            if (missing[i].description.toLowerCase().contains(w)
                    || missing[i].locationLost.toLowerCase().contains(w)
                    || missing[i].personName.toLowerCase().contains(w)) {
                show("  " + (i + 1) + ") " + missing[i]);
                found++;
            }
        }
        if (found == 0) show("  (no report matches)");
    }

    // ---------- 17 ----------
    static void showProcessedClaims() {
        show(Database.processedClaimsText());
    }

    // sample data so the program can be demonstrated straight away
    static void loadSampleData() {
        items.insert(new Item(3, "blue backpack", "bag", "2026-12-01", "library"));
        items.insert(new Item(1, "black phone charger", "electronics", "2026-11-28", "lab 3"));
        items.insert(new Item(5, "student id card", "card", "2026-12-04", "cafeteria"));
        items.insert(new Item(2, "set of keys", "keys", "2026-11-30", "gym"));
        items.insert(new Item(4, "green notebook", "stationery", "2026-12-02", "room B12"));

        history.add("added", 3, "2026-12-01");
        history.add("added", 1, "2026-11-28");
        history.add("added", 5, "2026-12-04");
        history.add("added", 2, "2026-11-30");
        history.add("added", 4, "2026-12-02");

        missing[0] = new MissingReport("Noor", "0100 000 0000", "blue backpack with a keychain",
                "2026-11-30", "library");
        missingCount = 1;
    }

}
