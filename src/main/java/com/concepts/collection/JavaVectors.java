package com.concepts.collection;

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
*/
public static void main(String[] args) {
    Vector<Integer> vector = new Vector<>();
    System.out.println(vector.capacity()); // Output: 10 -> This is default capacity of vector
    Vector<Integer> vectorOne = new Vector<>(11);
    System.out.println(vectorOne.capacity()); // Output: 11 -> We can set capacity Explicitly


}
}
