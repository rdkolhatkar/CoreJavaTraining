package com.concepts.collection;

import java.util.Comparator;

public class IntegerCustomComparator implements Comparator<Integer> {
    // Here we will write our custom logic for sorting the numbers based on our requirement

    // Sorting the elements or Integers in Ascending order
    /*
    @Override
    public int compare(Integer o1, Integer o2) {
        return o1 - o2;
    }
    */
    // Sorting the elements or Integers in Descending order
    @Override
    public int compare(Integer o1, Integer o2) {
        return o2 - o1;
    }
}
