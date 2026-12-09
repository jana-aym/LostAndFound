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
    static BST items = new BST(); // the tree of the found items, ordered by id
    static ClaimQueue claims = new ClaimQueue(); // the queue of the pending claims, oldest first
    static HistoryList history = new HistoryList(); // the linked list of every action we did

    static MissingReport[] missing = new MissingReport[100]; // fixed array, only saved and printed
    static int missingCount = 0; // how many places of the array are used

    // the big text box where all the results are written (this replaces System.out.println)
    static JTextArea output = new JTextArea();

    public static void main(String[] args) { // the program starts here

        Database.open(); // open the database file
        if (Database.isEmpty()) { // first run, nothing saved yet
            loadSampleData(); // fill the tree, the history and the array with sample data
            Database.saveSampleData(items, missing, missingCount); // copy the sample data into the database
        } else { // next runs, bring back what was saved
            missingCount = Database.loadAll(items, claims, history, missing); // refill the tree, the queue, the history and the array
        }

        // ---------- the window ----------
        JFrame frame = new JFrame("CAMPUS LOST AND FOUND"); // create the window (the text is its title)
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // closing the window ends the program
        frame.setSize(900, 560); // width and height in pixels
        frame.setLayout(new BorderLayout()); // split the window into five areas: north, south, east, west, center

        output.setEditable(false); // the user reads it, does not type in it
        output.setFont(new Font("Monospaced", Font.PLAIN, 13)); // fixed width so the columns line up
        frame.add(new JScrollPane(output), BorderLayout.CENTER); // scroll bar around the text box, in the middle

        // ---------- the buttons (these replace the console menu) ----------
        JPanel buttons = new JPanel(new GridLayout(0, 1, 4, 4)); // a panel for the buttons: one column, 4 pixel gaps
        // addButton = create button , addButton(buttons, "text on button" , () -> method())
        // lambda: () means no parameters, -> calls the method after it, so we do not need a whole class
        addButton(buttons, "1. Add a found item", () -> addItem()); // button 1 runs addItem()
        addButton(buttons, "2. Search an item by id", () -> searchById());
        addButton(buttons, "3. Search items by category", () -> searchByCategory());
        addButton(buttons, "4. Search items by location", () -> searchByLocation());
        addButton(buttons, "5. Search items by date found", () -> searchByDate());
        addButton(buttons, "6. Search items by description", () -> searchByDescription());
        addButton(buttons, "7. Report a missing item", () -> addMissingReport());
        addButton(buttons, "8. Make a claim on an item", () -> makeClaim());
        addButton(buttons, "9. Process the next pending claim", () -> processNextClaim());
        addButton(buttons, "10. Show all items sorted by date found", () -> showByDate());
        addButton(buttons, "11. Show unclaimed items sorted by category", () -> showUnclaimedByCategory());
        addButton(buttons, "12. Show pending claims queue", () -> show(claims.printAll())); // the queue returns the text, show prints it
        addButton(buttons, "13. Show history", () -> show(history.printAll())); // the linked list returns the text
        addButton(buttons, "14. Show missing-item reports", () -> showMissingReports());
        addButton(buttons, "Clear screen", () -> output.setText("")); // empty the text box
        addButton(buttons, "0. Exit", () -> System.exit(0)); // close the program
        frame.add(buttons, BorderLayout.WEST); // the column of buttons on the left
        frame.setLocationRelativeTo(null); // put the window in the middle of the screen
        frame.setVisible(true); // make the window visible
    }

    // ---------- helpers ----------

    // makes one button and connects it to the method that runs when it is clicked
    static void addButton(JPanel panel, String text, Runnable action) { // Runnable = any code with no parameters and no return
        JButton button = new JButton(text); // create the button with the text we passed
        button.addActionListener(e -> action.run()); // when clicked, run the action
        panel.add(button); // add it to the panel
    }

    // replaces System.out.println: writes one line in the text box
    static void show(String text) {
        output.append(text + "\n"); // print the text in the text box and start a new line
        output.setCaretPosition(output.getDocument().getLength()); // move the cursor to the end of the text, so the box scrolls down and shows the newest line
    }

    // replaces input.nextLine(): asks in a small input window, returns null if Cancel is pressed
    static String ask(String question) {
        String answer = JOptionPane.showInputDialog(null, question); // open a small window asking the question
        if (answer == null) return null; // Cancel: the caller stops
        return answer.trim(); // remove spaces before and after
    }

    // returns -1 if cancelled or if the text is not a number
    static int readInt(String question) {
        String line = ask(question); //call ask
        if (line == null) return -1; // Cancel
        try {
            return Integer.parseInt(line); // turn the text into a number
        } catch (NumberFormatException e) { // the user typed letters
            show("  Please type a number.");
            return -1;
        }
    }

    // ---------- 1 ----------
    static void addItem() {
        int id = readInt("Item id:"); // ask for the id as a number
        if (id < 0) return; // cancelled or not a number
        if (items.search(id) != null) { // the id must be free before we store anything
            show("  This id is already used.");
            return;
        }
        String description = ask("Description:");
        if (description == null) return; // Cancel stops the whole add
        String category = ask("Category:");
        if (category == null) return;
        String date = ask("Date found (yyyy-mm-dd):");
        if (date == null) return;
        String location = ask("Location found:");
        if (location == null) return;

        items.insert(new Item(id, description, category, date, location)); // store it in the tree
        history.add("added", id, LocalDate.now().toString()); // write it in the log
        Database.saveItem(items.search(id)); // save the item in the database
        Database.saveHistory("added", id, LocalDate.now().toString()); // save it in the history table
        show("  Item #" + id + " stored."); // call show to print it in the text box
    }

    // ---------- 2 ----------
    static void searchById() {
        int id = readInt("Item id:"); // check that it is a number
        if (id < 0) return;
        Item item = items.search(id); // one search in the tree
        if (item == null) show("  No item with this id.");
        else show("  " + item); //found it -> print toString of Item
    }

    // ---------- 3 ----------
    static void searchByCategory() {
        String category = ask("Category:");
        if (category == null) return;
        show(items.printByCategory(category)); // the tree returns the text
    }

    // ---------- 4 ----------
    static void searchByLocation() {
        String location = ask("Location:");
        if (location == null) return;
        show(items.printByLocation(location)); // the tree returns the text
    }

    // ---------- 5 ----------
    static void searchByDate() {
        String date = ask("Date (yyyy-mm-dd):");
        if (date == null) return;
        show(items.printByDate(date)); // the tree returns the text
    }

    // ---------- 6 ----------
    static void searchByDescription() {
        String word = ask("Word in the description:");
        if (word == null) return;
        show(items.printByDescription(word)); // the tree returns the text
    }

    // ---------- 7 ----------
    static void addMissingReport() {
        if (missingCount >= missing.length) { // the array is full
            show("  The missing-report list is full.");
            return;
        }
        String name = ask("Your name:");
        if (name == null) return;
        String contact = ask("Contact:");
        if (contact == null) return;
        String description = ask("What did you lose:");
        if (description == null) return;
        String date = ask("Date lost (yyyy-mm-dd):");
        if (date == null) return;
        String location = ask("Where:");
        if (location == null) return;

        missing[missingCount] = new MissingReport(name, contact, description, date, location); // next free place
        missingCount++; // one place is used now
        Database.saveMissing(missing[missingCount - 1]); // save the report in the database
        show("  Report saved. Staff will check the stored items.");
    }

    // ---------- 8 ----------
    static void makeClaim() {
        int id = readInt("Item id you are claiming:");
        if (id < 0) return;
        Item item = items.search(id); // the item must be in the tree
        if (item == null) { // the item must exist
            show("  No item with this id.");
            return;
        }
        if (!item.status.equals("stored")) { // and it must still be here, not already claimed
            show("  This item is already " + item.status + ".");
            return;
        }
        String name = ask("Your name:");
        if (name == null) return;
        String contact = ask("Contact:");
        if (contact == null) return;

        claims.enqueue(name, contact, id, LocalDate.now().toString()); // goes to the end of the queue
        history.add("claim", id, LocalDate.now().toString());
        Database.saveClaim(name, contact, id, LocalDate.now().toString()); // save the claim in the database
        Database.saveHistory("claim", id, LocalDate.now().toString()); // save it in the history table
        show("  Claim added. Position in the queue: " + claims.size()); // size = how many are waiting now
    }

    // ---------- 9 ----------
    static void processNextClaim() {
        if (claims.isEmpty()) {
            show("  (no pending claims)");
            return;
        }
        Claim c = claims.dequeue(); // always the oldest claim
        Database.deleteOldestClaim(); // remove it from the database too
        Item item = items.search(c.itemId); // find the item this claim is about

        show("  Claim by " + c.claimerName + " on item #" + c.itemId);
        if (item == null) { // the item may have been removed in the meantime
            show("  This item no longer exists. Claim closed.");
            return;
        }
        show("  Item: " + item); // print the item so staff can check the details

        // yes / no window
        int answer = JOptionPane.showConfirmDialog(null,
                "Was ownership verified with the identifying details?", // the question
                "Verify claim", JOptionPane.YES_NO_OPTION); // the title of the small window

        if (answer == JOptionPane.YES_OPTION) { // ownership confirmed
            item.status = "claimed"; // the item is no longer stored
            Database.updateStatus(c.itemId, "claimed"); // save the new status
            history.add("returned", c.itemId, LocalDate.now().toString()); // record it
            Database.saveHistory("returned", c.itemId, LocalDate.now().toString()); // save it in the history table
            show("  Item #" + c.itemId + " returned to " + c.claimerName + ".");
        } else { // not confirmed
            history.add("rejected", c.itemId, LocalDate.now().toString()); // record the rejection
            Database.saveHistory("rejected", c.itemId, LocalDate.now().toString()); // save it in the history table
            show("  Claim rejected. Item stays stored."); // and the item stays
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
        for (int i = 0; i < all.length; i++) show("  " + all[i]); // one line for each item
    }

    // ---------- 11 ----------
    static void showUnclaimedByCategory() {
        Item[] all = items.inOrder(); // all the items in id order
        int unclaimed = 0;
        for (int i = 0; i < all.length; i++) { // first count how many are still stored
            if (all[i].status.equals("stored")) unclaimed++; // this one is still here
        }
        if (unclaimed == 0) {
            show("  (everything has been claimed or disposed)");
            return;
        }
        Item[] result = new Item[unclaimed]; // an array of exactly the right size
        int k = 0; // where we write in result
        for (int i = 0; i < all.length; i++) { // copy only the stored ones
            if (all[i].status.equals("stored")) {
                result[k] = all[i]; // copy it
                k++; // next place in result
            }
        }
        Sorting.byCategory(result); // sort that copy by category, then by id
        show("  Unclaimed items, grouped by category:");
        for (int i = 0; i < result.length; i++) show("  " + result[i]); //print the unclaimed items
    }

    // ---------- 14 ----------
    static void showMissingReports() {
        if (missingCount == 0) {
            show("  (no missing-item reports)");
            return;
        }
        for (int i = 0; i < missingCount; i++) { // only the used places
            show("  " + (i + 1) + ") " + missing[i]); // number the report, then print it
        }
    }

    // sample data so the program can be demonstrated straight away
    static void loadSampleData() {
        items.insert(new Item(3, "blue backpack", "bag", "2026-12-01", "library")); // the tree puts them in id order by itself
        items.insert(new Item(1, "black phone charger", "electronics", "2026-11-28", "lab 3"));
        items.insert(new Item(5, "student id card", "card", "2026-12-04", "cafeteria"));
        items.insert(new Item(2, "set of keys", "keys", "2026-11-30", "gym"));
        items.insert(new Item(4, "green notebook", "stationery", "2026-12-02", "room B12"));

        history.add("added", 3, "2026-12-01"); // the same five items in the history list
        history.add("added", 1, "2026-11-28");
        history.add("added", 5, "2026-12-04");
        history.add("added", 2, "2026-11-30");
        history.add("added", 4, "2026-12-02");

        missing[0] = new MissingReport("Noor", "0100 000 0000", "blue backpack with a keychain", // one sample missing report
                "2026-11-30", "library");
        missingCount = 1; // one place of the array is used
    }

}
