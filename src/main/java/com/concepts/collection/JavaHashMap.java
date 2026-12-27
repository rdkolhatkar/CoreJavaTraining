package com.concepts.collection;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class JavaHashMap {

    /*
     * ========================================================================
     *                    INTERNAL WORKING OF HASHMAP
     * ========================================================================
     *
     * 1. WHAT IS INSIDE A HASHMAP?
     *
     * A HashMap is an ARRAY. Each position of the array is called a BUCKET.
     * Each bucket holds the entries (nodes) that belong to that position.
     *
     *      table (array of buckets)
     *
     *      index 0   -> null
     *      index 1   -> null
     *      ...
     *      index 5   -> [101=Rahul] -> null
     *      index 6   -> [102=Amit]  -> null
     *      ...
     *      index 15  -> null
     *
     * Every entry is stored in a Node object. Simplified code:
     *
     *      class Node<K,V> {
     *          int hash;          // hash of the key, saved for reuse
     *          K key;
     *          V value;
     *          Node<K,V> next;    // next node in the same bucket
     *      }
     *
     * Important fields of HashMap:
     *
     *      table       -> the bucket array
     *      size        -> number of entries stored
     *      threshold   -> when size becomes more than this, the array grows
     *      loadFactor  -> how full the map can get before growing (0.75)
     *      modCount    -> counts structural changes (used by iterators)
     *
     *
     * ------------------------------------------------------------------------
     * 2. WHAT HAPPENS ON new HashMap<>()?
     * ------------------------------------------------------------------------
     *
     * The bucket array is NOT created yet. Only loadFactor is set to 0.75.
     * The array of 16 buckets is created on the first put(). This is called
     * lazy initialization, and it saves memory for maps that stay empty.
     *
     *
     * ------------------------------------------------------------------------
     * 3. HOW IS THE BUCKET CHOSEN?
     * ------------------------------------------------------------------------
     *
     * STEP 1: Call hashCode() of the key.
     *
     *      h = key.hashCode()
     *
     * STEP 2: Mix the upper bits into the lower bits.
     *
     *      hash = h ^ (h >>> 16)
     *
     *      WHY? A small array uses only the lower bits of the hash. Without
     *      mixing, keys that differ only in the upper bits would all go to
     *      the same bucket.
     *
     * STEP 3: Convert the hash into an array index.
     *
     *      index = (capacity - 1) & hash
     *
     * Example with key 101 and capacity 16:
     *
     *      hashCode of Integer 101  = 101
     *      hash = 101 ^ (101 >>> 16) = 101 ^ 0 = 101
     *
     *      101  = 0110 0101
     *       15  = 0000 1111
     *      -----------------
     *        &  = 0000 0101  = 5       -> bucket 5
     *
     * WHY IS CAPACITY ALWAYS A POWER OF 2 (16, 32, 64 ...)?
     *
     *      Then (capacity - 1) has all 1s in the lower bits, so every bucket
     *      can be used, and the fast & operation gives the bucket index
     *      without a slower % (modulo) operation.
     *
     *
     * ------------------------------------------------------------------------
     * 4. HOW DOES put(key, value) WORK?
     * ------------------------------------------------------------------------
     *
     *      put(key, value)
     *            |
     *      calculate hash
     *            |
     *      is the table null or empty? -- yes --> create the table
     *            |
     *      calculate index
     *            |
     *      is the bucket empty? -- yes --> place the new node here
     *            |
     *            no
     *            |
     *      is the same key in this bucket?
     *            |                 |
     *           yes                no
     *            |                 |
     *      replace the value,    add the new node to the
     *      return the old        list (at the end) or tree
     *      value                   |
     *                            size + 1
     *                              |
     *                            size > threshold? -- yes --> resize
     *                              |
     *                            return null
     *
     * When are two keys the "same"?
     *
     *      Their hash is equal AND (key1 == key2 OR key1.equals(key2))
     *
     *
     * ------------------------------------------------------------------------
     * 5. WHAT IS A COLLISION?
     * ------------------------------------------------------------------------
     *
     * Two different keys going to the same bucket is a collision.
     *
     * Example: "FB" and "Ea" are different strings, but both have
     * hashCode 2236. So both go to the same bucket:
     *
     *      index 12 -> [FB=1] -> [Ea=2] -> null
     *
     * Nothing is lost. On get("Ea"), HashMap checks "FB" first, equals()
     * returns false, so it moves to the next node and finds "Ea".
     *
     *      hashCode() -> finds the bucket
     *      equals()   -> finds the exact key inside the bucket
     *
     *
     * ------------------------------------------------------------------------
     * 6. WHEN DOES A LINKED LIST BECOME A TREE? (Java 8+)
     * ------------------------------------------------------------------------
     *
     * A long list is slow, because nodes are checked one by one: O(n).
     * So HashMap can convert a long list into a Red-Black Tree: O(log n).
     *
     *      TREEIFY_THRESHOLD    = 8
     *      MIN_TREEIFY_CAPACITY = 64
     *      UNTREEIFY_THRESHOLD  = 6
     *
     * When a new node is added to a list that already has 8 nodes:
     *
     *      capacity is 64 or more  -> the list becomes a tree
     *      capacity is below 64    -> the array is resized instead
     *
     * If a resize leaves 6 or fewer nodes in a tree bucket, it becomes a
     * linked list again, because a tree node uses more memory.
     *
     *
     * ------------------------------------------------------------------------
     * 7. HOW DOES RESIZING WORK?
     * ------------------------------------------------------------------------
     *
     *      threshold = capacity * loadFactor = 16 * 0.75 = 12
     *
     * When the 13th entry is added, size (13) > threshold (12), so:
     *
     *      1. A new array of double size is created (16 -> 32).
     *      2. The threshold is also doubled (12 -> 24).
     *      3. All nodes are moved to the new array.
     *
     * hashCode() is not called again, because the hash is saved in the node.
     * Each node has only two possible places in the new array:
     *
     *      (hash & oldCapacity) == 0  -> same index
     *      otherwise                  -> old index + oldCapacity
     *
     * Example with keys 5 and 21:
     *
     *      capacity 16:   5 -> bucket 5     21 -> bucket 5   (collision)
     *      capacity 32:   5 -> bucket 5     21 -> bucket 21  (separated)
     *
     * Resizing visits every entry, so it is O(n). If you already know that
     * you will store many entries, give a suitable initial capacity.
     *
     * WHY 0.75? It is a balance. A smaller value wastes memory. A bigger
     * value causes more collisions.
     *
     *
     * ------------------------------------------------------------------------
     * 8. HOW DOES get(key) WORK?
     * ------------------------------------------------------------------------
     *
     *      1. Calculate the hash and the index, same as put().
     *      2. If the bucket is empty, return null.
     *      3. Check the first node. If the key matches, return its value.
     *      4. Otherwise search the remaining list or tree.
     *      5. If no key matches, return null.
     *
     *
     * ------------------------------------------------------------------------
     * 9. HOW DOES remove(key) WORK?
     * ------------------------------------------------------------------------
     *
     * It finds the node like get(), then removes it from the chain:
     *
     *      before:  [A] -> [B] -> [C]
     *      after :  [A] --------> [C]        (B removed)
     *
     * size becomes 1 less. The bucket array never becomes smaller.
     *
     *
     * ------------------------------------------------------------------------
     * 10. HOW IS A NULL KEY STORED?
     * ------------------------------------------------------------------------
     *
     * hashCode() cannot be called on null, so HashMap uses hash 0 for it.
     * That is why the null key always goes to bucket 0, and only one null
     * key is possible.
     *
     *
     * ------------------------------------------------------------------------
     * 11. TIME COMPLEXITY
     * ------------------------------------------------------------------------
     *
     *      Operation                    Average      Worst case
     *      put, get, remove             O(1)         O(log n) in a tree bucket
     *      containsKey                  O(1)         O(log n) in a tree bucket
     *      containsValue                O(n)         O(n)
     *
     *      Note: O(log n) needs keys that differ in hash or are Comparable.
     *      Otherwise the worst case can be O(n).
     *
     *
     * ------------------------------------------------------------------------
     * 12. POINTS TO REMEMBER
     * ------------------------------------------------------------------------
     *
     *      - The order of entries is not guaranteed and can change after a
     *        resize. The printed order in the examples is what Java gives
     *        for these keys, but do not depend on it.
     *      - HashMap is not thread-safe. Use ConcurrentHashMap for threads.
     *      - Use immutable keys such as String or Integer. If a key changes
     *        after put(), its hash changes, and get() may not find it.
     *      - If you override equals(), also override hashCode().
     *
     * ========================================================================
     *                    EXAMPLES OF HASHMAP METHODS
     * ========================================================================
     */

    public static void main(String[] args) {
        internalWorkingExample();
        constructorExample();
        putExample();
        getExample();
        getOrDefaultExample();
        containsKeyExample();
        containsValueExample();
        sizeExample();
        isEmptyExample();
        removeKeyExample();
        removeKeyValueExample();
        putAllExample();
        putIfAbsentExample();
        replaceExample();
        replaceOldNewExample();
        replaceAllExample();
        computeExample();
        computeIfAbsentExample();
        computeIfPresentExample();
        mergeExample();
        keySetExample();
        valuesExample();
        entrySetExample();
        forEachExample();
        clearExample();
        cloneExample();
        equalsAndHashCodeExample();
        toStringExample();
        characteristicsExample();
    }

    // ------------------------------------------------------------------------
    // 0. INTERNAL WORKING DEMO
    // ------------------------------------------------------------------------
    // PROBLEM: Show which bucket a key goes to, and show that two keys in the
    //          same bucket are both stored safely.
    static void internalWorkingExample() {
        System.out.println("Bucket of 101: " + bucketIndex(101, 16));
        System.out.println("Bucket of 5 and 21 (capacity 16): "
                + bucketIndex(5, 16) + ", " + bucketIndex(21, 16));
        System.out.println("Bucket of 5 and 21 (capacity 32): "
                + bucketIndex(5, 32) + ", " + bucketIndex(21, 32));

        System.out.println("hashCode of FB and Ea: "
                + "FB".hashCode() + ", " + "Ea".hashCode());

        Map<String, Integer> map = new HashMap<>();
        map.put("FB", 1);
        map.put("Ea", 2);
        System.out.println("FB = " + map.get("FB") + ", Ea = " + map.get("Ea"));

        // OUTPUT:
        // Bucket of 101: 5
        // Bucket of 5 and 21 (capacity 16): 5, 5
        // Bucket of 5 and 21 (capacity 32): 5, 21
        // hashCode of FB and Ea: 2236, 2236
        // FB = 1, Ea = 2

        // HOW IT WORKS:
        // 1. bucketIndex() repeats the same calculation that HashMap uses.
        // 2. 5 and 21 collide when the capacity is 16. After a resize to 32 they
        //    are in different buckets.
        // 3. "FB" and "Ea" have the same hashCode, so they share one bucket.
        //    equals() tells them apart, so both values are returned correctly.
    }

    // Same calculation that HashMap uses to find the bucket of a key.
    static int bucketIndex(Object key, int capacity) {
        int h = (key == null) ? 0 : key.hashCode();
        int hash = h ^ (h >>> 16);
        return (capacity - 1) & hash;
    }

    // ------------------------------------------------------------------------
    // 1. CONSTRUCTORS
    // ------------------------------------------------------------------------
    // RETURNS: a new HashMap object (constructors have no return type)
    // PROBLEM: Create a HashMap in all four possible ways.
    static void constructorExample() {
        Map<Integer, String> map1 = new HashMap<>();
        Map<Integer, String> map2 = new HashMap<>(20);
        Map<Integer, String> map3 = new HashMap<>(20, 0.5f);

        map1.put(101, "Rahul");
        Map<Integer, String> map4 = new HashMap<>(map1);

        System.out.println("map1: " + map1);
        System.out.println("map2: " + map2);
        System.out.println("map3: " + map3);
        System.out.println("map4: " + map4);

        // OUTPUT:
        // map1: {101=Rahul}
        // map2: {}
        // map3: {}
        // map4: {101=Rahul}

        // HOW IT WORKS:
        // 1. HashMap()              -> capacity 16, load factor 0.75.
        // 2. HashMap(20)            -> 20 is rounded up to a power of 2, so 32.
        // 3. HashMap(20, 0.5f)      -> capacity 32, and it resizes when more than
        //                              32 * 0.5 = 16 entries are stored.
        // 4. HashMap(map1)          -> copies all entries of map1 into a new map.
        // A negative capacity or an invalid load factor throws
        // IllegalArgumentException.
        // Java 19+ also has HashMap.newHashMap(n). It returns a HashMap that is big
        // enough for n entries without resizing.
    }

    // ------------------------------------------------------------------------
    // 2. put(K key, V value)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the OLD value of the key, or null if the key was not present
    // PROBLEM: Add an employee, then change the name for the same ID.
    static void putExample() {
        Map<Integer, String> map = new HashMap<>();

        String first = map.put(101, "Rahul");
        String second = map.put(101, "Amit");

        System.out.println("First put returned: " + first);
        System.out.println("Second put returned: " + second);
        System.out.println("Map: " + map);

        // OUTPUT:
        // First put returned: null
        // Second put returned: Rahul
        // Map: {101=Amit}

        // HOW IT WORKS:
        // 1. First put(): bucket 5 is empty, so a new node is added. There was no
        //    old value, so null is returned.
        // 2. Second put(): the same key is found in bucket 5, so only the value is
        //    replaced. The old value "Rahul" is returned.
        // 3. The size is still 1, because keys are unique.
    }

    // ------------------------------------------------------------------------
    // 3. get(Object key)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the value of the key, or null if the key is not found
    // PROBLEM: Find the name of an employee by ID.
    static void getExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("get(101): " + map.get(101));
        System.out.println("get(999): " + map.get(999));

        // OUTPUT:
        // get(101): Rahul
        // get(999): null

        // HOW IT WORKS:
        // 1. The hash of 101 leads directly to bucket 5, where the key matches.
        // 2. 999 is not in the map, so null is returned. No exception is thrown.
        // 3. null can also mean that the key exists with a null value. Use
        //    containsKey() to know the difference.
    }

    // ------------------------------------------------------------------------
    // 4. getOrDefault(Object key, V defaultValue)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the value of the key, or defaultValue if the key is absent
    // PROBLEM: Show "Not Found" when an employee ID does not exist.
    static void getOrDefaultExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("101: " + map.getOrDefault(101, "Not Found"));
        System.out.println("999: " + map.getOrDefault(999, "Not Found"));
        System.out.println("Size: " + map.size());

        // OUTPUT:
        // 101: Rahul
        // 999: Not Found
        // Size: 2

        // HOW IT WORKS:
        // 1. 101 exists, so its real value is returned.
        // 2. 999 does not exist, so the default value is returned.
        // 3. The default value is NOT added to the map, so the size is still 2.
        // 4. If the key exists with a null value, null is returned, not the
        //    default value.
    }

    // ------------------------------------------------------------------------
    // 5. containsKey(Object key)
    // ------------------------------------------------------------------------
    // RETURNS: boolean -> true if the key exists, otherwise false
    // PROBLEM: Check whether an employee ID exists, even if its name is null.
    static void containsKeyExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, null);

        System.out.println("Has 102: " + map.containsKey(102));
        System.out.println("Has 999: " + map.containsKey(999));

        // OUTPUT:
        // Has 102: true
        // Has 999: false

        // HOW IT WORKS:
        // 1. It searches the bucket like get(), but it checks only whether the
        //    node exists. It does not look at the value.
        // 2. That is why 102 gives true even though its value is null.
        // 3. It is fast: O(1) on average.
    }

    // ------------------------------------------------------------------------
    // 6. containsValue(Object value)
    // ------------------------------------------------------------------------
    // RETURNS: boolean -> true if at least one key has this value
    // PROBLEM: Check whether an employee named Amit exists.
    static void containsValueExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("Has Amit: " + map.containsValue("Amit"));
        System.out.println("Has Priya: " + map.containsValue("Priya"));

        // OUTPUT:
        // Has Amit: true
        // Has Priya: false

        // HOW IT WORKS:
        // 1. The bucket depends on the key, not on the value. So HashMap cannot
        //    calculate where a value is stored.
        // 2. It has to check the entries one by one with equals(), so it is O(n).
        // 3. It is slower than containsKey(). Avoid calling it often on big maps.
    }

    // ------------------------------------------------------------------------
    // 7. size()
    // ------------------------------------------------------------------------
    // RETURNS: int -> the number of entries in the map
    // PROBLEM: Count the total number of employees.
    static void sizeExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("Size: " + map.size());

        // OUTPUT:
        // Size: 2

        // HOW IT WORKS:
        // 1. HashMap keeps the count in a field named size. It is updated on every
        //    add and remove, so size() only returns that field: O(1).
        // 2. Size is the number of entries. Capacity is the number of buckets. Here
        //    the size is 2 but the capacity is 16.
    }

    // ------------------------------------------------------------------------
    // 8. isEmpty()
    // ------------------------------------------------------------------------
    // RETURNS: boolean -> true if the map has no entries
    // PROBLEM: Check whether any employee has been added.
    static void isEmptyExample() {
        Map<Integer, String> map = new HashMap<>();
        System.out.println("Before put: " + map.isEmpty());

        map.put(101, "Rahul");
        System.out.println("After put: " + map.isEmpty());

        // OUTPUT:
        // Before put: true
        // After put: false

        // HOW IT WORKS:
        // It simply checks whether size == 0, so it is O(1).
    }

    // ------------------------------------------------------------------------
    // 9. remove(Object key)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the value that was removed, or null if the key was not found
    // PROBLEM: Remove an employee by ID.
    static void removeKeyExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("Removed: " + map.remove(101));
        System.out.println("Removed: " + map.remove(999));
        System.out.println("Map: " + map);

        // OUTPUT:
        // Removed: Rahul
        // Removed: null
        // Map: {102=Amit}

        // HOW IT WORKS:
        // 1. 101 is found in its bucket. Its node is unlinked, size becomes 1 and
        //    the removed value is returned.
        // 2. 999 is not found, so nothing changes and null is returned.
    }

    // ------------------------------------------------------------------------
    // 10. remove(Object key, Object value)
    // ------------------------------------------------------------------------
    // RETURNS: boolean -> true if the entry was removed, otherwise false
    // PROBLEM: Remove employee 101 only if the name is really Rahul.
    static void removeKeyValueExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("Remove 101=Amit: " + map.remove(101, "Amit"));
        System.out.println("Remove 101=Rahul: " + map.remove(101, "Rahul"));
        System.out.println("Map: " + map);

        // OUTPUT:
        // Remove 101=Amit: false
        // Remove 101=Rahul: true
        // Map: {102=Amit}

        // HOW IT WORKS:
        // 1. Both the key and the value must match.
        // 2. First call: key 101 exists but its value is Rahul, not Amit. So
        //    nothing is removed.
        // 3. Second call: both match, so the entry is removed.
    }

    // ------------------------------------------------------------------------
    // 11. putAll(Map m)
    // ------------------------------------------------------------------------
    // RETURNS: void -> returns nothing
    // PROBLEM: Add all employees of one map to another map.
    static void putAllExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        Map<Integer, String> newEmployees = new HashMap<>();
        newEmployees.put(102, "Neha");
        newEmployees.put(103, "Priya");

        map.putAll(newEmployees);
        System.out.println("Map: " + map);

        // OUTPUT:
        // Map: {101=Rahul, 102=Neha, 103=Priya}

        // HOW IT WORKS:
        // 1. Every entry of newEmployees is added to map, just like calling put()
        //    for each entry.
        // 2. 102 already exists, so its value changes from Amit to Neha.
        // 3. newEmployees itself is not changed.
    }

    // ------------------------------------------------------------------------
    // 12. putIfAbsent(K key, V value)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the existing value, or null if the new value was added
    // PROBLEM: Add an employee only if the ID is not already used.
    static void putIfAbsentExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("101 returned: " + map.putIfAbsent(101, "Neha"));
        System.out.println("103 returned: " + map.putIfAbsent(103, "Priya"));
        System.out.println("Map: " + map);

        // OUTPUT:
        // 101 returned: Rahul
        // 103 returned: null
        // Map: {101=Rahul, 102=Amit, 103=Priya}

        // HOW IT WORKS:
        // 1. 101 already has a value, so it is not changed. The existing value is
        //    returned.
        // 2. 103 is absent, so it is added and null is returned.
        // 3. A key that is mapped to null is also treated as absent.
        // 4. Difference from put(): put() always overwrites, putIfAbsent() does not
        //    overwrite an existing non-null value.
    }

    // ------------------------------------------------------------------------
    // 13. replace(K key, V value)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the old value, or null if the key was not found
    // PROBLEM: Update an employee's name only if the ID already exists.
    static void replaceExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("101 returned: " + map.replace(101, "Neha"));
        System.out.println("999 returned: " + map.replace(999, "Priya"));
        System.out.println("Map: " + map);

        // OUTPUT:
        // 101 returned: Rahul
        // 999 returned: null
        // Map: {101=Neha, 102=Amit}

        // HOW IT WORKS:
        // 1. 101 exists, so its value is changed and the old value is returned.
        // 2. 999 does not exist, so nothing is added.
        // 3. Difference from put(): put() would have added 999 as a new entry.
    }

    // ------------------------------------------------------------------------
    // 14. replace(K key, V oldValue, V newValue)
    // ------------------------------------------------------------------------
    // RETURNS: boolean -> true if the value was replaced, otherwise false
    // PROBLEM: Change the name of 101 only if the current name is Rahul.
    static void replaceOldNewExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        System.out.println("Amit to Neha: " + map.replace(101, "Amit", "Neha"));
        System.out.println("Rahul to Neha: " + map.replace(101, "Rahul", "Neha"));
        System.out.println("Map: " + map);

        // OUTPUT:
        // Amit to Neha: false
        // Rahul to Neha: true
        // Map: {101=Neha, 102=Amit}

        // HOW IT WORKS:
        // 1. The current value is compared with oldValue using equals().
        // 2. First call: the current value is Rahul, not Amit. So nothing changes.
        // 3. Second call: the current value matches, so it becomes Neha.
    }

    // ------------------------------------------------------------------------
    // 15. replaceAll(BiFunction function)
    // ------------------------------------------------------------------------
    // RETURNS: void -> returns nothing
    // PROBLEM: Convert all employee names to upper case.
    static void replaceAllExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        map.replaceAll((key, value) -> value.toUpperCase());
        System.out.println("Map: " + map);

        // OUTPUT:
        // Map: {101=RAHUL, 102=AMIT}

        // HOW IT WORKS:
        // 1. The lambda is called once for every entry with its key and value.
        // 2. The result of the lambda becomes the new value of that entry.
        // 3. Keys never change, so no entry moves to another bucket.
    }

    // ------------------------------------------------------------------------
    // 16. compute(K key, BiFunction function)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the new value, or null if the function returned null
    // PROBLEM: Add 10 to the stock of a product. If it is new, start with 10.
    static void computeExample() {
        Map<String, Integer> stock = new HashMap<>();
        stock.put("Pen", 50);

        System.out.println("Pen: "
                + stock.compute("Pen", (k, v) -> v == null ? 10 : v + 10));
        System.out.println("Book: "
                + stock.compute("Book", (k, v) -> v == null ? 10 : v + 10));
        System.out.println("Remove Pen: " + stock.compute("Pen", (k, v) -> null));
        System.out.println("Map: " + stock);

        // OUTPUT:
        // Pen: 60
        // Book: 10
        // Remove Pen: null
        // Map: {Book=10}

        // HOW IT WORKS:
        // 1. The function always runs, whether the key exists or not.
        // 2. Pen exists, so v = 50 and the new value is 60.
        // 3. Book is absent, so v = null. The null check gives 10 and it is added.
        //    Without the null check, v + 10 would throw NullPointerException.
        // 4. If the function returns null, the entry is removed.
    }

    // ------------------------------------------------------------------------
    // 17. computeIfAbsent(K key, Function function)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the existing or newly created value (null if the function
    //          returned null)
    // PROBLEM: Group employee names by their department.
    static void computeIfAbsentExample() {
        Map<String, StringBuilder> groups = new HashMap<>();

        groups.computeIfAbsent("IT", k -> new StringBuilder()).append("Rahul ");
        groups.computeIfAbsent("IT", k -> new StringBuilder()).append("Amit");

        System.out.println("IT: " + groups.get("IT"));

        // OUTPUT:
        // IT: Rahul Amit

        // HOW IT WORKS:
        // 1. First call: "IT" is absent, so the function runs, creates a new
        //    StringBuilder, stores it and returns it. "Rahul " is added to it.
        // 2. Second call: "IT" exists, so the function does NOT run. The existing
        //    StringBuilder is returned, and "Amit" is added to the same object.
        // 3. Difference from putIfAbsent(): here the value is created only when it
        //    is needed, and the new value is returned instead of null.
    }

    // ------------------------------------------------------------------------
    // 18. computeIfPresent(K key, BiFunction function)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the new value, or null if the key is absent or was removed
    // PROBLEM: Sell one pen. Do nothing if the product does not exist.
    static void computeIfPresentExample() {
        Map<String, Integer> stock = new HashMap<>();
        stock.put("Pen", 50);

        System.out.println("Pen: " + stock.computeIfPresent("Pen", (k, v) -> v - 1));
        System.out.println("Bag: " + stock.computeIfPresent("Bag", (k, v) -> v - 1));
        System.out.println("Map: " + stock);

        // OUTPUT:
        // Pen: 49
        // Bag: null
        // Map: {Pen=49}

        // HOW IT WORKS:
        // 1. Pen exists with a non-null value, so the function runs: 50 - 1 = 49.
        // 2. Bag is absent, so the function does not run and nothing is added.
        // 3. If the function returns null, the entry is removed.
    }

    // ------------------------------------------------------------------------
    // 19. merge(K key, V value, BiFunction function)
    // ------------------------------------------------------------------------
    // RETURNS: V -> the new value, or null if the entry was removed
    // PROBLEM: Count how many times each word appears.
    static void mergeExample() {
        String[] words = {"Java", "Python", "Java", "Java"};
        Map<String, Integer> count = new HashMap<>();

        for (String word : words) {
            count.merge(word, 1, Integer::sum);
        }

        System.out.println("Java: " + count.get("Java"));
        System.out.println("Python: " + count.get("Python"));

        // OUTPUT:
        // Java: 3
        // Python: 1

        // HOW IT WORKS:
        // 1. If the word is absent, the value 1 is stored directly.
        // 2. If the word exists, Integer::sum adds the old value and 1.
        // 3. So Java changes like this: 1 -> 2 -> 3.
        // 4. If the function returns null, the entry is removed. The value argument
        //    itself cannot be null.
    }

    // ------------------------------------------------------------------------
    // 20. keySet()
    // ------------------------------------------------------------------------
    // RETURNS: Set<K> -> a view of all keys
    // PROBLEM: Print all employee IDs, then remove one ID using the key set.
    static void keySetExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        Set<Integer> keys = map.keySet();
        System.out.println("Keys: " + keys);

        keys.remove(101);
        System.out.println("Map: " + map);

        // OUTPUT:
        // Keys: [101, 102]
        // Map: {102=Amit}

        // HOW IT WORKS:
        // 1. It returns a Set because keys are unique.
        // 2. The Set is a VIEW, not a copy. Removing a key from it also removes the
        //    entry from the map.
        // 3. Adding is not supported: keys.add(103) throws
        //    UnsupportedOperationException, because there is no value for it.
    }

    // ------------------------------------------------------------------------
    // 21. values()
    // ------------------------------------------------------------------------
    // RETURNS: Collection<V> -> a view of all values
    // PROBLEM: Print all employee names, including repeated names.
    static void valuesExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");
        map.put(103, "Rahul");

        Collection<String> names = map.values();
        System.out.println("Values: " + names);

        // OUTPUT:
        // Values: [Rahul, Amit, Rahul]

        // HOW IT WORKS:
        // 1. It returns a Collection, not a Set, because values can repeat.
        // 2. It is also a view. names.remove("Rahul") would remove one matching
        //    entry from the map.
    }

    // ------------------------------------------------------------------------
    // 22. entrySet()
    // ------------------------------------------------------------------------
    // RETURNS: Set<Map.Entry<K, V>> -> a view of all key-value pairs
    // PROBLEM: Print every employee, and remove employee 101 while looping.
    static void entrySetExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        Iterator<Map.Entry<Integer, String>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, String> entry = iterator.next();
            System.out.println(entry.getKey() + " : " + entry.getValue());
            if (entry.getKey() == 101) {
                iterator.remove();
            }
        }
        System.out.println("Map: " + map);

        // OUTPUT:
        // 101 : Rahul
        // 102 : Amit
        // Map: {102=Amit}

        // HOW IT WORKS:
        // 1. The iterator goes through the bucket array from index 0 and visits
        //    every node in each bucket.
        // 2. Each entry already has the key and the value, so no extra get() is
        //    needed. This is better than keySet() + get().
        // 3. iterator.remove() is the safe way to remove while looping. Calling
        //    map.remove() inside the loop changes modCount, and the next
        //    iterator.next() can throw ConcurrentModificationException.
    }

    // ------------------------------------------------------------------------
    // 23. forEach(BiConsumer action)
    // ------------------------------------------------------------------------
    // RETURNS: void -> returns nothing
    // PROBLEM: Print all employees in one short statement.
    static void forEachExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        map.forEach((key, value) -> System.out.println(key + " -> " + value));

        // OUTPUT:
        // 101 -> Rahul
        // 102 -> Amit

        // HOW IT WORKS:
        // 1. The lambda is called once for every entry.
        // 2. It is a shorter way to loop when you only want to read the entries.
        // 3. Do not add or remove entries inside it. That throws
        //    ConcurrentModificationException.
    }

    // ------------------------------------------------------------------------
    // 24. clear()
    // ------------------------------------------------------------------------
    // RETURNS: void -> returns nothing
    // PROBLEM: Remove all employees from the map.
    static void clearExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        map.clear();
        System.out.println("Map: " + map + ", size: " + map.size());

        // OUTPUT:
        // Map: {}, size: 0

        // HOW IT WORKS:
        // 1. Every bucket is set to null and size becomes 0.
        // 2. The bucket array keeps its capacity, so the map can be used again.
    }

    // ------------------------------------------------------------------------
    // 25. clone()
    // ------------------------------------------------------------------------
    // RETURNS: Object -> a shallow copy, so a cast to HashMap is needed
    // PROBLEM: Copy a map, and change the copy without changing the original.
    static void cloneExample() {
        HashMap<Integer, String> original = new HashMap<>();
        original.put(101, "Rahul");

        @SuppressWarnings("unchecked")
        HashMap<Integer, String> copy =
                (HashMap<Integer, String>) original.clone();
        copy.put(102, "Amit");

        System.out.println("Original: " + original);
        System.out.println("Copy: " + copy);

        // OUTPUT:
        // Original: {101=Rahul}
        // Copy: {101=Rahul, 102=Amit}

        // HOW IT WORKS:
        // 1. A new map with its own nodes is created, so adding 102 to the copy
        //    does not affect the original.
        // 2. It is SHALLOW: the key and value objects are not copied. If a value is
        //    a mutable object, both maps share that same object.
        // 3. The variable type is HashMap, because Map does not have clone().
        // 4. new HashMap<>(original) does the same job without a cast.
    }

    // ------------------------------------------------------------------------
    // 26. equals(Object o) and hashCode()
    // ------------------------------------------------------------------------
    // RETURNS: equals   -> boolean, true if both maps have the same entries
    //          hashCode -> int, the sum of the hash codes of all entries
    // PROBLEM: Check whether two maps have the same data.
    static void equalsAndHashCodeExample() {
        Map<Integer, String> map1 = new HashMap<>();
        map1.put(1, "A");
        map1.put(2, "B");

        Map<Integer, String> map2 = new HashMap<>();
        map2.put(2, "B");
        map2.put(1, "A");

        System.out.println("equals: " + map1.equals(map2));
        System.out.println("==: " + (map1 == map2));
        System.out.println("hashCode: " + map1.hashCode() + ", " + map2.hashCode());

        // OUTPUT:
        // equals: true
        // ==: false
        // hashCode: 128, 128

        // HOW IT WORKS:
        // 1. equals() compares the size and then every key-value pair. The order
        //    in which entries were added does not matter.
        // 2. == is false because they are two different objects in memory.
        // 3. Hash of one entry = key.hashCode() ^ value.hashCode().
        //    1 ^ 65 (A) = 64 and 2 ^ 66 (B) = 64, so the total is 128.
    }

    // ------------------------------------------------------------------------
    // 27. toString()
    // ------------------------------------------------------------------------
    // RETURNS: String -> all entries in the form {key=value, key=value}
    // PROBLEM: Convert the map to text.
    static void toStringExample() {
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(102, "Amit");

        String text = map.toString();
        System.out.println("Text: " + text);

        // OUTPUT:
        // Text: {101=Rahul, 102=Amit}

        // HOW IT WORKS:
        // 1. It visits every entry and joins them as key=value.
        // 2. System.out.println(map) calls toString() automatically.
    }

    // ------------------------------------------------------------------------
    // 28. KEY CHARACTERISTICS OF HASHMAP
    // ------------------------------------------------------------------------
    // PROBLEM: Show each main characteristic of HashMap with a small example.
    static void characteristicsExample() {
        // 1. UNORDERED: entries are not kept in the order they were added.
        Map<String, Integer> fruits = new HashMap<>();
        fruits.put("cherry", 1);
        fruits.put("banana", 2);
        fruits.put("apple", 3);
        System.out.println("Unordered: " + fruits);

        // 2. UNIQUE KEYS: adding the same key again replaces the old value.
        Map<Integer, String> map = new HashMap<>();
        map.put(101, "Rahul");
        map.put(101, "Amit");
        System.out.println("Unique keys: " + map);

        // 3. ONE NULL KEY: a second null key replaces the value of the first one.
        map.put(null, "First");
        map.put(null, "Second");
        System.out.println("Null key: " + map.get(null));

        // 4. MANY NULL VALUES: any number of keys can have a null value.
        map.put(102, null);
        map.put(103, null);
        System.out.println("Null values: " + map.get(102) + ", " + map.get(103));

        // 5. NOT SYNCHRONIZED: HashMap is not thread-safe, so threads should share a ConcurrentHashMap.
        Map<String, Integer> safeMap = new java.util.concurrent.ConcurrentHashMap<>();
        java.util.stream.IntStream.range(0, 1000).parallel()
                .forEach(i -> safeMap.merge("count", 1, Integer::sum));
        System.out.println("Thread-safe count: " + safeMap.get("count"));

        // 6. PERFORMANCE: get() and put() are O(1) on average, even in a big map.
        Map<Integer, Integer> squares = new HashMap<>();
        for (int i = 1; i <= 10000; i++) {
            squares.put(i, i * i);
        }
        System.out.println("Fast get: " + squares.get(9999));

        // OUTPUT:
        // Unordered: {banana=2, cherry=1, apple=3}
        // Unique keys: {101=Amit}
        // Null key: Second
        // Null values: null, null
        // Thread-safe count: 1000
        // Fast get: 99980001
    }
}