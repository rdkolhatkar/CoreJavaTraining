package com.concepts.collection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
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
      System.out.println("*********************************************************************");
      // Creating a List of Student Class
      List<Student> students = new ArrayList<>();
      students.add(new Student("Aarav", 8.4));
      students.add(new Student("Priya", 7.5));
      students.add(new Student("Rohan", 9.2));
      students.add(new Student("Sneha", 9.1));
      students.add(new Student("Vikram", 8.8));

      // Here we want to sort the students based on their GPA
      students.sort((o1, o2) -> {
        if(o2.getGpa() - o1.getGpa() > 0){
          return 1;
        } else if (o2.getGpa() - o1.getGpa() < 0) {
          return -1;
        } else {
          return 0;
        }
      });
      // Descending Order
      System.out.println(students); // Output: [Student{name='Rohan', gpa=9.2}, Student{name='Sneha', gpa=9.1}, Student{name='Vikram', gpa=8.8}, Student{name='Aarav', gpa=8.4}, Student{name='Priya', gpa=7.5}]
      // Another way to sort it using Comparator method Java 8
      Comparator<Student> comparator = Comparator.comparing(Student::getGpa);
      students.sort(comparator);
      // Ascending Order
      System.out.println(students); // Output: [Student{name='Priya', gpa=7.5}, Student{name='Aarav', gpa=8.4}, Student{name='Vikram', gpa=8.8}, Student{name='Sneha', gpa=9.1}, Student{name='Rohan', gpa=9.2}]
      // Reverse the Comparator to make it descending again
      Comparator<Student> reverseComparator = Comparator.comparing(Student::getGpa).reversed();
      students.sort(reverseComparator);
      System.out.println(students); // Output: [Student{name='Rohan', gpa=9.2}, Student{name='Sneha', gpa=9.1}, Student{name='Vikram', gpa=8.8}, Student{name='Aarav', gpa=8.4}, Student{name='Priya', gpa=7.5}]
      // Now if we have two students with same GPA but different name in that case we want to compare them based on their names so for that we will use below code
      students.add(new Student("Utsav", 8.8));
      students.sort(reverseComparator);
      System.out.println(students); // Output: [Student{name='Rohan', gpa=9.2}, Student{name='Sneha', gpa=9.1}, Student{name='Vikram', gpa=8.8}, Student{name='Utsav', gpa=8.8}, Student{name='Aarav', gpa=8.4}, Student{name='Priya', gpa=7.5}]
      // Now here even though Utsav and Vikram have same GPA vikram's name is coming first in the list even if alphabetically Utsav should come first
      // To resolve this we will use below code
      Comparator<Student> nameReverseComparator = Comparator.comparing(Student::getGpa).reversed().thenComparing(Student::getName);
      students.sort(nameReverseComparator);
      System.out.println(students); // Output: [Student{name='Rohan', gpa=9.2}, Student{name='Sneha', gpa=9.1}, Student{name='Utsav', gpa=8.8}, Student{name='Vikram', gpa=8.8}, Student{name='Aarav', gpa=8.4}, Student{name='Priya', gpa=7.5}]
      // We can do same with above if-else condition as well
      students.sort((o1, o2) -> {
        if(o2.getGpa() - o1.getGpa() > 0){
          return 1;
        } else if (o2.getGpa() - o1.getGpa() < 0) {
          return -1;
        } else {
          return o1.getName().compareTo(o2.getName()); // Using this code to compare names Lexicographically. It means "in dictionary order": strings are compared character by character from the left, the way words are arranged in a dictionary.
        }
      });

    }
}
