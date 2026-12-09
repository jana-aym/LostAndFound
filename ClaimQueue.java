public class ClaimQueue { // a queue (FIFO): first claim in is the first claim out
    private Claim front; // the first claim in the queue (the oldest)
    private Claim rear; // the last claim in the queue (the newest)
    private int count; // how many claims are waiting

    void enqueue(String claimerName, String contact, int itemId, String date) { // add a new claim at the end
        Claim c = new Claim(claimerName, contact, itemId, date); // make the new node
        if (rear == null) { //if queue empty -> insert first element
            front = c; // the new node is both the front
            rear = c; // and the rear
        } else {
            rear.next = c; //make the element at rear point to the new c
            rear = c; //move rear to the new c
        }
        count++; // one more claim waiting
    }

    Claim dequeue() { // remove and return the claim at the front
        if (front == null) return null; //empty queue
        Claim c = front; //store the element at front (that will be deleted)
        front = front.next; //move front to the second element
        if (front == null) rear = null; //queue become empty
        count--; // one claim left the queue
        return c; // give the removed claim back to the caller
    }

    boolean isEmpty() { // true when nothing is waiting
        return front == null; // if there is no front node the queue is empty
    }

    int size() { // how many claims are waiting
        return count;
    }


    String printAll() { // the whole queue as text, oldest first
        if (front == null) return "(no pending claims)"; // nothing to print
        String result = ""; // we join the lines in this string
        Claim c = front; // a walking pointer, starts at the front
        int i = 1; // the number we show in front of each line
        while (c != null) { // go until we pass the last node
            result += i + ") " + c.claimerName // += adds to the end of the string
                    + " wants item #" + c.itemId
                    + " (contact: " + c.contact + ", date: " + c.date + ")\n"; // \n = new line
            c = c.next; // move to the next node
            i++; // next line number
        }
        return result;
    }
}
