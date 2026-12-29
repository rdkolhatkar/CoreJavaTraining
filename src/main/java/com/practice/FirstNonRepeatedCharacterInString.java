package com.practice;

import java.util.LinkedHashMap;
import java.util.Map;

/*
 * QUESTION:
 * Write a Java program to find the first non-repeated character
 * in the string "I love java programming".
 *
 * A non-repeated character is one that appears exactly once in the string.
 * Case is ignored, so 'I' and 'i' are treated as the same character.
 *
 * APPROACH:
 * 1. Convert the string to lower case, so 'I' and 'i' are counted together.
 * 2. Go through the string and count how many times each character appears.
 * 3. Go through the counts in order and return the first character
 *    whose count is 1.
 *
 * WHY LinkedHashMap?
 * It remembers the order in which characters were inserted, so the first
 * entry with count 1 is also the first one in the string.
 * A normal HashMap does not guarantee any order.
 *
 * Time complexity : O(n), where n is the length of the string
 * Space complexity: O(k), where k is the number of different characters
 */
public class FirstNonRepeatedCharacterInString {

    public static void main(String[] args) {

        String input = "I love java programming";

        Character result = findFirstNonRepeatedCharacter(input);

        System.out.println("Input string: " + input);

        if (result != null) {
            System.out.println("First non-repeated character: " + result);
        } else {
            System.out.println("No non-repeated character found");
        }
    }

    // Returns the first character that appears only once,
    // or null if every character is repeated (or the string is empty).
    static Character findFirstNonRepeatedCharacter(String str) {

        Map<Character, Integer> countMap = new LinkedHashMap<>();

        // Step 1: Convert to lower case so that 'I' becomes 'i'.
        String lowerCaseStr = str.toLowerCase();

        // Step 2: Count each character.
        // getOrDefault(ch, 0) gives the current count, or 0 if ch is new.
        for (char ch : lowerCaseStr.toCharArray()) {
            countMap.put(ch, countMap.getOrDefault(ch, 0) + 1);
        }

        // countMap is now:
        // {i=2,  =3, l=1, o=2, v=2, e=1, j=1, a=3, p=1, r=2, g=2, m=2, n=1}
        // (the entry " =3" is the space character)

        // Step 3: Return the first character whose count is 1.
        for (Map.Entry<Character, Integer> entry : countMap.entrySet()) {
            if (entry.getValue() == 1) {
                return entry.getKey(); // 'l' has count 1, so we stop here
            }
        }

        return null;
    }
}

/*
 * OUTPUT:
 * Input string: I love java programming
 * First non-repeated character: l
 *
 * WHY 'l'?
 * 'i' appears 2 times ("I" and "programming"), so it is repeated.
 * The space appears 3 times, so it is repeated.
 * 'l' appears only once (in "love"), so it is the answer.
 */