package com.concepts.collection;
/*
 * =====================================================================================
 *                      LINKED LIST IN JAVA - COMPLETE THEORY FOR FRESHERS
 * =====================================================================================
 *
 *  1. WHAT IS A LINKED LIST?
 *  -------------------------
 *  A Linked List is a LINEAR data structure. That means data is stored one after
 *  another, like a line of people.
 *
 *  But unlike an array, the elements of a linked list are NOT stored next to each
 *  other in memory. Each element can be anywhere in memory, and every element
 *  "remembers" where the next element is.
 *
 *  Real life example: a TREASURE HUNT game.
 *      - You get Clue 1. It says: "Next clue is under the sofa".
 *      - Under the sofa you find Clue 2. It says: "Next clue is in the kitchen".
 *      - In the kitchen you find Clue 3. It says: "This is the last clue. The end!"
 *
 *  The clues are scattered around the house (not side by side), but each clue
 *  tells you where the next one is. That is exactly how a linked list works.
 *
 *  Another example: a TRAIN.
 *      Engine -> Coach 1 -> Coach 2 -> Coach 3 -> (nothing)
 *  Each coach is connected (linked) to the next coach.
 *
 *
 *  2. WHY DO WE NEED A LINKED LIST? (ARRAY vs LINKED LIST)
 *  -------------------------------------------------------
 *  Array problems:
 *      a) FIXED SIZE: int[] arr = new int[5]; can hold only 5 items. If you want
 *         a 6th item, you must create a new bigger array and copy everything.
 *      b) SLOW INSERT/DELETE IN THE MIDDLE: to insert at index 0, every element
 *         must shift one place to the right. With 1 lakh elements, that is
 *         1 lakh shifts.
 *
 *  Linked List solves these:
 *      a) DYNAMIC SIZE: it grows and shrinks at runtime. Just create a new node
 *         and link it.
 *      b) EASY INSERT/DELETE: you only change a few links (pointers). No shifting.
 *
 *  But the Linked List has its own disadvantages:
 *      a) NO DIRECT ACCESS: in an array, arr[500] is instant. In a linked list,
 *         to reach the 500th element you must start from the first and walk
 *         one by one, 500 steps.
 *      b) EXTRA MEMORY: every node stores the data plus the address of the next
 *         node.
 *
 *      +----------------------+--------------------+-------------------------+
 *      | Feature              | Array              | Linked List             |
 *      +----------------------+--------------------+-------------------------+
 *      | Size                 | Fixed              | Dynamic (grows/shrinks) |
 *      | Memory               | Continuous block   | Scattered anywhere      |
 *      | Access by index      | Fast  O(1)         | Slow  O(n)              |
 *      | Insert at beginning  | Slow  O(n)         | Fast  O(1)              |
 *      | Delete at beginning  | Slow  O(n)         | Fast  O(1)              |
 *      | Extra memory         | No                 | Yes (for the links)     |
 *      +----------------------+--------------------+-------------------------+
 *
 *      (O(1) means "takes the same time no matter how big the list is".
 *       O(n) means "time grows as the number of elements (n) grows".)
 *
 *
 *  3. WHAT IS A NODE?
 *  ------------------
 *  A NODE is a single box (single element) of the linked list.
 *  Every node has TWO parts:
 *
 *      1) DATA : the actual value we want to store (for example 10, "Ravi", etc.)
 *      2) NEXT : a reference (pointer) to the next node in the list.
 *
 *      Picture of ONE node:
 *
 *              +--------+--------+
 *              |  DATA  |  NEXT  |
 *              |   10   |   ---------->  (points to the next node)
 *              +--------+--------+
 *
 *  In Java, a node is simply a CLASS:
 *
 *      class Node {
 *          int data;      // part 1: the value
 *          Node next;     // part 2: address of the next node
 *      }
 *
 *  Notice: "next" is of type Node itself. A Node holds a reference to another
 *  Node. This is called a SELF-REFERENTIAL class.
 *
 *
 *  4. WHAT IS A POINTER? (AND HOW IT WORKS IN JAVA)
 *  ------------------------------------------------
 *  A POINTER is a variable that stores the MEMORY ADDRESS of something,
 *  instead of storing the thing itself.
 *
 *  Example: your friend's house address written on a paper is NOT the house.
 *  It just tells you WHERE the house is. That paper is a "pointer" to the house.
 *
 *  IMPORTANT FOR JAVA:
 *      - Java does NOT have pointers like C/C++ (no *, no &, no address maths).
 *      - Instead, Java has REFERENCES. A reference works like a safe pointer.
 *      - When you write:   Node n = new Node();
 *        "n" does not contain the object. "n" contains a REFERENCE (address)
 *        to the object, which lives in the HEAP memory.
 *
 *  So when we say "pointer" in a Java linked list, we mean the "next" reference
 *  variable inside a node.
 *
 *
 *  5. WHAT IS HEAD?
 *  ----------------
 *  HEAD is a reference that always points to the FIRST node of the list.
 *  It is the ENTRY DOOR of the linked list.
 *      - If you lose the head, you lose the entire list, because there is no
 *        other way to reach the nodes.
 *      - If head == null, the list is EMPTY.
 *
 *
 *  6. WHAT IS TAIL?
 *  ----------------
 *  TAIL is the LAST node of the list. Its "next" is always NULL, because there
 *  is no node after it. (Some implementations also keep a separate "tail"
 *  reference to add elements at the end quickly.)
 *
 *
 *  7. WHAT IS NULL?
 *  ----------------
 *  null means "points to nothing". When a node's next is null, it means
 *  "this is the end of the list, stop here".
 *
 *
 *  8. FULL PICTURE OF A LINKED LIST WITH 4 NODES: 10, 20, 30, 40
 *  -------------------------------------------------------------
 *
 *     head
 *      |
 *      v
 *   +----+----+     +----+----+     +----+----+     +----+------+
 *   | 10 |  -------> | 20 |  -------> | 30 |  -------> | 40 | null |
 *   +----+----+     +----+----+     +----+----+     +----+------+
 *    Node 1           Node 2           Node 3           Node 4 (TAIL)
 *    addr:100         addr:540         addr:220         addr:880
 *
 *   The addresses (100, 540, 220, 880) are random. The nodes are NOT side by
 *   side in memory. Only the "next" links keep them in order.
 *
 *   Node 1's next stores 540 (address of Node 2)
 *   Node 2's next stores 220 (address of Node 3)
 *   Node 3's next stores 880 (address of Node 4)
 *   Node 4's next stores null (end of list)
 *
 *
 *  9. WHAT IS TRAVERSAL?
 *  ---------------------
 *  TRAVERSAL means visiting every node one by one, from head to the end.
 *  We use a temporary reference (usually called "temp" or "current") so that
 *  we do NOT move the head itself:
 *
 *      Node temp = head;           // start at the first node
 *      while (temp != null) {      // keep going till the end
 *          print(temp.data);       // do work with the node
 *          temp = temp.next;       // jump to the next node
 *      }
 *
 *  "temp = temp.next" is the MOST IMPORTANT line in linked lists.
 *  It means: "move my finger from this node to the next node".
 *
 *
 *  10. TYPES OF LINKED LIST
 *  ------------------------
 *  a) SINGLY LINKED LIST
 *     Each node has data + next. You can move only FORWARD.
 *         head -> [10|*] -> [20|*] -> [30|null]
 *
 *  b) DOUBLY LINKED LIST
 *     Each node has prev + data + next. You can move FORWARD and BACKWARD.
 *         null <- [*|10|*] <-> [*|20|*] <-> [*|30|*] -> null
 *     Example: browser Back and Forward buttons.
 *
 *  c) CIRCULAR LINKED LIST
 *     The last node's next points back to the FIRST node, not to null.
 *         head -> [10|*] -> [20|*] -> [30|*] --+
 *                  ^                            |
 *                  +----------------------------+
 *     Example: players taking turns in a game (after the last player,
 *     the first player plays again).
 *
 *
 *  11. COMMON OPERATIONS AND THEIR TIME
 *  ------------------------------------
 *      Insert at beginning ......... O(1)  (just change head)
 *      Insert at end ............... O(n)  (walk to the last node first)
 *      Insert at a position ........ O(n)
 *      Delete first node ........... O(1)
 *      Delete by value ............. O(n)
 *      Search ...................... O(n)
 *      Get element by index ........ O(n)
 *
 *
 *  12. WHERE ARE LINKED LISTS USED IN REAL LIFE?
 *  ---------------------------------------------
 *      - Music playlist (next song / previous song)
 *      - Browser history (back / forward)
 *      - Undo / Redo in editors
 *      - Building other data structures like Stack, Queue, HashMap buckets
 *
 *  Below, we BUILD our own Singly Linked List from scratch, step by step.
 *  At the end, we also see Java's ready-made java.util.LinkedList class.
 * =====================================================================================
 */

import java.util.LinkedList;

public class LinkedListTheory {

    /*
     * -------------------------------------------------------------------------
     *  STEP 1: THE NODE CLASS
     * -------------------------------------------------------------------------
     *  This is the "box" of our linked list.
     *
     *      +--------+--------+
     *      |  data  |  next  |
     *      +--------+--------+
     *
     *  - data : stores the value
     *  - next : stores the reference (address) of the next Node
     *
     *  When a new node is created, next is null by default, because it is not
     *  linked to anything yet.
     *
     *  "static" is used here only because this class is inside another class
     *  and we want to create Node objects from the static main() method.
     */
    static class Node {
        int data;      // the actual value
        Node next;     // pointer (reference) to the next node

        Node(int data) {
            this.data = data;
            this.next = null;   // a fresh node points to nothing
        }
    }

    /*
     * -------------------------------------------------------------------------
     *  STEP 2: THE LINKED LIST CLASS
     * -------------------------------------------------------------------------
     *  It only needs to remember the HEAD (first node). From the head we can
     *  reach every other node by following the "next" links.
     *
     *  We also keep a "size" counter so we don't have to count every time.
     */
    static class MyLinkedList {
        Node head;      // first node of the list (null means list is empty)
        int size;       // number of nodes

        /*
         * ---------------------------------------------------------------------
         *  OPERATION: INSERT AT BEGINNING  ->  O(1)
         * ---------------------------------------------------------------------
         *  Example: list is  10 -> 20 -> null  and we want to add 5 at the front.
         *
         *  Step A: create the new node
         *              [5|null]
         *
         *  Step B: new node's next = current head
         *              [5|*] -> 10 -> 20 -> null
         *
         *  Step C: move head to the new node
         *      head -> [5|*] -> 10 -> 20 -> null
         *
         *  ORDER MATTERS: if we did Step C before Step B, we would lose the
         *  old list (no one would be pointing to 10 anymore).
         */
        void insertAtBeginning(int value) {
            Node newNode = new Node(value);   // Step A
            newNode.next = head;              // Step B
            head = newNode;                   // Step C
            size++;
        }

        /*
         * ---------------------------------------------------------------------
         *  OPERATION: INSERT AT END  ->  O(n)
         * ---------------------------------------------------------------------
         *  Example: list is  10 -> 20 -> null  and we want to add 30 at the end.
         *
         *  Case 1: list is empty (head == null)
         *          -> the new node simply becomes the head.
         *
         *  Case 2: list is not empty
         *          -> walk with "temp" until temp.next == null
         *             (that means temp is standing on the LAST node)
         *          -> attach the new node: temp.next = newNode
         *
         *      temp starts at 10 : 10.next is 20 (not null), move ahead
         *      temp is now at 20 : 20.next is null -> STOP, this is the last
         *      20.next = [30|null]
         *
         *      Result: 10 -> 20 -> 30 -> null
         */
        void insertAtEnd(int value) {
            Node newNode = new Node(value);

            if (head == null) {          // Case 1: empty list
                head = newNode;
                size++;
                return;
            }

            Node temp = head;            // Case 2: start from first node
            while (temp.next != null) {  // stop at the LAST node
                temp = temp.next;        // move one step forward
            }
            temp.next = newNode;         // link last node to the new node
            size++;
        }

        /*
         * ---------------------------------------------------------------------
         *  OPERATION: INSERT AT A GIVEN POSITION (index starts from 0)  ->  O(n)
         * ---------------------------------------------------------------------
         *  Example: list is  10 -> 20 -> 40 -> null
         *           insert 30 at index 2
         *
         *  We must stop at the node JUST BEFORE index 2, which is index 1 (20).
         *
         *      prev = 20
         *      newNode.next = prev.next     ->  [30] -> 40
         *      prev.next    = newNode       ->  20 -> [30]
         *
         *      Result: 10 -> 20 -> 30 -> 40 -> null
         *
         *  Again, the ORDER of the two link lines is important. If we first
         *  do prev.next = newNode, we lose the link to 40.
         */
        void insertAtPosition(int index, int value) {
            if (index < 0 || index > size) {
                System.out.println("Invalid position: " + index);
                return;
            }
            if (index == 0) {                 // front of list
                insertAtBeginning(value);
                return;
            }

            Node newNode = new Node(value);
            Node prev = head;
            for (int i = 0; i < index - 1; i++) {   // go to node before index
                prev = prev.next;
            }
            newNode.next = prev.next;   // new node points to the rest of list
            prev.next = newNode;        // previous node points to new node
            size++;
        }

        /*
         * ---------------------------------------------------------------------
         *  OPERATION: DELETE FIRST NODE  ->  O(1)
         * ---------------------------------------------------------------------
         *  Example:  head -> 10 -> 20 -> 30 -> null
         *
         *  Just move head one step ahead:  head = head.next
         *
         *            head -> 20 -> 30 -> null
         *
         *  What happens to node 10? Nobody points to it anymore, so Java's
         *  GARBAGE COLLECTOR automatically frees its memory. (In C/C++ we
         *  would have to free it ourselves.)
         */
        void deleteFirst() {
            if (head == null) {
                System.out.println("List is empty, nothing to delete");
                return;
            }
            head = head.next;
            size--;
        }

        /*
         * ---------------------------------------------------------------------
         *  OPERATION: DELETE BY VALUE  ->  O(n)
         * ---------------------------------------------------------------------
         *  Example: list is  10 -> 20 -> 30 -> null,  delete 20
         *
         *  Idea: find the node BEFORE 20 (that is 10), then SKIP 20:
         *
         *      10.next = 10.next.next      (10 now points to 30)
         *
         *      Before:  10 -> 20 -> 30 -> null
         *      After :  10 ---------> 30 -> null      (20 is skipped/removed)
         *
         *  Special case: if the value is in the head node itself, just move
         *  the head (same as deleteFirst).
         */
        void deleteByValue(int value) {
            if (head == null) {
                System.out.println("List is empty");
                return;
            }
            if (head.data == value) {          // value is in the first node
                head = head.next;
                size--;
                return;
            }

            Node temp = head;
            // look one step ahead: is the NEXT node the one to delete?
            while (temp.next != null && temp.next.data != value) {
                temp = temp.next;
            }

            if (temp.next == null) {           // reached end, not found
                System.out.println(value + " not found in list");
            } else {
                temp.next = temp.next.next;    // skip the node
                size--;
            }
        }

        /*
         * ---------------------------------------------------------------------
         *  OPERATION: SEARCH  ->  O(n)
         * ---------------------------------------------------------------------
         *  Walk node by node and compare the data. Return the index if found,
         *  otherwise return -1.
         */
        int search(int value) {
            Node temp = head;
            int index = 0;
            while (temp != null) {
                if (temp.data == value) {
                    return index;
                }
                temp = temp.next;
                index++;
            }
            return -1;   // not found
        }

        /*
         * ---------------------------------------------------------------------
         *  OPERATION: REVERSE THE LIST  ->  O(n)   (very common interview question)
         * ---------------------------------------------------------------------
         *  Example: 10 -> 20 -> 30 -> null   becomes   30 -> 20 -> 10 -> null
         *
         *  We use 3 references:
         *      prev    : the node behind (starts as null)
         *      current : the node we are working on (starts at head)
         *      next    : saves the node ahead, so we don't lose the rest
         *
         *  For each node we turn its arrow BACKWARDS:
         *
         *      next = current.next;     // 1. remember what comes next
         *      current.next = prev;     // 2. reverse the arrow
         *      prev = current;          // 3. move prev forward
         *      current = next;          // 4. move current forward
         *
         *  Dry run:
         *      Start : prev=null, current=10
         *      Round1: 10 -> null           prev=10, current=20
         *      Round2: 20 -> 10 -> null     prev=20, current=30
         *      Round3: 30 -> 20 -> 10 -> null   prev=30, current=null (stop)
         *      Finally: head = prev (30)
         */
        void reverse() {
            Node prev = null;
            Node current = head;
            Node next;

            while (current != null) {
                next = current.next;
                current.next = prev;
                prev = current;
                current = next;
            }
            head = prev;
        }

        /*
         * ---------------------------------------------------------------------
         *  OPERATION: DISPLAY (TRAVERSAL)  ->  O(n)
         * ---------------------------------------------------------------------
         *  We use "temp" and NOT "head" for moving. If we moved head itself,
         *  after printing, head would be null and the whole list would be lost.
         */
        void display() {
            if (head == null) {
                System.out.println("List is empty");
                return;
            }
            Node temp = head;
            while (temp != null) {
                System.out.print(temp.data + " -> ");
                temp = temp.next;
            }
            System.out.println("null");
        }
    }

    /*
     * -------------------------------------------------------------------------
     *  MAIN METHOD: LET'S TEST EVERYTHING
     * -------------------------------------------------------------------------
     */
    public static void main(String[] args) {

        System.out.println("===== OUR OWN LINKED LIST =====");
        MyLinkedList list = new MyLinkedList();

        list.insertAtEnd(10);            // 10 -> null
        list.insertAtEnd(20);            // 10 -> 20 -> null
        list.insertAtEnd(40);            // 10 -> 20 -> 40 -> null
        System.out.print("After insertAtEnd(10, 20, 40): ");
        list.display();

        list.insertAtBeginning(5);       // 5 -> 10 -> 20 -> 40 -> null
        System.out.print("After insertAtBeginning(5):    ");
        list.display();

        list.insertAtPosition(3, 30);    // 5 -> 10 -> 20 -> 30 -> 40 -> null
        System.out.print("After insertAtPosition(3, 30): ");
        list.display();

        System.out.println("Size of list: " + list.size);
        System.out.println("Index of 30 : " + list.search(30));
        System.out.println("Index of 99 : " + list.search(99) + " (means not found)");

        list.deleteFirst();              // 10 -> 20 -> 30 -> 40 -> null
        System.out.print("After deleteFirst():           ");
        list.display();

        list.deleteByValue(30);          // 10 -> 20 -> 40 -> null
        System.out.print("After deleteByValue(30):       ");
        list.display();

        list.reverse();                  // 40 -> 20 -> 10 -> null
        System.out.print("After reverse():               ");
        list.display();

        /*
         * ---------------------------------------------------------------------
         *  JAVA'S BUILT-IN LinkedList (java.util.LinkedList)
         * ---------------------------------------------------------------------
         *  In real projects you usually don't write your own linked list.
         *  Java already gives us one in the Collections Framework.
         *
         *  Facts to remember:
         *      - java.util.LinkedList is a DOUBLY linked list internally
         *        (each node has prev and next).
         *      - It implements List and Deque interfaces, so it can be used
         *        as a list, a queue, or a stack.
         *      - It allows duplicates and null values.
         *      - It is NOT synchronized (not thread-safe by default).
         *      - It works with objects, so we use Integer, not int (generics).
         *
         *  When to use LinkedList vs ArrayList?
         *      - Lots of add/remove at the start or middle  -> LinkedList
         *      - Lots of get(index) / random access          -> ArrayList
         */
        System.out.println("\n===== JAVA BUILT-IN LinkedList =====");
        LinkedList<Integer> javaList = new LinkedList<>();

        javaList.add(10);           // add at end
        javaList.add(20);
        javaList.add(30);
        javaList.addFirst(5);       // add at beginning
        javaList.addLast(40);       // add at end
        javaList.add(2, 15);        // add 15 at index 2
        System.out.println("List          : " + javaList);

        System.out.println("First element : " + javaList.getFirst());
        System.out.println("Last element  : " + javaList.getLast());
        System.out.println("Element at 3  : " + javaList.get(3));
        System.out.println("Contains 20?  : " + javaList.contains(20));

        javaList.removeFirst();     // remove 5
        javaList.removeLast();      // remove 40
        javaList.remove(Integer.valueOf(15));   // remove by value
        System.out.println("After removes : " + javaList);
        System.out.println("Size          : " + javaList.size());
    }
}

/*
 * =====================================================================================
 *  EXPECTED OUTPUT
 * =====================================================================================
 *  ===== OUR OWN LINKED LIST =====
 *  After insertAtEnd(10, 20, 40): 10 -> 20 -> 40 -> null
 *  After insertAtBeginning(5):    5 -> 10 -> 20 -> 40 -> null
 *  After insertAtPosition(3, 30): 5 -> 10 -> 20 -> 30 -> 40 -> null
 *  Size of list: 5
 *  Index of 30 : 3
 *  Index of 99 : -1 (means not found)
 *  After deleteFirst():           10 -> 20 -> 30 -> 40 -> null
 *  After deleteByValue(30):       10 -> 20 -> 40 -> null
 *  After reverse():               40 -> 20 -> 10 -> null
 *
 *  ===== JAVA BUILT-IN LinkedList =====
 *  List          : [5, 10, 15, 20, 30, 40]
 *  First element : 5
 *  Last element  : 40
 *  Element at 3  : 20
 *  Contains 20?  : true
 *  After removes : [10, 20, 30]
 *  Size          : 3
 *
 * =====================================================================================
 *  QUICK REVISION (REMEMBER THESE 8 LINES)
 * =====================================================================================
 *  1. Linked List = chain of nodes connected by links.
 *  2. Node = data + next (reference to next node).
 *  3. Pointer = stores an address. In Java we call it a "reference".
 *  4. Head = first node. Lose the head, lose the list.
 *  5. Last node's next = null. That marks the end.
 *  6. Always traverse with a temp variable, never by moving head.
 *  7. Insert/delete at beginning is O(1); access by index is O(n).
 *  8. Types: Singly, Doubly, Circular. java.util.LinkedList is Doubly.
 * =====================================================================================
 */
