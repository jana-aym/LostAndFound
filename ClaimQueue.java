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
public class ClaimQueue { // the queue of claims: first come, first served
    private Claim front;
    private Claim rear;
    private int count;

    void enqueue(String claimerName, String contact, int itemId, String date, String identifyingDetails) {
        Claim c = new Claim(claimerName, contact, itemId, date, identifyingDetails);
        if (rear == null) { //if queue empty -> insert first element
            front = c;
            rear = c;
        } else {
            rear.next = c; //make the element at rear point to the new c
            rear = c; //move rear to the new c
        }
        count++;
    }

    Claim dequeue() {
        if (front == null) return null; //empty queue
        Claim c = front; //store the element at front (that will be deleted)
        front = front.next; //move front to the second element
        if (front == null) rear = null; //queue become empty
        count--;
        return c;
    }

    boolean isEmpty() {
        return front == null;
    }

    int size() {
        return count;
    }


    // the whole queue as text, oldest claim first
    String printAll() {
        if (front == null) return "(no pending claims)";
        String result = "";
        Claim c = front;
        int i = 1;
        while (c != null) {
            result += i + ") " + c.claimerName
                    + " wants item #" + c.itemId
                    + " (contact: " + c.contact + ", date: " + c.date + ")\n";
            c = c.next;
            i++;
        }
        return result;
    }
}
