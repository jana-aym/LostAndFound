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
public class HistoryList { //history of every action
    // one node in the list = one action
    private class Node {
        String action;   // claim / returned / rejected / disposed / added -> action that can be taken
        int itemId;
        String date;
        Node next;
        Node(String action, int itemId, String date) {
            this.action = action;
            this.itemId = itemId;
            this.date = date;
        }
    }

    private Node head;
    private Node tail;
    private int count;

    void add(String action, int itemId, String date) { //build nodes
        Node n = new Node(action, itemId, date);
        if (head == null) { //if linked list empty -> insert first node
            head = n;
            tail = n;
        } else {
            tail.next = n; //make the element at tail point to new n
            tail = n; //move tail to the new n
        }
        count++;
    }

    int size() { return count; }


    String printAll() { //return the whole history
        if (head == null) return "(history is empty)";
        String result = "";
        Node current = head;
        while (current != null) {
            result += current.date + " : " + current.action
                    + " item #" + current.itemId + "\n";
            current = current.next;
        }
        return result;
    }

}
