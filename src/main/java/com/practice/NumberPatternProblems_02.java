package com.practice;

public class NumberPatternProblems_02 {

    public static void main(String[] args) {

        int rowsCount = 4;   // number of rows, used by all four patterns

        System.out.println("*************************************************************");
/*
    Question 1:
    Write a Java program to print the 0-1 triangle (every row ends with 1).
    Output:
    1
    0 1
    1 0 1
    0 1 0 1

    How this code works:
    - Row 1 has 1 number, row 2 has 2 numbers, row 3 has 3 numbers...
      So row i has i numbers, and the inner loop runs i times.
    - Odd rows start with 1 and even rows start with 0, so the value
      depends on both the row (i) and the column (j).
    - Add them: if (i + j) is even print 1, if (i + j) is odd print 0.

    Dry run:
    i = 1 -> i + j = 2            -> prints 1
    i = 2 -> i + j = 3, 4         -> prints 0 1
    i = 3 -> i + j = 4, 5, 6      -> prints 1 0 1
    i = 4 -> i + j = 5, 6, 7, 8   -> prints 0 1 0 1
*/
        // Outer loop for rows
        for (int i = 1; i <= rowsCount; i++) {
            // Inner loop to print i numbers in row i
            for (int j = 1; j <= i; j++) {
                if ((i + j) % 2 == 0) {
                    System.out.print("1 ");   // even sum
                } else {
                    System.out.print("0 ");   // odd sum
                }
            }
            System.out.println();   // row is finished, go to the next line
        }

        System.out.println("*************************************************************");
/*
    Question 2:
    Write a Java program to print the right-aligned 0-1 triangle
    (every row starts with 1).
    Output:
          1
        1 0
      1 0 1
    1 0 1 0

    How this code works:
    - Each row has two parts: first the spaces, then the numbers.
      So we need two inner loops, one after the other.
    - Spaces: row 1 needs 3 gaps, row 2 needs 2, row 3 needs 1, row 4 needs 0.
      So row i needs (rowsCount - i) gaps.
    - Each gap is 2 spaces, because each number also takes 2 places
      (the digit and the space after it).
    - Numbers: row i has i numbers and every row starts with 1.
      So the value depends only on the column: odd j prints 1, even j prints 0.
      That is exactly what (j % 2) gives.

    Dry run:
    i = 1 -> 3 gaps, j = 1            -> prints 1
    i = 2 -> 2 gaps, j = 1, 2         -> prints 1 0
    i = 3 -> 1 gap,  j = 1, 2, 3      -> prints 1 0 1
    i = 4 -> 0 gaps, j = 1, 2, 3, 4   -> prints 1 0 1 0
*/
        // Outer loop for rows
        for (int i = 1; i <= rowsCount; i++) {
            // First inner loop to print the gaps
            for (int space = 1; space <= rowsCount - i; space++) {
                System.out.print("  ");   // 2 spaces
            }
            // Second inner loop to print i numbers in row i
            for (int j = 1; j <= i; j++) {
                System.out.print((j % 2) + " ");   // odd column = 1, even column = 0
            }
            System.out.println();   // row is finished, go to the next line
        }

        System.out.println("*************************************************************");
/*
    Question 3:
    Write a Java program to print the inverted right-aligned 0-1 triangle
    (every row starts with 1).
    Output:
    1 0 1 0
      1 0 1
        1 0
          1

    How this code works:
    - This is Question 2 turned upside down.
      So the outer loop runs in reverse, from rowsCount down to 1.
    - Here i means "how many numbers are in this row": 4, 3, 2, 1.
    - The two inner loops are exactly the same as in Question 2:
      (rowsCount - i) gaps first, then i numbers using (j % 2).

    Dry run:
    i = 4 -> 0 gaps, j = 1, 2, 3, 4   -> prints 1 0 1 0
    i = 3 -> 1 gap,  j = 1, 2, 3      -> prints 1 0 1
    i = 2 -> 2 gaps, j = 1, 2         -> prints 1 0
    i = 1 -> 3 gaps, j = 1            -> prints 1
*/
        // Outer loop for rows, in reverse
        for (int i = rowsCount; i >= 1; i--) {
            // First inner loop to print the gaps
            for (int space = 1; space <= rowsCount - i; space++) {
                System.out.print("  ");   // 2 spaces
            }
            // Second inner loop to print i numbers
            for (int j = 1; j <= i; j++) {
                System.out.print((j % 2) + " ");   // odd column = 1, even column = 0
            }
            System.out.println();   // row is finished, go to the next line
        }

        System.out.println("*************************************************************");
/*
    Question 4:
    Write a Java program to print the inverted 0-1 triangle
    (every row ends with 1).
    Output:
    0 1 0 1
    1 0 1
    0 1
    1

    How this code works:
    - This is Question 1 turned upside down.
      So the outer loop runs in reverse, from rowsCount down to 1.
    - Here i means "how many numbers are in this row": 4, 3, 2, 1.
    - The rule is the same as in Question 1:
      if (i + j) is even print 1, if (i + j) is odd print 0.
    - The rows start from the left side, so no spaces loop is needed.

    Dry run:
    i = 4 -> i + j = 5, 6, 7, 8   -> prints 0 1 0 1
    i = 3 -> i + j = 4, 5, 6      -> prints 1 0 1
    i = 2 -> i + j = 3, 4         -> prints 0 1
    i = 1 -> i + j = 2            -> prints 1
*/
        // Outer loop for rows, in reverse
        for (int i = rowsCount; i >= 1; i--) {
            // Inner loop to print i numbers
            for (int j = 1; j <= i; j++) {
                if ((i + j) % 2 == 0) {
                    System.out.print("1 ");   // even sum
                } else {
                    System.out.print("0 ");   // odd sum
                }
            }
            System.out.println();   // row is finished, go to the next line
        }

        System.out.println("*************************************************************");
    }
}
