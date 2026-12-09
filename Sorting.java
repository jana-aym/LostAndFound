public class Sorting { // selection sort, written twice: once by date and once by category
    // sort items by date found, oldest first (yyyy-mm-dd sorts)
    static void byDateFound(Item[] items) { // selection sort: find the smallest each round and put it in place
        for (int i = 0; i < items.length - 1; i++) { // i = the place we are filling now
            int min = i; //assume i is the oldest
            for (int j = i + 1; j < items.length; j++) { //look at items after i
                if (items[j].dateFound.compareTo(items[min].dateFound) < 0) { //compare i to j = compareTo returns negative number if j older than min
                    min = j; //make it the min
                }
            }
            //swap the oldest into position i
            Item temp = items[i]; //save items[i] before it is overwritten
            items[i] = items[min]; //swap i to min
            items[min] = temp; //swap min to i
        }
    }

    //compareTo compares the characters by their Unicode values, one by one. We only look at the sign: negative means the first string comes before the second, zero means they are equal, and positive means it comes after

    // sort items by category, then by id
    static void byCategory(Item[] items) { // same selection sort, but the comparison is different
        for (int i = 0; i < items.length - 1; i++) { // i = the place we are filling now
            int min = i; // assume i is the smallest
            for (int j = i + 1; j < items.length; j++) { // look at the items after i
                int cmp = items[j].category.compareToIgnoreCase(items[min].category); // compare the two categories, ignoring capital letters
                if (cmp < 0 || (cmp == 0 && items[j].id < items[min].id)) { //Sort by category first, then by id inside the same category, so the order is always the same and older items appear first.
                    min = j; // j is smaller, so it becomes the min
                }
            }
            Item temp = items[i]; // save items[i] before it is overwritten
            items[i] = items[min]; // put the smallest in place i
            items[min] = temp; // put what was in i where the smallest was
        }
    }

}
