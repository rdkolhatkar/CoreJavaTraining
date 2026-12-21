package com.concepts.collection;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.Vector;
import java.util.stream.Collectors;

public class JavaVectorMethods {
/*
    Methods of Vector (each one has an example below)
    1) Adding            : add(e), add(index, e), addElement(e), insertElementAt(e, index), addAll(c), addAll(index, c)
    2) Accessing         : get(index), elementAt(index), firstElement(), lastElement()
    3) Updating          : set(index, e), setElementAt(e, index), replaceAll(operator)
    4) Removing          : remove(index), remove(object), removeElement(object), removeElementAt(index), removeAll(c),
                           retainAll(c), removeIf(predicate), removeAllElements(), clear()
    5) Searching         : contains(o), containsAll(c), indexOf(o), indexOf(o, index), lastIndexOf(o), lastIndexOf(o, index)
    6) Size and capacity : size(), isEmpty(), capacity(), ensureCapacity(min), trimToSize(), setSize(newSize)
    7) Iterating         : for-each loop, forEach(action), iterator(), listIterator(), listIterator(index), elements(),
                           spliterator(), stream(), parallelStream()
    8) Copy / conversion : toArray(), toArray(T[]), copyInto(array), subList(from, to), clone(), toString()
    9) Sort and compare  : sort(comparator), equals(o), hashCode()
   10) Java 21+          : addFirst(e), addLast(e), getFirst(), getLast(), removeFirst(), removeLast(), reversed()

    Legacy methods (JDK 1.0) and their List equivalents
        addElement(e)             ->  add(e)
        insertElementAt(e, index) ->  add(index, e)      (argument order is reversed)
        elementAt(index)          ->  get(index)
        setElementAt(e, index)    ->  set(index, e)      (argument order is reversed)
        removeElement(o)          ->  remove(o)
        removeElementAt(index)    ->  remove(index)
        removeAllElements()       ->  clear()
        elements()                ->  iterator()
        copyInto(array)           ->  toArray(array)
*/
public static void main(String[] args) {
    addingMethods();
    accessingMethods();
    updatingMethods();
    removingMethods();
    searchingMethods();
    sizeAndCapacityMethods();
    iteratingMethods();
    conversionMethods();
    sortAndCompareMethods();
    java21Methods();
}

// 1) ADDING ELEMENTS
private static void addingMethods() {
    System.out.println("--- Adding ---");
    Vector<String> v = new Vector<>();

    // boolean add(E e): appends the element at the end. Always returns true for a vector
    System.out.println(v.add("A")); // Output: true
    v.add("C");
    System.out.println(v); // Output: [A, C]

    // void add(int index, E element): inserts at the index and shifts the later elements to the right
    v.add(1, "B");
    System.out.println(v); // Output: [A, B, C] -> C moved from index 1 to index 2

    // void addElement(E obj): legacy version of add(e). Same work, but returns nothing
    v.addElement("D");
    System.out.println(v); // Output: [A, B, C, D]

    // void insertElementAt(E obj, int index): legacy version of add(index, e). Here element comes first and index second
    v.insertElementAt("Z", 0);
    System.out.println(v); // Output: [Z, A, B, C, D]

    // boolean addAll(Collection c): appends all elements of the collection. Returns true if the vector changed
    System.out.println(v.addAll(Arrays.asList("E", "F"))); // Output: true
    System.out.println(v); // Output: [Z, A, B, C, D, E, F]

    // boolean addAll(int index, Collection c): inserts all elements of the collection starting from the index
    v.addAll(1, Arrays.asList("X", "Y"));
    System.out.println(v); // Output: [Z, X, Y, A, B, C, D, E, F]

    // Vector allows duplicates and null values
    Vector<String> v2 = new Vector<>(Arrays.asList("A", "A", null));
    System.out.println(v2); // Output: [A, A, null]
}

// 2) ACCESSING ELEMENTS
private static void accessingMethods() {
    System.out.println("--- Accessing ---");
    Vector<String> v = new Vector<>(Arrays.asList("A", "B", "C"));

    // E get(int index): returns the element at the index in O(1) time
    System.out.println(v.get(1)); // Output: B

    // E elementAt(int index): legacy version of get(index)
    System.out.println(v.elementAt(2)); // Output: C

    // E firstElement(): returns the element at index 0. Throws NoSuchElementException if the vector is empty
    System.out.println(v.firstElement()); // Output: A

    // E lastElement(): returns the element at index size() - 1. Throws NoSuchElementException if the vector is empty
    System.out.println(v.lastElement()); // Output: C

    // An invalid index throws ArrayIndexOutOfBoundsException (ArrayList throws IndexOutOfBoundsException)
    try {
        v.get(10);
    } catch (ArrayIndexOutOfBoundsException e) {
        System.out.println("Invalid index"); // Output: Invalid index -> Valid indexes are 0 to 2
    }
}

// 3) UPDATING ELEMENTS
private static void updatingMethods() {
    System.out.println("--- Updating ---");
    Vector<Integer> v = new Vector<>(Arrays.asList(10, 20, 30));

    // E set(int index, E element): replaces the element at the index and returns the OLD element
    System.out.println(v.set(1, 25)); // Output: 20 -> Old value is returned
    System.out.println(v); // Output: [10, 25, 30]

    // void setElementAt(E obj, int index): legacy version of set. Argument order is reversed and it returns nothing
    v.setElementAt(35, 2);
    System.out.println(v); // Output: [10, 25, 35]

    // void replaceAll(UnaryOperator op): applies the operation on every element and stores the result (Java 8+)
    v.replaceAll(n -> n * 2);
    System.out.println(v); // Output: [20, 50, 70]
}

// 4) REMOVING ELEMENTS
private static void removingMethods() {
    System.out.println("--- Removing ---");
    Vector<Integer> v = new Vector<>(Arrays.asList(10, 20, 30, 40, 50, 20, 60, 70, 80));

    // E remove(int index): removes the element at the index, shifts later elements left and returns the removed element
    System.out.println(v.remove(0)); // Output: 10
    System.out.println(v); // Output: [20, 30, 40, 50, 20, 60, 70, 80]

    // boolean remove(Object o): removes only the FIRST occurrence. Returns false if the element is not present
    // For a Vector<Integer>, remove(20) means index 20, so use Integer.valueOf(20) to remove the value 20
    System.out.println(v.remove(Integer.valueOf(20))); // Output: true
    System.out.println(v); // Output: [30, 40, 50, 20, 60, 70, 80] -> Second 20 is still present

    // boolean removeElement(Object obj): legacy version of remove(Object). Here 20 is treated as a value, not an index
    System.out.println(v.removeElement(20)); // Output: true
    System.out.println(v.removeElement(999)); // Output: false -> 999 is not present
    System.out.println(v); // Output: [30, 40, 50, 60, 70, 80]

    // void removeElementAt(int index): legacy version of remove(index), but does not return the removed element
    v.removeElementAt(0);
    System.out.println(v); // Output: [40, 50, 60, 70, 80]

    // boolean removeAll(Collection c): removes every element which is present in the given collection
    System.out.println(v.removeAll(Arrays.asList(40, 50, 100))); // Output: true -> 100 is not present, so it is ignored
    System.out.println(v); // Output: [60, 70, 80]

    // boolean retainAll(Collection c): opposite of removeAll, keeps ONLY the elements present in the given collection
    System.out.println(v.retainAll(Arrays.asList(70, 80, 90))); // Output: true -> true because 60 was removed
    System.out.println(v); // Output: [70, 80]

    // boolean removeIf(Predicate filter): removes every element which matches the condition (Java 8+)
    System.out.println(v.removeIf(n -> n > 75)); // Output: true
    System.out.println(v); // Output: [70]

    // void removeAllElements(): legacy version of clear(). Size becomes 0, but capacity does not change
    v.removeAllElements();
    System.out.println(v); // Output: []

    // void clear(): removes all the elements
    v.add(1);
    v.clear();
    System.out.println(v); // Output: []
    System.out.println(v.capacity()); // Output: 9 -> Capacity remains the same as when the vector was created

    // removeRange(int from, int to) also exists, but it is protected, so it can be called only from a subclass.
    // Use v.subList(from, to).clear() instead (see conversionMethods)
}

// 5) SEARCHING ELEMENTS (all of these compare using equals() and take O(n) time)
private static void searchingMethods() {
    System.out.println("--- Searching ---");
    Vector<String> v = new Vector<>(Arrays.asList("A", "B", "C", "B", "D"));

    // boolean contains(Object o): checks whether the element is present
    System.out.println(v.contains("C")); // Output: true
    System.out.println(v.contains("Z")); // Output: false

    // boolean containsAll(Collection c): returns true only if ALL the given elements are present
    System.out.println(v.containsAll(Arrays.asList("A", "D"))); // Output: true
    System.out.println(v.containsAll(Arrays.asList("A", "Z"))); // Output: false -> Z is not present

    // int indexOf(Object o): returns index of the first occurrence, or -1 if not found
    System.out.println(v.indexOf("B")); // Output: 1
    System.out.println(v.indexOf("Z")); // Output: -1

    // int indexOf(Object o, int index): searches FORWARD starting from the given index
    System.out.println(v.indexOf("B", 2)); // Output: 3 -> B at index 1 is skipped

    // int lastIndexOf(Object o): returns index of the last occurrence, or -1 if not found
    System.out.println(v.lastIndexOf("B")); // Output: 3

    // int lastIndexOf(Object o, int index): searches BACKWARD starting from the given index
    System.out.println(v.lastIndexOf("B", 2)); // Output: 1 -> Checks index 2, then 1
}

// 6) SIZE AND CAPACITY (size = number of elements present, capacity = length of the internal array)
private static void sizeAndCapacityMethods() {
    System.out.println("--- Size and capacity ---");
    Vector<Integer> v = new Vector<>();

    // boolean isEmpty(): returns true if size is 0
    System.out.println(v.isEmpty()); // Output: true

    v.add(1);
    v.add(2);
    v.add(3);

    // int size(): returns the number of elements
    System.out.println(v.size()); // Output: 3

    // int capacity(): returns how many elements can be stored before resizing. ArrayList does not have this method
    System.out.println(v.capacity()); // Output: 10

    // void ensureCapacity(int minCapacity): makes sure that capacity is AT LEAST minCapacity
    // It is useful before adding many elements because it avoids repeated resizing
    v.ensureCapacity(15);
    System.out.println(v.capacity()); // Output: 20 -> Not 15, because it grows to the larger of double (20) and requested (15)
    v.ensureCapacity(100);
    System.out.println(v.capacity()); // Output: 100 -> Requested 100 is larger than double (40)

    // void trimToSize(): reduces the capacity to the current size to save memory
    v.trimToSize();
    System.out.println(v.capacity()); // Output: 3

    // Without a capacity increment, the capacity doubles when the vector is full
    v.add(4);
    System.out.println(v.capacity()); // Output: 6 -> 3 * 2 = 6

    // void setSize(int newSize): changes the size. ArrayList does not have this method
    v.setSize(6);
    System.out.println(v); // Output: [1, 2, 3, 4, null, null] -> If new size is larger, null is added at the end
    v.setSize(2);
    System.out.println(v); // Output: [1, 2] -> If new size is smaller, extra elements are discarded
}

// 7) ITERATING OVER ELEMENTS
private static void iteratingMethods() {
    System.out.println("--- Iterating ---");
    Vector<Integer> v = new Vector<>(Arrays.asList(1, 2, 3, 4));

    // for-each loop: uses iterator() internally
    for (Integer n : v) {
        System.out.print(n + " ");
    }
    System.out.println(); // Output: 1 2 3 4

    // void forEach(Consumer action): performs the action for each element (Java 8+)
    v.forEach(n -> System.out.print(n * 10 + " "));
    System.out.println(); // Output: 10 20 30 40

    // Iterator<E> iterator(): moves only forward and can safely remove elements while iterating
    Iterator<Integer> iterator = v.iterator();
    while (iterator.hasNext()) {
        if (iterator.next() == 2) {
            iterator.remove(); // Removes the element which was last returned by next()
        }
    }
    System.out.println(v); // Output: [1, 3, 4]

    // iterator is fail-fast: changing the vector directly while iterating throws ConcurrentModificationException
    try {
        for (Integer n : v) {
            v.add(100); // Vector is modified without using the iterator
        }
    } catch (ConcurrentModificationException e) {
        System.out.println("Modified while iterating"); // Output: Modified while iterating
    }
    System.out.println(v); // Output: [1, 3, 4, 100] -> First add() worked, exception came on the next iteration

    // ListIterator<E> listIterator(): moves in both directions and also supports set() and add()
    ListIterator<Integer> listIterator = v.listIterator();
    while (listIterator.hasNext()) {
        listIterator.set(listIterator.next() + 1); // Replaces the current element
    }
    System.out.println(v); // Output: [2, 4, 5, 101]

    // ListIterator<E> listIterator(int index): starts from the given index. Starting from size() lets us go backward
    ListIterator<Integer> backward = v.listIterator(v.size());
    while (backward.hasPrevious()) {
        System.out.print(backward.previous() + " ");
    }
    System.out.println(); // Output: 101 5 4 2

    // Enumeration<E> elements(): legacy way of iterating. It is read-only (no remove method) and it is not fail-fast
    Enumeration<Integer> enumeration = v.elements();
    while (enumeration.hasMoreElements()) {
        System.out.print(enumeration.nextElement() + " ");
    }
    System.out.println(); // Output: 2 4 5 101

    // Spliterator<E> spliterator(): can split the elements into parts, used internally by parallel streams (Java 8+)
    Spliterator<Integer> secondHalf = v.spliterator();
    Spliterator<Integer> firstHalf = secondHalf.trySplit(); // Returns the first half, the original keeps the second half
    firstHalf.forEachRemaining(n -> System.out.print(n + " "));
    System.out.println(); // Output: 2 4
    secondHalf.forEachRemaining(n -> System.out.print(n + " "));
    System.out.println(); // Output: 5 101

    // Stream<E> stream(): used for operations like filter and map. The original vector does not change (Java 8+)
    List<Integer> even = v.stream().filter(n -> n % 2 == 0).collect(Collectors.toList());
    System.out.println(even); // Output: [2, 4]

    // Stream<E> parallelStream(): same as stream(), but the work may be divided among multiple threads (Java 8+)
    int sum = v.parallelStream().mapToInt(Integer::intValue).sum();
    System.out.println(sum); // Output: 112 -> 2 + 4 + 5 + 101
}

// 8) COPYING AND CONVERSION
@SuppressWarnings("unchecked") // Required because clone() returns Object and we cast it to Vector<Integer>
private static void conversionMethods() {
    System.out.println("--- Copy and conversion ---");
    Vector<Integer> v = new Vector<>(Arrays.asList(1, 2, 3, 4, 5));

    // Object[] toArray(): returns a new Object array containing all the elements
    Object[] objects = v.toArray();
    System.out.println(objects.length); // Output: 5

    // <T> T[] toArray(T[] a): returns an array of the given type. If the given array is too small, a new one is created
    Integer[] integers = v.toArray(new Integer[0]);
    System.out.println(Arrays.toString(integers)); // Output: [1, 2, 3, 4, 5]
    // In Java 11+ we can also write: v.toArray(Integer[]::new)

    // void copyInto(Object[] anArray): legacy way to copy the elements into an existing array
    // If the array is smaller than the vector, it throws ArrayIndexOutOfBoundsException
    Integer[] target = new Integer[7];
    v.copyInto(target);
    System.out.println(Arrays.toString(target)); // Output: [1, 2, 3, 4, 5, null, null]

    // List<E> subList(int from, int to): returns elements from index 'from' (included) to index 'to' (excluded)
    List<Integer> sub = v.subList(1, 4);
    System.out.println(sub); // Output: [2, 3, 4]
    sub.set(0, 99); // subList is a VIEW and not a copy, so this also changes the original vector
    System.out.println(v); // Output: [1, 99, 3, 4, 5]
    v.subList(1, 3).clear(); // Removes a range of elements from the original vector
    System.out.println(v); // Output: [1, 4, 5]

    // Object clone(): returns a shallow copy. It is a new vector, but the element objects are shared by both
    Vector<Integer> copy = (Vector<Integer>) v.clone();
    copy.add(6);
    System.out.println(copy); // Output: [1, 4, 5, 6]
    System.out.println(v); // Output: [1, 4, 5] -> Adding to the copy does not affect the original

    // String toString(): returns the elements as a String. println(v) calls it automatically
    String text = v.toString();
    System.out.println(text); // Output: [1, 4, 5]
}

// 9) SORTING AND COMPARING
private static void sortAndCompareMethods() {
    System.out.println("--- Sort and compare ---");
    Vector<Integer> v = new Vector<>(Arrays.asList(3, 1, 2));

    // void sort(Comparator c): sorts the vector itself. null means natural (ascending) order (Java 8+)
    v.sort(null);
    System.out.println(v); // Output: [1, 2, 3]
    v.sort(Comparator.reverseOrder());
    System.out.println(v); // Output: [3, 2, 1]
    Collections.sort(v); // Utility method, gives the same result as v.sort(null)
    System.out.println(v); // Output: [1, 2, 3]

    // boolean equals(Object o): true if the other object is a List with the same elements in the same order
    System.out.println(v.equals(Arrays.asList(1, 2, 3))); // Output: true -> It can be any List, not only a Vector
    System.out.println(v.equals(Arrays.asList(3, 2, 1))); // Output: false -> Order is different

    // int hashCode(): calculated from the elements, so equal lists always have the same hash code
    System.out.println(v.hashCode()); // Output: 30817
    System.out.println(v.hashCode() == Arrays.asList(1, 2, 3).hashCode()); // Output: true
}

// 10) JAVA 21+ METHODS (they come from the SequencedCollection interface, which List extends)
// The code is commented so that this class also compiles on older versions. Uncomment it if you use Java 21 or above
private static void java21Methods() {
    /*
    System.out.println("--- Java 21 ---");
    Vector<Integer> v = new Vector<>(Arrays.asList(2, 3));

    // void addFirst(E e) and void addLast(E e): add at the beginning and at the end
    v.addFirst(1);
    v.addLast(4);
    System.out.println(v); // Output: [1, 2, 3, 4]

    // E getFirst() and E getLast(): return first and last element. Throw NoSuchElementException if empty
    System.out.println(v.getFirst()); // Output: 1
    System.out.println(v.getLast()); // Output: 4

    // List<E> reversed(): returns a reverse-ordered VIEW, the original order does not change
    System.out.println(v.reversed()); // Output: [4, 3, 2, 1]

    // E removeFirst() and E removeLast(): remove and return first and last element. Throw NoSuchElementException if empty
    System.out.println(v.removeFirst()); // Output: 1
    System.out.println(v.removeLast()); // Output: 4
    System.out.println(v); // Output: [2, 3]
    */
}
}
