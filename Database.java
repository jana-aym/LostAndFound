import java.sql.*; // all the database classes: Connection, Statement, ResultSet, SQLException

// The database part of the project: saves the data in a SQLite file (lostandfound.db)
// so nothing is lost when the program is closed.
// The database is the permanent copy: we load it when the program starts & we write every change to it.
public class Database { // the class that keeps all the database methods in one place

    private static Connection connection = null; // the open link to the database file

    // opens the database file (it is created if it does not exist) and creates the tables
    // returns false if the SQLite driver jar is missing -> the program then works in memory only, like before
    static boolean open() { // static = we call it with the class name: Database.open()
        try { // try = run this part, and if an error happens jump to the catch below
            connection = DriverManager.getConnection("jdbc:sqlite:lostandfound.db"); // jdbc:sqlite:<file name> ,open connection
            Statement st = connection.createStatement(); // statement is used to send SQL text to the database
//CREATE TABLE IF NOT EXISTS className = create new table for each class if not exist 
// PRIMARY KEY = the column that identifies each row, so it cannot be duplicated
//st.execute = runs the sentences and returns boolean 
            st.execute("CREATE TABLE IF NOT EXISTS items (" // create the items table if it does not exist yet
                    + "id INTEGER PRIMARY KEY, description TEXT, category TEXT, " // the + joins the pieces of the sql text
                    + "dateFound TEXT, locationFound TEXT, status TEXT)"); // the rest of the columns, all TEXT = text type
            // claims has its own number (AUTOINCREMENT) so we know which claim is the oldest (database calculates it automatically = biggest num + 1 each time)
            st.execute("CREATE TABLE IF NOT EXISTS claims (" // the table of the claims
                    + "num INTEGER PRIMARY KEY AUTOINCREMENT, claimerName TEXT, contact TEXT, " // we do not insert num, the database gives it
                    + "itemId INTEGER, date TEXT)"); // itemId = which item the claim is about
            st.execute("CREATE TABLE IF NOT EXISTS history (" // the table of every action we did
                    + "num INTEGER PRIMARY KEY AUTOINCREMENT, action TEXT, itemId INTEGER, date TEXT)"); // action + which item + the date
            st.execute("CREATE TABLE IF NOT EXISTS missing (" // the table of the missing-item reports
                    + "num INTEGER PRIMARY KEY AUTOINCREMENT, personName TEXT, contact TEXT, " // who reported it and how to reach them
                    + "description TEXT, dateLost TEXT, locationLost TEXT)"); // what was lost, when and where
            st.close(); //close the statement to free the resources
            return true; // true = the database opened
        } catch (SQLException e) { // SQLException = the error type of every database problem
            System.out.println("Database not available, working in memory only: " + e.getMessage()); // print the reason and keep working without the database
            connection = null; // no connection, so every other method returns at once
            return false; // false = we could not open it
        }
    }

    // true when the database is not open or has no items yet (first run) -> we need the sample data
    static boolean isEmpty() { // decides if we have to put the sample data
        if (connection == null) return true; // no database -> treat it as empty
        try {
            Statement st = connection.createStatement(); // a statement to send the select
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM items"); // executeQuery = for select, the result comes back in a resultset
            rs.next(); // move to the first result row (the count has only one row)
            int n = rs.getInt(1); // read the number from column number 1
            rs.close(); // close the resultset first
            st.close(); // then the statement
            return n == 0; // 0 rows = the items table is empty
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return true; // on an error we act like the database is empty
        }
    }

    // ---------- writing (called when something changes) ----------

    static void saveItem(Item item) { // insert the item, or replace it if its id is already saved
        if (connection == null) return; // no database -> do nothing
        try {
            // the ? signs are filled by the set methods below (safer than joining the text by hand)
            PreparedStatement ps = connection.prepareStatement( // preparedstatement = a statement with ? places inside it
                    "INSERT OR REPLACE INTO items VALUES (?, ?, ?, ?, ?, ?)"); // insert, or replace the row with the same id
            ps.setInt(1, item.id); // first ? = the id (int)
            ps.setString(2, item.description); // second ? = the description
            ps.setString(3, item.category); // third ? = the category
            ps.setString(4, item.dateFound); // fourth ? = the date found
            ps.setString(5, item.locationFound); // fifth ? = the location found
            ps.setString(6, item.status); // sixth ? = the status
            ps.executeUpdate(); // executeUpdate = for insert, update and delete
            ps.close(); // free the prepared statement
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // changes the status of one item (stored -> claimed)
    static void updateStatus(int itemId, String status) {
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement("UPDATE items SET status = ? WHERE id = ?"); // update only the row whose id we give
            ps.setString(1, status); // first ? = the new status
            ps.setInt(2, itemId); // second ? = the id in the where
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void saveClaim(String claimerName, String contact, int itemId, String date) { // add one claim to the claims table
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO claims (claimerName, contact, itemId, date) VALUES (?, ?, ?, ?)"); // we do not give num, autoincrement gives it
            ps.setString(1, claimerName); // first ? = the name of the person claiming
            ps.setString(2, contact); // second ? = the contact
            ps.setInt(3, itemId); // third ? = the id of the item
            ps.setString(4, date); // fourth ? = the date of the claim
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // the queue removes the oldest claim, so we delete the claim with the smallest number
    static void deleteOldestClaim() {
        if (connection == null) return;
        try {
            Statement st = connection.createStatement();
            st.executeUpdate("DELETE FROM claims WHERE num = (SELECT MIN(num) FROM claims)"); // min(num) = the oldest claim, so we delete only it
            st.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void saveHistory(String action, int itemId, String date) { // add one line to the history table
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO history (action, itemId, date) VALUES (?, ?, ?)"); // three ? places, num is given by autoincrement
            ps.setString(1, action); // first ? = the action: added, claim, returned, rejected
            ps.setInt(2, itemId); // second ? = the item id
            ps.setString(3, date); // third ? = the date
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    static void saveMissing(MissingReport r) { // add one missing-item report
        if (connection == null) return;
        try {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO missing (personName, contact, description, dateLost, locationLost) " // the five columns we fill
                            + "VALUES (?, ?, ?, ?, ?)"); // five ? places, one for each column
            ps.setString(1, r.personName); // first ? = who reported it
            ps.setString(2, r.contact); // second ? = the contact
            ps.setString(3, r.description); // third ? = what was lost
            ps.setString(4, r.dateLost); // fourth ? = the date it was lost
            ps.setString(5, r.locationLost); // fifth ? = where it was lost
            ps.executeUpdate();
            ps.close();
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // first run only: copies the sample data (already in memory) into the database
    // the history of the sample data is one "added" line per item, with the date found
    static void saveSampleData(BST items, MissingReport[] missing, int missingCount) {
        Item[] all = items.inOrder(); // take the items out of the tree in id order
        for (int i = 0; i < all.length; i++) { // one turn for each item
            saveItem(all[i]); // save the item itself
            saveHistory("added", all[i].id, all[i].dateFound); // and one history line for it
        }
        for (int i = 0; i < missingCount; i++) { // only the used places of the array
            saveMissing(missing[i]); // save each missing report
        }
    }

    // ---------- reading (called once when the program starts) ----------

    // reads everything from the database and puts it back in the data structures
    // returns the number of missing reports (Main needs it for missingCount)
    static int loadAll(BST items, ClaimQueue claims, HistoryList history, MissingReport[] missing) {
        int missingCount = 0; // we count the missing reports we read
        if (connection == null) return 0; // no database -> nothing to load
        try {
            Statement st = connection.createStatement(); // one statement for all the selects below

            ResultSet rs = st.executeQuery("SELECT * FROM items"); // all the items, no order needed because the tree sorts by id
            while (rs.next()) { // one loop turn for each row
                Item item = new Item(rs.getInt("id"), rs.getString("description"), // build the item from the row, column by column
                        rs.getString("category"), rs.getString("dateFound"),
                        rs.getString("locationFound"));
                item.status = rs.getString("status"); // the saved status (the constructor sets "stored")
                items.insert(item); // back in the tree
            }
            rs.close(); // close this resultset before we reuse the name

            rs = st.executeQuery("SELECT * FROM claims ORDER BY num"); // oldest first, so the queue keeps its order
            while (rs.next()) {
                claims.enqueue(rs.getString("claimerName"), rs.getString("contact"), // put each claim back at the end of the queue
                        rs.getInt("itemId"), rs.getString("date"));
            }
            rs.close();

            rs = st.executeQuery("SELECT * FROM history ORDER BY num"); // the history in the order it happened
            while (rs.next()) {
                history.add(rs.getString("action"), rs.getInt("itemId"), rs.getString("date")); // add it back to the linked list
            }
            rs.close();

            rs = st.executeQuery("SELECT * FROM missing ORDER BY num");
            while (rs.next() && missingCount < missing.length) { // the array has a fixed size, so we stop when it is full
                missing[missingCount] = new MissingReport(rs.getString("personName"),
                        rs.getString("contact"), rs.getString("description"),
                        rs.getString("dateLost"), rs.getString("locationLost")); // put the report in the next free place
                missingCount++; // one place is used now
            }
            rs.close();
            st.close(); // close the statement when we finish
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
        return missingCount; // Main saves this number
    }
}
