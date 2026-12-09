public class HistoryList { //history of every action
    private class Node { // one node of the linked list (inner class: only this class can use it)
        String action;   // claim / returned / rejected / disposed / added -> action that can be taken
        int itemId; // which item the action was about
        String date; // when it happened
        Node next; // the link to the next node
        Node(String action, int itemId, String date) { // the constructor of one node
            this.action = action; // this.field = parameter
            this.itemId = itemId;
            this.date = date;
        }
    }

    private Node head; // the first node (the oldest action)
    private Node tail; // the last node (the newest action)
    private int count; // how many nodes we have

    void add(String action, int itemId, String date) { //build nodes
        Node n = new Node(action, itemId, date); // make the new node
        if (head == null) { //if linked list empty -> insert first node
            head = n; // the new node is the head
            tail = n; // and the tail too
        } else {
            tail.next = n; //make the element at tail point to new n
            tail = n; //move tail to the new n
        }
        count++; // one more node
    }

    int size() { return count; } // how many actions are saved


    String printAll() { //return the whole history
        if (head == null) return "(history is empty)"; // nothing to print
        String result = ""; // we join the lines here
        Node current = head; // walking pointer, starts at the head
        while (current != null) { // go until we pass the last node
            result += current.date + " : " + current.action // date first, then what happened
                    + " item #" + current.itemId + "\n"; // and the item, then a new line
            current = current.next; // move to the next node
        }
        return result;
    }

}
