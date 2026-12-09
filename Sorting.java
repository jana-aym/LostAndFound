public class Sorting { // the two sorts used in the project, both selection sort
    // sort items by date found, oldest first (yyyy-mm-dd sorts)
    static void byDateFound(Item[] items) {
        for (int i = 0; i < items.length - 1; i++) {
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
    static void byCategory(Item[] items) {
        for (int i = 0; i < items.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < items.length; j++) {
                int cmp = items[j].category.compareToIgnoreCase(items[min].category);
                if (cmp < 0 || (cmp == 0 && items[j].id < items[min].id)) { //Sort by category first, then by id inside the same category, so the order is always the same and older items appear first.
                    min = j;
                }
            }
            Item temp = items[i];
            items[i] = items[min];
            items[min] = temp;
        }
    }

}
