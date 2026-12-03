package com.concepts.collection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class JavaComparator {
    /*
        What is Comparator in Java?
        -> Comparator is an Interface with which we can do the custom ordering.
        -> We can sort the data present in the List using Comparator
    */
    public static void main(String[] args) {
      // Sorting the ArrayList in Ascending order.
      List<Integer> list = new ArrayList<>();
      list.add(5);
      list.add(3);
      list.add(1);
      list.add(4);
      list.add(2);
      System.out.println(list); // Output: [5, 3, 1, 4, 2]
      list.sort(null); // .sort() method accepts comparator as method arguments which is null in this case.
      // As we have passed null comparator inside the sort method we will get list in ascending order
      System.out.println(list); // Output: [1, 2, 3, 4, 5]
      // list.sort(new IntegerCustomComparator()); // Here compare(Integer o1, Integer o2) {} method returns o1 - o2
      // System.out.println(list); // Output: [1, 2, 3, 4, 5]
      list.sort(new IntegerCustomComparator()); // Here compare(Integer o1, Integer o2) {} method returns o2 - o1
      System.out.println(list); // Output: [5, 4, 3, 2, 1]
      // Similarly for String ArrayList
      List<String> words = Arrays.asList("Elderberry", "Banana", "Cherry", "Dragon fruit", "Apple");
      System.out.println(words); // Output: [Elderberry, Banana, Cherry, Dragon fruit, Apple]
      words.sort(null);
      System.out.println(words); // Output: [Apple, Banana, Cherry, Dragon fruit, Elderberry]
      // StringLengthComparator is a custom class we have created which implements the Comparator interface.
      // StringLengthComparator class has an custom logic written inside it which sorts the Strings present in the ArrayList based on the length of each string.
      words.sort(new StringLengthComparator()); // To sort the String based on length
      System.out.println(words);
      // Using Lambada Expression we will sort the String based on Alphabetical Order and we can do same for integer as well. We can sort them into ascending order
      // String
      words.sort((a, b) -> a.length() -b.length());
      System.out.println(words);
      // Integer
      list.sort((a, b) -> a - b);
      System.out.println(list);




    }
}
