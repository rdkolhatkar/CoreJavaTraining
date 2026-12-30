package com.practice;

public class NumberPatternProblems_01 {

    public static void main(String[] args) {

        int rowsCount = 4;   // number of rows, used by all four patterns

        System.out.println("*************************************************************");
/*
    Question 1:
    Write a Java program to print the increasing number triangle.
    Output:
    1
    2 3
    4 5 6
    7 8 9 10

    How this code works:
    - Row 1 has 1 number, row 2 has 2 numbers, row 3 has 3 numbers...
      So row i has i numbers, and the inner loop runs i times.
    - The numbers never restart, they continue from one row to the next.
      So 'number' is declared OUTSIDE both loops and is only increased.

    Dry run:
    i = 1 -> prints 1          (number becomes 2)
    i = 2 -> prints 2 3        (number becomes 4)
    i = 3 -> prints 4 5 6      (number becomes 7)
    i = 4 -> prints 7 8 9 10   (number becomes 11)
*/
        int number = 1;
        // Outer loop for rows
        for (int i = 1; i <= rowsCount; i++) {
            // Inner loop to print i numbers in row i
            for (int j = 1; j <= i; j++) {
                System.out.print(number + " ");
                number++;   // move to the next number
            }
            System.out.println();   // row is finished, go to the next line
        }

        System.out.println("*************************************************************");
/*
    Question 2:
    Write a Java program to print the number triangle with its rows in reverse order.
    Output:
    7 8 9 10
    4 5 6
    2 3
    1

    How this code works:
    - These are the rows of Question 1 printed from bottom to top,
      so the outer loop runs in reverse: i = 4, 3, 2, 1.
    - Inside a row the numbers still increase, so we need the FIRST number of row i.
    - The last number of row i is 1 + 2 + ... + i = i * (i + 1) / 2.
    - The first number of row i is one more than the last number of the
      row above it (row i - 1), so it is (i - 1) * i / 2 + 1.

    Dry run:
    i = 4 -> first = 3 * 4 / 2 + 1 = 7 -> prints 7 8 9 10
    i = 3 -> first = 2 * 3 / 2 + 1 = 4 -> prints 4 5 6
    i = 2 -> first = 1 * 2 / 2 + 1 = 2 -> prints 2 3
    i = 1 -> first = 0 * 1 / 2 + 1 = 1 -> prints 1
*/
        // Outer loop for rows (reverse order)
        for (int i = rowsCount; i >= 1; i--) {
            int first = (i - 1) * i / 2 + 1;   // first number of row i
            // Inner loop to print i increasing numbers
            for (int j = 1; j <= i; j++) {
                System.out.print(first + " ");
                first++;
            }
            System.out.println();
        }

        System.out.println("*************************************************************");
/*
    Question 3:
    Write a Java program to print the right-aligned number triangle
    with the numbers of each row in decreasing order.
    Output:
           1
         3 2
       6 5 4
    10 9 8 7

    How this code works:
    - Each row has two parts: first the leading spaces, then the numbers.
    - Spaces: row i has (rowsCount - i) numbers missing on the left. Each missing
      number takes 2 characters (one digit + one space), so we print 2 spaces
      for each of them.
    - Numbers: each row starts from its largest number, i * (i + 1) / 2,
      and decreases by 1, i times.
    - The first number of a row is printed with "%2d", which means "use at least
      2 characters". So 6 is printed as " 6" and lines up under/over 10.

    Dry run:
    i = 1 -> 3 pairs of spaces, last = 1  -> prints 1
    i = 2 -> 2 pairs of spaces, last = 3  -> prints 3 2
    i = 3 -> 1 pair of spaces,  last = 6  -> prints 6 5 4
    i = 4 -> 0 pairs of spaces, last = 10 -> prints 10 9 8 7
*/
        // Outer loop for rows
        for (int i = 1; i <= rowsCount; i++) {
            // First inner loop to print the leading spaces
            for (int s = 1; s <= rowsCount - i; s++) {
                System.out.print("  ");   // 2 spaces
            }
            int last = i * (i + 1) / 2;   // largest number of row i
            // Second inner loop to print i decreasing numbers
            for (int j = 1; j <= i; j++) {
                if (j == 1) {
                    System.out.printf("%2d", last);   // first number, 2 characters wide
                } else {
                    System.out.print(" " + last);     // other numbers, space before each
                }
                last--;
            }
            System.out.println();
        }

        System.out.println("*************************************************************");
/*
    Question 4:
    Write a Java program to print the right-aligned decreasing number triangle
    with its rows in reverse order.
    Output:
    10 9 8 7
       6 5 4
         3 2
           1

    How this code works:
    - These are the rows of Question 3 printed from bottom to top, so only the
      outer loop changes: i = 4, 3, 2, 1. The spaces logic stays the same.
    - The numbers go 10, 9, 8 ... 1 without restarting, so we don't need to
      calculate the start of each row. We start 'value' at the largest number,
      rowsCount * (rowsCount + 1) / 2 = 10, and only decrease it.

    Dry run:
    i = 4 -> 0 pairs of spaces -> prints 10 9 8 7   (value becomes 6)
    i = 3 -> 1 pair of spaces  -> prints 6 5 4      (value becomes 3)
    i = 2 -> 2 pairs of spaces -> prints 3 2        (value becomes 1)
    i = 1 -> 3 pairs of spaces -> prints 1          (value becomes 0)
*/
        int value = rowsCount * (rowsCount + 1) / 2;   // largest number of the pattern
        // Outer loop for rows (reverse order)
        for (int i = rowsCount; i >= 1; i--) {
            // First inner loop to print the leading spaces
            for (int s = 1; s <= rowsCount - i; s++) {
                System.out.print("  ");   // 2 spaces
            }
            // Second inner loop to print i decreasing numbers
            for (int j = 1; j <= i; j++) {
                if (j == 1) {
                    System.out.printf("%2d", value);   // first number, 2 characters wide
                } else {
                    System.out.print(" " + value);     // other numbers, space before each
                }
                value--;
            }
            System.out.println();
        }

        System.out.println("*************************************************************");
    }
}