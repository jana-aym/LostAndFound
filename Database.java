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
import java.sql.*;

// The database part of the project: saves the data in a SQLite file (lostandfound.db)
// so nothing is lost when the program is closed.
// The database is the permanent copy: we load it when the program starts & we write every change to it.
public class Database {

    private static Connection connection = null; // the open link to the database file

    // one place for every database message: the console and the window both get it,
    // so a missing jar or a locked file is visible in the program and not only in a terminal
    static void report(String message) {
        System.out.println(message);
        Main.show("  " + message);
    }

    // opens the database file (it is created if it does not exist) and creates the tables
    // returns false if the SQLite driver jar is missing -> the program then works in memory only, like before
    static boolean open() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:lostandfound.db"); // jdbc:sqlite:<file name> ,open connection
            Statement st = connection.createStatement(); // statement is used to send SQL text to the database
//CREATE TABLE IF NOT EXISTS className = create new table for each class if not exist 
// PRIMARY KEY = the column that identifies each row, so it cannot be duplicated
//st.execute = runs the sentences and returns boolean 
            st.execute("CREATE TABLE IF NOT EXISTS items ("
                    + "id INTEGER PRIMARY KEY, description TEXT, category TEXT, "
                    + "dateFound TEXT, locationFound TEXT, status TEXT)");
            // claims has its own number (AUTOINCREMENT) so we know which claim is the oldest (database calculates it automatically = biggest num + 1 each time)
            st.execute("CREATE TABLE IF NOT EXISTS claims ("
                    + "num INTEGER PRIMARY KEY AUTOINCREMENT, claimerName TEXT, contact TEXT, "
                    + "itemId INTEGER, date TEXT, identifyingDetails TEXT, "
                    + "verified INTEGER DEFAULT 0, outcome TEXT DEFAULT 'pending')");
            // adds the columns to a database file created before this change
            try { st.execute("ALTER TABLE claims ADD COLUMN identifyingDetails TEXT"); } catch (SQLException exists) { }
            try { st.execute("ALTER TABLE claims ADD COLUMN verified INTEGER DEFAULT 0"); } catch (SQLException exists) { }
            try { st.execute("ALTER TABLE claims ADD COLUMN outcome TEXT DEFAULT 'pending'"); } catch (SQLException exists) { }
            st.execute("CREATE TABLE IF NOT EXISTS history ("
                    + "num INTEGER PRIMARY KEY AUTOINCREMENT, action TEXT, itemId INTEGER, date TEXT)");
            st.execute("CREATE TABLE IF NOT EXISTS missing ("
                    + "num INTEGER PRIMARY KEY AUTOINCREMENT, personName TEXT, contact TEXT, "
                    + "description TEXT, dateLost TEXT, locationLost TEXT)");
            st.close(); //close the statement to free the resources
            return true;
        } catch (SQLException e) {
            report("Database not available, working in memory only: " + e.getMessage());
            connection = null;
            return false;
        }
    }

    // true when the database is not open or has no items yet (first run) -> we need the sample data
    static boolean isEmpty() {
        if (connection == null) return true;
        try {
            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM items"); // how many rows in items
            rs.next(); // move to the first (and only) result row
            int n = rs.getInt(1);
            rs.close();
            st.close();
            return n == 0;
        } catch (SQLException e) {
            report("Database error: " + e.getMessage());
            return true;
        }
    }

    // ---------- writing (called when something changes) ----------

    static void saveItem(Item item) {
        if (connection == null) return; // no database -> do nothing
        try {
            // the ? signs are filled by the set methods below (safer than joining the text by hand)
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT OR REPLACE INTO items VALUES (?, ?, ?, ?, ?, ?)");
            ps.setInt(1, item.id);
            ps.setString(2, item.description);
            ps.setString(3, item.category);
            ps.setString(4, item.dateFound);
            ps.setString(5, item.locationFound);
            ps.setString(6, item.status);
            ps.executeUpdate(); // run the command
            ps.close();
        } catch (SQLException e) {
            report("Database error: " + e.getMessage());
        }
    }

    // changes the status of one item (stored -> claimed)
    static void updateStatus(int itemId, String status) {
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement("UPDATE items SET status = ? WHERE id = ?");
            ps.setString(1, status);
            ps.setInt(2, itemId);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            report("Database error: " + e.getMessage());
        }
    }

    static void saveClaim(String claimerName, String contact, int itemId, String date, String identifyingDetails) {
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO claims (claimerName, contact, itemId, date, identifyingDetails) VALUES (?, ?, ?, ?, ?)");
            ps.setString(1, claimerName);
            ps.setString(2, contact);
            ps.setInt(3, itemId);
            ps.setString(4, date);
            ps.setString(5, identifyingDetails);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            report("Database error: " + e.getMessage());
        }
    }

    // the queue removes the oldest pending claim, so we mark the claim with the smallest number
    // the row stays in the table, which is how a processed claim is still recorded after it leaves the queue
    static void markOldestClaimProcessed(String outcome, boolean verified) {
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "UPDATE claims SET outcome = ?, verified = ? "
                            + "WHERE num = (SELECT MIN(num) FROM claims WHERE COALESCE(outcome, 'pending') = 'pending')");
            ps.setString(1, outcome);
            ps.setInt(2, verified ? 1 : 0);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            report("Database error: " + e.getMessage());
        }
    }

    static void saveHistory(String action, int itemId, String date) {
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO history (action, itemId, date) VALUES (?, ?, ?)");
            ps.setString(1, action);
            ps.setInt(2, itemId);
            ps.setString(3, date);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            report("Database error: " + e.getMessage());
        }
    }

    static void saveMissing(MissingReport r) {
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO missing (personName, contact, description, dateLost, locationLost) "
                            + "VALUES (?, ?, ?, ?, ?)");
            ps.setString(1, r.personName);
            ps.setString(2, r.contact);
            ps.setString(3, r.description);
            ps.setString(4, r.dateLost);
            ps.setString(5, r.locationLost);
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            report("Database error: " + e.getMessage());
        }
    }

    // every claim that has been processed, oldest first, with who claimed, what they said and whether it was verified
    static String processedClaimsText() {
        if (connection == null) return "(no database: processed claims are not stored)";
        String result = "";
        try {
            Statement st = connection.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM claims "
                    + "WHERE COALESCE(outcome, 'pending') <> 'pending' ORDER BY num");
            while (rs.next()) {
                result += "claim #" + rs.getInt("num")
                        + " | item #" + rs.getInt("itemId")
                        + " | " + rs.getString("claimerName")
                        + " | " + rs.getString("outcome")
                        + " | verified: " + (rs.getInt("verified") == 1 ? "yes" : "no")
                        + " | " + rs.getString("date") + "\n"
                        + "     contact: " + rs.getString("contact")
                        + " | details: " + rs.getString("identifyingDetails") + "\n";
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
        if (result.equals("")) return "(no processed claims yet)";
        return result;
    }

    // first run only: copies the sample data (already in memory) into the database
    // the history of the sample data is one "added" line per item, with the date found
    static void saveSampleData(BST items, MissingReport[] missing, int missingCount) {
        Item[] all = items.inOrder();
        for (int i = 0; i < all.length; i++) {
            saveItem(all[i]);
            saveHistory("added", all[i].id, all[i].dateFound);
        }
        for (int i = 0; i < missingCount; i++) {
            saveMissing(missing[i]);
        }
    }

    // ---------- reading (called once when the program starts) ----------

    // reads everything from the database and puts it back in the data structures
    // returns the number of missing reports (Main needs it for missingCount)
    static int loadAll(BST items, ClaimQueue claims, HistoryList history, MissingReport[] missing) {
        int missingCount = 0;
        if (connection == null) return 0;
        try {
            Statement st = connection.createStatement();

            ResultSet rs = st.executeQuery("SELECT * FROM items ORDER BY id");
            int itemCount = 0; // count the rows first so the array has the right size
            while (rs.next()) itemCount++;
            rs.close();

            rs = st.executeQuery("SELECT * FROM items ORDER BY id");
            Item[] loaded = new Item[itemCount];
            int pos = 0;
            while (rs.next()) { // one loop turn for each row
                Item item = new Item(rs.getInt("id"), rs.getString("description"),
                        rs.getString("category"), rs.getString("dateFound"),
                        rs.getString("locationFound"));
                item.status = rs.getString("status"); // the saved status (the constructor sets "stored")
                loaded[pos] = item;
                pos++;
            }
            rs.close();
            items.buildBalanced(loaded); // the middle item becomes the root, so the tree stays short

            rs = st.executeQuery("SELECT * FROM claims WHERE COALESCE(outcome, 'pending') = 'pending' ORDER BY num"); // oldest pending first
            while (rs.next()) {
                claims.enqueue(rs.getString("claimerName"), rs.getString("contact"),
                        rs.getInt("itemId"), rs.getString("date"), rs.getString("identifyingDetails"));
            }
            rs.close();

            rs = st.executeQuery("SELECT * FROM history ORDER BY num");
            while (rs.next()) {
                history.add(rs.getString("action"), rs.getInt("itemId"), rs.getString("date"));
            }
            rs.close();

            rs = st.executeQuery("SELECT * FROM missing ORDER BY num");
            while (rs.next() && missingCount < missing.length) { // the array has a fixed size
                missing[missingCount] = new MissingReport(rs.getString("personName"),
                        rs.getString("contact"), rs.getString("description"),
                        rs.getString("dateLost"), rs.getString("locationLost"));
                missingCount++;
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            report("Database error: " + e.getMessage());
        }
        return missingCount;
    }
}
