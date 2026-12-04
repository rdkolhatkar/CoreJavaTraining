package com.practice;

public class StarPatternProblems_03 {
    public static void main(String[] args) {

    /*
      =====================================================================
      HOW TO SOLVE ANY STAR PATTERN (read this first!)
      =====================================================================
      Step 1: Count the number of ROWS (lines).   -> This is the OUTER loop.
      Step 2: For ONE row, ask: "What do I print in this line?"
              - How many spaces at the start?
              - How many stars?
              - Any spaces in between the stars?
                                                  -> These are the INNER loops.
      Step 3: Write a small table: row number vs spaces vs stars.
              Find the relation (formula) between the row number and the counts.
      Step 4: After every row, use System.out.println() to go to the next line.

      Remember:
      - System.out.print("*")  -> prints on the SAME line.
      - System.out.println()   -> moves to the NEXT line.
      =====================================================================
    */


    /*
      ===================== PROBLEM STATEMENT ONE =====================
      Write a Java program to print the following SOLID RECTANGLE
      star (*) pattern:
      **********
      **********
      **********
      **********
      -------------------------------------------------------------
      Total number of rows    = 4
      Total number of columns = 10
      -------------------------------------------------------------
      LOGIC BUILDING:
      - There are 4 rows        -> outer loop runs 4 times (row = 1 to 4).
      - Every row has 10 stars  -> inner loop runs 10 times (col = 1 to 10).
      - The number of stars does NOT change from row to row,
        so the inner loop is always 1 to 10.

        row | stars
        ----+------
         1  |  10
         2  |  10
         3  |  10
         4  |  10
      =============================================================
    */
        for (int row = 1; row <= 4; row++) {           // 4 rows
            for (int col = 1; col <= 10; col++) {      // 10 stars in each row
                System.out.print("*");
            }
            System.out.println();                      // go to the next line
        }
        System.out.println("##########################################################################");


    /*
      ===================== PROBLEM STATEMENT TWO =====================
      Write a Java program to print the following HOLLOW RECTANGLE
      star (*) pattern:
      **********
      *        *
      *        *
      **********
      -------------------------------------------------------------
      Total number of rows    = 4
      Total number of columns = 10
      -------------------------------------------------------------
      LOGIC BUILDING:
      - Think of the rectangle as a GRID of 4 rows and 10 columns.
      - At every position (row, col) we decide: print "*" or print " ".
      - A star is printed only on the BORDER of the rectangle:
          row == 1   -> top border
          row == 4   -> bottom border
          col == 1   -> left border
          col == 10  -> right border
      - Everywhere else (inside) we print a space " ".

        Example for row 2:
        col : 1 2 3 4 5 6 7 8 9 10
        print: *                 *     <- only col 1 and col 10 get a star
      =============================================================
    */
        for (int row = 1; row <= 4; row++) {
            for (int col = 1; col <= 10; col++) {
                if (row == 1 || row == 4 || col == 1 || col == 10) {
                    System.out.print("*");             // border -> star
                } else {
                    System.out.print(" ");             // inside -> space
                }
            }
            System.out.println();
        }
        System.out.println("##########################################################################");


    /*
      ===================== PROBLEM STATEMENT THREE =====================
      Write a Java program to print the following "Z" star (*) pattern:
      **********
             *
           *
         *
       *
      **********
      -------------------------------------------------------------
      LOGIC BUILDING:
      Break the pattern into 3 simple parts:

      PART 1: Top line    -> print 10 stars.
      PART 2: Diagonal    -> 4 rows, each row has some spaces and then 1 star.
      PART 3: Bottom line -> print 10 stars.

      For PART 2, count the spaces before the star in each row:

        row | spaces | stars
        ----+--------+------
         1  |   7    |  1
         2  |   5    |  1
         3  |   3    |  1
         4  |   1    |  1

      - Spaces start at 7 and become 2 LESS in every next row.
      - So we keep a variable "spaces = 7" and do "spaces = spaces - 2"
        after printing each row.
      =============================================================
    */
        // PART 1: Top line
        for (int col = 1; col <= 10; col++) {
            System.out.print("*");
        }
        System.out.println();

        // PART 2: Diagonal
        int spaces = 7;                                // first diagonal row has 7 spaces
        for (int row = 1; row <= 4; row++) {
            for (int s = 1; s <= spaces; s++) {
                System.out.print(" ");                 // print the spaces
            }
            System.out.println("*");                   // print 1 star and go to next line
            spaces = spaces - 2;                       // next row has 2 spaces less
        }

        // PART 3: Bottom line
        for (int col = 1; col <= 10; col++) {
            System.out.print("*");
        }
        System.out.println();
        System.out.println("##########################################################################");


    /*
      ===================== PROBLEM STATEMENT FOUR =====================
      Write a Java program to print the following HOLLOW RIGHT-ANGLED
      TRIANGLE star (*) pattern:
              *
             * *
            *  *
           *   *
          *    *
         *     *
        *      *
       *********
      -------------------------------------------------------------
      Total number of rows = 8
      -------------------------------------------------------------
      LOGIC BUILDING:
      Every row has 2 things: SPACES at the start, then the STAR part.

        row | spaces at start | star part
        ----+-----------------+------------------------------
         1  |       8         | *                (only 1 star)
         2  |       7         | * *              (star, 1 space, star)
         3  |       6         | *  *             (star, 2 spaces, star)
         4  |       5         | *   *            (star, 3 spaces, star)
         ...|      ...        | ...
         7  |       2         | *      *         (star, 6 spaces, star)
         8  |       1         | *********        (9 stars, full base)

      Find the formulas:
      - spaces at start = 9 - row      (row 1 -> 8, row 2 -> 7, ... row 8 -> 1)
      - gap between the two stars = row - 1   (row 2 -> 1, row 3 -> 2, ...)

      So there are 3 different cases:
      - row == 1  -> print only 1 star.
      - row == 8  -> print 9 stars (the base).
      - otherwise -> print star, (row - 1) spaces, star.
      =============================================================
    */
        for (int row = 1; row <= 8; row++) {

            // Step 1: print the spaces at the start
            for (int s = 1; s <= 9 - row; s++) {
                System.out.print(" ");
            }

            // Step 2: print the star part
            if (row == 1) {
                System.out.print("*");                 // top: only 1 star
            } else if (row == 8) {
                for (int star = 1; star <= 9; star++) {
                    System.out.print("*");             // base: 9 stars
                }
            } else {
                System.out.print("*");                 // left star
                for (int gap = 1; gap <= row - 1; gap++) {
                    System.out.print(" ");             // empty space inside
                }
                System.out.print("*");                 // right star
            }

            System.out.println();
        }
        System.out.println("##########################################################################");


    /*
      ===================== PROBLEM STATEMENT FIVE =====================
      Write a Java program to print the following HOLLOW DIAMOND
      star (*) pattern:
               *
              * *
             *   *
            *     *
           *       *
            *     *
             *   *
              * *
               *
      -------------------------------------------------------------
      LOGIC BUILDING:
      Break the diamond into 2 parts:
      - UPPER HALF : rows 1 to 5 (the middle row is included here)
      - LOWER HALF : rows 4 down to 1 (it is just the upper half upside down)

      Table for the UPPER HALF:

        row | spaces at start | gap between the two stars
        ----+-----------------+--------------------------
         1  |       9         |  -   (only 1 star)
         2  |       8         |  1
         3  |       7         |  3
         4  |       6         |  5
         5  |       5         |  7

      Find the formulas:
      - spaces at start = 10 - row    (row 1 -> 9, row 2 -> 8, ...)
      - gap             = 2 * row - 3 (row 2 -> 1, row 3 -> 3, row 4 -> 5 ...)
        (the gap grows by 2 in every row, that's why we multiply row by 2)

      - Row 1 is special: it has only 1 star, no gap and no second star.

      For the LOWER HALF we use the SAME formulas,
      we only run the loop backwards: row = 4, 3, 2, 1.
      =============================================================
    */
        // UPPER HALF (row 1 to 5)
        for (int row = 1; row <= 5; row++) {
            for (int s = 1; s <= 10 - row; s++) {
                System.out.print(" ");                 // spaces at start
            }
            System.out.print("*");                     // first star
            if (row != 1) {                            // row 1 has only one star
                for (int gap = 1; gap <= 2 * row - 3; gap++) {
                    System.out.print(" ");             // gap inside
                }
                System.out.print("*");                 // second star
            }
            System.out.println();
        }

        // LOWER HALF (row 4 down to 1) -> same code, loop runs backwards
        for (int row = 4; row >= 1; row--) {
            for (int s = 1; s <= 10 - row; s++) {
                System.out.print(" ");
            }
            System.out.print("*");
            if (row != 1) {
                for (int gap = 1; gap <= 2 * row - 3; gap++) {
                    System.out.print(" ");
                }
                System.out.print("*");
            }
            System.out.println();
        }
        System.out.println("##########################################################################");


    /*
      ===================== PROBLEM STATEMENT SIX =====================
      Write a Java program to print the following HOLLOW PYRAMID
      star (*) pattern:
               *
              * *
             *   *
            *     *
           *********
      -------------------------------------------------------------
      Total number of rows = 5
      -------------------------------------------------------------
      LOGIC BUILDING:
      - This is the UPPER HALF of the diamond (Problem Five),
        but the LAST row is filled completely with stars.
      - So rows 1 to 4 use the SAME formulas as the diamond:
          spaces at start = 10 - row
          gap             = 2 * row - 3
      - Row 5 (the base) is different:
          5 spaces at start, then 9 stars.

        row | spaces at start | what to print
        ----+-----------------+------------------------
         1  |       9         | *
         2  |       8         | star, 1 space,  star
         3  |       7         | star, 3 spaces, star
         4  |       6         | star, 5 spaces, star
         5  |       5         | 9 stars (base)
      =============================================================
    */
        for (int row = 1; row <= 5; row++) {
            for (int s = 1; s <= 10 - row; s++) {
                System.out.print(" ");                 // spaces at start
            }

            if (row == 5) {
                for (int star = 1; star <= 9; star++) {
                    System.out.print("*");             // base: 9 stars
                }
            } else {
                System.out.print("*");                 // first star
                if (row != 1) {
                    for (int gap = 1; gap <= 2 * row - 3; gap++) {
                        System.out.print(" ");         // gap inside
                    }
                    System.out.print("*");             // second star
                }
            }
            System.out.println();
        }
        System.out.println("##########################################################################");


    /*
      ===================== PROBLEM STATEMENT SEVEN =====================
      Write a Java program to print the following HOLLOW INVERTED PYRAMID
      star (*) pattern:
           *********
            *     *
             *   *
              * *
               *
      -------------------------------------------------------------
      Total number of rows = 5
      -------------------------------------------------------------
      LOGIC BUILDING:
      - This is Problem Six turned UPSIDE DOWN.
      - So we run the loop BACKWARDS: row = 5, 4, 3, 2, 1
        and use exactly the same formulas and the same code.

        row | spaces at start | what to print
        ----+-----------------+------------------------
         5  |       5         | 9 stars (top)
         4  |       6         | star, 5 spaces, star
         3  |       7         | star, 3 spaces, star
         2  |       8         | star, 1 space,  star
         1  |       9         | *

      TIP: Whenever a pattern is the upside-down version of another pattern,
           just reverse the outer loop (count down instead of up).
      =============================================================
    */
        for (int row = 5; row >= 1; row--) {           // loop runs backwards
            for (int s = 1; s <= 10 - row; s++) {
                System.out.print(" ");                 // spaces at start
            }

            if (row == 5) {
                for (int star = 1; star <= 9; star++) {
                    System.out.print("*");             // top: 9 stars
                }
            } else {
                System.out.print("*");                 // first star
                if (row != 1) {
                    for (int gap = 1; gap <= 2 * row - 3; gap++) {
                        System.out.print(" ");         // gap inside
                    }
                    System.out.print("*");             // second star
                }
            }
            System.out.println();
        }
    }
}
