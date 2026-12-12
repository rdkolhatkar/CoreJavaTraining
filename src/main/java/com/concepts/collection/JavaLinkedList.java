package com.concepts.collection;
// ===================== ArrayList vs LinkedList (Java) =====================

// 1. INTERNAL STRUCTURE
// ArrayList  -> Backed by a resizable dynamic array (Object[]).
// LinkedList -> Backed by a doubly linked list; each node holds the
//               element plus references to the previous and next nodes.

// 2. RANDOM ACCESS: get(index) / set(index, e)
// ArrayList  -> O(1). Jumps straight to the index in the array.
// LinkedList -> O(n). Has to walk node by node (from the head or the tail,
//               whichever is closer).

// 3. ADD AT THE END: add(e)
// ArrayList  -> Amortized O(1). When the array is full it grows to about
//               1.5x its size and copies every element over (O(n) for that one call).
// LinkedList -> O(1). Links a new node after the tail.

// 4. ADD/REMOVE AT THE BEGINNING OR MIDDLE: add(index, e) / remove(index)
// ArrayList  -> O(n). Every element after that index shifts over
//               (System.arraycopy).
// LinkedList -> O(n) to find the position, then O(1) to relink the nodes.
//               Inserting or removing at the head or tail is O(1)
//               (addFirst, removeFirst, addLast, removeLast).

// 5. REMOVING WHILE ITERATING: iterator.remove()
// ArrayList  -> O(n) per removal, because the elements after it shift.
// LinkedList -> O(1) per removal, because the iterator already holds the node.

// 6. MEMORY USAGE
// ArrayList  -> Low. Stores only the elements, plus some unused spare capacity.
// LinkedList -> High. Each element is wrapped in a Node object that carries
//               2 extra references (prev and next) and its own object header.

// 7. CPU CACHE PERFORMANCE
// ArrayList  -> Very good. The elements sit next to each other in memory.
// LinkedList -> Poor. The nodes are scattered across the heap, so the CPU
//               gets more cache misses.
//               In practice ArrayList is often faster even where the
//               Big-O says LinkedList should win.

// 8. INTERFACES IMPLEMENTED
// ArrayList  -> List, RandomAccess, Cloneable, Serializable.
// LinkedList -> List, Deque, Cloneable, Serializable.
//               So LinkedList also works as a Queue or Stack
//               (offer, poll, peek, push, pop).
//               ArrayList implements RandomAccess; LinkedList does not.

// 9. NULLS, DUPLICATES AND ORDER
// Both -> Allow null and duplicates, and keep the order elements were inserted in.

// 10. THREAD SAFETY
// Both -> Not synchronized. Wrap with Collections.synchronizedList(...)
//         or use CopyOnWriteArrayList / ConcurrentLinkedDeque.
// Both -> Their iterators are fail-fast: they throw
//         ConcurrentModificationException if the list is changed during
//         iteration by anything other than the iterator itself.

// 11. INITIAL CAPACITY
// ArrayList  -> Has a capacity. You can set it with new ArrayList<>(n)
//               and call ensureCapacity() / trimToSize().
// LinkedList -> Has no concept of capacity.

// 12. WHEN TO USE WHICH
// ArrayList  -> The default choice: lots of reads, index access, iteration,
//               and adding at the end.
// LinkedList -> Frequent adds or removes at both ends (queue or deque use),
//               or many removals through an iterator.
//               For a plain queue or stack, ArrayDeque is usually better
//               than either one.

import java.util.LinkedList;

// ============================ QUICK SUMMARY ===============================
// Operation              | ArrayList        | LinkedList
// -----------------------|------------------|-------------------
// get(i) / set(i)        | O(1)             | O(n)
// add(e) at end          | O(1) amortized   | O(1)
// add/remove at start    | O(n)             | O(1)
// add/remove in middle   | O(n) shifting    | O(n) to find, O(1) to link
// iterator.remove()      | O(n)             | O(1)
// Memory per element     | Low              | High
// Implements Deque       | No               | Yes
// ==========================================================================
public class JavaLinkedList {
/*
    The LinkedList in Java is a part of the Collection framework and implements the interface. Unlike an arayList, which uses a dynamic array to store the elements,
    a LinkedList stores its elements as nodes in a doubly linked list. This provides different performance characteristics and usage scenarios compared to ArrayList.
    A LinkedList is a linear data structure where each element is separate object called node. Each node contains two parts:
    -> 1) Data : The value stored in the node.
    -> 2) Pointers : Two pointers, one pointing to the next node (next) and the other pointing to the previous node (previous)
*/
// ===================== SINGLE NODE =====================
//
//          +----------+----------+----------+
//          |   prev   |   data   |   next   |
//          +----------+----------+----------+
//
//   class Node<E> {
//       Node<E> prev;
//       E       data;
//       Node<E> next;
//   }

// ===================== LinkedList<String> list = [A, B, C, D] =====================
//
//   head (first)                                                   tail (last)
//      |                                                               |
//      v                                                               v
//   +------+---+------+    +------+---+------+    +------+---+------+    +------+---+------+
//   | null | A |  o---+--->|  o   | B |  o---+--->|  o   | C |  o---+--->|  o   | D | null |
//   +------+---+------+    +--|---+---+------+    +--|---+---+------+    +--|---+---+------+
//      ^                      |    ^                 |    ^                 |
//      |                      |    |                 |    |                 |
//      +----------------------+    +-----------------+    +-----------------+
//
//   next  ----->   forward link
//   prev  <-----   backward link

// ===================== SIMPLIFIED VIEW =====================
//
//   null <- [A] <-> [B] <-> [C] <-> [D] -> null
//            ^                       ^
//          head                    tail

// ===================== ArrayList vs LinkedList IN MEMORY =====================
//
//   ArrayList (contiguous array):
//
//     index:   0     1     2     3     4     5
//            +-----+-----+-----+-----+-----+-----+
//            |  A  |  B  |  C  |  D  |     |     |
//            +-----+-----+-----+-----+-----+-----+
//
//   LinkedList (nodes scattered across the heap):
//
//        @0x10               @0x88               @0x34               @0xF2
//     +-----------+       +-----------+       +-----------+       +-----------+
//     | prev:null |       | prev:0x10 |       | prev:0x88 |       | prev:0x34 |
//     | data: A   |       | data: B   |       | data: C   |       | data: D   |
//     | next:0x88 |       | next:0x34 |       | next:0xF2 |       | next:null |
//     +-----------+       +-----------+       +-----------+       +-----------+

// ===================== INSERT X between B and C : add(2, "X") =====================
//
//   BEFORE:
//     [A] <-> [B] <-------------> [C] <-> [D]
//
//   AFTER:
//     [A] <-> [B] <-> [X] <-> [C] <-> [D]
//
//     B.next = X      X.prev = B
//     X.next = C      C.prev = X

// ===================== REMOVE C : remove("C") =====================
//
//   BEFORE:
//     [A] <-> [B] <-> [C] <-> [D]
//
//   AFTER:
//     [A] <-> [B] <-----------> [D]          [C]  -> garbage collected
//
//     B.next = D
//     D.prev = B

    // ===================== ACCESS get(2) =====================
//
//   head
//    |
//    v
//   [A] ---> [B] ---> [C]   found
//    0        1        2
//
//   ArrayList:  array[2]  -> direct jump
public static void main(String[] args) {
    LinkedList<Integer> linkedList = new LinkedList<>();
    linkedList.add(1);
}
}


