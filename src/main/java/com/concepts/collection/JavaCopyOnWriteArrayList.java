package com.concepts.collection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/*
 * =====================================================================================
 *                              CopyOnWriteArrayList (COWAL)
 * =====================================================================================
 *
 * 1. WHAT IS IT?
 * --------------
 *  - A thread-safe version of ArrayList, in package java.util.concurrent (since Java 5).
 *  - Every operation that changes the list (add, set, remove...) makes a NEW COPY of the
 *    internal array, changes the copy, then makes the list point to the copy.
 *    Hence the name "Copy On Write".
 *  - Reads (get, iteration, contains...) take NO lock.
 *
 *
 * 2. PARENT HIERARCHY
 * -------------------
 *
 *          Iterable<E>                      (interface)
 *              |
 *          Collection<E>                    (interface)
 *              |
 *      SequencedCollection<E>               (interface, only from Java 21)
 *              |
 *            List<E>     RandomAccess     Cloneable     Serializable    (interfaces)
 *              |              |               |              |
 *              +--------------+-------+-------+--------------+
 *                                     |
 *                          CopyOnWriteArrayList<E>            (class)
 *
 *  public class CopyOnWriteArrayList<E>
 *          implements List<E>, RandomAccess, Cloneable, java.io.Serializable
 *
 *  - Its direct superclass is Object. Unlike ArrayList, it does NOT extend AbstractList.
 *  - RandomAccess : marker interface, get(index) is fast, O(1).
 *  - Cloneable    : clone() is supported (shallow copy).
 *  - Serializable : the list can be converted to a byte stream.
 *
 *
 * 3. HOW IT WORKS INTERNALLY
 * --------------------------
 *      final transient Object lock = new Object();      // used by writers only
 *      private transient volatile Object[] array;       // the actual data
 *
 *  Simplified add():
 *
 *      public boolean add(E e) {
 *          synchronized (lock) {                              // 1. one writer at a time
 *              Object[] es = getArray();                      // 2. current array
 *              int len = es.length;
 *              es = Arrays.copyOf(es, len + 1);               // 3. copy, one slot bigger
 *              es[len] = e;                                   // 4. change the copy
 *              setArray(es);                                  // 5. publish the copy
 *              return true;
 *          }
 *      }
 *
 *      Before add("C"):   array ---> [A, B]
 *      During add("C"):   array ---> [A, B]        readers still use this one
 *                                    [A, B, C]     writer prepares this one
 *      After  add("C"):   array ---> [A, B, C]     new readers see this one
 *
 *  - "volatile" makes the new array visible to all threads immediately.
 *  - Java 5 to 8 used a ReentrantLock; Java 9+ uses synchronized. Behaviour is the same.
 *  - There is no spare capacity: array length is always equal to size().
 *
 *
 * 4. KEY PROPERTIES
 * -----------------
 *  - Keeps insertion order, allows duplicates, allows null.
 *  - Iterators are SNAPSHOT iterators: they see the list as it was when the iterator was
 *    created. They never throw ConcurrentModificationException (often called "fail-safe").
 *  - Iterators are read-only: iterator.remove()/set()/add() throw
 *    UnsupportedOperationException.
 *
 *
 * 5. TIME COMPLEXITY
 * ------------------
 *      get(i), size(), isEmpty()             O(1)   no lock
 *      contains, indexOf, iteration          O(n)   no lock
 *      add, set, remove, addIfAbsent         O(n)   lock + array copy
 *      n calls of add() in a loop            O(n^2) prefer addAll() or the constructor
 *
 *
 * 6. WHEN TO USE IT
 * -----------------
 *  USE when reads are far more frequent than writes and the list is small:
 *      - Event listeners / observers (listeners rarely change, events fire often)
 *      - Configuration or feature-flag lists, whitelists / blacklists
 *      - Routing tables or a list of active servers
 *
 *  AVOID when:
 *      - Writes are frequent, or the list is very large (each write copies everything)
 *      - A running iteration must see the latest changes (it sees an old snapshot)
 *
 *
 * 7. COMPARISON
 * -------------
 *  Feature                | ArrayList   | Collections.synchronizedList | CopyOnWriteArrayList
 *  -----------------------|-------------|------------------------------|---------------------
 *  Thread-safe            | No          | Yes                          | Yes
 *  Lock on read           | No          | Yes                          | No
 *  Lock on write          | No          | Yes                          | Yes, plus array copy
 *  Modify while iterating | CME         | CME                          | Allowed
 *  Lock during iteration  | -           | Caller must synchronize      | Not needed
 *  iterator.remove()      | Supported   | Supported                    | Not supported
 *  Best for               | One thread  | Balanced / write-heavy       | Read-heavy
 *
 *  (CME = ConcurrentModificationException)
 * =====================================================================================
 */
public class JavaCopyOnWriteArrayList {

    public static void main(String[] args) throws InterruptedException {
        // Basic Example of CopyOnWriteArrayList
        /*
        List<String> shoppingCart = new ArrayList<>();
        shoppingCart.add("Eggs");
        shoppingCart.add("Bread");
        shoppingCart.add("Butter");
        shoppingCart.add("Jam");
        for(String item : shoppingCart){
            System.out.println(item);
            if(item.equals("Eggs")){
                shoppingCart.add("Milk");
                System.out.println("Added Milk while reading the ArrayList");
            }
        }
        System.out.println("Updated Shopping List "+ shoppingCart);
        // Output: This will throw exception because we are adding data in the ArrayList while reading the original arrayList.
        // Hence Java compiler throws exception as "Concurrent Modification Exception" because it is not expected to modify existing arrayList while reading or iterating it.
        // To avoid this issue we use CopyOnWriteArrayList when we have to perform two operations simultaneously o ArrayList like reading and writing at the same time.
        */
        List<String> shoppingCart = new CopyOnWriteArrayList<>(); // Here arrayList reading happens on a Snapshot of original list while writing occurs on copy
        shoppingCart.add("Eggs");
        shoppingCart.add("Bread");
        shoppingCart.add("Butter");
        shoppingCart.add("Jam");
        System.out.println("Original Shopping List "+shoppingCart);
        for(String item : shoppingCart){
            System.out.println(item);
            if(item.equals("Eggs")){
                shoppingCart.add("Milk");
                System.out.println("Added Milk while reading the ArrayList");
            }
        }
        System.out.println("Updated Shopping List "+ shoppingCart);
        /*
            Output:
                Original Shopping List [Eggs, Bread, Butter, Jam]
                Eggs
                Added Milk while reading the ArrayList
                Bread
                Butter
                Jam
                Updated Shopping List [Eggs, Bread, Butter, Jam, Milk]
        */
        /*
        List<String> sharedList = new ArrayList<>();
        sharedList.add("Item1");
        sharedList.add("Item2");
        sharedList.add("Item3");
        // Reader Thread
        Thread readerThread = new Thread(
                () -> {
                    try{
                        while (true){
                            for (String item : sharedList){
                                System.out.println("Reading Item : "+ item);
                                Thread.sleep(100);// small delay to simulate work
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Exception in reader thread : "+ e);
                    }
                }
        );
        // Writer Thread
        Thread writerThread = new Thread(
                () -> {
                    try{
                        Thread.sleep(500); // delay to allow reading to start first
                        sharedList.add("Item4");
                        System.out.println("Added Item4 to the list");
                        Thread.sleep(500);
                        sharedList.remove("Item1");
                        System.out.println("Removed Item1 from the list");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
        );
        // Output: This will throw exception because writer thread tried to modify the list while reader thread is iterating over it
        */
        List<String> sharedList = new CopyOnWriteArrayList<>();
        sharedList.add("Item1");
        sharedList.add("Item2");
        sharedList.add("Item3");
        // Reader Thread
        Thread readerThread = new Thread(
                () -> {
                    try{
                        for (int i = 1; i <= 5; i++){
                            for (String item : sharedList){
                                System.out.println("Reading Item : "+ item);
                                Thread.sleep(100);// small delay to simulate work
                            }
                        }
                    } catch (Exception e) {
                        System.out.println("Exception in reader thread : "+ e);
                    }
                }
        );
        // Writer Thread
        Thread writerThread = new Thread(
                () -> {
                    try{
                        Thread.sleep(500); // delay to allow reading to start first
                        sharedList.add("Item4");
                        System.out.println("Added Item4 to the list");
                        Thread.sleep(500);
                        sharedList.remove("Item1");
                        System.out.println("Removed Item1 from the list");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
        );
        readerThread.start();
        writerThread.start();
        readerThread.join();
        writerThread.join();
        /*
        Output:
            Reading Item : Item1
            Reading Item : Item2
            Reading Item : Item3
            Reading Item : Item1
            Reading Item : Item2
            Added Item4 to the list
            Reading Item : Item3
            Reading Item : Item1
            Reading Item : Item2
            Reading Item : Item3
            Reading Item : Item4
            Removed Item1 from the list
            Reading Item : Item2
            Reading Item : Item3
            Reading Item : Item4
            Reading Item : Item2
            Reading Item : Item3
            Reading Item : Item4
        */
        System.out.println("********************************************************************************");
        constructors();
        addMethods();
        absentMethods();
        readAndSearchMethods();
        updateMethods();
        removeMethods();
        iterationMethods();
        subListMethod();
        conversionMethods();
        objectMethods();
        arrayListVsCopyOnWrite();
        multiThreading();
        listenerUseCase();
    }

    // ---------------------------------------------------------------------------------
    // 1. CONSTRUCTORS
    // ---------------------------------------------------------------------------------
    private static void constructors() {
        title("1. Constructors");

        // CopyOnWriteArrayList() : empty list. There is no initial-capacity constructor.
        CopyOnWriteArrayList<String> empty = new CopyOnWriteArrayList<>();
        System.out.println(empty);                              // Output : []

        // CopyOnWriteArrayList(Collection c) : copies the elements of another collection
        CopyOnWriteArrayList<String> fromList =
                new CopyOnWriteArrayList<>(Arrays.asList("A", "B"));
        System.out.println(fromList);                           // Output : [A, B]

        // CopyOnWriteArrayList(E[] array) : copies the elements of an array
        String[] array = {"X", "Y"};
        CopyOnWriteArrayList<String> fromArray = new CopyOnWriteArrayList<>(array);
        array[0] = "changed";                                   // does not affect the list
        System.out.println(fromArray);                          // Output : [X, Y]
    }

    // ---------------------------------------------------------------------------------
    // 2. ADDING ELEMENTS (each call copies the array once)
    // ---------------------------------------------------------------------------------
    private static void addMethods() {
        title("2. add, addAll");
        CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>();

        // boolean add(E e) : adds at the end, always returns true
        System.out.println(list.add("Java"));                   // Output : true
        list.add("Java");                                       // duplicates are allowed
        list.add(null);                                         // null is allowed
        System.out.println(list);                               // Output : [Java, Java, null]

        // void add(int index, E e) : inserts at index, shifts the rest to the right
        list.add(1, "Python");
        System.out.println(list);                               // Output : [Java, Python, Java, null]

        // boolean addAll(Collection c) : adds all at the end with only ONE array copy,
        // so it is much better than calling add() in a loop
        list.addAll(Arrays.asList("Go", "C"));
        System.out.println(list);                               // Output : [Java, Python, Java, null, Go, C]

        // boolean addAll(int index, Collection c) : inserts all from the given index
        list.addAll(0, Arrays.asList("R", "SQL"));
        System.out.println(list);                               // Output : [R, SQL, Java, Python, Java, null, Go, C]
    }

    // ---------------------------------------------------------------------------------
    // 3. METHODS THAT EXIST ONLY IN CopyOnWriteArrayList (not in List or ArrayList)
    //    Declare the variable as CopyOnWriteArrayList, not List, to call them.
    // ---------------------------------------------------------------------------------
    private static void absentMethods() {
        title("3. addIfAbsent, addAllAbsent");
        CopyOnWriteArrayList<String> list =
                new CopyOnWriteArrayList<>(Arrays.asList("A", "B"));

        // boolean addIfAbsent(E e) : adds only if not already present.
        // It is ATOMIC. Writing "if (!list.contains(x)) list.add(x);" is not safe, because
        // another thread can add x between the two calls.
        System.out.println(list.addIfAbsent("A"));              // Output : false
        System.out.println(list.addIfAbsent("C"));              // Output : true

        // int addAllAbsent(Collection c) : adds the missing ones, returns how many were added
        System.out.println(list.addAllAbsent(Arrays.asList("A", "D", "E", "D")));   // Output : 2
        System.out.println(list);                               // Output : [A, B, C, D, E]
    }

    // ---------------------------------------------------------------------------------
    // 4. READING AND SEARCHING (no lock, no copy)
    // ---------------------------------------------------------------------------------
    private static void readAndSearchMethods() {
        title("4. get, size, isEmpty, contains, containsAll, indexOf, lastIndexOf");
        CopyOnWriteArrayList<String> list =
                new CopyOnWriteArrayList<>(Arrays.asList("A", "B", "C", "B"));

        // E get(int index) : element at the index
        System.out.println(list.get(2));                        // Output : C

        // int size() and boolean isEmpty()
        System.out.println(list.size());                        // Output : 4
        System.out.println(list.isEmpty());                     // Output : false

        // boolean contains(Object o) : compares using equals()
        System.out.println(list.contains("B"));                 // Output : true

        // boolean containsAll(Collection c) : true only if every element is present
        System.out.println(list.containsAll(Arrays.asList("A", "Z")));   // Output : false

        // int indexOf(Object o) / lastIndexOf(Object o) : first / last position, or -1
        System.out.println(list.indexOf("B"));                  // Output : 1
        System.out.println(list.lastIndexOf("B"));              // Output : 3
        System.out.println(list.indexOf("Z"));                  // Output : -1

        // int indexOf(E e, int from) : searches forward from the given index.
        // int lastIndexOf(E e, int from) : searches backward from the given index.
        // These two overloads are also specific to CopyOnWriteArrayList.
        System.out.println(list.indexOf("B", 2));               // Output : 3
        System.out.println(list.lastIndexOf("B", 2));           // Output : 1

        // An invalid index throws an exception, same as ArrayList
        try {
            list.get(10);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Invalid index");                // Output : Invalid index
        }
    }

    // ---------------------------------------------------------------------------------
    // 5. UPDATING ELEMENTS
    // ---------------------------------------------------------------------------------
    private static void updateMethods() {
        title("5. set, replaceAll, sort");
        CopyOnWriteArrayList<Integer> list =
                new CopyOnWriteArrayList<>(Arrays.asList(30, 10, 20));

        // E set(int index, E e) : replaces the element, returns the OLD value.
        // Even replacing a single element copies the whole array.
        System.out.println(list.set(0, 50));                    // Output : 30
        System.out.println(list);                               // Output : [50, 10, 20]

        // void replaceAll(UnaryOperator op) : applies the function to every element
        list.replaceAll(n -> n * 2);
        System.out.println(list);                               // Output : [100, 20, 40]

        // void sort(Comparator c) : null means natural order
        list.sort(null);
        System.out.println(list);                               // Output : [20, 40, 100]
        list.sort(Comparator.reverseOrder());
        System.out.println(list);                               // Output : [100, 40, 20]
    }

    // ---------------------------------------------------------------------------------
    // 6. REMOVING ELEMENTS
    // ---------------------------------------------------------------------------------
    private static void removeMethods() {
        title("6. remove, removeAll, retainAll, removeIf, clear");
        CopyOnWriteArrayList<Integer> list =
                new CopyOnWriteArrayList<>(Arrays.asList(10, 20, 30, 40, 50, 60, 70));

        // E remove(int index) : removes by position, returns the removed element
        System.out.println(list.remove(0));                     // Output : 10

        // boolean remove(Object o) : removes the first match, returns true if found.
        // For an Integer list use Integer.valueOf(), otherwise 20 is treated as an index.
        System.out.println(list.remove(Integer.valueOf(20)));   // Output : true
        System.out.println(list);                               // Output : [30, 40, 50, 60, 70]

        // boolean removeAll(Collection c) : removes everything that is in c
        list.removeAll(Arrays.asList(30, 99));
        System.out.println(list);                               // Output : [40, 50, 60, 70]

        // boolean retainAll(Collection c) : keeps only what is in c
        list.retainAll(Arrays.asList(40, 50, 60));
        System.out.println(list);                               // Output : [40, 50, 60]

        // boolean removeIf(Predicate p) : removes elements matching the condition
        list.removeIf(n -> n > 50);
        System.out.println(list);                               // Output : [40, 50]

        // void clear() : removes everything
        list.clear();
        System.out.println(list);                               // Output : []
    }

    // ---------------------------------------------------------------------------------
    // 7. ITERATING (all of these work on a snapshot)
    // ---------------------------------------------------------------------------------
    private static void iterationMethods() {
        title("7. iterator, listIterator, forEach, stream, spliterator");
        CopyOnWriteArrayList<String> list =
                new CopyOnWriteArrayList<>(Arrays.asList("A", "B", "C"));

        // Iterator iterator() : the snapshot is taken here, so "D" is not seen by it
        Iterator<String> iterator = list.iterator();
        list.add("D");
        while (iterator.hasNext()) {
            System.out.print(iterator.next() + " ");            // Output : A B C
        }
        System.out.println();
        System.out.println(list);                               // Output : [A, B, C, D]

        // iterator.remove() is not supported, because a snapshot must never change.
        // Use list.remove() or list.removeIf() instead.
        Iterator<String> second = list.iterator();
        second.next();
        try {
            second.remove();
        } catch (UnsupportedOperationException e) {
            System.out.println("iterator.remove() not supported");   // Output : iterator.remove() not supported
        }

        // ListIterator listIterator() / listIterator(int index) : moves in both directions.
        // Its remove(), set() and add() are not supported either.
        ListIterator<String> backward = list.listIterator(list.size());
        while (backward.hasPrevious()) {
            System.out.print(backward.previous() + " ");        // Output : D C B A
        }
        System.out.println();

        // void forEach(Consumer c)
        list.forEach(s -> System.out.print(s.toLowerCase() + " "));   // Output : a b c d
        System.out.println();

        // Stream stream() : inherited from Collection (parallelStream() also exists)
        System.out.println(list.stream()
                .filter(s -> !s.equals("B"))
                .collect(Collectors.toList()));                 // Output : [A, C, D]

        // Spliterator spliterator() : used internally by streams. It is IMMUTABLE here
        // because it also works on a snapshot.
        System.out.println(list.spliterator()
                .hasCharacteristics(Spliterator.IMMUTABLE));    // Output : true
    }

    // ---------------------------------------------------------------------------------
    // 8. SUBLIST
    // ---------------------------------------------------------------------------------
    private static void subListMethod() {
        title("8. subList");
        CopyOnWriteArrayList<Integer> list =
                new CopyOnWriteArrayList<>(Arrays.asList(1, 2, 3, 4, 5));

        // List subList(int from, int to) : a VIEW, "from" is included, "to" is excluded
        List<Integer> view = list.subList(1, 4);
        System.out.println(view);                               // Output : [2, 3, 4]

        // Changing the view also changes the original list
        view.set(0, 200);
        System.out.println(list);                               // Output : [1, 200, 3, 4, 5]

        // Careful: if the original list is changed directly, the old view becomes invalid.
        // This is the one place where CopyOnWriteArrayList can give a CME.
        list.add(6);
        try {
            view.get(0);
        } catch (ConcurrentModificationException e) {
            System.out.println("Old subList is invalid");       // Output : Old subList is invalid
        }
    }

    // ---------------------------------------------------------------------------------
    // 9. CONVERTING TO AN ARRAY
    // ---------------------------------------------------------------------------------
    private static void conversionMethods() {
        title("9. toArray");
        CopyOnWriteArrayList<String> list =
                new CopyOnWriteArrayList<>(Arrays.asList("A", "B"));

        // Object[] toArray() : returns a new array, safe to modify
        Object[] objects = list.toArray();
        objects[0] = "changed";
        System.out.println(Arrays.toString(objects));           // Output : [changed, B]
        System.out.println(list);                               // Output : [A, B]

        // T[] toArray(T[] a) : returns an array of the given type
        String[] strings = list.toArray(new String[0]);
        System.out.println(strings.length);                     // Output : 2
    }

    // ---------------------------------------------------------------------------------
    // 10. clone, equals, hashCode, toString
    // ---------------------------------------------------------------------------------
    private static void objectMethods() {
        title("10. clone, equals, hashCode, toString");
        CopyOnWriteArrayList<String> list =
                new CopyOnWriteArrayList<>(Arrays.asList("A", "B"));

        // Object clone() : SHALLOW copy. The list is new, the elements are shared.
        @SuppressWarnings("unchecked")
        CopyOnWriteArrayList<String> copy = (CopyOnWriteArrayList<String>) list.clone();
        copy.add("C");
        System.out.println(list + " " + copy);                  // Output : [A, B] [A, B, C]

        // boolean equals(Object o) : true for any List with equal elements in equal order
        List<String> arrayList = new ArrayList<>(Arrays.asList("A", "B"));
        System.out.println(list.equals(arrayList));             // Output : true

        // int hashCode() : equal lists have equal hash codes
        System.out.println(list.hashCode() == arrayList.hashCode());   // Output : true

        // String toString()
        System.out.println(list.toString());                    // Output : [A, B]
    }

    /*
     * ---------------------------------------------------------------------------------
     * 11. EXTRA METHODS FROM JAVA 21 (SequencedCollection)
     *     Kept in a comment so this file also compiles on Java 8+.
     *     On Java 21+, paste these lines in a method to try them.
     * ---------------------------------------------------------------------------------
     *  CopyOnWriteArrayList<String> list = new CopyOnWriteArrayList<>(List.of("B", "C"));
     *  list.addFirst("A");
     *  list.addLast("D");
     *  System.out.println(list);                  // Output : [A, B, C, D]
     *  System.out.println(list.getFirst());       // Output : A
     *  System.out.println(list.getLast());        // Output : D
     *  // reversed() returns a view, not a copy
     *  System.out.println(list.reversed());       // Output : [D, C, B, A]
     *  System.out.println(list.removeFirst());    // Output : A
     *  System.out.println(list.removeLast());     // Output : D
     *  System.out.println(list);                  // Output : [B, C]
     *
     *  getFirst, getLast, removeFirst and removeLast throw NoSuchElementException
     *  when the list is empty.
     */

    // ---------------------------------------------------------------------------------
    // 12. WHY IT EXISTS: modifying a list while iterating over it
    // ---------------------------------------------------------------------------------
    private static void arrayListVsCopyOnWrite() {
        title("12. ArrayList vs CopyOnWriteArrayList");

        // ArrayList is fail-fast: it detects the change and throws an exception
        List<String> arrayList = new ArrayList<>(Arrays.asList("A", "B", "C"));
        try {
            for (String s : arrayList) {
                if (s.equals("A")) {
                    arrayList.remove(s);
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("ArrayList: ConcurrentModificationException");
            // Output : ArrayList: ConcurrentModificationException
        }

        // CopyOnWriteArrayList: the loop runs on the old array, remove() makes a new one
        List<String> cowList = new CopyOnWriteArrayList<>(Arrays.asList("A", "B", "C"));
        for (String s : cowList) {
            if (s.equals("A")) {
                cowList.remove(s);
            }
            System.out.print(s + " ");                          // Output : A B C
        }
        System.out.println();
        System.out.println(cowList);                            // Output : [B, C]
    }

    // ---------------------------------------------------------------------------------
    // 13. THREAD SAFETY: two threads writing at the same time
    // ---------------------------------------------------------------------------------
    private static void multiThreading() throws InterruptedException {
        title("13. Multi-threading");
        List<Integer> list = new CopyOnWriteArrayList<>();

        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                list.add(i);
            }
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        t1.join();                                              // wait for both to finish
        t2.join();

        // Always 2000. With a plain ArrayList some elements could be lost, or an
        // ArrayIndexOutOfBoundsException could occur.
        // (add() in a loop is used only to show safety; it is slow because of the copies.)
        System.out.println(list.size());                        // Output : 2000

        // Note: single calls are atomic, but a combination of calls is not. For example,
        // "if (!list.isEmpty()) list.get(0);" can still fail if another thread clears the
        // list in between.
    }

    // ---------------------------------------------------------------------------------
    // 14. REAL USE CASE: event listeners
    //     Events fire often (reads), listeners are added/removed rarely (writes).
    // ---------------------------------------------------------------------------------
    interface OrderListener {
        void onOrder(String orderId);
    }

    static class OrderService {
        private final CopyOnWriteArrayList<OrderListener> listeners = new CopyOnWriteArrayList<>();

        void register(OrderListener listener) {
            listeners.addIfAbsent(listener);                    // no duplicate registration
        }

        void unregister(OrderListener listener) {
            listeners.remove(listener);
        }

        void placeOrder(String orderId) {
            for (OrderListener listener : listeners) {          // no lock needed
                listener.onOrder(orderId);
            }
        }
    }

    private static void listenerUseCase() {
        title("14. Use case: event listeners");
        OrderService service = new OrderService();

        service.register(id -> System.out.println("Email sent for " + id));

        // This listener removes itself while the listeners are being iterated.
        // With ArrayList this pattern is unsafe; here it works.
        service.register(new OrderListener() {
            @Override
            public void onOrder(String id) {
                System.out.println("First-order coupon for " + id);
                service.unregister(this);
            }
        });

        service.placeOrder("ORD-1");
        // Output : Email sent for ORD-1
        // Output : First-order coupon for ORD-1

        service.placeOrder("ORD-2");
        // Output : Email sent for ORD-2
    }

    private static void title(String text) {
        System.out.println("\n===== " + text + " =====");
    }
}

/*
 * =====================================================================================
 * QUICK INTERVIEW RECAP
 * =====================================================================================
 *  Q. Why is it thread-safe?
 *  A. Writers take a lock and change a copy; readers use an array that never changes.
 *
 *  Q. Why does its iterator not throw ConcurrentModificationException?
 *  A. It iterates over a snapshot array that no one modifies.
 *
 *  Q. What is the main drawback?
 *  A. Each write copies the whole array (time + memory), and iterators can see old data.
 *
 *  Q. Is there a Set version?
 *  A. Yes, CopyOnWriteArraySet. It uses a CopyOnWriteArrayList internally and calls
 *     addIfAbsent(). There is no CopyOnWriteMap in the JDK; use ConcurrentHashMap.
 * =====================================================================================
 */