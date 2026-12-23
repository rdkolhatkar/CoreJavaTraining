package com.concepts.collection;
/*
 * =====================================================================================
 *                        STACK IN JAVA - COMPLETE THEORY FOR FRESHERS
 * =====================================================================================
 *
 *  1. WHAT IS A STACK?
 *  -------------------
 *  A Stack is a LINEAR data structure where you add and remove items from only ONE
 *  end. That end is called the TOP.
 *
 *  It follows LIFO: LAST IN, FIRST OUT. The item added last comes out first.
 *
 *  Real life example: a STACK OF PLATES.
 *      - You put a new plate on the top.
 *      - You take a plate from the top.
 *      - To reach the bottom plate, you must first remove all plates above it.
 *
 *
 *  2. PICTURE OF A STACK
 *  ---------------------
 *      push(10), push(20), push(30)            pop()  -> returns 30
 *
 *          +------+                                +------+
 *          |  30  |  <- TOP (last in)              |  20  |  <- TOP
 *          +------+                                +------+
 *          |  20  |                                |  10  |  <- BOTTOM
 *          +------+                                +------+
 *          |  10  |  <- BOTTOM (first in)
 *          +------+
 *
 *
 *  3. IMPORTANT WORDS
 *  ------------------
 *      TOP       : the end where we add and remove.
 *      PUSH      : add an item on the top.
 *      POP       : remove the top item and return it.
 *      PEEK      : look at the top item WITHOUT removing it.
 *      UNDERFLOW : trying to pop from an empty stack.
 *                  Java throws EmptyStackException.
 *      OVERFLOW  : trying to push into a full stack. This happens in a fixed size
 *                  stack. java.util.Stack grows automatically, so you don't see it.
 *
 *
 *  4. WHERE DOES Stack SIT IN THE COLLECTIONS FRAMEWORK?
 *  -----------------------------------------------------
 *
 *      Iterable -> Collection -> List        (interfaces)
 *                                 ^
 *                                 |  implements
 *                              Vector        (class)
 *                                 ^
 *                                 |  extends
 *                              Stack         (class)
 *
 *  So a Stack IS-A Vector and IS-A List. That is why it has two groups of methods:
 *      - Its OWN 5 methods        : push, pop, peek, empty, search
 *      - INHERITED Vector methods : add, get, set, remove, size, contains, ...
 *
 *
 *  5. HOW DOES IT STORE DATA INTERNALLY?
 *  -------------------------------------
 *  Vector uses a normal ARRAY (Object[]). Index 0 is the BOTTOM and the last used
 *  index is the TOP.
 *
 *      index :    0      1      2      3 ... 9
 *              +------+------+------+-----------+
 *              |  10  |  20  |  30  |  (empty)  |
 *              +------+------+------+-----------+
 *               BOTTOM         TOP
 *
 *      SIZE     = how many items are stored now      (3 here)
 *      CAPACITY = how many items the array can hold  (10 by default)
 *
 *  When the array is full, a new array of DOUBLE the size is created and all items
 *  are copied into it (10 -> 20 -> 40 ...).
 *
 *
 *  6. THREAD SAFETY
 *  ----------------
 *  Stack is synchronized: only one thread at a time can run a method such as push()
 *  or pop() on the same stack object.
 *
 *  BUT two calls together are NOT safe automatically:
 *
 *      if (!stack.isEmpty()) {     // thread A checks: one item is there
 *                                  // thread B pops that item here!
 *          stack.pop();            // thread A gets EmptyStackException
 *      }
 *
 *  To make it safe, lock both calls together:
 *
 *      synchronized (stack) {
 *          if (!stack.isEmpty()) {
 *              stack.pop();
 *          }
 *      }
 *
 *
 *  7. ALL METHODS AT A GLANCE
 *  --------------------------
 *      STACK'S OWN METHODS
 *      +--------------------+------------------------------------------+---------+
 *      | Method             | What it does                             | Time    |
 *      +--------------------+------------------------------------------+---------+
 *      | push(item)         | Add on top, returns the item             | O(1) *  |
 *      | pop()              | Remove and return the top                | O(1)    |
 *      | peek()             | Return the top, don't remove             | O(1)    |
 *      | empty()            | true if there are no items               | O(1)    |
 *      | search(object)     | Position from TOP, starts at 1, else -1  | O(n)    |
 *      +--------------------+------------------------------------------+---------+
 *      (* When the array is full, that one push is O(n) because of copying.
 *         On average it is still O(1). This is called "amortized O(1)".)
 *
 *      INHERITED METHODS (from Vector and its parents)
 *      +--------------------+----------------------------------------------------+
 *      | Purpose            | Methods                                            |
 *      +--------------------+----------------------------------------------------+
 *      | Add                | add, addElement, insertElementAt, addAll           |
 *      | Read               | get, elementAt, firstElement, lastElement          |
 *      | Update             | set, setElementAt, replaceAll                      |
 *      | Remove             | remove, removeElement, removeElementAt, removeIf,  |
 *      |                    | removeAll, retainAll, removeAllElements, clear     |
 *      | Search             | contains, containsAll, indexOf, lastIndexOf        |
 *      | Size and capacity  | size, isEmpty, capacity, ensureCapacity,           |
 *      |                    | trimToSize, setSize                                |
 *      | Loop               | iterator, listIterator, elements, forEach, stream  |
 *      | Copy and convert   | toArray, copyInto, subList, clone, toString        |
 *      | Sort and compare   | sort, equals, hashCode                             |
 *      +--------------------+----------------------------------------------------+
 *
 *      Java 21 and above also give every List (so Stack too): getFirst, getLast,
 *      addFirst, addLast, removeFirst, removeLast, reversed. They are not used below,
 *      so that this file runs on Java 8 as well.
 *      Careful: getFirst() returns the BOTTOM item, not the top!
 *
 *
 *  8. WHERE ARE STACKS USED IN REAL LIFE?
 *  --------------------------------------
 *      - Undo in editors (the last change is undone first)
 *      - Browser Back button (the last visited page comes first)
 *      - Method calls in Java (the "call stack", seen in every stack trace)
 *      - Checking brackets: ( ) { } [ ]
 *      - Reversing a word or a list
 *
 *
 *  9. SHOULD I USE Stack IN REAL PROJECTS?
 *  ---------------------------------------
 *  Stack is an old class (Java 1.0). Java's own documentation recommends Deque:
 *
 *      Deque<Integer> stack = new ArrayDeque<>();
 *
 *      +----------------------+---------------------+---------------------------+
 *      | Feature              | Stack               | ArrayDeque                |
 *      +----------------------+---------------------+---------------------------+
 *      | Synchronized         | Yes (slower)        | No (faster)               |
 *      | Allows null          | Yes                 | No (NullPointerException) |
 *      | Access by index      | Yes (breaks LIFO)   | No (stays pure)           |
 *      | Loop / print order   | Bottom to top       | Top to bottom             |
 *      | pop() when empty     | EmptyStackException | NoSuchElementException    |
 *      | peek() when empty    | EmptyStackException | returns null              |
 *      +----------------------+---------------------+---------------------------+
 *
 *  Learn Stack for interviews and old code. Prefer ArrayDeque in new code.
 * =====================================================================================
 */

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.EmptyStackException;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Stack;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

public class JavaStack {
    // Stack class extends Vector class that means stack is subclass of vector class in Java. Stack Works on Last In and First Out (LIFO) principle
    // It means the last item added to stack will be the first item to come out of stack
    // As stack extends vector, hence stack is also synchronized and thread safe.
    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<>();

        stackOwnMethods(stack);
        addMethods();
        readMethods();
        updateMethods();
        removeMethods();
        searchMethods();
        sizeAndCapacityMethods();
        loopMethods();
        copyAndConvertMethods();
        sortAndCompareMethods();
        practicalExamples();
        ownStackDemo();
        arrayDequeDemo();
        linkedListAsStackDemo();
        arrayListAsStackDemo();
        linkedStackDemo();
        threadSafeStackDemo();
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 1: THE 5 METHODS OF THE Stack CLASS ITSELF
     * -------------------------------------------------------------------------
     *  REMEMBER: when Java prints a stack, the LEFT side is the BOTTOM and the
     *  RIGHT side is the TOP.
     *
     *      [10, 20, 30]
     *       ^        ^
     *     BOTTOM    TOP
     */
    static void stackOwnMethods(Stack<Integer> stack) {
        System.out.println("===== 1. STACK'S OWN METHODS =====");

        /*
         *  empty()  ->  O(1)
         *  Returns true if the stack has no items.
         */
        System.out.println("empty()       : " + stack.empty());
        // Output: empty()       : true

        /*
         *  push(item)  ->  O(1)
         *  Puts the item on the top. It also RETURNS the same item.
         *
         *      push(10)     push(20)     push(30)
         *                                 | 30 | <- TOP
         *                    | 20 |       | 20 |
         *       | 10 |       | 10 |       | 10 |
         */
        stack.push(10);
        stack.push(20);
        Integer pushed = stack.push(30);
        System.out.println("push(30)      : returned " + pushed + ", stack = " + stack);
        // Output: push(30)      : returned 30, stack = [10, 20, 30]

        /*
         *  peek()  ->  O(1)
         *  Only LOOKS at the top item. The stack does not change.
         */
        System.out.println("peek()        : returned " + stack.peek() + ", stack = " + stack);
        // Output: peek()        : returned 30, stack = [10, 20, 30]

        /*
         *  search(object)  ->  O(n)
         *  Tells how far the item is from the TOP.
         *
         *      | 30 |  position 1  (TOP)
         *      | 20 |  position 2
         *      | 10 |  position 3
         *
         *  TWO TRAPS:
         *      - Counting starts from 1, not 0.
         *      - Counting starts from the TOP, not the bottom.
         *  If the item is not present, it returns -1.
         */
        System.out.println("search(30)    : " + stack.search(30));
        // Output: search(30)    : 1
        System.out.println("search(10)    : " + stack.search(10));
        // Output: search(10)    : 3
        System.out.println("search(99)    : " + stack.search(99));
        // Output: search(99)    : -1

        /*
         *  pop()  ->  O(1)
         *  REMOVES the top item and returns it. 30 went in last, so it comes
         *  out first. That is LIFO.
         */
        Integer popped = stack.pop();
        System.out.println("pop()         : returned " + popped + ", stack = " + stack);
        // Output: pop()         : returned 30, stack = [10, 20]

        /*
         *  UNDERFLOW: pop() or peek() on an empty stack throws
         *  EmptyStackException. Always check empty() or isEmpty() first.
         */
        stack.pop();     // removes 20
        stack.pop();     // removes 10, the stack is empty now
        try {
            stack.pop();
        } catch (EmptyStackException e) {
            System.out.println("pop() on empty: EmptyStackException");
        }
        // Output: pop() on empty: EmptyStackException
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 2: ADD METHODS (inherited)
     * -------------------------------------------------------------------------
     *  Adding at the end of the array means adding on the TOP.
     *  Adding in the middle shifts the items after it, so it is O(n). It also
     *  BREAKS the LIFO rule, so avoid it when you need a real stack.
     */
    static void addMethods() {
        System.out.println("\n===== 2. ADD METHODS =====");
        Stack<Integer> stack = new Stack<>();

        /*
         *  add(item)  ->  O(1)
         *  Same effect as push(), but returns true instead of the item.
         */
        boolean added = stack.add(10);
        System.out.println("add(10)               : returned " + added + ", stack = " + stack);
        // Output: add(10)               : returned true, stack = [10]

        /*
         *  addElement(item)  ->  O(1)
         *  Old Vector method. Same effect, but returns nothing (void).
         */
        stack.addElement(20);
        System.out.println("addElement(20)        : " + stack);
        // Output: addElement(20)        : [10, 20]

        /*
         *  add(index, item)  ->  O(n)
         *  Inserts at an index. Index 0 is the BOTTOM.
         */
        stack.add(1, 15);
        System.out.println("add(1, 15)            : " + stack);
        // Output: add(1, 15)            : [10, 15, 20]

        /*
         *  insertElementAt(item, index)  ->  O(n)
         *  Same as add(index, item), but the ORDER of arguments is opposite.
         */
        stack.insertElementAt(5, 0);
        System.out.println("insertElementAt(5, 0) : " + stack);
        // Output: insertElementAt(5, 0) : [5, 10, 15, 20]

        /*
         *  addAll(collection)
         *  Adds all items on the top, in the same order. The last one (40)
         *  becomes the new top.
         */
        stack.addAll(Arrays.asList(30, 40));
        System.out.println("addAll([30, 40])      : " + stack);
        // Output: addAll([30, 40])      : [5, 10, 15, 20, 30, 40]

        /*
         *  addAll(index, collection)
         *  Inserts all items starting from the given index.
         */
        stack.addAll(0, Arrays.asList(1, 2));
        System.out.println("addAll(0, [1, 2])     : " + stack);
        // Output: addAll(0, [1, 2])     : [1, 2, 5, 10, 15, 20, 30, 40]
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 3: READ METHODS (inherited)
     * -------------------------------------------------------------------------
     *  All of these are O(1), because an array gives direct access by index.
     *  None of them removes anything.
     */
    static void readMethods() {
        System.out.println("\n===== 3. READ METHODS =====");
        Stack<Integer> stack = new Stack<>();
        stack.addAll(Arrays.asList(10, 20, 30));

        // get(index): item at the index, counted from the BOTTOM, starting at 0
        System.out.println("get(0)         : " + stack.get(0));
        // Output: get(0)         : 10

        // elementAt(index): old Vector name for get(index)
        System.out.println("elementAt(1)   : " + stack.elementAt(1));
        // Output: elementAt(1)   : 20

        // firstElement(): the BOTTOM item (NOT the top!)
        System.out.println("firstElement() : " + stack.firstElement());
        // Output: firstElement() : 10

        // lastElement(): the TOP item, same as peek()
        System.out.println("lastElement()  : " + stack.lastElement());
        // Output: lastElement()  : 30

        // A wrong index throws ArrayIndexOutOfBoundsException
        try {
            stack.get(5);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("get(5)         : ArrayIndexOutOfBoundsException");
        }
        // Output: get(5)         : ArrayIndexOutOfBoundsException
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 4: UPDATE METHODS (inherited)
     * -------------------------------------------------------------------------
     *  These replace existing items. The size does not change.
     */
    static void updateMethods() {
        System.out.println("\n===== 4. UPDATE METHODS =====");
        Stack<Integer> stack = new Stack<>();
        stack.addAll(Arrays.asList(10, 20, 30));

        // set(index, item): replaces the item and RETURNS THE OLD one
        Integer old = stack.set(1, 25);
        System.out.println("set(1, 25)          : returned " + old + ", stack = " + stack);
        // Output: set(1, 25)          : returned 20, stack = [10, 25, 30]

        // setElementAt(item, index): same work, opposite arguments, returns nothing
        stack.setElementAt(35, 2);
        System.out.println("setElementAt(35, 2) : " + stack);
        // Output: setElementAt(35, 2) : [10, 25, 35]

        // replaceAll(function): changes EVERY item using the given rule
        stack.replaceAll(n -> n * 2);
        System.out.println("replaceAll(n * 2)   : " + stack);
        // Output: replaceAll(n * 2)   : [20, 50, 70]
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 5: REMOVE METHODS (inherited)
     * -------------------------------------------------------------------------
     *  pop() removes only the top. These can remove from ANYWHERE. They are O(n)
     *  because the items after the removed one shift to fill the gap.
     */
    static void removeMethods() {
        System.out.println("\n===== 5. REMOVE METHODS =====");
        Stack<Integer> stack = new Stack<>();
        stack.addAll(Arrays.asList(10, 20, 30, 40, 50, 60, 70, 80));

        /*
         *  remove(int index) vs remove(Object item)  -  FAMOUS INTERVIEW TRAP
         *
         *      stack.remove(1)                   -> removes the item AT INDEX 1
         *      stack.remove(Integer.valueOf(30)) -> removes the VALUE 30
         *
         *  With an Integer stack, a plain number is always taken as an INDEX.
         */
        Integer removed = stack.remove(1);
        System.out.println("remove(1)              : returned " + removed + ", stack = " + stack);
        // Output: remove(1)              : returned 20, stack = [10, 30, 40, 50, 60, 70, 80]

        boolean found = stack.remove(Integer.valueOf(30));
        System.out.println("remove(valueOf(30))    : returned " + found + ", stack = " + stack);
        // Output: remove(valueOf(30))    : returned true, stack = [10, 40, 50, 60, 70, 80]

        // removeElement(item): old Vector name, removes the first match by VALUE
        stack.removeElement(40);
        System.out.println("removeElement(40)      : " + stack);
        // Output: removeElement(40)      : [10, 50, 60, 70, 80]

        // removeElementAt(index): old Vector name, removes by INDEX, returns nothing
        stack.removeElementAt(0);
        System.out.println("removeElementAt(0)     : " + stack);
        // Output: removeElementAt(0)     : [50, 60, 70, 80]

        // removeIf(condition): removes every item for which the condition is true
        stack.removeIf(n -> n > 70);
        System.out.println("removeIf(n > 70)       : " + stack);
        // Output: removeIf(n > 70)       : [50, 60, 70]

        // removeAll(collection): removes every item that IS in the collection
        stack.removeAll(Arrays.asList(50, 99));
        System.out.println("removeAll([50, 99])    : " + stack);
        // Output: removeAll([50, 99])    : [60, 70]

        // retainAll(collection): KEEPS only the items in the collection (opposite)
        stack.retainAll(Arrays.asList(70, 99));
        System.out.println("retainAll([70, 99])    : " + stack);
        // Output: retainAll([70, 99])    : [70]

        // clear(): removes everything
        stack.clear();
        System.out.println("clear()                : " + stack);
        // Output: clear()                : []

        // removeAllElements(): old Vector name for clear()
        stack.push(1);
        stack.removeAllElements();
        System.out.println("removeAllElements()    : " + stack);
        // Output: removeAllElements()    : []
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 6: SEARCH METHODS (inherited)
     * -------------------------------------------------------------------------
     *  search() vs indexOf():
     *
     *      stack = [10, 20, 30, 20]
     *
     *      search(20)      -> 1   counts from the TOP, starts at 1
     *      indexOf(20)     -> 1   counts from the BOTTOM, starts at 0
     *      lastIndexOf(20) -> 3   index of the match nearest to the top
     *
     *  search and indexOf both give 1 here, but they mean DIFFERENT places!
     *  All of them compare one by one, so they are O(n).
     */
    static void searchMethods() {
        System.out.println("\n===== 6. SEARCH METHODS =====");
        Stack<Integer> stack = new Stack<>();
        stack.addAll(Arrays.asList(10, 20, 30, 20));

        System.out.println("contains(30)          : " + stack.contains(30));
        // Output: contains(30)          : true

        // containsAll: true only if ALL the given items are present
        System.out.println("containsAll([10, 99]) : " + stack.containsAll(Arrays.asList(10, 99)));
        // Output: containsAll([10, 99]) : false

        System.out.println("search(20)            : " + stack.search(20));
        // Output: search(20)            : 1

        System.out.println("indexOf(20)           : " + stack.indexOf(20));
        // Output: indexOf(20)           : 1

        System.out.println("lastIndexOf(20)       : " + stack.lastIndexOf(20));
        // Output: lastIndexOf(20)       : 3

        // indexOf(item, start): starts looking from index 2 and moves towards the top
        System.out.println("indexOf(20, 2)        : " + stack.indexOf(20, 2));
        // Output: indexOf(20, 2)        : 3

        // lastIndexOf(item, start): starts from index 2 and moves towards the bottom
        System.out.println("lastIndexOf(20, 2)    : " + stack.lastIndexOf(20, 2));
        // Output: lastIndexOf(20, 2)    : 1
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 7: SIZE AND CAPACITY METHODS (inherited)
     * -------------------------------------------------------------------------
     *  Think of a bus: CAPACITY = total seats, SIZE = passengers sitting now.
     */
    static void sizeAndCapacityMethods() {
        System.out.println("\n===== 7. SIZE AND CAPACITY METHODS =====");
        Stack<Integer> stack = new Stack<>();
        stack.addAll(Arrays.asList(10, 20, 30));

        System.out.println("size()             : " + stack.size());
        // Output: size()             : 3

        // isEmpty(): same answer as empty(). It comes from Collection, so it
        // works on every collection. empty() exists only in Stack.
        System.out.println("isEmpty()          : " + stack.isEmpty());
        // Output: isEmpty()          : false

        System.out.println("capacity()         : " + stack.capacity());
        // Output: capacity()         : 10

        // Add 8 more items: 3 + 8 = 11, more than 10, so the capacity DOUBLES
        for (int i = 1; i <= 8; i++) {
            stack.push(i);
        }
        System.out.println("After 11 items     : size = " + stack.size() + ", capacity = " + stack.capacity());
        // Output: After 11 items     : size = 11, capacity = 20

        // ensureCapacity(n): makes room in advance, avoids repeated copying
        stack.ensureCapacity(100);
        System.out.println("ensureCapacity(100): capacity = " + stack.capacity());
        // Output: ensureCapacity(100): capacity = 100

        // trimToSize(): cuts the unused space, so capacity becomes equal to size
        stack.trimToSize();
        System.out.println("trimToSize()       : capacity = " + stack.capacity());
        // Output: trimToSize()       : capacity = 11

        // setSize(n): smaller n -> the items at the TOP are thrown away
        stack.setSize(2);
        System.out.println("setSize(2)         : " + stack);
        // Output: setSize(2)         : [10, 20]

        // setSize(n): bigger n -> the extra places are filled with null
        stack.setSize(4);
        System.out.println("setSize(4)         : " + stack);
        // Output: setSize(4)         : [10, 20, null, null]
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 8: WAYS TO LOOP (inherited)
     * -------------------------------------------------------------------------
     *  SURPRISE: normal loops go from BOTTOM to TOP, not in LIFO order!
     *  To go from the top, use listIterator backwards, or pop one by one.
     */
    static void loopMethods() {
        System.out.println("\n===== 8. LOOPING =====");
        Stack<Integer> stack = new Stack<>();
        stack.addAll(Arrays.asList(10, 20, 30));

        // for-each loop: bottom to top
        System.out.print("for-each               : ");
        for (Integer n : stack) {
            System.out.print(n + " ");
        }
        System.out.println();
        // Output: for-each               : 10 20 30

        // forEach(action): same order, written with a lambda
        System.out.print("forEach(lambda)        : ");
        stack.forEach(n -> System.out.print(n + " "));
        System.out.println();
        // Output: forEach(lambda)        : 10 20 30

        // elements(): old style Enumeration. It can only read, not remove.
        System.out.print("elements()             : ");
        Enumeration<Integer> en = stack.elements();
        while (en.hasMoreElements()) {
            System.out.print(en.nextElement() + " ");
        }
        System.out.println();
        // Output: elements()             : 10 20 30

        // listIterator(size): start after the last item and walk BACKWARDS
        System.out.print("listIterator backwards : ");
        ListIterator<Integer> li = stack.listIterator(stack.size());
        while (li.hasPrevious()) {
            System.out.print(li.previous() + " ");
        }
        System.out.println();
        // Output: listIterator backwards : 30 20 10

        // stream(): filter, map, collect, etc.
        List<Integer> big = stack.stream().filter(n -> n > 10).collect(Collectors.toList());
        System.out.println("stream filter (n > 10) : " + big);
        // Output: stream filter (n > 10) : [20, 30]

        /*
         *  iterator(): the SAFE way to remove while looping.
         *  Calling stack.remove() inside a for-each loop can throw
         *  ConcurrentModificationException. it.remove() does not.
         */
        Iterator<Integer> it = stack.iterator();
        while (it.hasNext()) {
            if (it.next() == 20) {
                it.remove();
            }
        }
        System.out.println("iterator remove 20     : " + stack);
        // Output: iterator remove 20     : [10, 30]

        // pop one by one: true LIFO order, but the stack becomes EMPTY
        System.out.print("pop until empty        : ");
        while (!stack.isEmpty()) {
            System.out.print(stack.pop() + " ");
        }
        System.out.println();
        // Output: pop until empty        : 30 10
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 9: COPY AND CONVERT METHODS (inherited)
     * -------------------------------------------------------------------------
     */
    static void copyAndConvertMethods() {
        System.out.println("\n===== 9. COPY AND CONVERT METHODS =====");
        Stack<Integer> stack = new Stack<>();
        stack.addAll(Arrays.asList(10, 20, 30, 40));

        // toArray(new Integer[0]): gives an Integer[] (plain toArray() gives Object[])
        Integer[] arr = stack.toArray(new Integer[0]);
        System.out.println("toArray()       : " + Arrays.toString(arr));
        // Output: toArray()       : [10, 20, 30, 40]

        // copyInto(array): copies into an array YOU made. It must be big enough.
        Integer[] target = new Integer[4];
        stack.copyInto(target);
        System.out.println("copyInto(array) : " + Arrays.toString(target));
        // Output: copyInto(array) : [10, 20, 30, 40]

        // subList(from, to): "from" is included, "to" is NOT included.
        // It is a VIEW, not a copy: changing it also changes the stack.
        System.out.println("subList(1, 3)   : " + stack.subList(1, 3));
        // Output: subList(1, 3)   : [20, 30]

        /*
         *  clone(): makes a separate stack with the same items. Popping from
         *  the copy does not touch the original.
         *  It is a SHALLOW copy: the items themselves are shared, not copied.
         */
        @SuppressWarnings("unchecked")
        Stack<Integer> copy = (Stack<Integer>) stack.clone();
        copy.pop();
        System.out.println("clone()         : copy = " + copy + ", original = " + stack);
        // Output: clone()         : copy = [10, 20, 30], original = [10, 20, 30, 40]

        // toString(): called automatically when you print the stack
        System.out.println("toString()      : " + stack.toString());
        // Output: toString()      : [10, 20, 30, 40]
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 10: SORT AND COMPARE METHODS (inherited)
     * -------------------------------------------------------------------------
     */
    static void sortAndCompareMethods() {
        System.out.println("\n===== 10. SORT AND COMPARE METHODS =====");
        Stack<Integer> stack = new Stack<>();
        stack.addAll(Arrays.asList(30, 10, 20));

        // sort(null): natural order. The BIGGEST item ends up on the top.
        stack.sort(null);
        System.out.println("sort(null)           : " + stack + ", top = " + stack.peek());
        // Output: sort(null)           : [10, 20, 30], top = 30

        // sort(reverseOrder()): the SMALLEST item ends up on the top
        stack.sort(Collections.reverseOrder());
        System.out.println("sort(reverseOrder()) : " + stack + ", top = " + stack.peek());
        // Output: sort(reverseOrder()) : [30, 20, 10], top = 10

        // equals(): true if both have the same items in the SAME ORDER
        Stack<Integer> other = new Stack<>();
        other.addAll(Arrays.asList(30, 20, 10));
        System.out.println("equals(other)        : " + stack.equals(other));
        // Output: equals(other)        : true

        // hashCode(): equal stacks always have equal hash codes
        System.out.println("same hashCode()?     : " + (stack.hashCode() == other.hashCode()));
        // Output: same hashCode()?     : true
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 11: PRACTICAL EXAMPLES (common interview questions)
     * -------------------------------------------------------------------------
     */
    static void practicalExamples() {
        System.out.println("\n===== 11. PRACTICAL EXAMPLES =====");

        System.out.println("reverse(\"JAVA\")       : " + reverse("JAVA"));
        // Output: reverse("JAVA")       : AVAJ

        System.out.println("isBalanced(\"{[()]}\")  : " + isBalanced("{[()]}"));
        // Output: isBalanced("{[()]}")  : true

        System.out.println("isBalanced(\"{[(])}\")  : " + isBalanced("{[(])}"));
        // Output: isBalanced("{[(])}")  : false

        System.out.println("isBalanced(\"((\")      : " + isBalanced("(("));
        // Output: isBalanced("((")      : false
    }

    /*
     *  EXAMPLE A: REVERSE A STRING  ->  O(n)
     *
     *  Push all letters, then pop all letters. The last letter comes out first.
     *
     *      push J, A, V, A        pop -> A, V, A, J
     */
    static String reverse(String text) {
        Stack<Character> letters = new Stack<>();
        for (char c : text.toCharArray()) {
            letters.push(c);
        }
        StringBuilder result = new StringBuilder();
        while (!letters.isEmpty()) {
            result.append(letters.pop());
        }
        return result.toString();
    }

    /*
     *  EXAMPLE B: BALANCED BRACKETS  ->  O(n)
     *
     *  Idea: the bracket opened LAST must be closed FIRST. That is LIFO!
     *      - Opening bracket -> push it.
     *      - Closing bracket -> pop, and check that it is the matching pair.
     *      - At the end the stack must be empty (nothing left open).
     *
     *  Dry run for "{[(])}":
     *      {  push      stack = [{]
     *      [  push      stack = [{, []
     *      (  push      stack = [{, [, (]
     *      ]  pop -> (  but ] needs [  -> MISMATCH, return false
     */
    static boolean isBalanced(String text) {
        Stack<Character> open = new Stack<>();
        for (char c : text.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                open.push(c);
            } else if (c == ')' || c == ']' || c == '}') {
                if (open.isEmpty()) {
                    return false;            // closing bracket without an opening one
                }
                char last = open.pop();
                boolean match = (last == '(' && c == ')')
                        || (last == '[' && c == ']')
                        || (last == '{' && c == '}');
                if (!match) {
                    return false;
                }
            }
        }
        return open.isEmpty();               // anything left open? then not balanced
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 12: BUILD OUR OWN STACK (to understand how it works inside)
     * -------------------------------------------------------------------------
     *  We use a fixed size array and a variable "top" that holds the index of
     *  the top item.
     *
     *      top = -1            -> the stack is EMPTY
     *      top = length - 1    -> the stack is FULL
     *
     *      push : move top up first, then store       data[++top] = value
     *      pop  : read first, then move top down      return data[top--]
     */
    static class MyStack {
        private final int[] data;
        private int top = -1;             // -1 means empty

        MyStack(int capacity) {
            data = new int[capacity];
        }

        void push(int value) {
            if (top == data.length - 1) {
                System.out.println("MyStack push(" + value + ") : OVERFLOW, stack is full");
                return;
            }
            data[++top] = value;
        }

        int pop() {
            if (top == -1) {
                throw new EmptyStackException();   // UNDERFLOW
            }
            return data[top--];
        }

        int peek() {
            if (top == -1) {
                throw new EmptyStackException();
            }
            return data[top];
        }

        boolean isEmpty() {
            return top == -1;
        }
    }

    static void ownStackDemo() {
        System.out.println("\n===== 12. OUR OWN STACK =====");
        MyStack my = new MyStack(2);      // room for only 2 items
        my.push(10);
        my.push(20);
        my.push(30);                      // no room left
        // Output: MyStack push(30) : OVERFLOW, stack is full

        System.out.println("MyStack peek()   : " + my.peek());
        // Output: MyStack peek()   : 20
        System.out.println("MyStack pop()    : " + my.pop());
        // Output: MyStack pop()    : 20
        System.out.println("MyStack pop()    : " + my.pop());
        // Output: MyStack pop()    : 10
        System.out.println("MyStack isEmpty(): " + my.isEmpty());
        // Output: MyStack isEmpty(): true
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 13: THE MODERN WAY - ArrayDeque AS A STACK
     * -------------------------------------------------------------------------
     *  Same push, pop and peek. Two differences to notice:
     *      - It prints from TOP to BOTTOM (Stack prints bottom to top).
     *      - peek() on an empty deque returns null instead of an exception.
     */
    static void arrayDequeDemo() {
        System.out.println("\n===== 13. ArrayDeque AS A STACK =====");
        Deque<Integer> deque = new ArrayDeque<>();
        deque.push(10);
        deque.push(20);
        deque.push(30);
        System.out.println("After push 10, 20, 30 : " + deque);
        // Output: After push 10, 20, 30 : [30, 20, 10]
        System.out.println("pop()                 : " + deque.pop());
        // Output: pop()                 : 30
        System.out.println("peek()                : " + deque.peek());
        // Output: peek()                : 20
        deque.clear();
        System.out.println("peek() on empty       : " + deque.peek());
        // Output: peek() on empty       : null
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 14: LinkedList AS A STACK
     * -------------------------------------------------------------------------
     *  LinkedList implements the Deque interface, so it already has push, pop
     *  and peek. The TOP of the stack is the HEAD (first node) of the list.
     *
     *      push(10)  :  head -> [10]
     *      push(20)  :  head -> [20] <-> [10]
     *      push(30)  :  head -> [30] <-> [20] <-> [10]
     *                           TOP              BOTTOM
     *
     *  Why the head? Adding or removing the first node is O(1): only a few links
     *  change. No shifting and no array copying.
     *
     *      Stack method   LinkedList method   Same as
     *      ------------   -----------------   -------------
     *      push(x)        push(x)             addFirst(x)
     *      pop()          pop()               removeFirst()
     *      peek()         peek()              peekFirst()
     *      empty()        isEmpty()           size() == 0
     *
     *  GOOD : never needs to grow an array, allows null.
     *  BAD  : every item needs a node with prev and next links, so it uses more
     *         memory and is usually slower than ArrayDeque.
     */
    static void linkedListAsStackDemo() {
        System.out.println("\n===== 14. LinkedList AS A STACK =====");

        // Declared as Deque (not LinkedList) so that index methods such as get(1)
        // are hidden and nobody can break the LIFO rule with them by mistake.
        Deque<Integer> stack = new LinkedList<>();

        stack.push(10);
        stack.push(20);
        stack.push(30);
        // It prints from TOP to BOTTOM, because the top is the head
        System.out.println("After push 10, 20, 30 : " + stack);
        // Output: After push 10, 20, 30 : [30, 20, 10]

        System.out.println("peek()                : " + stack.peek());
        // Output: peek()                : 30

        System.out.println("pop()                 : returned " + stack.pop() + ", stack = " + stack);
        // Output: pop()                 : returned 30, stack = [20, 10]

        /*
         *  TRAP: add() is NOT the same as push() here!
         *      push(x) -> adds at the head = TOP
         *      add(x)  -> adds at the tail = BOTTOM
         *  In java.util.Stack both add on the top. In LinkedList and ArrayDeque
         *  they go to opposite ends. So always use push() for a stack.
         */
        stack.add(99);
        System.out.println("add(99) goes to bottom: " + stack);
        // Output: add(99) goes to bottom: [20, 10, 99]

        stack.clear();
        // peek() on empty returns null, but pop() on empty throws an exception
        System.out.println("peek() on empty       : " + stack.peek());
        // Output: peek() on empty       : null
        try {
            stack.pop();
        } catch (NoSuchElementException e) {
            System.out.println("pop() on empty        : NoSuchElementException");
        }
        // Output: pop() on empty        : NoSuchElementException
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 15: ArrayList AS A STACK
     * -------------------------------------------------------------------------
     *  ArrayList has NO push, pop or peek. We get the same behaviour by working
     *  only at the END of the list. The TOP is the LAST index: size() - 1.
     *
     *      index :    0      1      2
     *              +------+------+------+
     *              |  10  |  20  |  30  |
     *              +------+------+------+
     *               BOTTOM         TOP = size() - 1
     *
     *      Stack method   ArrayList code
     *      ------------   ------------------------------
     *      push(x)        list.add(x)
     *      pop()          list.remove(list.size() - 1)
     *      peek()         list.get(list.size() - 1)
     *      empty()        list.isEmpty()
     *
     *  WHY THE END AND NOT INDEX 0?
     *      At the end    : nothing has to shift            -> O(1)
     *      At index 0    : every item shifts by one place  -> O(n)
     *
     *  GOOD : simple, fast, allows null, not synchronized.
     *  BAD  : no push/pop names, so the code is harder to read, and anyone can
     *         still insert or remove in the middle.
     */
    static void arrayListAsStackDemo() {
        System.out.println("\n===== 15. ArrayList AS A STACK =====");
        List<Integer> list = new ArrayList<>();

        list.add(10);                      // push 10
        list.add(20);                      // push 20
        list.add(30);                      // push 30
        // It prints from BOTTOM to TOP, same as java.util.Stack
        System.out.println("After adding 10, 20, 30  : " + list);
        // Output: After adding 10, 20, 30  : [10, 20, 30]

        // peek: read the last item, don't remove it
        System.out.println("get(size - 1)    = peek  : " + list.get(list.size() - 1));
        // Output: get(size - 1)    = peek  : 30

        // pop: remove(int index) removes the last item and returns it
        Integer popped = list.remove(list.size() - 1);
        System.out.println("remove(size - 1) = pop   : returned " + popped + ", list = " + list);
        // Output: remove(size - 1) = pop   : returned 30, list = [10, 20]

        // When empty, size() - 1 is -1, which is not a valid index.
        // So always check isEmpty() before pop or peek.
        list.clear();
        try {
            list.remove(list.size() - 1);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("pop on empty             : IndexOutOfBoundsException");
        }
        // Output: pop on empty             : IndexOutOfBoundsException

        // Better way: hide the ArrayList inside a small class (see below)
        ArrayListStack<String> pages = new ArrayListStack<>();
        pages.push("Home");
        pages.push("Products");
        pages.push("Cart");
        System.out.println("ArrayListStack           : " + pages);
        // Output: ArrayListStack           : [Home, Products, Cart]
        System.out.println("Back button pressed, left: " + pages.pop());
        // Output: Back button pressed, left: Cart
        System.out.println("Now on page              : " + pages.peek());
        // Output: Now on page              : Products
    }

    /*
     *  WRAPPER CLASS: the ArrayList is private, so outside code can use only
     *  push, pop, peek and isEmpty. Nobody can touch the middle of the stack.
     *
     *  We HAVE an ArrayList inside (composition). We do not EXTEND it. Stack
     *  extends Vector, and that is why Stack exposes get, add(index) and so on.
     *
     *  <T> means it works for any type: Integer, String, etc. (generics)
     */
    static class ArrayListStack<T> {
        private final List<T> items = new ArrayList<>();

        void push(T item) {
            items.add(item);
        }

        T pop() {
            if (items.isEmpty()) {
                throw new EmptyStackException();
            }
            return items.remove(items.size() - 1);
        }

        T peek() {
            if (items.isEmpty()) {
                throw new EmptyStackException();
            }
            return items.get(items.size() - 1);
        }

        boolean isEmpty() {
            return items.isEmpty();
        }

        @Override
        public String toString() {
            return items.toString();
        }
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 16: OUR OWN STACK USING LINKED NODES
     * -------------------------------------------------------------------------
     *  In Part 12 we built a stack with a fixed array, so it could OVERFLOW.
     *  With nodes there is no fixed size: we create a new node for each push.
     *
     *      push(30):
     *          Step A: newNode.next = top      [30] -> [20] -> [10] -> null
     *          Step B: top = newNode           top is now at 30
     *
     *      pop():
     *          Step A: save top.data           30
     *          Step B: top = top.next          top is now at 20
     *
     *  This is just a singly linked list where we insert and delete only at the
     *  head. All operations are O(1).
     */
    static class LinkedStack {
        private static class Node {
            int data;
            Node next;

            Node(int data) {
                this.data = data;
            }
        }

        private Node top;                 // null means the stack is empty

        void push(int value) {
            Node newNode = new Node(value);
            newNode.next = top;           // Step A
            top = newNode;                // Step B
        }

        int pop() {
            if (top == null) {
                throw new EmptyStackException();
            }
            int value = top.data;         // Step A
            top = top.next;               // Step B
            return value;
        }

        void display() {
            Node temp = top;
            while (temp != null) {
                System.out.print(temp.data + " -> ");
                temp = temp.next;
            }
            System.out.println("null");
        }
    }

    static void linkedStackDemo() {
        System.out.println("\n===== 16. OUR OWN STACK USING LINKED NODES =====");
        LinkedStack stack = new LinkedStack();
        stack.push(10);
        stack.push(20);
        stack.push(30);
        System.out.print("After push 10, 20, 30 : ");
        stack.display();
        // Output: After push 10, 20, 30 : 30 -> 20 -> 10 -> null
        System.out.println("pop()                 : " + stack.pop());
        // Output: pop()                 : 30
        System.out.print("After pop()           : ");
        stack.display();
        // Output: After pop()           : 20 -> 10 -> null
    }

    /*
     * -------------------------------------------------------------------------
     *  PART 17: THREAD SAFE STACK - ConcurrentLinkedDeque
     * -------------------------------------------------------------------------
     *  LinkedList, ArrayList and ArrayDeque are NOT thread safe. If many threads
     *  share one stack, ConcurrentLinkedDeque is a modern choice.
     *
     *  Use pollFirst() instead of "check isEmpty(), then pop()". It does both in
     *  ONE safe step: it removes and returns the top, or returns null if empty.
     *
     *  Below, 2 threads push 1000 items each. No item is lost, so we get 2000.
     *  With a plain ArrayList the answer could be less, or it could even crash.
     */
    static void threadSafeStackDemo() {
        System.out.println("\n===== 17. THREAD SAFE STACK =====");
        Deque<Integer> stack = new ConcurrentLinkedDeque<>();

        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                stack.push(i);
            }
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        try {
            t1.join();                    // wait for both threads to finish
            t2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("Items after 2 threads : " + stack.size());
        // Output: Items after 2 threads : 2000

        stack.clear();
        System.out.println("pollFirst() on empty  : " + stack.pollFirst());
        // Output: pollFirst() on empty  : null
    }

    /*
     * -------------------------------------------------------------------------
     *  WHICH ONE SHOULD I USE AS A STACK?
     * -------------------------------------------------------------------------
     *  +-----------------------+-----------+-------+-------------+--------------+
     *  | Class                 | TOP is at | Null  | Thread safe | Print order  |
     *  |                       |           | items | (per call)  |              |
     *  +-----------------------+-----------+-------+-------------+--------------+
     *  | Stack                 | end       | Yes   | Yes         | bottom -> top|
     *  | ArrayDeque            | front     | No    | No          | top -> bottom|
     *  | LinkedList            | front     | Yes   | No          | top -> bottom|
     *  | ArrayList             | end       | Yes   | No          | bottom -> top|
     *  | ConcurrentLinkedDeque | front     | No    | Yes         | top -> bottom|
     *  +-----------------------+-----------+-------+-------------+--------------+
     *
     *      Normal case               -> ArrayDeque (best choice)
     *      Need to store null        -> LinkedList
     *      Many threads share it     -> ConcurrentLinkedDeque
     *      Old code / interviews     -> Stack
     *      ArrayList                 -> works, but better inside a wrapper class
     */
}

/*
 * =====================================================================================
 *  EXPECTED OUTPUT
 * =====================================================================================
 *  ===== 1. STACK'S OWN METHODS =====
 *  empty()       : true
 *  push(30)      : returned 30, stack = [10, 20, 30]
 *  peek()        : returned 30, stack = [10, 20, 30]
 *  search(30)    : 1
 *  search(10)    : 3
 *  search(99)    : -1
 *  pop()         : returned 30, stack = [10, 20]
 *  pop() on empty: EmptyStackException
 *
 *  ===== 2. ADD METHODS =====
 *  add(10)               : returned true, stack = [10]
 *  addElement(20)        : [10, 20]
 *  add(1, 15)            : [10, 15, 20]
 *  insertElementAt(5, 0) : [5, 10, 15, 20]
 *  addAll([30, 40])      : [5, 10, 15, 20, 30, 40]
 *  addAll(0, [1, 2])     : [1, 2, 5, 10, 15, 20, 30, 40]
 *
 *  ===== 3. READ METHODS =====
 *  get(0)         : 10
 *  elementAt(1)   : 20
 *  firstElement() : 10
 *  lastElement()  : 30
 *  get(5)         : ArrayIndexOutOfBoundsException
 *
 *  ===== 4. UPDATE METHODS =====
 *  set(1, 25)          : returned 20, stack = [10, 25, 30]
 *  setElementAt(35, 2) : [10, 25, 35]
 *  replaceAll(n * 2)   : [20, 50, 70]
 *
 *  ===== 5. REMOVE METHODS =====
 *  remove(1)              : returned 20, stack = [10, 30, 40, 50, 60, 70, 80]
 *  remove(valueOf(30))    : returned true, stack = [10, 40, 50, 60, 70, 80]
 *  removeElement(40)      : [10, 50, 60, 70, 80]
 *  removeElementAt(0)     : [50, 60, 70, 80]
 *  removeIf(n > 70)       : [50, 60, 70]
 *  removeAll([50, 99])    : [60, 70]
 *  retainAll([70, 99])    : [70]
 *  clear()                : []
 *  removeAllElements()    : []
 *
 *  ===== 6. SEARCH METHODS =====
 *  contains(30)          : true
 *  containsAll([10, 99]) : false
 *  search(20)            : 1
 *  indexOf(20)           : 1
 *  lastIndexOf(20)       : 3
 *  indexOf(20, 2)        : 3
 *  lastIndexOf(20, 2)    : 1
 *
 *  ===== 7. SIZE AND CAPACITY METHODS =====
 *  size()             : 3
 *  isEmpty()          : false
 *  capacity()         : 10
 *  After 11 items     : size = 11, capacity = 20
 *  ensureCapacity(100): capacity = 100
 *  trimToSize()       : capacity = 11
 *  setSize(2)         : [10, 20]
 *  setSize(4)         : [10, 20, null, null]
 *
 *  ===== 8. LOOPING =====
 *  for-each               : 10 20 30
 *  forEach(lambda)        : 10 20 30
 *  elements()             : 10 20 30
 *  listIterator backwards : 30 20 10
 *  stream filter (n > 10) : [20, 30]
 *  iterator remove 20     : [10, 30]
 *  pop until empty        : 30 10
 *
 *  ===== 9. COPY AND CONVERT METHODS =====
 *  toArray()       : [10, 20, 30, 40]
 *  copyInto(array) : [10, 20, 30, 40]
 *  subList(1, 3)   : [20, 30]
 *  clone()         : copy = [10, 20, 30], original = [10, 20, 30, 40]
 *  toString()      : [10, 20, 30, 40]
 *
 *  ===== 10. SORT AND COMPARE METHODS =====
 *  sort(null)           : [10, 20, 30], top = 30
 *  sort(reverseOrder()) : [30, 20, 10], top = 10
 *  equals(other)        : true
 *  same hashCode()?     : true
 *
 *  ===== 11. PRACTICAL EXAMPLES =====
 *  reverse("JAVA")       : AVAJ
 *  isBalanced("{[()]}")  : true
 *  isBalanced("{[(])}")  : false
 *  isBalanced("((")      : false
 *
 *  ===== 12. OUR OWN STACK =====
 *  MyStack push(30) : OVERFLOW, stack is full
 *  MyStack peek()   : 20
 *  MyStack pop()    : 20
 *  MyStack pop()    : 10
 *  MyStack isEmpty(): true
 *
 *  ===== 13. ArrayDeque AS A STACK =====
 *  After push 10, 20, 30 : [30, 20, 10]
 *  pop()                 : 30
 *  peek()                : 20
 *  peek() on empty       : null
 *
 *  ===== 14. LinkedList AS A STACK =====
 *  After push 10, 20, 30 : [30, 20, 10]
 *  peek()                : 30
 *  pop()                 : returned 30, stack = [20, 10]
 *  add(99) goes to bottom: [20, 10, 99]
 *  peek() on empty       : null
 *  pop() on empty        : NoSuchElementException
 *
 *  ===== 15. ArrayList AS A STACK =====
 *  After adding 10, 20, 30  : [10, 20, 30]
 *  get(size - 1)    = peek  : 30
 *  remove(size - 1) = pop   : returned 30, list = [10, 20]
 *  pop on empty             : IndexOutOfBoundsException
 *  ArrayListStack           : [Home, Products, Cart]
 *  Back button pressed, left: Cart
 *  Now on page              : Products
 *
 *  ===== 16. OUR OWN STACK USING LINKED NODES =====
 *  After push 10, 20, 30 : 30 -> 20 -> 10 -> null
 *  pop()                 : 30
 *  After pop()           : 20 -> 10 -> null
 *
 *  ===== 17. THREAD SAFE STACK =====
 *  Items after 2 threads : 2000
 *  pollFirst() on empty  : null
 *
 * =====================================================================================
 *  QUICK REVISION (REMEMBER THESE 10 LINES)
 * =====================================================================================
 *  1.  Stack = LIFO. Last in, first out. Add and remove only at the TOP.
 *  2.  Stack extends Vector, so it is a List and is synchronized.
 *  3.  Own methods: push, pop, peek, empty, search.
 *  4.  pop() removes the top, peek() only looks at it.
 *  5.  pop() or peek() on an empty stack throws EmptyStackException.
 *  6.  search() counts from the TOP starting at 1. indexOf() counts from the
 *      BOTTOM starting at 0. Both return -1 if not found.
 *  7.  remove(1) removes by INDEX. remove(Integer.valueOf(1)) removes by VALUE.
 *  8.  Loops and printing go from bottom to top, not in LIFO order.
 *  9.  Default capacity is 10 and it doubles when full.
 *  10. In new code, prefer Deque<Integer> stack = new ArrayDeque<>();
 * =====================================================================================
 *  EXTRA REVISION: OTHER CLASSES AS A STACK
 * =====================================================================================
 *  1. LinkedList : push, pop, peek work at the HEAD. add() goes to the BOTTOM!
 *  2. ArrayList  : push = add(x), pop = remove(size - 1), peek = get(size - 1).
 *  3. On empty   : LinkedList pop() -> NoSuchElementException, peek() -> null.
 *                  ArrayList -> IndexOutOfBoundsException.
 *  4. Many threads: ConcurrentLinkedDeque with push() and pollFirst().
 * =====================================================================================
 */