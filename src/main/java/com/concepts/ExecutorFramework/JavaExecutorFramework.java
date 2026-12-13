package com.concepts.ExecutorFramework;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class JavaExecutorFramework {
    public static void main(String[] args) throws ExecutionException {
        // Perform a Task using Executor Framework

        // Create an Object of ExecutorService Interface using Executors utility class which implements ExecutorService
        // Number of Threads present in the newFixedThreadPool is two which are our workers
        ExecutorService executorService = Executors.newFixedThreadPool(2);
        // Total number of unassigned tasks we have are 5
        for(int i = 1; i<=5; i++){
            int taskId = i;
            executorService.execute(
                    () -> {
                        System.out.println("Task "+ taskId + " is Performed By "+ Thread.currentThread().getName());
                    }
            );
        }
        // Inside the .execute() method we have to pass the object of Runnable because it accepts Runnable interface as arguments
        // Similarly .submit method accepts the Callable interface. The only difference is Callable interface returns something while Runnable does not.
        // As executor returns synchronous data we cannot store the returned value inside normal data types like Integer, String etc. To store the data from the Executor we have to use the Special Datatype called "Future<>"
        // Example:; Future<Integer> f1 = executor.submit(() -> 1);
        // To extract the output we have to use the get() method. Example: f1.get();
        // Shutting Down the Executor to save the memory
        Future<Integer> f1 = executorService.submit(() -> 10);
        try {
            System.out.println(f1.get());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // All Runnable exceptions are lost exceptions but All Callable exceptions are not lost exceptions
        try{
            executorService.execute(
                    () -> {
//                        int i = 10 / 0;
                    }
            );
        } catch (Exception e) {
            System.out.println("Caught Execute Exception is : "+ e.getMessage());
            // Here inside the try block we have ten divided by zero which will throw exception but that we cannot store as exception message in catch block
        }
        try{
            Future<Integer> j1 = executorService.submit(
                    () -> {
                        return(10 / 0);
                    }
            );
            System.out.println(j1.get());
        } catch (Exception e) {
            System.out.println("Caught Future Exception is : "+ e.getMessage());
            // Here inside the try block we have ten divided by zero which will throw exception but that we can store as exception message in catch block with submit method
            // We can catch the Exceptions thrown by .submit() method but we cannot catch exceptions thrown by .execute() method because the exceptions thrown by .execute() are present in different thread.
            // To handle the Exceptions thrown by .execute() method we have to use different approach using "ThreadFactory"
        }

        executorService.shutdown();
        // executorService.shutdownNow(); -> immediately terminates all threads unlike shutdown method which waits till all threads are finished with their tasks


    }

}
