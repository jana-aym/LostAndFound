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
public class BST { // binary search tree of the items, keyed by id
    private class Node { //Create Class Node -> to create tree
        Item item;
        Node left;
        Node right;
        Node(Item item) { this.item = item; }
    }
    //Why private ? = any other class can't change the tree
    private Node root;
    private int count;

    void insert(Item item) {
        root = insertRec(root, item); //recursive call to insert new nodes
    }

    private Node insertRec(Node node, Item item) {
        if (node == null) { //found empty space -> insert new node
            count++;
            return new Node(item);
        }
        if (item.id < node.item.id) { //smaller ids in left subtree
            node.left = insertRec(node.left, item);
        } else if (item.id > node.item.id) {
            node.right = insertRec(node.right, item);
        }
        // same id is ignored (ids are unique)
        return node;
    }

    // build the tree from items that are already in id order: the middle item
    // becomes the root, then the middle of each half, so the tree stays short
    void buildBalanced(Item[] sorted) {
        count = 0;
        root = buildFrom(sorted, 0, sorted.length - 1);
    }

    private Node buildFrom(Item[] sorted, int low, int high) {
        if (low > high) return null; //empty half -> no node here
        int mid = (low + high) / 2;
        Node node = new Node(sorted[mid]);
        count++;
        node.left = buildFrom(sorted, low, mid - 1); //the smaller half goes left
        node.right = buildFrom(sorted, mid + 1, high); //the bigger half goes right
        return node;
    }

    Item search(int id) {
        Node current = root;
        while (current != null) {
            if (id == current.item.id) return current.item;
            current = (id < current.item.id) ? current.left : current.right; //if searching id < current = go left ,otherwise go right
        }
        return null;
    }

    int size() { return count; }

    Item[] inOrder() { //sorting items by its id
        Item[] out = new Item[count];
        int[] pos = {0}; //make array position = the counter tell me which position to fill in "out"
        fillInOrder(root, out, pos);
        return out;
    }

    private void fillInOrder(Node node, Item[] out, int[] pos) {
        if (node == null) return;
        fillInOrder(node.left, out, pos); //call itself on left subtree (smaller ids) -> go left as possible
        out[pos[0]] = node.item;
        pos[0] = pos[0] + 1;
        fillInOrder(node.right, out, pos);
    }

    String printInOrder() { //print by id order
        Item[] all = inOrder();
        if (all.length == 0) return "(no items yet)"; //returns the text instead of printing it, so the GUI decides where it goes
        String result = "";
        for (int i = 0; i < all.length; i++) {
            result += all[i] + "\n";
        }
        return result;
    }

    String printByCategory(String category) { //items of one category
        if (category.trim().equals("")) return "(type a category to search)";
        Item[] all = inOrder();
        String result = "";
        for (int i = 0; i < all.length; i++) {
            if (all[i].category.toLowerCase().contains(category.toLowerCase())) {
                result += all[i] + "\n";
            }
        }
        if (result.equals("")) return "(nothing in this category)";
        return result;
    }
    //.equalsIgnoreCase() search ignoring the capital letters

    String printByLocation(String location) { //items found in one location
        if (location.trim().equals("")) return "(type a location to search)";
        Item[] all = inOrder();
        String result = "";
        for (int i = 0; i < all.length; i++) {
            if (all[i].locationFound.toLowerCase().contains(location.toLowerCase())) {
                result += all[i] + "\n";
            }
        }
        if (result.equals("")) return "(nothing found there)";
        return result;
    }


    String printByDate(String date) { //items found on one date
        if (date.trim().equals("")) return "(type a date to search)";
        Item[] all = inOrder();
        String result = "";
        for (int i = 0; i < all.length; i++) {
            if (all[i].dateFound.contains(date)) { // "2026-12" finds every December item
                result += all[i] + "\n";
            }
        }
        if (result.equals("")) return "(nothing found on that date)";
        return result;
    }

    String printByDescription(String keyword) { //items whose description contains the keyword
        if (keyword.trim().equals("")) return "(type a word to search for)";
        Item[] all = inOrder();
        String result = "";
        for (int i = 0; i < all.length; i++) {
            if (all[i].description.toLowerCase().contains(keyword.toLowerCase())) {
                result += all[i] + "\n";
            }
        }
        if (result.equals("")) return "(no description matches)";
        return result;
    }
    //.toLowerCase().contains(keyword.toLowerCase()) search for specific word in the description

}
