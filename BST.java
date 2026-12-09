public class BST { // binary search tree of items, ordered by id
    private class Node { //Create Class Node -> to create tree
        Item item; // the item saved in this node
        Node left; // the left child (smaller ids)
        Node right; // the right child (bigger ids)
        Node(Item item) { this.item = item; } // the constructor: a new node starts with no children
    }
    //Why private ? = any other class can't change the tree
    private Node root; // the top node, where the search starts
    private int count; // how many items are in the tree

    void insert(Item item) { // public insert: we call this one
        root = insertRec(root, item); //recursive call to insert new nodes
    }

    private Node insertRec(Node node, Item item) { //insert nodes
        if (node == null) { //found empty space -> insert new node
            count++; // one more item in the tree
            return new Node(item); // the new node goes here
        }
        if (item.id < node.item.id) { //smaller ids in left subtree
            node.left = insertRec(node.left, item); // go down the left side
        } else if (item.id > node.item.id) {
            node.right = insertRec(node.right, item); //larger ids in right subtree
        }
        // same id is ignored (ids are unique)
        return node; // give the same node back up, so the parent keeps its child
    }

    Item search(int id) { //search by id
        Node current = root; //temp node to search
        while (current != null) { // keep going down until we find it or reach the end
            if (id == current.item.id) return current.item; //found it
            current = (id < current.item.id) ? current.left : current.right; //if searching id < current = go left ,otherwise go right
        }
        return null; //can't found it
    }

    int size() { return count; } // how many items in the tree

    Item[] inOrder() { //sorting items by its id
        Item[] out = new Item[count]; //store items
        int[] pos = {0}; //make array position = the counter tell me which position to fill in "out"
        fillInOrder(root, out, pos); //fill "out" in order
        return out;
    }

    private void fillInOrder(Node node, Item[] out, int[] pos) { // left, then the node, then right = sorted by id
        if (node == null) return; //the tree is empty
        fillInOrder(node.left, out, pos); //call itself on left subtree (smaller ids) -> go left as possible
        out[pos[0]] = node.item; //fill it in "out"
        pos[0] = pos[0] + 1; //move counter to next item
        fillInOrder(node.right, out, pos); //go to the right subtree (bigger ids) -> go right as possible
    }

    String printInOrder() { //print by id order
        Item[] all = inOrder();//after sorting the items store it in new array to print them
        if (all.length == 0) return "(no items yet)"; //returns the text instead of printing it, so the GUI decides where it goes
        String result = ""; //to store the strings that will return to the main gui
        for (int i = 0; i < all.length; i++) { // one turn for each item
            result += all[i] + "\n"; // add the item and a new line
        }
        return result;
    }

    String printByCategory(String category) { //items of one category
        Item[] all = inOrder(); // all the items, in id order
        String result = ""; // we join the matching items here
        for (int i = 0; i < all.length; i++) { // check every item
            if (all[i].category.equalsIgnoreCase(category)) { // same category? capital letters do not matter
                result += all[i] + "\n"; // add it
            }
        }
        if (result.equals("")) return "(nothing in this category)"; //if result = empty
        return result;
    }
    //.equalsIgnoreCase() search ignoring the capital letters

    String printByLocation(String location) { //items found in one location
        Item[] all = inOrder();
        String result = "";
        for (int i = 0; i < all.length; i++) {
            if (all[i].locationFound.equalsIgnoreCase(location)) { // same location, capital letters do not matter
                result += all[i] + "\n";
            }
        }
        if (result.equals("")) return "(nothing found there)";
        return result;
    }


    String printByDate(String date) { //items found on one date
        Item[] all = inOrder();
        String result = "";
        for (int i = 0; i < all.length; i++) {
            if (all[i].dateFound.equals(date)) { // same date, here equals is enough because the date has one shape
                result += all[i] + "\n";
            }
        }
        if (result.equals("")) return "(nothing found on that date)";
        return result;
    }

    String printByDescription(String keyword) { //items whose description contains the keyword
        Item[] all = inOrder();
        String result = "";
        for (int i = 0; i < all.length; i++) {
            if (all[i].description.toLowerCase().contains(keyword.toLowerCase())) { // both sides lowercase, then check if the word is inside
                result += all[i] + "\n";
            }
        }
        if (result.equals("")) return "(no description matches)";
        return result;
    }
    //.toLowerCase().contains(keyword.toLowerCase()) search for specific word in the description

}
