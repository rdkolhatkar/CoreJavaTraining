package com.concepts.collection;

import java.util.Collections;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/*
 * ============================================================================
 *                         JAVA MAP INTERFACE
 * ============================================================================
 *
 * 1. WHAT IS MAP IN JAVA?
 *
 * Map is an interface in Java that represents data in KEY-VALUE pairs.
 *
 * Each entry in a Map contains:
 *      1. Key
 *      2. Value
 *
 * Example:
 *
 *      Employee ID  ---> Employee Name
 *      --------------------------------
 *      101          ---> Rahul
 *      102          ---> Amit
 *      103          ---> Priya
 *
 * Here:
 *      101, 102, 103 are Keys.
 *      Rahul, Amit, Priya are Values.
 *
 * IMPORTANT CHARACTERISTICS:
 *
 * 1. Keys must be unique.
 * 2. Values can be duplicated.
 * 3. Each key maps to at most one value.
 * 4. A key can map to null if the implementation permits it.
 * 5. Different implementations maintain different ordering.
 *
 * KEY CHARACTERISTICS
 *
 * 1) Key-Value Pairs: Each entry in a Map consists of Key and Value
 * 2) Unique Keys: No two entries can have the same key
 * 3) One Value per Key: Each key maps to a single value.
 * 4) Order: Some implementations maintain insertion order (LinkedHashMap), natural order (TreeMap), Or No Order (HashMap)
 *
 *
 * Example:
 *
 *      Map<Integer, String> employees = new HashMap<>();
 *
 *      employees.put(101, "Rahul");
 *      employees.put(102, "Amit");
 *      employees.put(103, "Rahul");
 *
 *      System.out.println(employees);
 *
 *      Possible Output:
 *      {101=Rahul, 102=Amit, 103=Rahul}
 *
 * Notice:
 *      Duplicate values are allowed.
 *      Duplicate keys are NOT allowed.
 *
 *
 * ============================================================================
 * 2. WHY IS MAP NOT PART OF THE COLLECTION INTERFACE?
 * ============================================================================
 *
 * Java Collections Framework contains two major concepts:
 *
 *      1. Collection
 *      2. Map
 *
 * Collection represents a group of individual elements.
 *
 * Example:
 *
 *      List<String> names = new ArrayList<>();
 *      names.add("Rahul");
 *      names.add("Amit");
 *
 *      Each element is stored independently.
 *
 * Map represents KEY-VALUE associations.
 *
 * Example:
 *
 *      Map<Integer, String> employees = new HashMap<>();
 *      employees.put(101, "Rahul");
 *      employees.put(102, "Amit");
 *
 *      Each entry represents a relationship between
 *      a key and its corresponding value.
 *
 * WHY DOES MAP NOT EXTEND COLLECTION?
 *
 * Because their fundamental operations are different.
 *
 * Collection:
 *      add(element)
 *      remove(element)
 *      contains(element)
 *
 * Map:
 *      put(key, value)
 *      get(key)
 *      remove(key)
 *      containsKey(key)
 *      containsValue(value)
 *
 * Another important difference:
 *
 * Collection allows duplicate elements depending on implementation.
 *
 * Map does not allow duplicate keys.
 *
 * Therefore, Map has a separate interface instead of extending
 * the Collection interface.
 *
 * BUT WHY DO WE STILL CONSIDER MAP PART OF THE COLLECTIONS FRAMEWORK?
 *
 * Because Java Collections Framework is a broader framework.
 *
 * It includes:
 *
 *      1. Collection hierarchy
 *      2. Map hierarchy
 *      3. Implementations
 *      4. Utility algorithms
 *      5. Iterators and supporting interfaces
 *
 * Therefore:
 *
 *      Map is NOT a subtype of Collection.
 *
 *      Map IS a part of Java Collections Framework.
 *
 *
 * ============================================================================
 * 3. JAVA COLLECTIONS FRAMEWORK - OVERALL HIERARCHY
 * ============================================================================
 *
 *
 *                   Iterable (Interface)
 *                         |
 *                         |
 *                    Collection
 *                         |
 *          +--------------+--------------+
 *          |              |              |
 *         List           Set            Queue
 *          |              |              |
 *      ArrayList       HashSet       PriorityQueue
 *      LinkedList      LinkedHashSet  Deque
 *      Vector          TreeSet           |
 *        |                            ArrayDeque
 *      Stack
 *
 *
 *              JAVA COLLECTIONS FRAMEWORK
 *                         |
 *              +----------+----------+
 *              |                     |
 *          Collection              Map
 *              |                     |
 *       Individual Elements     Key-Value Pairs
 *
 *
 * IMPORTANT:
 *
 * Map is a separate hierarchy.
 * It does not extend Collection.
 *
 *
 * ============================================================================
 * 4. MAP INTERFACE HIERARCHY
 * ============================================================================
 *
 *
 *                         Map (Interface)
 *                              |
 *           +------------------+------------------+
 *           |                  |                  |
 *        HashMap            SortedMap         Other Maps
 *           |                  |                  |
 *           |               NavigableMap         Hashtable
 *           |                  |                  |
 *           |                TreeMap        Properties
 *           |
 *      +----+-------------------+
 *      |                        |
 *  LinkedHashMap          Other HashMap-based
 *                         implementations
 *
 *
 * ConcurrentHashMap implements ConcurrentMap.
 *
 * Simplified interface hierarchy:
 *
 *      Map
 *       |
 *       +---- SortedMap
 *       |        |
 *       |     NavigableMap
 *       |
 *       +---- ConcurrentMap
 *
 * Implementations:
 *
 *      HashMap          -> Map
 *      LinkedHashMap    -> HashMap
 *      TreeMap          -> NavigableMap
 *      Hashtable        -> Map
 *      ConcurrentHashMap -> ConcurrentMap
 *
 * Note:
 * This is a simplified hierarchy. Actual inheritance and interface
 * relationships should be checked separately for each implementation.
 *
 *
 * ============================================================================
 * 5. IMPORTANT MAP IMPLEMENTATIONS
 * ============================================================================
 *
 * 1. HashMap
 *
 *      - Stores key-value pairs.
 *      - Does not guarantee insertion order.
 *      - Allows one null key.
 *      - Allows multiple null values.
 *      - Not synchronized.
 *      - Average O(1) get() and put().
 *
 * 2. LinkedHashMap
 *
 *      - Maintains insertion order by default.
 *      - Allows one null key.
 *      - Allows multiple null values.
 *      - Not synchronized.
 *      - Useful when insertion order matters.
 *
 * 3. TreeMap
 *
 *      - Stores keys in sorted order.
 *      - Uses Red-Black Tree internally.
 *      - Does not allow null keys with natural ordering.
 *      - Allows null values.
 *      - get(), put(), remove() generally O(log n).
 *
 * 4. Hashtable
 *
 *      - Legacy implementation.
 *      - Synchronized methods.
 *      - Does not allow null keys.
 *      - Does not allow null values.
 *
 * 5. ConcurrentHashMap
 *
 *      - Thread-safe Map implementation.
 *      - Supports concurrent access.
 *      - Does not allow null keys or null values.
 *      - Better concurrency than synchronizing an entire Hashtable
 *        for typical concurrent workloads.
 *
 *
 * ============================================================================
 * 6. HASHMAP - BASIC EXAMPLE
 * ============================================================================
 *
 * import java.util.HashMap;
 * import java.util.Map;
 *
 * public class Example {
 *
 *     public static void main(String[] args) {
 *
 *         Map<Integer, String> employees = new HashMap<>();
 *
 *         employees.put(101, "Rahul");
 *         employees.put(102, "Amit");
 *         employees.put(103, "Priya");
 *
 *         System.out.println(employees);
 *
 *         System.out.println(employees.get(101));
 *
 *         System.out.println(employees.containsKey(102));
 *
 *         System.out.println(employees.containsValue("Priya"));
 *
 *     }
 * }
 *
 * OUTPUT:
 *
 *      {101=Rahul, 102=Amit, 103=Priya}
 *      Rahul
 *      true
 *      true
 *
 * Note:
 * HashMap does not guarantee ordering. This output is illustrative.
 *
 *
 * ============================================================================
 * 7. INTERNAL WORKING OF HASHMAP
 * ============================================================================
 *
 * This is one of the most important Java Collections interview topics.
 *
 * HashMap internally uses:
 *
 *      1. Array
 *      2. Hashing
 *      3. Linked List
 *      4. Balanced Tree (Red-Black Tree)
 *
 * Simplified internal structure:
 *
 *                HashMap
 *                   |
 *                   |
 *              Bucket Array
 *                   |
 *        +----------+----------+
 *        |          |          |
 *      Bucket 0  Bucket 1   Bucket 2
 *        |          |          |
 *       Node       Node       Node
 *                   |
 *                Next Node
 *                   |
 *                Next Node
 *
 *
 * Each bucket can contain:
 *
 *      1. No node
 *      2. One node
 *      3. Multiple nodes using a linked structure
 *      4. A tree structure when treeification conditions are met
 *
 * Each HashMap node conceptually contains:
 *
 *      hash
 *      key
 *      value
 *      next
 *
 * Simplified Node structure:
 *
 *      class Node<K,V> {
 *
 *          int hash;
 *          K key;
 *          V value;
 *          Node<K,V> next;
 *
 *      }
 *
 *
 * ============================================================================
 * 8. HOW DOES HASHMAP PUT() WORK INTERNALLY?
 * ============================================================================
 *
 * Suppose:
 *
 *      Map<Integer, String> map = new HashMap<>();
 *
 *      map.put(101, "Rahul");
 *
 * INTERNAL STEPS:
 *
 * STEP 1:
 * HashMap receives the key and value.
 *
 *      key   = 101
 *      value = Rahul
 *
 * STEP 2:
 * HashMap calculates the hash of the key.
 *
 *      hash = hash(key)
 *
 * In modern OpenJDK implementations, the spread hash is calculated
 * approximately as:
 *
 *      h = key.hashCode()
 *      hash = h ^ (h >>> 16)
 *
 * STEP 3:
 * HashMap calculates the bucket index.
 *
 *      index = (capacity - 1) & hash
 *
 * Here:
 *      capacity = current internal array length
 *
 * STEP 4:
 * HashMap checks the calculated bucket.
 *
 *      If bucket is empty:
 *          Insert the new node.
 *
 *      If bucket is occupied:
 *          Compare hash and key.
 *
 *          If same key:
 *              Replace the existing value.
 *
 *          If different key:
 *              Handle collision.
 *
 * STEP 5:
 * If required, HashMap checks whether resizing is necessary.
 *
 *
 * ============================================================================
 * 9. HOW DOES HASHMAP GET() WORK INTERNALLY?
 * ============================================================================
 *
 * Example:
 *
 *      map.get(101);
 *
 * INTERNAL STEPS:
 *
 *      1. Calculate hash of key 101.
 *
 *      2. Calculate the bucket index.
 *
 *      3. Go to the corresponding bucket.
 *
 *      4. Compare the hash.
 *
 *      5. Compare the actual key using equals().
 *
 *      6. If the key matches, return its value.
 *
 *      7. Otherwise, check the next node or tree node.
 *
 * Diagram:
 *
 *      get(101)
 *          |
 *          v
 *      Calculate Hash
 *          |
 *          v
 *      Calculate Index
 *          |
 *          v
 *      Locate Bucket
 *          |
 *          v
 *      Compare Keys
 *          |
 *       +--+--+
 *       |     |
 *      Match  No Match
 *       |     |
 *       v     v
 *      Value  Next Node / Tree Search
 *
 *
 * ============================================================================
 * 10. WHAT IS HASHING?
 * ============================================================================
 *
 * Hashing is a technique used to convert an object into an integer
 * hash value using hashCode().
 *
 * Example:
 *
 *      String name = "Rahul";
 *
 *      int hash = name.hashCode();
 *
 *      System.out.println(hash);
 *
 * OUTPUT:
 *
 *      78872917
 *
 * Note:
 * The hashCode value is based on the object's implementation.
 *
 * Hashing helps HashMap locate a bucket efficiently.
 *
 *
 * ============================================================================
 * 11. HASHCODE() AND EQUALS() CONTRACT
 * ============================================================================
 *
 * These two methods are extremely important for HashMap.
 *
 * hashCode():
 *      Returns an integer hash value.
 *
 * equals():
 *      Checks whether two objects are logically equal.
 *
 * IMPORTANT CONTRACT:
 *
 * 1. If two objects are equal according to equals(),
 *    they MUST have the same hashCode().
 *
 * 2. If two objects have the same hashCode(),
 *    they are NOT necessarily equal.
 *
 * Example:
 *
 *      String s1 = new String("Java");
 *      String s2 = new String("Java");
 *
 *      System.out.println(s1.equals(s2));
 *      System.out.println(s1.hashCode() == s2.hashCode());
 *      System.out.println(s1 == s2);
 *
 * OUTPUT:
 *
 *      true
 *      true
 *      false
 *
 * Explanation:
 *
 *      ==       -> Checks reference identity.
 *      equals() -> Checks logical equality.
 *      hashCode() -> Returns hash value.
 *
 *
 * ============================================================================
 * 12. WHAT IS HASH COLLISION?
 * ============================================================================
 *
 * Collision occurs when two different keys map to the same bucket.
 *
 * Example:
 *
 *      Key 1 -> Hash -> Bucket 2
 *      Key 2 -> Hash -> Bucket 2
 *
 * Both keys are different, but their bucket index is the same.
 *
 * Diagram:
 *
 *              Bucket Array
 *
 *              +-----------+
 *         0    |           |
 *              +-----------+
 *         1    |           |
 *              +-----------+
 *         2    | Node A    | ----> Node B
 *              +-----------+
 *         3    |           |
 *              +-----------+
 *
 * How does HashMap handle collisions?
 *
 * Older Java versions primarily used linked lists.
 *
 * Java 8 and later can convert a sufficiently large collision chain
 * into a Red-Black Tree.
 *
 * This is called TREEIFICATION.
 *
 * IMPORTANT DEFAULT CONDITIONS IN MODERN HASHMAP:
 *
 *      TREEIFY_THRESHOLD = 8
 *      UNTREEIFY_THRESHOLD = 6
 *      MIN_TREEIFY_CAPACITY = 64
 *
 * These are OpenJDK implementation details.
 *
 * Treeification is not simply triggered by reaching eight entries:
 * the table must also be sufficiently large. Otherwise, resizing
 * may happen instead.
 *
 *
 * ============================================================================
 * 13. LOAD FACTOR AND INITIAL CAPACITY
 * ============================================================================
 *
 * HashMap has two important concepts:
 *
 *      1. Initial Capacity
 *      2. Load Factor
 *
 * Initial Capacity:
 *
 *      Initial bucket-array capacity is normally 16 when using
 *      the default constructor.
 *
 * Load Factor:
 *
 *      Default load factor = 0.75
 *
 * It determines when resizing should occur.
 *
 * Formula:
 *
 *      Threshold = Capacity * Load Factor
 *
 * Example:
 *
 *      Capacity    = 16
 *      Load Factor = 0.75
 *
 *      Threshold = 16 * 0.75
 *                = 12
 *
 * When the number of entries exceeds the threshold,
 * HashMap resizes its table.
 *
 * Diagram:
 *
 *      Initial Capacity = 16
 *
 *      +--+--+--+--+--+--+--+--+
 *      |  |  |  |  |  |  |  |  |
 *      +--+--+--+--+--+--+--+--+
 *
 *      Threshold = 12
 *
 *      After resizing:
 *
 *      Capacity = 32
 *      Threshold = 24
 *
 * IMPORTANT:
 *
 *      HashMap does not necessarily allocate its internal array
 *      immediately when constructed.
 *
 *      The default HashMap initializes its table lazily when
 *      entries are first inserted.
 *
 *
 * ============================================================================
 * 14. WHY SHOULD WE OVERRIDE HASHCODE() AND EQUALS()?
 * ============================================================================
 *
 * Suppose we create our own Employee class.
 *
 * Two Employee objects may represent the same employee ID.
 *
 * Without overriding equals() and hashCode(), HashMap normally
 * treats separate object references as different keys.
 *
 * Example:
 *
 *      class Employee {
 *
 *          int id;
 *
 *          Employee(int id) {
 *              this.id = id;
 *          }
 *
 *          @Override
 *          public boolean equals(Object obj) {
 *
 *              if (this == obj) return true;
 *
 *              if (!(obj instanceof Employee)) return false;
 *
 *              Employee employee = (Employee) obj;
 *
 *              return this.id == employee.id;
 *          }
 *
 *          @Override
 *          public int hashCode() {
 *              return Integer.hashCode(id);
 *          }
 *      }
 *
 *      public static void main(String[] args) {
 *
 *          Map<Employee, String> employees = new HashMap<>();
 *
 *          Employee e1 = new Employee(101);
 *          Employee e2 = new Employee(101);
 *
 *          employees.put(e1, "Rahul");
 *          employees.put(e2, "Amit");
 *
 *          System.out.println(employees.size());
 *          System.out.println(employees.get(new Employee(101)));
 *
 *      }
 *
 * OUTPUT:
 *
 *      1
 *      Amit
 *
 * Explanation:
 *
 *      Both Employee objects have the same ID.
 *
 *      Their hashCode() values are equal.
 *
 *      Their equals() comparison returns true.
 *
 *      Therefore, the second put() replaces the first value.
 *
 * IMPORTANT BEST PRACTICE:
 *
 * Avoid changing fields used in hashCode() and equals() while
 * an object is being used as a HashMap key.
 *
 * Otherwise, the map may no longer locate the entry correctly.
 *
 *
 * ============================================================================
 * 15. LINKEDHASHMAP
 * ============================================================================
 *
 * LinkedHashMap extends HashMap.
 *
 * It maintains a doubly linked list of entries to preserve ordering.
 *
 * Example:
 *
 *      Map<Integer, String> map = new LinkedHashMap<>();
 *
 *      map.put(103, "Priya");
 *      map.put(101, "Rahul");
 *      map.put(102, "Amit");
 *
 *      System.out.println(map);
 *
 * OUTPUT:
 *
 *      {103=Priya, 101=Rahul, 102=Amit}
 *
 * Insertion order is preserved.
 *
 * Internal structure:
 *
 *      Hash Table + Doubly Linked List
 *
 *      Entry 1 <----> Entry 2 <----> Entry 3
 *
 * LinkedHashMap also supports access-order mode.
 *
 * Example:
 *
 *      Map<Integer, String> map =
 *          new LinkedHashMap<>(16, 0.75f, true);
 *
 * The third argument true enables access order.
 *
 * This is useful when implementing an LRU cache.
 *
 *
 * ============================================================================
 * 16. TREEMAP
 * ============================================================================
 *
 * TreeMap implements NavigableMap.
 *
 * It stores keys in sorted order.
 *
 * Internally it uses a Red-Black Tree.
 *
 * Example:
 *
 *      Map<Integer, String> map = new TreeMap<>();
 *
 *      map.put(103, "Priya");
 *      map.put(101, "Rahul");
 *      map.put(102, "Amit");
 *
 *      System.out.println(map);
 *
 * OUTPUT:
 *
 *      {101=Rahul, 102=Amit, 103=Priya}
 *
 * Diagram:
 *
 *                 102
 *                /   \
 *              101   103
 *
 * This is an illustrative balanced-tree structure.
 *
 * IMPORTANT:
 *
 *      HashMap      -> No guaranteed ordering.
 *      LinkedHashMap -> Insertion order by default.
 *      TreeMap      -> Sorted key order.
 *
 *
 * ============================================================================
 * 17. SORTING TREEMAP USING COMPARATOR
 * ============================================================================
 *
 * Example:
 *
 *      Map<Integer, String> map =
 *          new TreeMap<>(Comparator.reverseOrder());
 *
 *      map.put(101, "Rahul");
 *      map.put(102, "Amit");
 *      map.put(103, "Priya");
 *
 *      System.out.println(map);
 *
 * OUTPUT:
 *
 *      {103=Priya, 102=Amit, 101=Rahul}
 *
 * Comparable:
 *      Defines natural ordering inside the class.
 *
 * Comparator:
 *      Defines external/custom ordering.
 *
 *
 * ============================================================================
 * 18. HASHTABLE
 * ============================================================================
 *
 * Hashtable is a legacy Map implementation.
 *
 * Characteristics:
 *
 *      1. Synchronized methods.
 *      2. Thread-safe for individual operations.
 *      3. Does not allow null keys.
 *      4. Does not allow null values.
 *      5. Does not guarantee insertion order.
 *
 * Example:
 *
 *      Map<Integer, String> map = new Hashtable<>();
 *
 *      map.put(101, "Rahul");
 *      map.put(102, "Amit");
 *
 *      System.out.println(map);
 *
 * OUTPUT:
 *
 *      {102=Amit, 101=Rahul}
 *
 * Output order is illustrative and not guaranteed.
 *
 * Modern applications generally prefer ConcurrentHashMap
 * for concurrent access.
 *
 *
 * ============================================================================
 * 19. CONCURRENTHASHMAP
 * ============================================================================
 *
 * ConcurrentHashMap belongs to java.util.concurrent.
 *
 * It supports concurrent access by multiple threads.
 *
 * Example:
 *
 *      Map<Integer, String> map = new ConcurrentHashMap<>();
 *
 *      map.put(101, "Rahul");
 *      map.put(102, "Amit");
 *
 *      System.out.println(map.get(101));
 *
 * OUTPUT:
 *
 *      Rahul
 *
 * Characteristics:
 *
 *      1. Thread-safe.
 *      2. Does not allow null keys.
 *      3. Does not allow null values.
 *      4. Supports concurrent reads and updates.
 *      5. Iterators are weakly consistent.
 *
 * INTERNAL WORKING:
 *
 * Java 8+ ConcurrentHashMap uses techniques including:
 *
 *      - CAS (Compare-And-Swap)
 *      - synchronized blocks for certain bucket updates
 *      - volatile fields
 *      - Tree bins for heavily collided buckets
 *
 * It does not simply synchronize every operation on the
 * entire Map.
 *
 *
 * ============================================================================
 * 20. IMPORTANT MAP METHODS
 * ============================================================================
 *
 * put(key, value)
 *      Adds or updates an entry.
 *
 * get(key)
 *      Returns value associated with the key.
 *
 * remove(key)
 *      Removes an entry.
 *
 * containsKey(key)
 *      Checks whether key exists.
 *
 * containsValue(value)
 *      Checks whether value exists.
 *
 * size()
 *      Returns number of entries.
 *
 * isEmpty()
 *      Checks whether Map is empty.
 *
 * clear()
 *      Removes all entries.
 *
 * keySet()
 *      Returns a Set containing all keys.
 *
 * values()
 *      Returns a Collection containing all values.
 *
 * entrySet()
 *      Returns a Set containing all key-value entries.
 *
 *
 * ============================================================================
 * 21. DIFFERENT WAYS TO ITERATE OVER MAP
 * ============================================================================
 *
 * Example:
 *
 *      Map<Integer, String> employees = new HashMap<>();
 *
 *      employees.put(101, "Rahul");
 *      employees.put(102, "Amit");
 *      employees.put(103, "Priya");
 *
 *
 * METHOD 1: Using keySet()
 *
 *      for (Integer key : employees.keySet()) {
 *
 *          System.out.println(key + " : " + employees.get(key));
 *
 *      }
 *
 * OUTPUT:
 *
 *      101 : Rahul
 *      102 : Amit
 *      103 : Priya
 *
 * Order is illustrative for HashMap.
 *
 *
 * METHOD 2: Using entrySet()
 *
 *      for (Map.Entry<Integer, String> entry :
 *              employees.entrySet()) {
 *
 *          System.out.println(
 *              entry.getKey() + " : " + entry.getValue()
 *          );
 *
 *      }
 *
 * This is generally more efficient than looking up every value
 * separately using keySet() and get().
 *
 *
 * METHOD 3: Using forEach()
 *
 *      employees.forEach((key, value) -> {
 *
 *          System.out.println(key + " : " + value);
 *
 *      });
 *
 *
 * METHOD 4: Using Iterator
 *
 *      Iterator<Map.Entry<Integer, String>> iterator =
 *          employees.entrySet().iterator();
 *
 *      while (iterator.hasNext()) {
 *
 *          Map.Entry<Integer, String> entry = iterator.next();
 *
 *          System.out.println(
 *              entry.getKey() + " : " + entry.getValue()
 *          );
 *
 *      }
 *
 *
 * ============================================================================
 * 22. JAVA 8+ IMPORTANT MAP METHODS
 * ============================================================================
 *
 * putIfAbsent(key, value)
 *
 *      Adds the value only if the key is absent or mapped to null.
 *
 *      map.putIfAbsent(101, "Rahul");
 *
 * getOrDefault(key, defaultValue)
 *
 *      Returns the default value when the key is absent.
 *
 *      System.out.println(map.getOrDefault(999, "Not Found"));
 *
 * OUTPUT:
 *
 *      Not Found
 *
 * computeIfAbsent(key, function)
 *
 *      Computes a value when the key is absent or mapped to null.
 *
 *      map.computeIfAbsent(104, key -> "Employee " + key);
 *
 * computeIfPresent(key, function)
 *
 *      Computes a new value when key is present and mapped to
 *      a non-null value.
 *
 *      map.computeIfPresent(101,
 *          (key, value) -> value.toUpperCase());
 *
 * compute(key, function)
 *
 *      Computes a new value for the given key.
 *
 *      Returning null removes the mapping.
 *
 * merge(key, value, function)
 *
 *      Combines an existing value with a new value.
 *
 *      Very useful for frequency counting.
 *
 *      map.merge("Java", 1, Integer::sum);
 *
 * replace(key, value)
 *
 *      Replaces an existing value.
 *
 * replaceAll(function)
 *
 *      Replaces every value using the supplied function.
 *
 *      map.replaceAll((key, value) -> value.toUpperCase());
 *
 *
 * ============================================================================
 * 23. COUNT FREQUENCY USING HASHMAP
 * ============================================================================
 *
 * One of the most common coding interview examples.
 *
 *      String[] languages = {
 *          "Java", "Python", "Java", "Java", "Python", "C++"
 *      };
 *
 *      Map<String, Integer> frequency = new HashMap<>();
 *
 *      for (String language : languages) {
 *
 *          frequency.merge(language, 1, Integer::sum);
 *
 *      }
 *
 *      System.out.println(frequency);
 *
 * OUTPUT:
 *
 *      {Java=3, Python=2, C++=1}
 *
 * Note:
 * HashMap output ordering is not guaranteed.
 *
 * Without merge(), the same logic can be written as:
 *
 *      for (String language : languages) {
 *
 *          if (frequency.containsKey(language)) {
 *
 *              frequency.put(
 *                  language,
 *                  frequency.get(language) + 1
 *              );
 *
 *          } else {
 *
 *              frequency.put(language, 1);
 *
 *          }
 *
 *      }
 *
 *
 * ============================================================================
 * 24. NULL HANDLING IN DIFFERENT MAP IMPLEMENTATIONS
 * ============================================================================
 *
 *                       Null Key       Null Value
 *
 *      HashMap             Yes             Yes
 *      LinkedHashMap       Yes             Yes
 *      TreeMap             Usually No      Yes
 *      Hashtable           No              No
 *      ConcurrentHashMap   No              No
 *
 * Note:
 * TreeMap can support a null key only with a comparator that
 * explicitly supports null keys.
 *
 * A Map can contain a null value, so get(key) returning null
 * does not always mean the key is absent.
 *
 * Use containsKey() to distinguish these cases.
 *
 *
 * ============================================================================
 * 25. FAIL-FAST ITERATORS
 * ============================================================================
 *
 * HashMap iterators are generally fail-fast.
 *
 * If a Map is structurally modified during iteration outside
 * the iterator's own permitted removal mechanism, the iterator
 * may throw ConcurrentModificationException.
 *
 * Example:
 *
 *      Map<Integer, String> map = new HashMap<>();
 *
 *      map.put(101, "Rahul");
 *      map.put(102, "Amit");
 *
 *      for (Integer key : map.keySet()) {
 *
 *          map.put(103, "Priya");
 *
 *      }
 *
 * This can throw:
 *
 *      java.util.ConcurrentModificationException
 *
 * CORRECT WAY TO REMOVE DURING ITERATION:
 *
 *      Iterator<Integer> iterator = map.keySet().iterator();
 *
 *      while (iterator.hasNext()) {
 *
 *          Integer key = iterator.next();
 *
 *          if (key == 101) {
 *
 *              iterator.remove();
 *
 *          }
 *
 *      }
 *
 * Note:
 * Fail-fast behavior is best-effort, not a guaranteed mechanism
 * for thread synchronization or detecting every concurrent change.
 *
 *
 * ============================================================================
 * 26. TIME COMPLEXITY OF MAP IMPLEMENTATIONS
 * ============================================================================
 *
 * Operation         HashMap       TreeMap
 *
 * put()             O(1)*         O(log n)
 * get()             O(1)*         O(log n)
 * remove()          O(1)*         O(log n)
 * containsKey()     O(1)*         O(log n)
 *
 * * HashMap operations are O(1) on average under good hash
 *   distribution. Worst-case behavior can be O(log n) for
 *   tree bins in modern implementations, subject to the
 *   implementation's assumptions and details.
 *
 * LinkedHashMap:
 *
 *      get()    -> O(1) average
 *      put()    -> O(1) average
 *      remove() -> O(1) average
 *
 *
 * ============================================================================
 * 27. DIFFERENCE BETWEEN HASHMAP, LINKEDHASHMAP AND TREEMAP
 * ============================================================================
 *
 * Feature          HashMap       LinkedHashMap     TreeMap
 *
 * Ordering         No guarantee  Insertion order   Sorted keys
 * Internal DS      Hash table    Hash table +      Red-Black Tree
 *                               linked list
 * Null Key         One           One               Usually No
 * Null Values      Yes           Yes               Yes
 * Performance      O(1)*         O(1)*             O(log n)
 *
 *
 * ============================================================================
 * 28. MAP ENTRY INTERFACE
 * ============================================================================
 *
 * Map.Entry represents one key-value pair inside a Map.
 *
 * Example:
 *
 *      Map.Entry<Integer, String> entry;
 *
 * Important methods:
 *
 *      getKey()
 *      getValue()
 *      setValue()
 *
 * Example:
 *
 *      for (Map.Entry<Integer, String> entry :
 *              employees.entrySet()) {
 *
 *          System.out.println(entry.getKey());
 *          System.out.println(entry.getValue());
 *
 *      }
 *
 * Map.Entry is a nested interface inside Map.
 *
 *
 * ============================================================================
 * 29. IMMUTABLE MAP
 * ============================================================================
 *
 * Java 9 introduced convenient factory methods for creating
 * unmodifiable maps.
 *
 * Example:
 *
 *      Map<Integer, String> map = Map.of(
 *          101, "Rahul",
 *          102, "Amit"
 *      );
 *
 *      System.out.println(map);
 *
 * OUTPUT:
 *
 *      {101=Rahul, 102=Amit}
 *
 * Attempting to modify it:
 *
 *      map.put(103, "Priya");
 *
 * Throws:
 *
 *      UnsupportedOperationException
 *
 * IMPORTANT:
 *
 * Map.of() does not allow null keys or null values.
 *
 * It returns an unmodifiable Map, not necessarily a deeply
 * immutable object graph.
 *
 *
 * ============================================================================
 * 30. SYNCHRONIZED MAP
 * ============================================================================
 *
 * Collections.synchronizedMap() creates a synchronized Map wrapper.
 *
 * Example:
 *
 *      Map<Integer, String> map =
 *          Collections.synchronizedMap(new HashMap<>());
 *
 * Individual operations are synchronized through the wrapper.
 *
 * IMPORTANT:
 *
 * Iteration requires external synchronization:
 *
 *      synchronized (map) {
 *
 *          for (Map.Entry<Integer, String> entry :
 *                  map.entrySet()) {
 *
 *              System.out.println(entry);
 *
 *          }
 *
 *      }
 *
 *
 * ============================================================================
 * 31. WHICH MAP SHOULD WE USE?
 * ============================================================================
 *
 * Requirement                         Recommended Map
 *
 * General-purpose storage             HashMap
 * Preserve insertion order            LinkedHashMap
 * Maintain sorted keys                TreeMap
 * Concurrent access                   ConcurrentHashMap
 * Legacy synchronized Map             Hashtable (avoid in new code)
 * Unmodifiable fixed entries          Map.of()
 * LRU cache                           LinkedHashMap
 *
 *
 * ============================================================================
 * 32. INTERVIEW QUESTIONS
 * ============================================================================
 *
 * Q1. Is Map a part of Collection interface?
 *
 * Answer:
 * No. Map does not extend Collection, but it is part of
 * Java Collections Framework.
 *
 * Q2. Can HashMap contain duplicate keys?
 *
 * Answer:
 * No. A new value replaces the old value for an equal key.
 *
 * Q3. Can HashMap contain duplicate values?
 *
 * Answer:
 * Yes.
 *
 * Q4. Can HashMap contain null?
 *
 * Answer:
 * It supports one null key and multiple null values.
 *
 * Q5. What happens if we insert the same key twice?
 *
 * Answer:
 * The existing value is replaced.
 *
 * Q6. What is a hash collision?
 *
 * Answer:
 * When multiple keys map to the same bucket.
 *
 * Q7. How does HashMap handle collisions?
 *
 * Answer:
 * Through linked nodes and, under certain conditions,
 * Red-Black Tree bins.
 *
 * Q8. What is the default load factor?
 *
 * Answer:
 * 0.75.
 *
 * Q9. What is the default initial capacity?
 *
 * Answer:
 * 16, when the default table is first initialized.
 *
 * Q10. Why override hashCode() when overriding equals()?
 *
 * Answer:
 * To ensure logically equal objects have the same hash code
 * and can be located correctly in hash-based collections.
 *
 * Q11. Difference between HashMap and Hashtable?
 *
 * Answer:
 * HashMap is not synchronized and supports null keys/values.
 * Hashtable is synchronized and does not support null keys/values.
 *
 * Q12. Difference between HashMap and ConcurrentHashMap?
 *
 * Answer:
 * ConcurrentHashMap supports thread-safe concurrent operations
 * and does not allow null keys or values.
 *
 * Q13. Does HashMap maintain insertion order?
 *
 * Answer:
 * No.
 *
 * Q14. Which Map maintains sorted order?
 *
 * Answer:
 * TreeMap.
 *
 * Q15. Which Map is useful for implementing an LRU cache?
 *
 * Answer:
 * LinkedHashMap with access-order enabled.
 *
 *
 * ============================================================================
 * 33. FINAL SUMMARY
 * ============================================================================
 *
 * JAVA COLLECTIONS FRAMEWORK
 *
 *      Collection Hierarchy:
 *          List
 *          Set
 *          Queue
 *
 *      Map Hierarchy:
 *          HashMap
 *          LinkedHashMap
 *          TreeMap
 *          Hashtable
 *          ConcurrentHashMap
 *
 * REMEMBER:
 *
 *      Collection -> Individual elements.
 *
 *      Map        -> Key-value associations.
 *
 *      HashMap    -> Hash table.
 *
 *      LinkedHashMap -> Hash table + linked list.
 *
 *      TreeMap    -> Red-Black Tree.
 *
 *      ConcurrentHashMap -> Concurrent hash-based Map.
 *
 *      hashCode() -> Helps identify bucket.
 *
 *      equals()   -> Helps identify the correct key.
 *
 *      Collision  -> Different keys mapped to same bucket.
 *
 *      Load Factor -> Controls resizing threshold.
 *
 * ============================================================================
 *                         END OF MAP NOTES
 * ============================================================================
 */
public class MapsInJava {

    public static void main(String[] args) throws InterruptedException {
        hashMapExample();
        linkedHashMapExample();
        treeMapExample();
        hashtableExample();
        concurrentHashMapExample();
        immutableMapExample();
        synchronizedMapExample();
    }

    // ------------------------------------------------------------------------
    // 1. HASHMAP
    // ------------------------------------------------------------------------
    // PROBLEM: Store employee IDs with their names, and find the name of the
    //          employee whose ID is 102.
    static void hashMapExample() {
        Map<Integer, String> employees = new HashMap<>();
        employees.put(101, "Rahul");
        employees.put(102, "Amit");
        employees.put(103, "Priya");

        System.out.println("Employee 102: " + employees.get(102));
        System.out.println("Total employees: " + employees.size());

        // OUTPUT:
        // Employee 102: Amit
        // Total employees: 3

        // EXPLANATION:
        // 1. new HashMap<>() creates an empty map. Integer is the key type (ID)
        //    and String is the value type (name).
        // 2. put(102, "Amit") calculates the hash of key 102. The hash decides
        //    the bucket. With the default 16 buckets: (16 - 1) & 102 = 6, so the
        //    entry is stored in bucket 6.
        // 3. get(102) repeats the same calculation, goes directly to bucket 6,
        //    confirms the key and returns "Amit".
        // 4. size() returns 3 because three different keys were added.
        //
        // WHY HASHMAP?
        // We only need a fast search by ID, and order does not matter. HashMap
        // does not check every employee one by one, so get() is O(1) on average.
    }

    // ------------------------------------------------------------------------
    // 2. LINKEDHASHMAP
    // ------------------------------------------------------------------------
    // PROBLEM: Store the items of a shopping cart with their quantities, and
    //          print them in the same order in which they were added.
    static void linkedHashMapExample() {
        Map<String, Integer> cart = new LinkedHashMap<>();
        cart.put("Milk", 2);
        cart.put("Bread", 1);
        cart.put("Apple", 6);

        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            System.out.println(entry.getKey() + " x " + entry.getValue());
        }

        // OUTPUT:
        // Milk x 2
        // Bread x 1
        // Apple x 6

        // EXPLANATION:
        // 1. put() stores each item in a bucket, exactly like HashMap.
        // 2. LinkedHashMap also links every entry to the one before and after it:
        //    Milk <----> Bread <----> Apple
        // 3. entrySet() gives all key-value pairs. The for-each loop follows these
        //    links, starting from the first entry added, not the bucket order.
        // 4. getKey() returns the item name and getValue() returns its quantity.
        //
        // WHY LINKEDHASHMAP?
        // A cart should show items in the order the user added them. HashMap does
        // not guarantee any order, so the items could print in a different order.
    }

    // ------------------------------------------------------------------------
    // 3. TREEMAP
    // ------------------------------------------------------------------------
    // PROBLEM: Student roll numbers are entered in random order. Print the
    //          students sorted by roll number, and find the first student.
    static void treeMapExample() {
        TreeMap<Integer, String> students = new TreeMap<>();
        students.put(3, "Priya");
        students.put(1, "Rahul");
        students.put(2, "Amit");

        System.out.println(students);
        System.out.println("First student: " + students.firstEntry().getValue());

        // OUTPUT:
        // {1=Rahul, 2=Amit, 3=Priya}
        // First student: Rahul

        // EXPLANATION:
        // 1. Keys are added in the order 3, 1, 2.
        // 2. On every put(), TreeMap compares the new key with existing keys.
        //    Smaller keys go to the left and bigger keys go to the right.
        // 3. The tree balances itself, so after three inserts it looks like this:
        //           2
        //          / \
        //         1   3
        // 4. Printing visits left, middle, right, so the result is 1, 2, 3.
        // 5. firstEntry() returns the entry with the smallest key (1=Rahul), and
        //    getValue() takes only the name from it.
        //
        // WHY TREEMAP?
        // It keeps the keys sorted all the time, so no separate sorting is needed.
        // The variable type is TreeMap, not Map, because the Map interface does
        // not have the firstEntry() method.
    }

    // ------------------------------------------------------------------------
    // 4. HASHTABLE
    // ------------------------------------------------------------------------
    // PROBLEM: Store country codes, and show that Hashtable does not accept
    //          a null key.
    static void hashtableExample() {
        Map<String, String> countries = new Hashtable<>();
        countries.put("IN", "India");
        countries.put("JP", "Japan");

        System.out.println("IN = " + countries.get("IN"));

        try {
            countries.put(null, "Unknown");
        } catch (NullPointerException e) {
            System.out.println("Null key is not allowed");
        }

        // OUTPUT:
        // IN = India
        // Null key is not allowed

        // EXPLANATION:
        // 1. put() stores the two countries in buckets using the hash of the key.
        // 2. get("IN") finds the bucket of "IN" and returns "India".
        // 3. put(null, "Unknown") fails. Hashtable calls key.hashCode(), and
        //    calling a method on null throws NullPointerException.
        // 4. The catch block handles the exception, so the program prints the
        //    message and continues instead of stopping.
        //
        // WHY IS HASHTABLE DIFFERENT?
        // HashMap has special handling for a null key, but Hashtable does not.
        // Hashtable methods are also synchronized, so only one thread can use the
        // map at a time. This is safe but slow, so new code should normally use
        // HashMap or ConcurrentHashMap instead.
    }

    // ------------------------------------------------------------------------
    // 5. CONCURRENTHASHMAP
    // ------------------------------------------------------------------------
    // PROBLEM: Two threads count page visits at the same time, 1000 visits
    //          each. Make sure that no visit is lost.
    static void concurrentHashMapExample() throws InterruptedException {
        Map<String, Integer> visits = new ConcurrentHashMap<>();

        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                visits.merge("home", 1, Integer::sum); // atomic update
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        t1.join(); // wait for both threads to finish
        t2.join();

        System.out.println("Home page visits: " + visits.get("home"));

        // OUTPUT:
        // Home page visits: 2000

        // EXPLANATION:
        // 1. task is the work for one thread: add 1 to "home" 1000 times.
        // 2. merge("home", 1, Integer::sum) works like this:
        //    - If "home" is absent, store 1.
        //    - If "home" is present, store old value + 1.
        // 3. t1.start() and t2.start() run the same task in two threads together.
        // 4. join() makes the main thread wait until both threads finish. Without
        //    it, we could print the count before the work is complete.
        // 5. Final count = 1000 + 1000 = 2000.
        //
        // WHY CONCURRENTHASHMAP?
        // merge() is atomic here, which means read + add + write happens as one
        // step for that key. With a normal HashMap, both threads could read 5 and
        // both could write 6, so one visit would be lost.
    }

    // ------------------------------------------------------------------------
    // 6. IMMUTABLE MAP - Map.of() (Java 9+)
    // ------------------------------------------------------------------------
    // PROBLEM: Store fixed HTTP status codes that nobody should be able to
    //          change later.
    static void immutableMapExample() {
        Map<Integer, String> statusCodes = Map.of(
                200, "OK",
                404, "Not Found"
        );

        System.out.println("404 = " + statusCodes.get(404));

        try {
            statusCodes.put(500, "Server Error");
        } catch (UnsupportedOperationException e) {
            System.out.println("Map cannot be modified");
        }

        // OUTPUT:
        // 404 = Not Found
        // Map cannot be modified

        // EXPLANATION:
        // 1. Map.of(200, "OK", 404, "Not Found") creates the map and fills it in
        //    one step. Arguments are read in pairs: key, value, key, value.
        // 2. get(404) works normally because reading is allowed. It returns
        //    "Not Found".
        // 3. put(500, "Server Error") tries to add a new entry. The map returned
        //    by Map.of() does not support any change, so put() immediately throws
        //    UnsupportedOperationException. Nothing is added to the map.
        // 4. The catch block handles the exception and prints the message. Without
        //    try-catch, the program would stop at the put() line.
        // 5. After this, the map still has only two entries: 200 and 404.
        //
        // WHICH OPERATIONS ARE BLOCKED?
        // put(), remove(), clear(), replace() and all other changing methods. The
        // code compiles because put() exists in the Map interface. The error comes
        // only when the program runs.
        //
        // WHY USE AN IMMUTABLE MAP?
        // HTTP status codes are fixed. If the map cannot change, no other code can
        // modify it by mistake, and many threads can safely read it.
        //
        // REMEMBER:
        // - A null key or null value throws NullPointerException.
        // - A duplicate key throws IllegalArgumentException.
        // - The printing order of the entries is not guaranteed.
        // - Making the variable final is not the same thing. final only stops
        //   the variable from pointing to another map; it does not stop put().
    }

    // ------------------------------------------------------------------------
    // 7. SYNCHRONIZED MAP - Collections.synchronizedMap()
    // ------------------------------------------------------------------------
    // PROBLEM: Make a normal map of product stock thread-safe, and print all
    //          of its entries safely.
    static void synchronizedMapExample() {
        // LinkedHashMap is wrapped here so that the print order is fixed.
        Map<String, Integer> stock =
                Collections.synchronizedMap(new LinkedHashMap<>());
        stock.put("Pen", 50);
        stock.put("Book", 20);

        synchronized (stock) { // needed while iterating
            for (Map.Entry<String, Integer> entry : stock.entrySet()) {
                System.out.println(entry.getKey() + " = " + entry.getValue());
            }
        }

        // OUTPUT:
        // Pen = 50
        // Book = 20

        // EXPLANATION:
        // 1. new LinkedHashMap<>() is a normal map and is not thread-safe.
        // 2. Collections.synchronizedMap() puts a wrapper around it. Every call,
        //    such as put() or get(), first takes a lock and then calls the real map.
        // 3. So stock.put("Pen", 50) is safe: only one thread can be inside the map
        //    at a time.
        // 4. A loop is not one call. It makes many small calls, and another thread
        //    could change the map between them. synchronized (stock) holds the same
        //    lock for the full loop, so other threads must wait until it ends.
        //
        // WHY SYNCHRONIZEDMAP?
        // It makes an existing type of map thread-safe while keeping its features,
        // such as the insertion order here. If many threads use the map heavily,
        // ConcurrentHashMap is usually faster.
    }
}