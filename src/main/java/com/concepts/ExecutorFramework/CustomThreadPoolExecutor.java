package com.concepts.ExecutorFramework;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class CustomThreadPoolExecutor {
// Thread pools are configurable engines which contains worker threads, ques for holding extra request and rules
/*
Thread Pool Configuration rules :
-> 1) If current threads/workers are less than current/core pool size then create a thread and execute the task.
-> 2) If current threads/workers are greater than current/core pool size then if Que/ThreadQue/WaitingQue has space then put tasks in que.
-> 3) If current threads/workers are greater than current/core pool size and Que/ThreadQue/WaitingQue has no space then check if current threads are less than maximum limit or upper limit of core pool size.
      If remaining current threads/workers are less than maximum limit or upper limit of core pool size then we will utilize upper limit of core pool size and create a new worker thread from it.
      Important Note: New worker thread will pull the first adjacent uppermost task from the que and remaining tasks in que will shift one cell ahead. It will create the vacancy in the last cell of que and new task will occupy that place.
-> 4) If current threads/workers are greater than maximum limit or upper limit of core pool size then reject the task
*/
/*
Types of Que in ThreadPool:
-> 1) There are two types of Ques first is "ArrayBlockingQue" and Second is "LinkedBlockingQue"
-> 2) "ArrayBlockingQue" is of fixed size and it uses ArrayList internally
-> 3) "LinkedBlockingQue" is of variable size and it uses LinkedList internally, It can scale up to infinite size

Types of Thread Pools:
A) Fixed Thread pool:
-> It uses ThreadPoolExecutor internally and configures fixed number of threads plus an unbounded que.
-> This causes memory issues
B) Catched Thread Pool:
-> It uses ThreadPoolExecutor internally and configures unlimited threads and no que
-> Here threads are created on demand and it's default keep alive time is of 60 seconds.
-> It consumes high memory
C) Single Thread pool:
-> It has only one thread present inside it and it uses que. All tasks are done by one thread only.
-> It makes our tasks serializable.
D) Scheduled Thread Pool:
-> This thread pool schedules tasks to run in future.
-> It can schedule tasks at specific time in future and with specific fixed rate

Thread Rejection Policy:
-> 1) Abort Policy: In this policy if a task is rejected then we throw an exception called rejected execution exception.
-> 2) Discard Policy: This policy tell the compiler to silently discard the task (It is dangerous because we will not able to identify whether our task is performed or not)
-> 3) Discard Oldest: This policy tell to discard the oldest task from our Que and insert new task at that blank space. (Most widely used policy)
*/
public static void main(String[] args) {
    ThreadPoolExecutor executor = new ThreadPoolExecutor(
            2,
            5,
            10,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(2)
    );

    for(int i = 1; i<=10; i++){
        int taskId = i;
        executor.execute(() -> {
            System.out.println("Task " + taskId + " is performed by " + Thread.currentThread().getName());
        });
        try{
            Thread.sleep(2000);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
/*

*/
    executor.shutdown();
}
}
