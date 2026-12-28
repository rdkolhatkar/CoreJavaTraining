package com.concepts.collection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * ======================================================================================
 *                         INTERNAL WORKING OF HASHMAP IN JAVA
 * ======================================================================================
 *
 * WHO IS THIS FOR?
 *   - New to Java?   Read from top to bottom. Every term is explained when it first appears.
 *   - Experienced?   Look for the notes marked [DEEP DIVE]. They match the real JDK code.
 *
 * HOW TO RUN
 *   1. Save this file as HashMapInternalWorking.java
 *   2. javac HashMapInternalWorking.java      (compile: turn the code into bytecode)
 *   3. java HashMapInternalWorking            (run)
 *
 * CONTENTS
 *   Section 1  : What is a HashMap? Key, Value, Bucket, Hash Function
 *   Section 2  : Hash function - calculation and key characteristics
 *   Section 3  : How data is STORED      -> put(key, value)
 *   Section 4  : How data is RETRIEVED   -> get(key)
 *   Section 5  : What the array stores, and why we must search inside a bucket
 *   Section 6  : Collisions - linked list and Red-Black Tree
 *   Section 7  : Load factor, resizing and rehashing
 *   Section 8  : Time complexity
 *   Section 9  : Common mistakes and special cases
 *   Section 10 : Quick revision and interview questions
 *
 * HOW EACH TERM IS WRITTEN
 *   DEFINITION          : the formal meaning, which you can use in an exam or interview
 *   EACH PART EXPLAINED : the important words of the definition in simple language
 *   EXAMPLE             : the term used with real data
 *
 * THE WHOLE IDEA IN ONE PICTURE
 *
 *     key "Amit"
 *         |
 *         v
 *    [ hash function ]  ---->  2044535          (a number made from the key)
 *         |
 *         v
 *    [ index formula ]  ---->  8                (a position in the array)
 *         |
 *         v
 *    array:  [0] [1] [2] ... [8] ... [15]
 *                             |
 *                             v
 *                       "Amit" = 90             (the pair is stored here)
 *
 *   Later, get("Amit") repeats the same calculation, gets 8 again, and goes straight
 *   to bucket 8. It does not look through the whole array. That is why HashMap is fast.
 */
public class HashMapInternalWorking {

    // "main" is where every Java program starts. Each demo below matches one section.
    public static void main(String[] args) {
        demo1_basicComponents();
        demo2_hashFunction();
        demo3_storingData();
        demo4_retrievingData();
        demo5_whyWeSearchABucket();
        demo6_collisions();
        demo7_resizing();
        demo8_timeComplexity();
        demo9_specialCases();
    }

    /*
     * ==================================================================================
     * SECTION 1 : WHAT IS A HASHMAP?  (BASIC COMPONENTS)
     * ==================================================================================
     *
     * HASHMAP
     *   DEFINITION
     *     A HashMap is a data structure in Java (class java.util.HashMap) that implements the
     *     Map interface and stores data as key-value pairs. It uses a technique called hashing
     *     to decide where each pair is stored, so that a value can be inserted, found or removed
     *     by its key in constant time, O(1), on average.
     *
     *   EACH PART EXPLAINED
     *     "data structure"       : a way of organising data in memory so it is easy to use.
     *     "implements Map"       : Map is the list of operations (put, get, remove ...). HashMap
     *                              is one class that provides the working code for them.
     *     "key-value pairs"      : each piece of data (value) is saved with a label (key).
     *     "hashing"              : turning a key into a number that tells us where to store it.
     *     "constant time, O(1)"  : the time stays about the same, even when the data grows.
     *
     *   EXAMPLE: a wall of numbered lockers
     *     Your name                                 -> KEY            ("Amit")
     *     Your bag                                  -> VALUE          (90)
     *     One locker                                -> BUCKET         (locker number 8)
     *     The rule that turns a name into a number  -> HASH FUNCTION
     *
     * ----------------------------------------------------------------------------------
     * I) KEY
     * ----------------------------------------------------------------------------------
     *   DEFINITION
     *     A key is a unique object that identifies a value in the HashMap. It is the input given
     *     to the hash function, and it is used to store, find, update and remove its value.
     *
     *   EACH PART EXPLAINED
     *     "unique"               : a map cannot hold two equal keys. Putting an equal key again
     *                              replaces the old value; it does not add a second pair.
     *     "object"               : a key can be a String, an Integer or an object of your own
     *                              class. A primitive such as int is converted to Integer.
     *     "identifies a value"   : if you know the key, you can get the value.
     *     "input to the hash
     *      function"             : the bucket is calculated from the key, never from the value.
     *
     *   EXAMPLE: in marks.put("Amit", 90) the key is "Amit".
     *   NOTE   : one null key is allowed.
     *
     * ----------------------------------------------------------------------------------
     * II) VALUE
     * ----------------------------------------------------------------------------------
     *   DEFINITION
     *     A value is the actual data associated with a key. It is stored together with its key
     *     and is returned when that key is passed to get().
     *
     *   EACH PART EXPLAINED
     *     "actual data"          : the information you really want to keep, such as the marks.
     *     "associated with a key": every value belongs to exactly one key in the map.
     *     "stored together"      : the key and value sit side by side in one object (a node).
     *
     *   EXAMPLE: in marks.put("Amit", 90) the value is 90.
     *   NOTE   : values can repeat, and many null values are allowed.
     *
     * ----------------------------------------------------------------------------------
     * III) BUCKET
     * ----------------------------------------------------------------------------------
     *   DEFINITION
     *     A bucket is one position (slot) in the internal array of a HashMap. It holds all the
     *     key-value pairs whose keys produce the same array index.
     *
     *   EACH PART EXPLAINED
     *     "internal array"       : a HashMap keeps an array inside it, named "table". An array
     *                              is a row of slots numbered from 0.
     *     "one position"         : table[0] is one bucket, table[1] is the next, and so on.
     *     "all the pairs"        : a bucket can be empty, hold one pair, or hold several pairs.
     *     "same array index"     : the index is calculated from the key's hash (Section 3).
     *
     *   EXAMPLE: 16 buckets by default. "Amit" goes to bucket 8.
     *
     *          index:    0     1     2     3    ...    8    ...   15
     *                 +-----+-----+-----+-----+-----+------+-----+-----+
     *          table: |     |     |     |     | ... | Amit | ... |     |
     *                 +-----+-----+-----+-----+-----+------+-----+-----+
     *
     * ----------------------------------------------------------------------------------
     * IV) HASH FUNCTION
     * ----------------------------------------------------------------------------------
     *   DEFINITION
     *     A hash function is an algorithm that takes an input (or key) and returns a fixed-size
     *     string of bytes, typically a numerical value. The output is known as a hash code, hash
     *     value, or simply a hash. The primary purpose of a hash function is to map data of
     *     arbitrary size to data of fixed size. In a HashMap, this fixed-size number is then
     *     used to calculate the bucket in which the key-value pair is stored.
     *
     *   EACH PART EXPLAINED
     *     "algorithm"            : a fixed set of steps, like a recipe. In Java, these steps are
     *                              written in the key's hashCode() method.
     *     "input (or key)"       : the data we give it: text, a number, or any Java object.
     *     "fixed-size"           : the result always takes the same space. In Java, hashCode()
     *                              returns an int, which is always 32 bits (4 bytes).
     *     "string of bytes"      : here "string" means a SEQUENCE of bytes, not a Java String.
     *     "numerical value"      : those 4 bytes are read together as one whole number.
     *     "hash code / hash
     *      value / hash"         : three names for the same thing: the output number.
     *     "arbitrary size"       : the input can be any length, 1 character or 1 million.
     *     "map data ... to"      : here "map" means "convert": big or small input goes in, and
     *                              a same-sized number comes out.
     *
     *   EXAMPLE
     *       INPUT (any size)                                    OUTPUT (always 32 bits)
     *       "x"                       --> [ hash function ] --> 120
     *       "Amit"                    --> [ hash function ] --> 2044535
     *       100000 letters of 'x'     --> [ hash function ] --> 308785152
     *
     * READING THE CODE:  Map<String, Integer>  means "keys are text, values are whole numbers".
     *
     * OUTPUT:
     *     === DEMO 1: BASIC COMPONENTS ===
     *     Marks of Amit  = 90
     *     Marks of Rahul = 90
     *     Old value = 90, new value = 95
     *     Number of pairs = 3
     */
    static void demo1_basicComponents() {
        System.out.println("=== DEMO 1: BASIC COMPONENTS ===");

        Map<String, Integer> marks = new HashMap<>();
        marks.put("Amit", 90);      // key = "Amit",  value = 90
        marks.put("Priya", 85);
        marks.put("Rahul", 90);     // the VALUE 90 repeats - this is allowed

        System.out.println("Marks of Amit  = " + marks.get("Amit"));
        System.out.println("Marks of Rahul = " + marks.get("Rahul"));

        // Same KEY again: the value is replaced, and put() returns the old value.
        Integer oldValue = marks.put("Amit", 95);
        System.out.println("Old value = " + oldValue + ", new value = " + marks.get("Amit"));
        System.out.println("Number of pairs = " + marks.size());
        System.out.println();
    }

    /*
     * ==================================================================================
     * SECTION 2 : THE HASH FUNCTION
     * ==================================================================================
     *
     * The full definition is in Section 1, part IV. In one line: it converts a key of any size
     * into a number of fixed size, called the hash code. This section shows how that number is
     * calculated and what makes a hash function good.
     *
     * HOW JAVA CALCULATES THE HASH OF TEXT
     *   Start with 0. For each character:  hash = 31 * hash + (character's number)
     *
     *   Example: "cat"     c = 99,  a = 97,  t = 116
     *       after 'c' : 31 * 0    + 99  = 99
     *       after 'a' : 31 * 99   + 97  = 3166
     *       after 't' : 31 * 3166 + 116 = 98262    <- "cat".hashCode()
     *
     * KEY CHARACTERISTICS
     *
     *   1) DETERMINISTIC
     *      DEFINITION : A hash function is deterministic if the same input always produces the
     *                   same output, no matter how many times it is called.
     *      EXPLANATION: put("cat") and get("cat") must reach the SAME bucket. If the hash changed
     *                   between the two calls, we could never find our data again.
     *      EXAMPLE    : "cat".hashCode() is 98262 every time.
     *
     *   2) FIXED OUTPUT SIZE
     *      DEFINITION : A hash function has a fixed output size if every hash it produces has the
     *                   same number of bits (for example 32 or 64), whatever the input size.
     *      EXPLANATION: Java's hashCode() always gives 32 bits, so the value is between
     *                   -2,147,483,648 and 2,147,483,647. It CAN be negative. Other hash
     *                   functions may use 64, 128 or 256 bits.
     *      EXAMPLE    : "x" -> 120 and 100000 letters -> 308785152. Both are 32-bit numbers.
     *
     *   3) EFFICIENT COMPUTATION
     *      DEFINITION : A hash function is efficient if it can calculate the hash of any input
     *                   quickly, using little processing power and memory.
     *      EXPLANATION: it runs on every put() and get(), so a slow hash function would make the
     *                   whole HashMap slow.
     *      EXAMPLE    : for "cat", Java needs only 3 small multiply-and-add steps.
     *      [DEEP DIVE] Hashing a String of length L takes O(L) the first time. String then
     *      remembers (caches) its hash, so later calls on that same object are O(1).
     *
     *   4) UNIFORM DISTRIBUTION (a bonus point, but very important)
     *      DEFINITION : A hash function is uniform if it spreads different keys as evenly as
     *                   possible over the whole range of hash values.
     *      EXPLANATION: an even spread means few keys share a bucket, so searching stays fast.
     *      EXAMPLE    : 12 keys over many buckets is good. 12 keys in one bucket is bad.
     *
     * NOTE: a hash is NOT encryption. You cannot turn 98262 back into "cat", and different keys
     *       can have the same hash. Never use hashCode() to protect passwords.
     *
     * OUTPUT:
     *     === DEMO 2: HASH FUNCTION ===
     *     after 'c' hash = 99
     *     after 'a' hash = 3166
     *     after 't' hash = 98262
     *     our hash = 98262, Java's hash = 98262
     *     Deterministic? true
     *     1 character       -> 120
     *     100000 characters -> 308785152
     *     Size of every hashCode = 32 bits
     */
    static void demo2_hashFunction() {
        System.out.println("=== DEMO 2: HASH FUNCTION ===");

        // The same calculation as String.hashCode(), written by hand.
        String word = "cat";
        int hash = 0;
        for (char c : word.toCharArray()) {
            hash = 31 * hash + c;
            System.out.println("after '" + c + "' hash = " + hash);
        }
        System.out.println("our hash = " + hash + ", Java's hash = " + word.hashCode());

        // 1) Deterministic: two separate objects with the same text have the same hash.
        System.out.println("Deterministic? "
                + (new String("cat").hashCode() == new String("cat").hashCode()));

        // 2) Fixed output size: a long text still gives one 32-bit int.
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 100000; i++) {
            longText.append('x');
        }
        System.out.println("1 character       -> " + "x".hashCode());
        System.out.println("100000 characters -> " + longText.toString().hashCode());
        System.out.println("Size of every hashCode = " + Integer.SIZE + " bits");
        System.out.println();
    }

    /*
     * ==================================================================================
     * SECTION 3 : HOW DATA IS STORED  ->  put(key, value)
     * ==================================================================================
     *
     * CAPACITY
     *   DEFINITION : Capacity is the total number of buckets in the internal array of a HashMap,
     *                whether they are used or empty.
     *   EXAMPLE    : a new HashMap has a capacity of 16, even when it holds only 1 pair.
     *
     * INDEX
     *   DEFINITION : An index is a whole number, from 0 to capacity - 1, that gives the position
     *                of a bucket in the array. It is calculated from the key's hash code.
     *   EXAMPLE    : with capacity 16, the index is 0 to 15. The index of "Amit" is 8.
     *
     * DEFAULT ARRAY SIZE = 16 buckets (index 0 to 15).
     *   [DEEP DIVE] new HashMap<>() does not create the array. The array of 16 is created on
     *   the first put(). The size is always a power of two: 16, 32, 64, 128 ...
     *
     * STEP 1 : HASH THE KEY
     *     int hashCode = key.hashCode();           "Amit" -> 2044535
     *
     * STEP 2 : CALCULATE THE INDEX
     *     The hash is huge but we only have 16 buckets, so we must bring it into 0..15.
     *     The simple way to understand it is the remainder operator %:
     *
     *         int index = hashCode % arraySize;
     *         2044535 % 16 = 7        (16 * 127783 = 2044528, and 7 is left over)
     *
     *     A remainder after dividing by 16 can only be 0 to 15 (for a positive hash), so it
     *     always points to a real bucket.
     *
     *     WHAT JAVA REALLY DOES: the idea is the same, but it uses two bit operations.
     *
     *         int hash  = hashCode ^ (hashCode >>> 16);      // (a) "spread" the hash
     *         int index = (arraySize - 1) & hash;            // (b) same job as %
     *
     *     So the real bucket for "Amit" is 8, not 7. Use % to understand the concept; use the
     *     two lines above when you want the real bucket number.
     *
     *     [DEEP DIVE] Why (b) & instead of %?
     *         - It is a faster CPU operation.
     *         - % can be negative (-7 % 16 = -7) and -7 is not a valid array index.
     *           & with 15 always gives 0 to 15.
     *         - It works only because the size is a power of two: 15 is 1111 in binary, so
     *           "& 15" keeps the last 4 bits of the hash.
     *
     *     [DEEP DIVE] Why (a) spreading?
     *         With 16 buckets only the last 4 bits choose the bucket. Hashes that differ only
     *         in their upper bits would all collide. XOR (^) mixes the upper 16 bits into the
     *         lower 16 bits, so the upper bits also have a say. The demo shows this.
     *
     *     HOW IS THE BUCKET DECIDED?  The index IS the bucket number. index = 8 means "this
     *     pair belongs in table[8]".
     *
     * STEP 3 : STORE IN THE BUCKET
     *
     *         Is table[index] empty?
     *            |
     *            +-- YES --> put the new pair there. Done.
     *            |
     *            +-- NO ---> compare with each pair already in the bucket
     *                          |
     *                          +-- same key found  --> replace its value
     *                          |
     *                          +-- no same key     --> COLLISION: add the new pair to the
     *                                                  bucket's linked list or tree
     *                                                  (Section 6)
     *
     *         Finally, if the map now holds too many pairs, make the array bigger (Section 7).
     *
     *     "Same key" means: the hashes are equal AND (key1 == key2 OR key1.equals(key2)).
     *
     * DIAGRAM: the map after storing the 5 names used in the demo
     *
     *     table
     *     [0]  empty
     *     [1]  -> Rahul
     *     [2]  empty
     *     [3]  -> Priya
     *     ...
     *     [6]  -> Sneha
     *     [7]  empty
     *     [8]  -> Amit -> John          <- collision: two keys in one bucket
     *     ...
     *     [15] empty
     *
     * OUTPUT:
     *     === DEMO 3: STORING DATA ===
     *     Amit: hashCode = 2044535, with % = 7, real bucket = 8
     *     Priya: hashCode = 77382607, with % = 15, real bucket = 3
     *     Rahul: hashCode = 78722128, with % = 0, real bucket = 1
     *     Sneha: hashCode = 80029635, with % = 3, real bucket = 6
     *     John: hashCode = 2314539, with % = 11, real bucket = 8
     *     Negative hash: -7 % 16 = -7 (invalid index), but -7 & 15 = 9 (valid)
     *     Without spreading: buckets 0 and 0
     *     With spreading   : buckets 1 and 2
     */
    static void demo3_storingData() {
        System.out.println("=== DEMO 3: STORING DATA ===");

        String[] names = {"Amit", "Priya", "Rahul", "Sneha", "John"};
        for (String name : names) {
            System.out.println(name + ": hashCode = " + name.hashCode()
                    + ", with % = " + (name.hashCode() % 16)
                    + ", real bucket = " + bucketIndex(name, 16));
        }

        System.out.println("Negative hash: -7 % 16 = " + (-7 % 16)
                + " (invalid index), but -7 & 15 = " + (-7 & 15) + " (valid)");

        // These numbers differ only in their upper bits.
        int a = 65536;      // binary 1 followed by 16 zeros
        int b = 131072;     // binary 10 followed by 16 zeros
        System.out.println("Without spreading: buckets " + (a & 15) + " and " + (b & 15));
        System.out.println("With spreading   : buckets " + bucketIndex(a, 16)
                + " and " + bucketIndex(b, 16));
        System.out.println();
    }

    /**
     * Returns the bucket that java.util.HashMap (Java 8 and later) uses for a key.
     * The null key has no hashCode(), so HashMap treats its hash as 0.
     */
    static int bucketIndex(Object key, int arraySize) {
        int hashCode = (key == null) ? 0 : key.hashCode();
        int hash = hashCode ^ (hashCode >>> 16);
        return (arraySize - 1) & hash;
    }

    /*
     * ==================================================================================
     * SECTION 4 : HOW DATA IS RETRIEVED  ->  get(key)
     * ==================================================================================
     *
     * STEP 1 : HASH THE KEY
     *     Same function, same key, so we get the same hash as when we stored it.
     *
     * STEP 2 : FIND THE INDEX
     *     Same formula, so we get the same bucket. We jump directly to table[index].
     *
     * STEP 3 : SEARCH THE BUCKET
     *     - Bucket empty             -> return null
     *     - First pair has our key   -> return its value (the most common case)
     *     - Otherwise                -> walk the linked list, or search the tree
     *     - Key not found            -> return null
     *
     * EXAMPLE: get("John")
     *
     *     "John" -> hash -> bucket 8
     *
     *     [8] ->  Amit = 90   ->   John = 70
     *              |                 |
     *          "John"? No        "John"? YES -> return 70
     *          go to next
     *
     * NOTE: get() returning null can mean "key is missing" OR "key exists with a null value".
     *       Use containsKey(key) to tell the difference.
     *
     * OUTPUT:
     *     === DEMO 4: RETRIEVING DATA ===
     *     Bucket of Amit = 8, bucket of John = 8
     *     get(John)  = 70
     *     get(Sara)  = null, containsKey = true
     *     get(Vijay) = null, containsKey = false
     */
    static void demo4_retrievingData() {
        System.out.println("=== DEMO 4: RETRIEVING DATA ===");

        Map<String, Integer> marks = new HashMap<>();
        marks.put("Amit", 90);
        marks.put("John", 70);      // same bucket as Amit
        marks.put("Sara", null);    // a key with a null value

        System.out.println("Bucket of Amit = " + bucketIndex("Amit", 16)
                + ", bucket of John = " + bucketIndex("John", 16));
        System.out.println("get(John)  = " + marks.get("John"));
        System.out.println("get(Sara)  = " + marks.get("Sara")
                + ", containsKey = " + marks.containsKey("Sara"));
        System.out.println("get(Vijay) = " + marks.get("Vijay")
                + ", containsKey = " + marks.containsKey("Vijay"));
        System.out.println();
    }

    /*
     * ==================================================================================
     * SECTION 5 : WHAT THE ARRAY STORES, AND WHY WE MUST SEARCH A BUCKET
     * ==================================================================================
     *
     * WHAT TYPE OF DATA IS IN THE ARRAY?
     *   The array does not store only values. Each slot refers to a NODE object (or is null).
     *
     * NODE
     *   DEFINITION
     *     A node is an object that stores one key-value pair of the HashMap, together with the
     *     key's hash and a reference to the next node in the same bucket.
     *
     *   EACH PART EXPLAINED
     *     "one key-value pair"   : 5 pairs in the map means 5 node objects.
     *     "the key's hash"       : saved, so that it does not have to be calculated again.
     *     "reference to next"    : an arrow to another node. It is null for the last node.
     *
     *   Simplified from the JDK:
     *
     *       static class Node<K, V> {
     *           final int hash;      // the spread hash, saved so it is not recalculated
     *           final K key;         // the original key
     *           V value;             // the value
     *           Node<K, V> next;     // link to the next node in the same bucket
     *       }
     *
     *       Node<K, V>[] table;      // the array of buckets
     *
     *       table[8] --> +---------+-------+-------+------+     +---------+-------+-------+------+
     *                    | 2044520 | Amit  |  90   | next-|---> | 2314504 | John  |  70   | null |
     *                    +---------+-------+-------+------+     +---------+-------+-------+------+
     *                       hash      key    value   next          hash      key    value   next
     *
     *   When a bucket becomes a tree, its nodes are TreeNode objects (a special kind of Node).
     *
     * WHY SEARCH AT ALL, IF THE HASH ALREADY GIVES US THE BUCKET?
     *   Because one bucket can hold MANY different keys. This happens for two reasons:
     *
     *   Reason 1: the number of hash values is FINITE.
     *       An int has 2^32 = 4,294,967,296 possible values, but there is no practical limit to
     *       the number of different texts. So some different keys MUST have the same hash
     *       (this is the pigeonhole principle, defined below).
     *       Real example: "FB" and "Ea" both have the hashCode 2236.
     *
     *       PIGEONHOLE PRINCIPLE
     *         DEFINITION : If there are more items than containers, at least one container must hold
     *                      more than one item.
     *         EXAMPLE    : 10 pigeons in 9 holes -> some hole has at least 2 pigeons.
     *
     *   Reason 2: the number of buckets is even smaller.
     *       With 16 buckets, billions of hashes are squeezed into 16 positions. So even keys
     *       with DIFFERENT hashes can share a bucket, like "Amit" and "John".
     *
     *   The bucket tells us WHERE to look. equals() tells us WHICH pair is really ours. This is
     *   why the node stores the key and not only the value.
     *
     * OUTPUT:
     *     === DEMO 5: WHY WE SEARCH A BUCKET ===
     *     FB hash = 2236, Ea hash = 2236, equal keys? false
     *     Amit hash = 2044535, John hash = 2314539, but both use bucket 8
     *     get(FB) = value of FB
     *     get(Ea) = value of Ea
     */
    static void demo5_whyWeSearchABucket() {
        System.out.println("=== DEMO 5: WHY WE SEARCH A BUCKET ===");

        System.out.println("FB hash = " + "FB".hashCode() + ", Ea hash = " + "Ea".hashCode()
                + ", equal keys? " + "FB".equals("Ea"));
        System.out.println("Amit hash = " + "Amit".hashCode() + ", John hash = " + "John".hashCode()
                + ", but both use bucket " + bucketIndex("Amit", 16));

        Map<String, String> map = new HashMap<>();
        map.put("FB", "value of FB");
        map.put("Ea", "value of Ea");       // same hash, but nothing is overwritten
        System.out.println("get(FB) = " + map.get("FB"));
        System.out.println("get(Ea) = " + map.get("Ea"));
        System.out.println();
    }

    /*
     * ==================================================================================
     * SECTION 6 : COLLISIONS - LINKED LIST AND RED-BLACK TREE
     * ==================================================================================
     *
     * COLLISION
     *   DEFINITION
     *     A collision is a situation in which two or more different keys are assigned to the same
     *     bucket, because their hash codes are equal or produce the same index.
     *
     *   EACH PART EXPLAINED
     *     "different keys"       : if the keys were equal, the value would just be replaced.
     *     "hash codes are equal" : "FB" and "Ea" both have the hash 2236.
     *     "same index"           : "Amit" and "John" have different hashes, but both give 8.
     *   NOTE: a collision is normal. It is not an error, and no data is lost.
     *
     * COLLISION HANDLING BY SEPARATE CHAINING
     *   DEFINITION
     *     Separate chaining is a collision handling technique in which every bucket keeps its own
     *     separate collection of all the pairs that belong to it. Java's HashMap uses it, with a
     *     linked list or a red-black tree as that collection.
     *   EXAMPLE: [8] -> Amit -> John
     *
     * ----------------------------------------------------------------------------------
     * BEFORE JAVA 8: LINKED LIST ONLY
     * ----------------------------------------------------------------------------------
     *     [8] -> A -> B -> C -> D -> E -> F -> G -> ...
     *
     *   LINKED LIST
     *     DEFINITION
     *       A linked list is a linear data structure made of nodes, in which each node stores its
     *       data and a reference to the next node.
     *
     *     EACH PART EXPLAINED
     *       "linear"             : the items come one after another, in a single line.
     *       "reference to next"  : each node knows only the node after it, so you cannot jump to
     *                              the middle. You must start at the first node and walk.
     *
     *     EXAMPLE: to find G you must pass A, B, C, D, E and F. With n nodes this can take n
     *     steps, which is written as O(n).
     *
     * ----------------------------------------------------------------------------------
     * JAVA 8 AND LATER: LINKED LIST FIRST, THEN A RED-BLACK TREE
     * ----------------------------------------------------------------------------------
     *   TREEIFICATION
     *     DEFINITION : Treeification is the process of converting a crowded bucket from a linked
     *                  list into a red-black tree. The reverse process is called untreeification.
     *
     *   A common misunderstanding is that the tree completely replaced the linked list. It did
     *   not. A bucket STARTS as a linked list and becomes a tree only when it gets crowded:
     *
     *     Rule                                  JDK constant               Value
     *     ------------------------------------  -------------------------  -----
     *     List may become a tree (treeify)      TREEIFY_THRESHOLD            8
     *     ...only if the array has at least     MIN_TREEIFY_CAPACITY        64 buckets
     *     Tree becomes a list again             UNTREEIFY_THRESHOLD          6
     *
     *   [DEEP DIVE] The bucket is converted when a NEW node is added to a bucket that already
     *   has 8, so the 9th node triggers it. If the array has fewer than 64 buckets, HashMap
     *   doubles the array instead, because more buckets usually fix the crowding.
     *
     *   [DEEP DIVE] Why not always use trees? A TreeNode takes about twice the memory of a Node,
     *   and for a few nodes a list is just as fast. With well-spread hashes, a bucket of 8 is
     *   extremely rare: the JDK source estimates about 6 in 100 million. The gap between 8 and
     *   6 stops a bucket from switching back and forth again and again.
     *
     * ----------------------------------------------------------------------------------
     * WHAT IS A BALANCED BINARY SEARCH TREE (BST)?
     * ----------------------------------------------------------------------------------
     *   DEFINITION
     *     A balanced binary search tree is a tree data structure in which each node has at most
     *     two children, smaller items are kept on the left and larger items on the right, and the
     *     height is kept small so that searching takes O(log n) time.
     *
     *   EACH PART EXPLAINED
     *     "tree"                 : nodes joined in levels, starting from one top node (the root).
     *     "at most two children" : this is the "binary" part. They are called left and right.
     *     "smaller left,
     *      larger right"         : this is the "search" part. At each node we know which side to
     *                              go to, so we can ignore the other side.
     *     "height is kept small" : this is the "balanced" part. Height is the number of levels.
     *                              The tree stays short and bushy, not one long line.
     *
     *   EXAMPLE
     *            BALANCED                          NOT BALANCED
     *
     *               40                             10
     *             /    \                             \
     *           20      60                            20
     *          /  \    /  \                             \
     *        10   30  50   70                            30
     *                                                      \
     *                                                       40 ...  (just like a linked list)
     *
     *   Find 50 in the balanced tree:
     *       50 > 40, go right  ->  50 < 60, go left  ->  found 50.    3 steps
     *   In the linked list 10->20->30->40->50->60->70 it takes 5 steps. With 1000 nodes the
     *   difference is much larger. Each step in the tree throws away about half of the rest,
     *   and this is what O(log n) means.
     *
     * ----------------------------------------------------------------------------------
     * WHAT IS A RED-BLACK TREE?
     * ----------------------------------------------------------------------------------
     *   DEFINITION
     *     A red-black tree is a self-balancing binary search tree in which every node is coloured
     *     red or black. A set of colour rules keeps the tree approximately balanced after every
     *     insertion and deletion, so search, insert and delete take O(log n) time even in the
     *     worst case.
     *
     *   EACH PART EXPLAINED
     *     "self-balancing"       : the tree repairs its own shape whenever it is changed.
     *     "coloured red or black": the colour is only a label (one true/false field) that helps
     *                              the tree notice when it is becoming lopsided.
     *     "approximately
     *      balanced"             : not perfectly equal on both sides, but never badly lopsided.
     *     "O(log n)"             : 1000 nodes need roughly 10 to 20 steps, not 1000.
     *
     *   So "balanced binary search tree" is the general family, and "red-black tree" is the
     *   exact type from that family that HashMap uses.
     *
     *   THE RULES
     *     1. Every node is either red or black.
     *     2. The root (top node) is black.
     *     3. Empty (null) positions count as black.
     *     4. A red node cannot have a red child.
     *     5. From any node, every path down to an empty position passes the same number of
     *        black nodes.
     *
     *   Rules 4 and 5 together mean the longest path can be at most twice the shortest path.
     *   So the height stays O(log n).
     *
     *   ROTATION
     *     DEFINITION : A rotation is a small rearrangement of neighbouring nodes that reduces the
     *                  height of one side of the tree, while keeping smaller items on the left
     *                  and larger items on the right.
     *
     *   HOW IT FIXES ITSELF: by changing colours and by ROTATING nodes.
     *   Example: insert 10, 20, 30   (B = black, R = red; new nodes start red)
     *
     *       10(B)                                20(B)
     *          \          rotate left           /     \
     *          20(R)      and recolour      10(R)     30(R)
     *             \       ------------>
     *             30(R)
     *        ^ rule 4 broken                 ^ balanced again
     *
     *   [DEEP DIVE] How does HashMap order nodes inside the tree? First by hash. If the hashes
     *   are equal and the keys implement Comparable (like String and Integer), by compareTo().
     *   If the hashes are equal and the keys are NOT Comparable, a lookup may have to check both
     *   sides, so it can still be O(n).
     *
     * OUTPUT:
     *     === DEMO 6: COLLISIONS ===
     *        8 pairs in one bucket (linked list)   : worst get() = 8 key checks
     *     1000 pairs in one bucket (red-black tree): worst get() = 18 key checks
     *
     *   Reading the result: the last linked-list key needed 8 checks for 8 pairs. For 1000 pairs
     *   in one bucket, a linked list would need up to 1000 checks, but the tree needed very few.
     */
    static void demo6_collisions() {
        System.out.println("=== DEMO 6: COLLISIONS ===");

        // Every BadKey has the same hash, so ALL of them go into ONE bucket.
        System.out.println("   8 pairs in one bucket (linked list)   : worst get() = "
                + worstLookup(8) + " key checks");
        System.out.println("1000 pairs in one bucket (red-black tree): worst get() = "
                + worstLookup(1000) + " key checks");
        System.out.println();
    }

    /** Stores n colliding keys, looks up each one, and returns the highest number of checks. */
    static int worstLookup(int n) {
        Map<BadKey, Integer> map = new HashMap<>();
        for (int i = 0; i < n; i++) {
            map.put(new BadKey(i), i);
        }
        int worst = 0;
        for (int i = 0; i < n; i++) {
            BadKey.equalsCalls = 0;
            map.get(new BadKey(i));
            worst = Math.max(worst, BadKey.equalsCalls);
        }
        return worst;
    }

    /** A deliberately BAD key: its hashCode() is always 42. Never do this in real code. */
    static final class BadKey implements Comparable<BadKey> {
        static int equalsCalls = 0;     // counts how many keys were checked
        private final int id;

        BadKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return 42;
        }

        @Override
        public boolean equals(Object other) {
            equalsCalls++;
            return other instanceof BadKey && ((BadKey) other).id == id;
        }

        @Override
        public int compareTo(BadKey other) {
            return Integer.compare(id, other.id);
        }
    }

    /*
     * ==================================================================================
     * SECTION 7 : LOAD FACTOR, RESIZING AND REHASHING
     * ==================================================================================
     *
     * THE PROBLEM
     *   1000 pairs in 16 buckets means about 62 pairs per bucket. Searching becomes slow.
     *   The solution is to make the array bigger before it becomes too crowded.
     *
     * SIZE
     *   DEFINITION : Size is the number of key-value pairs currently stored in the HashMap.
     *   NOTE       : do not confuse it with capacity, which is the number of buckets.
     *
     * LOAD FACTOR
     *   DEFINITION
     *     The load factor is a number that measures how full a HashMap is allowed to get before
     *     its capacity is automatically increased. Its DEFAULT VALUE is 0.75.
     *
     *   EACH PART EXPLAINED
     *     "how full"             : the number of pairs compared with the number of buckets.
     *     "allowed to get"       : it is a limit we set, not the current fullness.
     *     "automatically"        : HashMap does this itself. You do not call any method.
     *     "0.75"                 : grow when the pairs exceed 75% of the number of buckets.
     *
     * THRESHOLD
     *   DEFINITION
     *     The threshold is the maximum number of pairs a HashMap can hold at its current capacity
     *     before it is resized. It is calculated as capacity * load factor.
     *   EXAMPLE
     *       threshold = capacity * load factor
     *                 = 16 * 0.75 = 12
     *
     *   The first 12 pairs fit. Adding the 13th pair makes size > 12, so the array is doubled.
     *   (It counts PAIRS, not used buckets.)
     *
     *       Capacity   Threshold   Grows when you add pair number
     *          16          12                 13
     *          32          24                 25
     *          64          48                 49
     *         128          96                 97
     *
     *   Why 0.75? It is a balance between time and memory:
     *       lower  (0.5) -> fewer collisions, but more empty buckets (wasted memory)
     *       higher (1.0) -> less memory, but more collisions (slower search)
     *
     * RESIZING
     *   DEFINITION
     *     Resizing is the process of replacing the internal array with a new array of double the
     *     capacity, when the number of pairs exceeds the threshold.
     *
     * REHASHING
     *   DEFINITION
     *     Rehashing is the process of working out the bucket of every existing pair again for the
     *     new capacity, and moving the pairs to their correct buckets in the new array.
     *
     *   HOW THEY ARE RELATED: resizing makes the bigger array, and rehashing fills it. They
     *   always happen together, so people often use the two words for the same thing.
     *
     * RESIZING / REHASHING STEPS
     *   1. Create a new array of DOUBLE the size (16 -> 32).
     *   2. Work out the bucket of every existing pair again, because the array size is part of
     *      the index formula.
     *   3. Move the pairs to the new array. The old array is thrown away.
     *
     *   [DEEP DIVE] "Rehashing" does not call hashCode() again. The hash is saved in each node.
     *   Since Java 8 only ONE extra bit of it is checked, because the size exactly doubled:
     *
     *       (hash & oldCapacity) == 0  ->  stays at the SAME index
     *       (hash & oldCapacity) != 0  ->  moves to index + oldCapacity
     *
     *   EXAMPLE: bucket 4 when the array grows from 16 to 32
     *
     *       BEFORE (16 buckets)                    AFTER (32 buckets)
     *       [4] -> Neha -> Ravi -> Asha            [4]  -> Ravi
     *                                              [20] -> Neha -> Asha       (20 = 4 + 16)
     *
     *       One long chain has become two shorter ones.
     *
     *   COST: a resize touches every pair, so it is O(n). It happens rarely, so the average cost
     *   of put() is still O(1). This is called "amortized O(1)".
     *
     *   TIP: if you know you will store about 100 pairs, avoid the resizes in between:
     *       new HashMap<>(134)          // 100 / 0.75, rounded up. Java makes it 256 buckets.
     *       HashMap.newHashMap(100)     // Java 19+: does this calculation for you
     *     Note: new HashMap<>(100) gives 128 buckets with threshold 96, so it still resizes once.
     *
     * OUTPUT:
     *     === DEMO 7: LOAD FACTOR AND RESIZING ===
     *     Adding pair 13: capacity 16 -> 32
     *     Adding pair 25: capacity 32 -> 64
     *     Adding pair 49: capacity 64 -> 128
     *     Adding pair 97: capacity 128 -> 256
     *     -- 12 names in 16 buckets --
     *     [0] -> Meera
     *     [1] -> Rahul
     *     [2] -> Vijay
     *     [3] -> Priya -> Kiran
     *     [4] -> Neha -> Ravi -> Asha
     *     [6] -> Sneha
     *     [8] -> Amit -> John
     *     [10] -> Sara
     *     -- the same 12 names in 32 buckets --
     *     [1] -> Rahul
     *     [2] -> Vijay
     *     [4] -> Ravi
     *     [6] -> Sneha
     *     [8] -> Amit -> John
     *     [16] -> Meera
     *     [19] -> Priya -> Kiran
     *     [20] -> Neha -> Asha
     *     [26] -> Sara
     */
    static void demo7_resizing() {
        System.out.println("=== DEMO 7: LOAD FACTOR AND RESIZING ===");

        // HashMap hides its capacity, so here we follow the same rule ourselves.
        int capacity = 16;
        for (int size = 1; size <= 100; size++) {
            if (size > capacity * 0.75) {
                System.out.println("Adding pair " + size + ": capacity " + capacity
                        + " -> " + (capacity * 2));
                capacity = capacity * 2;
            }
        }

        // 12 names fit in 16 buckets. The 13th pair would trigger the resize.
        String[] names = {"Amit", "Priya", "Rahul", "Sneha", "John", "Sara",
                          "Neha", "Ravi", "Kiran", "Asha", "Vijay", "Meera"};
        System.out.println("-- 12 names in 16 buckets --");
        printBuckets(names, 16);
        System.out.println("-- the same 12 names in 32 buckets --");
        printBuckets(names, 32);
        System.out.println();
    }

    /** Prints which keys share which bucket for the given array size. Empty buckets are skipped. */
    static void printBuckets(String[] keys, int arraySize) {
        for (int bucket = 0; bucket < arraySize; bucket++) {
            List<String> chain = new ArrayList<>();
            for (String key : keys) {
                if (bucketIndex(key, arraySize) == bucket) {
                    chain.add(key);
                }
            }
            if (!chain.isEmpty()) {
                System.out.println("[" + bucket + "] -> " + String.join(" -> ", chain));
            }
        }
    }

    /*
     * ==================================================================================
     * SECTION 8 : TIME COMPLEXITY
     * ==================================================================================
     *
     * TIME COMPLEXITY
     *   DEFINITION
     *     Time complexity is a measure of how the number of steps an algorithm performs grows as
     *     the size of its input (n) grows. It is usually written in Big-O notation.
     *
     *   EACH PART EXPLAINED
     *     "number of steps"      : we count work, not seconds, because seconds depend on the
     *                              computer.
     *     "size of input (n)"    : for a HashMap, n is the number of pairs in it.
     *     "Big-O notation"       : a short way to write the growth, such as O(1) or O(n).
     *
     *     O(1)     : the work stays about the same, however much data there is
     *     O(log n) : grows very slowly (1000 pairs -> about 10 steps, 1 million -> about 20)
     *     O(n)     : grows with the data (1000 pairs -> up to 1000 steps)
     *
     *     Operation        Average    Worst, Java 7       Worst, Java 8+
     *                                 (linked list)       (red-black tree)
     *     ---------------  ---------  ------------------  ----------------
     *     put(key, value)  O(1)       O(n)                O(log n) *
     *     get(key)         O(1)       O(n)                O(log n) *
     *     remove(key)      O(1)       O(n)                O(log n) *
     *     containsKey      O(1)       O(n)                O(log n) *
     *     containsValue    O(n)       O(n)                O(n)  (must look at every pair)
     *     one resize       O(n)       O(n)                O(n)
     *     Memory           O(n)       O(n)                O(n)
     *
     *     *  When the keys have different hashes or are Comparable (Section 6), and not
     *        counting a put() that triggers a resize, which is O(n) for that one call.
     *
     * WHY IS THE AVERAGE O(1)?
     *   Calculating the hash and index does not depend on how many pairs exist. The load factor
     *   keeps the average number of pairs per bucket at 0.75 or less, so there is very little to
     *   search. "n" can grow, but the work per lookup does not.
     *
     * AVERAGE CASE : the normal situation, when keys are spread well over the buckets.
     * WORST CASE   : the most work an operation can ever need for n pairs.
     * AMORTIZED    : the average cost per operation over many operations, so that one rare,
     *                expensive step (a resize) is shared between all the cheap ones.
     *
     * BEST CASE : one key in the bucket            [8] -> Amit                    1 check
     * WORST CASE: all keys in the same bucket      [8] -> k1 -> k2 -> ... -> kn   many checks
     *
     * The demo counts key checks instead of measuring time, so the result is the same on every
     * computer. In a plain list we have to compare the items one by one.
     *
     * OUTPUT:
     *     === DEMO 8: TIME COMPLEXITY ===
     *     n = 10: plain list = up to 10 checks, HashMap = up to 1
     *     n = 1000: plain list = up to 1000 checks, HashMap = up to 1
     *     n = 100000: plain list = up to 100000 checks, HashMap = up to 1
     */
    static void demo8_timeComplexity() {
        System.out.println("=== DEMO 8: TIME COMPLEXITY ===");

        for (int n : new int[] {10, 1000, 100000}) {
            // Keys 0..n-1 as Integers: their hashes are all different and well spread.
            int capacity = 16;
            while (n > capacity * 0.75) {
                capacity = capacity * 2;
            }
            int[] pairsInBucket = new int[capacity];
            int fullestBucket = 0;
            for (int key = 0; key < n; key++) {
                int bucket = bucketIndex(key, capacity);
                pairsInBucket[bucket]++;
                fullestBucket = Math.max(fullestBucket, pairsInBucket[bucket]);
            }
            System.out.println("n = " + n + ": plain list = up to " + n
                    + " checks, HashMap = up to " + fullestBucket);
        }
        System.out.println();
    }

    /*
     * ==================================================================================
     * SECTION 9 : COMMON MISTAKES AND SPECIAL CASES
     * ==================================================================================
     *
     * TERMS USED BELOW
     *   IMMUTABLE OBJECT : an object whose contents cannot be changed after it is created.
     *   THREAD-SAFE      : code that works correctly even when several threads (tasks running at
     *                      the same time) use it together.
     *
     * 1) NULL KEY
     *    One null key is allowed. Its hash is treated as 0, so it goes to bucket 0.
     *
     * 2) equals() AND hashCode() MUST AGREE
     *    If two objects are equal by equals(), they MUST return the same hashCode(). If you
     *    override equals() in your own key class, always override hashCode() too. Otherwise two
     *    equal keys can go to different buckets, and get() will not find your data.
     *    (The opposite is not required: the same hash does not mean the keys are equal.)
     *
     * 3) DO NOT CHANGE A KEY AFTER PUTTING IT IN THE MAP
     *    If the key changes, its hash changes. The map then looks in a different bucket and the
     *    pair is "lost". Use immutable (unchangeable) keys such as String or Integer.
     *
     * 4) NO ORDER
     *    HashMap does not promise any order, and the order may change after a resize.
     *    Need insertion order? Use LinkedHashMap. Need sorted keys? Use TreeMap.
     *
     * 5) NOT THREAD-SAFE
     *    If several threads change the same map, use ConcurrentHashMap.
     *
     * OUTPUT:
     *     === DEMO 9: SPECIAL CASES ===
     *     null key: value = 100, bucket = 0
     *     Before changing the key: my data
     *     After changing the key : null (but size is still 1)
     */
    static void demo9_specialCases() {
        System.out.println("=== DEMO 9: SPECIAL CASES ===");

        Map<String, Integer> map = new HashMap<>();
        map.put(null, 100);
        System.out.println("null key: value = " + map.get(null)
                + ", bucket = " + bucketIndex(null, 16));

        // A List can change, so it is a poor choice of key.
        List<String> key = new ArrayList<>();
        key.add("A");
        Map<List<String>, String> risky = new HashMap<>();
        risky.put(key, "my data");
        System.out.println("Before changing the key: " + risky.get(key));
        key.add("B");               // the key's hashCode is different now
        System.out.println("After changing the key : " + risky.get(key)
                + " (but size is still " + risky.size() + ")");
    }

    /*
     * ==================================================================================
     * SECTION 10 : QUICK REVISION AND INTERVIEW QUESTIONS
     * ==================================================================================
     *
     *     put(key, value)                          get(key)
     *     ---------------                          --------
     *     1. hash the key                          1. hash the key
     *     2. find the bucket index                 2. find the bucket index
     *     3. empty?     -> store                   3. empty?     -> null
     *        same key?  -> replace value              key found? -> return value
     *        collision? -> add to list/tree           not found? -> null
     *     4. size > threshold? -> double the array
     *
     *     NUMBERS TO REMEMBER
     *       Default capacity ................ 16
     *       Default load factor ............. 0.75
     *       First resize .................... on the 13th pair (threshold 12)
     *       List -> tree .................... more than 8 nodes AND at least 64 buckets
     *       Tree -> list .................... 6 or fewer nodes, when a resize splits the bucket
     *
     *     Q: Can two different keys have the same hashCode?
     *     A: Yes. "FB" and "Ea" do. HashMap keeps both and uses equals() to tell them apart.
     *
     *     Q: What if two keys have the same hashCode AND are equal?
     *     A: They are the same key, so the new value replaces the old one.
     *
     *     Q: Did Java 8 replace the linked list with a tree?
     *     A: Not completely. The list is still used first. Only crowded buckets become trees.
     *
     *     Q: Why is the capacity always a power of two?
     *     A: So that (capacity - 1) & hash can replace %, and so that a resize only needs to
     *        check one extra bit.
     *
     *     Q: Why is String a good key?
     *     A: It cannot change, it has correct equals() and hashCode(), and it caches its hash.
     */
}
