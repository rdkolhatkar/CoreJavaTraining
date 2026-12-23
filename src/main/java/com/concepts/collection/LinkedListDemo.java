package com.concepts.collection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Spliterator;

/*
 * Every public LinkedList method, with its output and effect.
 *
 * How to read the comments:
 *   // Output : what the println above it prints
 *   // Change : what the method did to the list
 *
 * Each section starts with its own new list, so it can be read separately.
 */
public class LinkedListDemo {

    public static void main(String[] args) {
        LinkedList<Integer> linkedList = new LinkedList<>();
        linkedList.add(1);
        System.out.println(linkedList);
        // Output : [1]
        // Change : 1 was added to the empty list.

        constructors();
        addMethods();
        getAndSetMethods();
        searchAndInfoMethods();
        removeMethods();
        bulkMethods();
        queueMethods();
        dequeMethods();
        stackMethods();
        iterationMethods();
        sortAndReplaceMethods();
        streamMethods();
        copyAndConvertMethods();
        viewMethods();
        compareMethods();
        emptyListBehaviour();
        performanceComparison();
    }

    // ------------------------------------------------------------------
    // 1. CONSTRUCTORS
    // ------------------------------------------------------------------
    static void constructors() {
        System.out.println("\n--- 1. Constructors ---");

        LinkedList<Integer> empty = new LinkedList<>();
        System.out.println(empty);
        // Output : []
        // Change : a new list with no elements was created.

        LinkedList<Integer> copy = new LinkedList<>(List.of(10, 20, 30));
        System.out.println(copy);
        // Output : [10, 20, 30]
        // Change : a new list was created with all elements of the given collection.
    }

    // ------------------------------------------------------------------
    // 2. ADDING
    // ------------------------------------------------------------------
    static void addMethods() {
        System.out.println("\n--- 2. Adding ---");
        LinkedList<Integer> list = new LinkedList<>();

        // add(element) - O(1)
        System.out.println(list.add(20) + " " + list);
        // Output : true [20]
        // Change : 20 was added at the end. add() returns true.

        // addFirst(element) - O(1)
        list.addFirst(10);
        System.out.println(list);
        // Output : [10, 20]
        // Change : 10 became the first element.

        // addLast(element) - O(1), same effect as add(element)
        list.addLast(40);
        System.out.println(list);
        // Output : [10, 20, 40]
        // Change : 40 became the last element.

        // add(index, element) - O(n), walks to the index first
        list.add(2, 30);
        System.out.println(list);
        // Output : [10, 20, 30, 40]
        // Change : 30 was inserted at index 2, and 40 moved from index 2 to 3.

        // addAll(collection) - O(k), where k is the number of new elements
        list.addAll(List.of(50, 60));
        System.out.println(list);
        // Output : [10, 20, 30, 40, 50, 60]
        // Change : 50 and 60 were added at the end, in the same order.

        // addAll(index, collection) - O(n + k)
        list.addAll(1, List.of(11, 12));
        System.out.println(list);
        // Output : [10, 11, 12, 20, 30, 40, 50, 60]
        // Change : 11 and 12 were inserted from index 1, and later elements moved by 2.
    }

    // ------------------------------------------------------------------
    // 3. READING AND UPDATING
    // ------------------------------------------------------------------
    static void getAndSetMethods() {
        System.out.println("\n--- 3. Reading and updating ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(10, 20, 30, 40));

        // get(index) - O(n), random access is slow in a LinkedList
        System.out.println(list.get(2));
        // Output : 30
        // Change : none, it only reads the element at index 2.

        // getFirst() - O(1)
        System.out.println(list.getFirst());
        // Output : 10
        // Change : none, it only reads the first element.

        // getLast() - O(1)
        System.out.println(list.getLast());
        // Output : 40
        // Change : none, it only reads the last element.

        // set(index, element) - O(n)
        System.out.println(list.set(1, 25) + " " + list);
        // Output : 20 [10, 25, 30, 40]
        // Change : index 1 changed from 20 to 25. set() returns the old value, 20.
    }

    // ------------------------------------------------------------------
    // 4. SEARCHING AND INFORMATION
    // ------------------------------------------------------------------
    static void searchAndInfoMethods() {
        System.out.println("\n--- 4. Searching and information ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(10, 20, 30, 20));

        // contains(value) - O(n)
        System.out.println(list.contains(30));
        // Output : true
        // Change : none. 30 is in the list.

        // containsAll(collection) - O(n * k)
        System.out.println(list.containsAll(List.of(10, 99)));
        // Output : false
        // Change : none. 10 is in the list but 99 is not, so the result is false.

        // indexOf(value) - O(n)
        System.out.println(list.indexOf(20));
        // Output : 1
        // Change : none. The FIRST 20 is at index 1.

        // lastIndexOf(value) - O(n)
        System.out.println(list.lastIndexOf(20));
        // Output : 3
        // Change : none. The LAST 20 is at index 3.

        // indexOf(value) when the value is missing
        System.out.println(list.indexOf(99));
        // Output : -1
        // Change : none. -1 means "not found".

        // size() - O(1)
        System.out.println(list.size());
        // Output : 4
        // Change : none. The list has 4 elements.

        // isEmpty() - O(1)
        System.out.println(list.isEmpty());
        // Output : false
        // Change : none. The list has elements, so it is not empty.
    }

    // ------------------------------------------------------------------
    // 5. REMOVING
    // ------------------------------------------------------------------
    static void removeMethods() {
        System.out.println("\n--- 5. Removing ---");
        LinkedList<Integer> list =
                new LinkedList<>(List.of(10, 20, 30, 40, 20, 50, 30, 60, 70));

        // remove() - O(1), same effect as removeFirst()
        System.out.println(list.remove() + " " + list);
        // Output : 10 [20, 30, 40, 20, 50, 30, 60, 70]
        // Change : the first element, 10, was removed and returned.

        // removeFirst() - O(1)
        System.out.println(list.removeFirst() + " " + list);
        // Output : 20 [30, 40, 20, 50, 30, 60, 70]
        // Change : the first element, 20, was removed and returned.

        // removeLast() - O(1)
        System.out.println(list.removeLast() + " " + list);
        // Output : 70 [30, 40, 20, 50, 30, 60]
        // Change : the last element, 70, was removed and returned.

        // remove(index) - O(n), an int argument means an INDEX
        System.out.println(list.remove(1) + " " + list);
        // Output : 40 [30, 20, 50, 30, 60]
        // Change : the element at index 1, 40, was removed and returned.

        // remove(Object) - O(n), an Integer object means a VALUE
        System.out.println(list.remove(Integer.valueOf(50)) + " " + list);
        // Output : true [30, 20, 30, 60]
        // Change : the value 50 was removed. true means it was found.

        // removeFirstOccurrence(value) - O(n), searches from the beginning
        System.out.println(list.removeFirstOccurrence(30) + " " + list);
        // Output : true [20, 30, 60]
        // Change : the first 30 was removed, and the other 30 stayed.

        list.addFirst(30);
        System.out.println(list);
        // Output : [30, 20, 30, 60]
        // Change : 30 was added at the beginning so that there are two again.

        // removeLastOccurrence(value) - O(n), searches from the end
        System.out.println(list.removeLastOccurrence(30) + " " + list);
        // Output : true [30, 20, 60]
        // Change : the last 30 was removed, and the first 30 stayed.

        // removeIf(condition) - O(n)
        System.out.println(list.removeIf(value -> value > 50) + " " + list);
        // Output : true [30, 20]
        // Change : every element greater than 50 was removed, here only 60.

        // clear() - O(n)
        list.clear();
        System.out.println(list);
        // Output : []
        // Change : all elements were removed.
    }

    // ------------------------------------------------------------------
    // 6. BULK REMOVING
    // ------------------------------------------------------------------
    static void bulkMethods() {
        System.out.println("\n--- 6. Bulk removing ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(10, 20, 30, 40, 50));

        // removeAll(collection)
        System.out.println(list.removeAll(List.of(10, 20)) + " " + list);
        // Output : true [30, 40, 50]
        // Change : every element that is in the given collection was removed.

        // retainAll(collection)
        System.out.println(list.retainAll(List.of(30, 50, 99)) + " " + list);
        // Output : true [30, 50]
        // Change : only elements in the given collection were kept, so 40 was removed.
    }

    // ------------------------------------------------------------------
    // 7. QUEUE (first in, first out) - all O(1)
    // ------------------------------------------------------------------
    static void queueMethods() {
        System.out.println("\n--- 7. Queue ---");
        LinkedList<String> queue = new LinkedList<>(List.of("A", "B"));

        // offer(element), same effect as add(element)
        System.out.println(queue.offer("C") + " " + queue);
        // Output : true [A, B, C]
        // Change : C joined the end of the queue.

        // peek()
        System.out.println(queue.peek() + " " + queue);
        // Output : A [A, B, C]
        // Change : none, it only looks at the first element.

        // element(), like peek() but throws an exception if the list is empty
        System.out.println(queue.element() + " " + queue);
        // Output : A [A, B, C]
        // Change : none, it only looks at the first element.

        // poll()
        System.out.println(queue.poll() + " " + queue);
        // Output : A [B, C]
        // Change : the first element, A, was removed and returned.
    }

    // ------------------------------------------------------------------
    // 8. DEQUE (works at both ends) - all O(1)
    // ------------------------------------------------------------------
    static void dequeMethods() {
        System.out.println("\n--- 8. Deque ---");
        LinkedList<String> deque = new LinkedList<>(List.of("B"));

        // offerFirst(element)
        System.out.println(deque.offerFirst("A") + " " + deque);
        // Output : true [A, B]
        // Change : A was added at the beginning.

        // offerLast(element)
        System.out.println(deque.offerLast("C") + " " + deque);
        // Output : true [A, B, C]
        // Change : C was added at the end.

        // peekFirst()
        System.out.println(deque.peekFirst() + " " + deque);
        // Output : A [A, B, C]
        // Change : none, it only looks at the first element.

        // peekLast()
        System.out.println(deque.peekLast() + " " + deque);
        // Output : C [A, B, C]
        // Change : none, it only looks at the last element.

        // pollFirst()
        System.out.println(deque.pollFirst() + " " + deque);
        // Output : A [B, C]
        // Change : the first element, A, was removed and returned.

        // pollLast()
        System.out.println(deque.pollLast() + " " + deque);
        // Output : C [B]
        // Change : the last element, C, was removed and returned.
    }

    // ------------------------------------------------------------------
    // 9. STACK (last in, first out) - all O(1)
    // ------------------------------------------------------------------
    static void stackMethods() {
        System.out.println("\n--- 9. Stack ---");
        LinkedList<String> stack = new LinkedList<>();

        // push(element), same effect as addFirst(element)
        stack.push("A");
        stack.push("B");
        System.out.println(stack);
        // Output : [B, A]
        // Change : A was pushed first, then B went on top (the beginning of the list).

        // pop(), same effect as removeFirst()
        System.out.println(stack.pop() + " " + stack);
        // Output : B [A]
        // Change : the top element, B, was removed and returned.
    }

    // ------------------------------------------------------------------
    // 10. ITERATING - O(n) for the whole list
    // Avoid looping with get(i), which takes O(n^2) overall.
    // ------------------------------------------------------------------
    static void iterationMethods() {
        System.out.println("\n--- 10. Iterating ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(10, 20, 30));

        // for-each loop
        for (int value : list) {
            System.out.print(value + " ");
        }
        System.out.println();
        // Output : 10 20 30
        // Change : none, it only reads each element.

        // forEach(action)
        list.forEach(value -> System.out.print(value + " "));
        System.out.println();
        // Output : 10 20 30
        // Change : none, it only runs the action for each element.

        // iterator(), which can safely remove while looping
        Iterator<Integer> iterator = list.iterator();
        while (iterator.hasNext()) {
            if (iterator.next() == 20) {
                iterator.remove();
            }
        }
        System.out.println(list);
        // Output : [10, 30]
        // Change : 20 was removed. The removal itself is O(1).

        // listIterator(), which can also add and replace while looping
        ListIterator<Integer> listIterator = list.listIterator();
        while (listIterator.hasNext()) {
            int value = listIterator.next();
            if (value == 10) {
                listIterator.add(15);
            } else if (value == 30) {
                listIterator.set(35);
            }
        }
        System.out.println(list);
        // Output : [10, 15, 35]
        // Change : 15 was inserted after 10, and 30 was replaced with 35.

        // listIterator(index), here starting at the end and moving backwards
        ListIterator<Integer> backwards = list.listIterator(list.size());
        while (backwards.hasPrevious()) {
            System.out.print(backwards.previous() + " ");
        }
        System.out.println();
        // Output : 35 15 10
        // Change : none, it only reads the elements from end to beginning.

        // descendingIterator()
        Iterator<Integer> descending = list.descendingIterator();
        while (descending.hasNext()) {
            System.out.print(descending.next() + " ");
        }
        System.out.println();
        // Output : 35 15 10
        // Change : none, it is a simpler way to read in reverse order.

        // spliterator(), used internally by streams and rarely called directly
        Spliterator<Integer> spliterator = list.spliterator();
        spliterator.tryAdvance(value -> System.out.println(value));
        // Output : 10
        // Change : none in the list. The spliterator moved past the first element.

        System.out.println(spliterator.estimateSize());
        // Output : 2
        // Change : none. 2 elements are still left to visit.
    }

    // ------------------------------------------------------------------
    // 11. SORTING AND REPLACING
    // ------------------------------------------------------------------
    static void sortAndReplaceMethods() {
        System.out.println("\n--- 11. Sorting and replacing ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(30, 10, 20));

        // sort(null) - O(n log n), null means natural order
        list.sort(null);
        System.out.println(list);
        // Output : [10, 20, 30]
        // Change : the elements were rearranged in ascending order.

        // sort(comparator) - O(n log n)
        list.sort((a, b) -> Integer.compare(b, a));
        System.out.println(list);
        // Output : [30, 20, 10]
        // Change : the elements were rearranged in descending order.

        // replaceAll(operator) - O(n)
        list.replaceAll(value -> value * 2);
        System.out.println(list);
        // Output : [60, 40, 20]
        // Change : every element was replaced with double its value.
    }

    // ------------------------------------------------------------------
    // 12. STREAMS
    // ------------------------------------------------------------------
    static void streamMethods() {
        System.out.println("\n--- 12. Streams ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(10, 20, 30));

        // stream()
        System.out.println(list.stream().filter(value -> value >= 20).count());
        // Output : 2
        // Change : none in the list. Two elements are 20 or more.

        // parallelStream(), which may use several threads
        // LinkedList splits poorly, so it rarely gains much from this.
        System.out.println(list.parallelStream().mapToInt(Integer::intValue).sum());
        // Output : 60
        // Change : none in the list. 10 + 20 + 30 = 60.
    }

    // ------------------------------------------------------------------
    // 13. COPYING AND CONVERTING
    // ------------------------------------------------------------------
    static void copyAndConvertMethods() {
        System.out.println("\n--- 13. Copying and converting ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(10, 20, 30));

        // clone() - O(n), a shallow copy
        @SuppressWarnings("unchecked")
        LinkedList<Integer> cloned = (LinkedList<Integer>) list.clone();
        cloned.add(40);
        System.out.println(list + " " + cloned);
        // Output : [10, 20, 30] [10, 20, 30, 40]
        // Change : 40 was added only to the copy. The original stayed the same.

        // toArray()
        Object[] objects = list.toArray();
        System.out.println(Arrays.toString(objects));
        // Output : [10, 20, 30]
        // Change : none in the list. A new Object[] was created.

        // toArray(array)
        Integer[] integers = list.toArray(new Integer[0]);
        System.out.println(Arrays.toString(integers));
        // Output : [10, 20, 30]
        // Change : none in the list. A new Integer[] was created.

        // toArray(generator) - Java 11 or later
        Integer[] generated = list.toArray(Integer[]::new);
        System.out.println(Arrays.toString(generated));
        // Output : [10, 20, 30]
        // Change : none in the list. Same result with a shorter syntax.

        // toString(), which println calls automatically
        System.out.println(list.toString());
        // Output : [10, 20, 30]
        // Change : none. It returns the list as text.
    }

    // ------------------------------------------------------------------
    // 14. VIEWS (linked to the original list, not copies)
    // ------------------------------------------------------------------
    static void viewMethods() {
        System.out.println("\n--- 14. Views ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(10, 20, 30, 40));

        // subList(from, to), where "from" is included and "to" is not
        List<Integer> part = list.subList(1, 3);
        System.out.println(part);
        // Output : [20, 30]
        // Change : none. It is a view of indexes 1 and 2.

        part.set(0, 99);
        System.out.println(list);
        // Output : [10, 99, 30, 40]
        // Change : changing the view also changed the original list.

        // reversed() - Java 21 or later
        // It is commented out so that this file also compiles on older versions.
        // System.out.println(list.reversed());
        // Prints : [40, 30, 99, 10]
        // Change : none. It is a view of the same list in reverse order.
    }

    // ------------------------------------------------------------------
    // 15. COMPARING
    // ------------------------------------------------------------------
    static void compareMethods() {
        System.out.println("\n--- 15. Comparing ---");
        LinkedList<Integer> list = new LinkedList<>(List.of(10, 20, 30));

        // equals(object) - O(n)
        System.out.println(list.equals(new ArrayList<>(List.of(10, 20, 30))));
        // Output : true
        // Change : none. Lists are equal if they have equal elements in the same
        //          order, even when one is an ArrayList.

        // hashCode() - O(n)
        System.out.println(list.hashCode());
        // Output : 40051
        // Change : none. The number is calculated from the elements, so equal lists
        //          have equal hash codes.
    }

    // ------------------------------------------------------------------
    // 16. EMPTY LIST: null or an exception?
    // ------------------------------------------------------------------
    static void emptyListBehaviour() {
        System.out.println("\n--- 16. Empty list ---");
        LinkedList<Integer> list = new LinkedList<>();

        // peek, peekFirst, peekLast, poll, pollFirst and pollLast return null
        System.out.println(list.peek() + " " + list.poll());
        // Output : null null
        // Change : none, there was nothing to read or remove.

        // getFirst, getLast, element, remove, removeFirst, removeLast and pop throw
        try {
            list.getFirst();
        } catch (NoSuchElementException e) {
            System.out.println("NoSuchElementException");
        }
        // Output : NoSuchElementException
        // Change : none, the call failed because the list is empty.
    }

    // ------------------------------------------------------------------
    // 17. PERFORMANCE: LinkedList vs ArrayList
    // Simple timing for learning only; use JMH for accurate benchmarks.
    // ------------------------------------------------------------------
    static void performanceComparison() {
        System.out.println("\n--- 17. LinkedList vs ArrayList (milliseconds) ---");
        int n = 50_000;
        List<Integer> linked = new LinkedList<>();
        List<Integer> array = new ArrayList<>();

        System.out.printf("%-22s %12s %12s%n", "Operation", "LinkedList", "ArrayList");

        // The times below are from one sample run. Yours will be different.

        printRow("Add at beginning",
                time(() -> addAtBeginning(linked, n)),
                time(() -> addAtBeginning(array, n)));
        // Sample : LinkedList 5.25, ArrayList 106.24
        // Change : 50,000 elements were added to each list. ArrayList is slower
        //          because it shifts all existing elements on every insertion.

        printRow("Random access get(i)",
                time(() -> sumByIndex(linked)),
                time(() -> sumByIndex(array)));
        // Sample : LinkedList 1073.96, ArrayList 2.63
        // Change : none. LinkedList is slower because every get(i) walks the nodes.

        printRow("for-each loop",
                time(() -> sumByForEach(linked)),
                time(() -> sumByForEach(array)));
        // Sample : LinkedList 2.58, ArrayList 3.33
        // Change : none. Both are O(n), and this gap is too small to mean anything.

        printRow("Remove from beginning",
                time(() -> removeFromBeginning(linked)),
                time(() -> removeFromBeginning(array)));
        // Sample : LinkedList 3.31, ArrayList 97.05
        // Change : both lists were emptied. ArrayList is slower because it shifts
        //          all remaining elements on every removal.

        // Memory overhead: a LinkedList node stores 3 references per element
        // (item, next, prev), while ArrayList stores 1 plus some spare capacity.
    }

    static void addAtBeginning(List<Integer> list, int n) {
        for (int i = 0; i < n; i++) {
            list.add(0, i);
        }
    }

    static long sumByIndex(List<Integer> list) {
        long sum = 0;
        for (int i = 0; i < list.size(); i++) {
            sum += list.get(i);
        }
        return sum;
    }

    static long sumByForEach(List<Integer> list) {
        long sum = 0;
        for (int value : list) {
            sum += value;
        }
        return sum;
    }

    static void removeFromBeginning(List<Integer> list) {
        while (!list.isEmpty()) {
            list.remove(0);
        }
    }

    static double time(Runnable task) {
        long start = System.nanoTime();
        task.run();
        return (System.nanoTime() - start) / 1_000_000.0;
    }

    static void printRow(String name, double linkedMs, double arrayMs) {
        System.out.printf("%-22s %12.2f %12.2f%n", name, linkedMs, arrayMs);
    }
}
