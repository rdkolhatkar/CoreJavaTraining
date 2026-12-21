package com.concepts.collection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Vector;

public class JavaVectors {
/*
    A Vector in Java is a part of the java.util package and is one of the legacy classes in java that implements the List interface.
    It was introduced in JDK 1.0 before collection framework and is synchronized, making it thread-safe.
    Now it is a part of collection framework.
    However, due to its synchronization overhead, it is generally recommended to use other modern alternatives like ArrayList.
    In single-threaded scenarios. Despite this, vector is still useful in certain situations, particularly in multi-threaded environments where thread safety is a concern.

    Key Features of Vectors
    1) Dynamic Array: Like ArrayList, vector is a dynamic array that grows automatically when more elements are added than it's current capacity.
    2) Synchronized: All the methods in vector are synchronized, which makes it thread-safe. This means multiple threads can work on vector without the risk of corrupting the data.
                     However, this can introduce performance overhead in single-threaded environments.
    3) Legacy Class: Vector was part of java's original release and is considered a legacy class. It's generally recommended to use ArrayList in single-threaded environments
                     due to performance considerations
    4) Resizing Mechanism: When the current capacity of vector is exceeded, it doubles its size by default(or increases by a specific capacity increment if provided)
    5) Random Access: Similar to arrays and ArrayList, vector allows random access to elements, making it efficient for accessing elements using an index.

    Constructors of Vector
    1) Vector(): Creates a vector with an initial capacity of 10
    2) Vector(int initialCapacity): Creates vector with specified initial capacity
    3) Vector(int initialCapacity, int capacityIncrement): Creates a vector with an initial capacity and capacity increment(how much the vector should grow when it's capacity is exceeded).
    4) Vector(Collection<? extends E> c): Creates a vector containing the elements of the specified collection

    Internal Implementation of Vector
    -> Internally, vector uses an array to store its elements. The size of this array grows as needed when more elements are added. The default behavior is to double the size of the array when it runs out of space.
       This resizing operation is costly one, as it requires copying the old elements to the new, larger array.

    Synchronization and Performance
    -> Since vector methods are synchronized, it ensures that only one thread can access the vector at a time.
       This makes it thread-safe but can introduce performance overhead in single threaded environment because synchronization adds locking and unlocking costs.
       In modern java applications, ArrayList is generally preferred over vector when synchronization isn't required.
       For thread safe collections, the copyOnWritingArrayList or ConcurrentHashMap from the java.util.concurrent package is often recommended instead.

*/
public static void main(String[] args) {
    Vector<Integer> vector = new Vector<>();
    System.out.println(vector.capacity()); // Output: 10 -> This is default capacity of vector
    Vector<Integer> vectorOne = new Vector<>(11);
    System.out.println(vectorOne.capacity()); // Output: 11 -> We can set capacity Explicitly
    Vector<Integer> vectorTwo = new Vector<>(5, 3);// Here 5 is initial capacity and 3 is capacity increment
    vectorTwo.add(1);
    vectorTwo.add(2);
    vectorTwo.add(3);
    vectorTwo.add(4);
    vectorTwo.add(5);
    System.out.println(vectorTwo.capacity()); // Output: 5 -> This is initial capacity
    vectorTwo.add(6);
    vectorTwo.add(7);
    System.out.println(vectorTwo.capacity()); // Output: 8 -> Here capacity is incremented by 3 which is 5 + 3 = 8

    Vector<Integer> vectorThree = new Vector<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8));
    LinkedList<Integer> linkedList= new LinkedList<>();
    linkedList.add(1);
    linkedList.add(2);
    linkedList.add(3);
    Vector<Integer> vectorFour = new Vector<>(linkedList);

    // Synchronization Example
    ArrayList<Integer> arrayList = new ArrayList<>();
    Thread t1 = new Thread(
            () -> {
                for(int i = 0; i < 1000; i++){
                    arrayList.add(i);
                }
            }
    );
    Thread t2 = new Thread(
            () -> {
                for(int i = 0; i < 1000; i++){
                    arrayList.add(i);
                }
            }
    );

    t1.start();
    t2.start();

    try{
        t1.join();
        t2.join();
    } catch (Exception e) {
        throw new RuntimeException(e);
    }

    System.out.println("Size of ArrayList "+ arrayList.size()); // Output : Size of ArrayList 1558 (But here ideally we should be getting size as 2000 because there are two threads t1 and t2 and each thread is adding 1000 elements)
    // Output : Size of ArrayList 1558 -> this incorrect Output is because of thread synchronization issue.
    // As ArrayList is not synchronized, Hence this proves that ArrayList is not thread safe.
    // But vector is synchronized so if we use vector instead of ArrayList we will get Output as 2000 for vector size.
    Vector<Integer> testVector = new Vector<>();
    Thread t3 = new Thread(
            () -> {
                for(int i = 0; i < 1000; i++){
                    testVector.add(i);
                }
            }
    );
    Thread t4 = new Thread(
            () -> {
                for(int i = 0; i < 1000; i++){
                    testVector.add(i);
                }
            }
    );

    t3.start();
    t4.start();

    try{
        t3.join();
        t4.join();
    } catch (Exception e) {
        throw new RuntimeException(e);
    }

    System.out.println("Size of test Vector "+ testVector.size()); // Output : Size of test Vector 2000
}
}
