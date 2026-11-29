package com.concepts.ExecutorFramework;

import java.util.List;
import java.util.concurrent.*;

/*
 * =====================================================================================
 *                      JAVA EXECUTOR FRAMEWORK  -  HIERARCHY
 *                          (package java.util.concurrent)
 * =====================================================================================
 *
 *                              <<interface>>
 *                        +---------------------+
 *                        |      Executor       |-------->  execute(Runnable)
 *                        +---------------------+
 *                                   |
 *                                   | extends
 *                                   v
 *                              <<interface>>
 *                        +---------------------+
 *                        |   ExecutorService   |-------->  Methods: submit(), invokeAll(),
 *                        +---------------------+           invokeAny(), shutdown(),
 *                                   |                      shutdownNow(), isShutdown(),
 *                                   |                      isTerminated(), awaitTermination()
 *          +------------------------+---------------------------+
 *          |                        |                           |
 *          | implements             | implements                | extends
 *          v                        v                           v
 *        class                    class                    <<interface>>
 * +--------------------+   +------------------+   +----------------------------+
 * | ThreadPoolExecutor |   |   ForkJoinPool   |   |  ScheduledExecutorService  |
 * +--------------------+   +------------------+   +----------------------------+
 *          |                                                    |
 *          |                                                    | implements
 *          |                                                    v
 *          |                                                  class
 *          |                                     +------------------------------+
 *          +------- extends -------------------->| ScheduledThreadPoolExecutor  |
 *                                                +------------------------------+
 *                                                               |
 *                                                               v
 *                                       Schedule: schedule(), scheduleAtFixedRate(),
 *                                                 scheduleWithFixedDelay()
 *
 *  The three classes ThreadPoolExecutor, ForkJoinPool and ScheduledThreadPoolExecutor
 *  are the concrete implementations you actually create (directly, or through the
 *  Executors factory class). Executor, ExecutorService and ScheduledExecutorService are
 *  only interfaces (contracts).
 *
 *  NOTE ON THE "HIDDEN" CLASS:
 *  The video draws ThreadPoolExecutor and ForkJoinPool directly under ExecutorService.
 *  In the real JDK there is an abstract class in between:
 *
 *      ExecutorService  <--implements--  AbstractExecutorService  <--extends--  ThreadPoolExecutor
 *                                                                 <--extends--  ForkJoinPool
 *
 *  AbstractExecutorService gives default implementations of submit(), invokeAll() and
 *  invokeAny() by wrapping tasks in a FutureTask, so the subclasses only need to write
 *  execute() and the shutdown logic.
 * =====================================================================================
 */
public class ExecutorHierarchy {

    /*
     * -------------------------------------------------------------------------------
     * 1. Executor  (interface)  -  the ROOT of the hierarchy
     * -------------------------------------------------------------------------------
     * Declaration:
     *     public interface Executor {
     *         void execute(Runnable command);
     *     }
     *
     * - It has exactly ONE method: execute(Runnable).
     * - Its purpose is to separate "submitting a task" from "how the task is run"
     *   (which thread, when, pool or no pool). Your code says WHAT to run, and the
     *   Executor decides HOW to run it.
     * - execute() returns void, so you get NO result and NO Future back, and you
     *   cannot cancel the task or find out whether it finished.
     * - It has no lifecycle methods (it cannot be shut down).
     * - Because of these limits, it is rarely used on its own. ExecutorService
     *   is used in practice.
     * -------------------------------------------------------------------------------
     */
    static void executorDemo() {
        Executor executor = task -> new Thread(task).start();   // a new thread per task
        executor.execute(() ->
                System.out.println("[Executor] running on " + Thread.currentThread().getName()));
    }

    /*
     * -------------------------------------------------------------------------------
     * 2. ExecutorService  (interface)  extends Executor
     * -------------------------------------------------------------------------------
     * Adds two important things on top of Executor:
     *
     * (a) TASK SUBMISSION WITH RESULTS
     *     Future<T> submit(Callable<T> task)   -> runs the task and returns a Future holding the result
     *     Future<?> submit(Runnable task)      -> Future.get() returns null when the task is done
     *     List<Future<T>> invokeAll(tasks)     -> runs ALL tasks and waits for all of them
     *     T invokeAny(tasks)                   -> returns the result of the FIRST task that
     *                                             succeeds and cancels the rest
     *
     * (b) LIFECYCLE MANAGEMENT
     *     shutdown()            -> takes no new tasks and finishes the tasks already submitted
     *     shutdownNow()         -> tries to stop running tasks (interrupts them) and returns
     *                              the List<Runnable> of tasks that never started
     *     isShutdown()          -> true after shutdown() or shutdownNow() is called
     *     isTerminated()        -> true once all tasks have finished after a shutdown
     *     awaitTermination(t,u) -> blocks until terminated or until the timeout runs out
     *     close()               -> (Java 19+) ExecutorService is AutoCloseable, so it can
     *                              be used in try-with-resources
     *
     * Future vs Callable:
     *     Runnable -> run(), no return value, cannot throw checked exceptions
     *     Callable -> call(), returns a value, CAN throw checked exceptions
     *     Future   -> a handle to the result: get(), get(timeout), cancel(), isDone()
     *
     * IMPORTANT: always shut the service down. A pool's threads are non-daemon by default,
     * so the JVM keeps running until the pool is shut down.
     * -------------------------------------------------------------------------------
     */
    static void executorServiceDemo() throws Exception {
        ExecutorService service = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> future = service.submit(() -> 10 + 20);           // Callable
            System.out.println("[ExecutorService] submit -> " + future.get());

            List<Callable<String>> tasks = List.of(() -> "A", () -> "B", () -> "C");
            for (Future<String> f : service.invokeAll(tasks)) {
                System.out.println("[ExecutorService] invokeAll -> " + f.get());
            }
            System.out.println("[ExecutorService] invokeAny -> " + service.invokeAny(tasks));
        } finally {
            service.shutdown();
            service.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    /*
     * -------------------------------------------------------------------------------
     * 3. ThreadPoolExecutor  (class)  - the general-purpose thread pool
     * -------------------------------------------------------------------------------
     * The main ExecutorService implementation. It reuses a fixed set of worker
     * threads instead of creating a new thread for every task.
     *
     * Constructor parameters:
     *     new ThreadPoolExecutor(
     *         corePoolSize,      // threads kept alive even when idle
     *         maximumPoolSize,   // upper limit on the number of threads
     *         keepAliveTime,     // how long threads above core may stay idle before they are killed
     *         unit,              // TimeUnit for keepAliveTime
     *         workQueue,         // BlockingQueue that holds tasks waiting to run
     *         threadFactory,     // (optional) how threads are created: names, daemon, priority
     *         handler            // (optional) RejectedExecutionHandler
     *     );
     *
     * HOW A NEW TASK IS HANDLED (very common interview question):
     *     1. running threads < corePoolSize      -> create a new thread for the task
     *     2. otherwise, if the queue is not full  -> put the task in the queue
     *     3. otherwise, if threads < maximumPoolSize -> create a non-core thread
     *     4. otherwise                             -> REJECT the task (call the handler)
     *
     *     Consequence: with an UNBOUNDED queue (e.g. a LinkedBlockingQueue with no limit),
     *     step 3 is never reached, so maximumPoolSize has no effect.
     *
     * Rejection policies (RejectedExecutionHandler):
     *     AbortPolicy         -> throws RejectedExecutionException (the DEFAULT)
     *     CallerRunsPolicy    -> the submitting thread runs the task itself (natural back-pressure)
     *     DiscardPolicy       -> silently drops the task
     *     DiscardOldestPolicy -> drops the oldest task in the queue, then retries this one
     *
     * Factory shortcuts in Executors that return a ThreadPoolExecutor:
     *     newFixedThreadPool(n)     -> core = max = n, unbounded LinkedBlockingQueue
     *     newCachedThreadPool()     -> core = 0, max = Integer.MAX_VALUE, SynchronousQueue,
     *                                  60s keep-alive (good for many short tasks)
     *     newSingleThreadExecutor() -> one thread, so tasks run one at a time, in order
     *
     * Best for: independent, ordinary tasks (I/O calls, request handling, batch jobs).
     * -------------------------------------------------------------------------------
     */
    static void threadPoolExecutorDemo() throws InterruptedException {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                2,                                  // corePoolSize
                4,                                  // maximumPoolSize
                30, TimeUnit.SECONDS,               // keepAliveTime
                new ArrayBlockingQueue<>(2),        // bounded queue
                new ThreadPoolExecutor.CallerRunsPolicy());

        for (int i = 1; i <= 8; i++) {
            int id = i;
            pool.execute(() ->
                    System.out.println("[ThreadPoolExecutor] task " + id + " on "
                            + Thread.currentThread().getName()));
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
    }

    /*
     * -------------------------------------------------------------------------------
     * 4. ForkJoinPool  (class)  - a work-stealing pool for divide-and-conquer work
     * -------------------------------------------------------------------------------
     * Designed for tasks that split themselves into smaller subtasks (fork),
     * run them in parallel, then combine the results (join).
     *
     * WORK STEALING:
     *     - Every worker thread has its own double-ended queue (deque) of tasks.
     *     - A thread takes work from the HEAD of its own deque (LIFO order, which is cache-friendly).
     *     - An idle thread STEALS work from the TAIL of another thread's deque,
     *       which keeps every CPU core busy.
     *
     * Task types (both extend ForkJoinTask):
     *     RecursiveTask<V>  -> compute() returns a value     (e.g. sum of an array)
     *     RecursiveAction   -> compute() returns nothing     (e.g. sort an array in place)
     *
     * Key points:
     *     - ForkJoinPool.commonPool() is a shared pool used by parallel streams
     *       and by CompletableFuture's *Async methods when no executor is given.
     *     - By default, parallelism = number of CPU cores (common pool: cores - 1).
     *     - Executors.newWorkStealingPool() returns a ForkJoinPool.
     *     - Avoid blocking I/O inside it: it is meant for CPU-bound work.
     * -------------------------------------------------------------------------------
     */
    static class SumTask extends RecursiveTask<Long> {
        private static final int THRESHOLD = 1_000;
        private final int[] arr;
        private final int from, to;

        SumTask(int[] arr, int from, int to) {
            this.arr = arr;
            this.from = from;
            this.to = to;
        }

        @Override
        protected Long compute() {
            if (to - from <= THRESHOLD) {                // small enough -> do it directly
                long sum = 0;
                for (int i = from; i < to; i++) sum += arr[i];
                return sum;
            }
            int mid = (from + to) >>> 1;
            SumTask left = new SumTask(arr, from, mid);
            SumTask right = new SumTask(arr, mid, to);
            left.fork();                                 // run the left half asynchronously
            long rightResult = right.compute();          // compute the right half in this thread
            return left.join() + rightResult;            // wait for the left half, then combine
        }
    }

    static void forkJoinPoolDemo() {
        int[] numbers = new int[100_000];
        for (int i = 0; i < numbers.length; i++) numbers[i] = i + 1;

        ForkJoinPool pool = ForkJoinPool.commonPool();
        long total = pool.invoke(new SumTask(numbers, 0, numbers.length));
        System.out.println("[ForkJoinPool] sum 1..100000 = " + total);
    }

    /*
     * -------------------------------------------------------------------------------
     * 5. ScheduledExecutorService  (interface)  extends ExecutorService
     * -------------------------------------------------------------------------------
     * Adds the ability to run tasks AFTER A DELAY or PERIODICALLY.
     * It is the modern replacement for java.util.Timer: it uses several threads, and one
     * failing task does not kill the whole scheduler.
     *
     * Methods (each returns a ScheduledFuture, which is a Future that also has getDelay()):
     *
     *   schedule(Runnable/Callable, delay, unit)
     *        -> runs ONCE after the given delay.
     *
     *   scheduleAtFixedRate(task, initialDelay, period, unit)
     *        -> runs at a fixed RATE: start times are initialDelay, +period, +2*period, ...
     *           measured from START to START. If one run takes longer than the period,
     *           the next run starts late. Runs NEVER overlap.
     *
     *   scheduleWithFixedDelay(task, initialDelay, delay, unit)
     *        -> waits a fixed DELAY between runs, measured from the END of one run
     *           to the START of the next.
     *
     *   Timeline example (period/delay = 2s, task takes 1s):
     *       FixedRate : |run|---|run|---|run|        starts at 0s, 2s, 4s
     *       FixedDelay: |run|------|run|------|run|  starts at 0s, 3s, 6s
     *
     *   WARNING: if a periodic task throws an exception, all its future runs
     *   are cancelled SILENTLY. Catch exceptions inside periodic tasks.
     * -------------------------------------------------------------------------------
     */

    /*
     * -------------------------------------------------------------------------------
     * 6. ScheduledThreadPoolExecutor  (class)
     *        extends    ThreadPoolExecutor
     *        implements ScheduledExecutorService
     * -------------------------------------------------------------------------------
     * The concrete class behind ScheduledExecutorService. It reuses the thread-pool
     * machinery of ThreadPoolExecutor and adds scheduling.
     *
     * How it works:
     *     - Tasks are stored in an internal DelayedWorkQueue (a priority queue ordered by
     *       the time each task is due), so the task that is due soonest runs first.
     *     - The pool has a FIXED size of corePoolSize threads, and the queue is
     *       unbounded, so maximumPoolSize has no effect.
     *     - A periodic task is put back in the queue with its next due time after each run.
     *     - setRemoveOnCancelPolicy(true) removes cancelled tasks from the queue straight away.
     *
     * Factory shortcuts:
     *     Executors.newScheduledThreadPool(n)
     *     Executors.newSingleThreadScheduledExecutor()
     *
     * Common uses: heartbeats, cache refresh, retry with back-off, timeouts, periodic cleanup.
     * -------------------------------------------------------------------------------
     */
    static void scheduledDemo() throws Exception {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

        // one-shot task with a delay
        ScheduledFuture<String> once = scheduler.schedule(
                () -> "ran once after 200 ms", 200, TimeUnit.MILLISECONDS);
        System.out.println("[Scheduled] schedule -> " + once.get());

        // periodic task: fixed rate
        ScheduledFuture<?> rate = scheduler.scheduleAtFixedRate(
                () -> System.out.println("[Scheduled] fixedRate tick " + System.currentTimeMillis() % 10_000),
                0, 300, TimeUnit.MILLISECONDS);

        // periodic task: fixed delay
        ScheduledFuture<?> delay = scheduler.scheduleWithFixedDelay(
                () -> System.out.println("[Scheduled] fixedDelay tick " + System.currentTimeMillis() % 10_000),
                0, 300, TimeUnit.MILLISECONDS);

        Thread.sleep(1_000);     // let the periodic tasks run a few times
        rate.cancel(false);
        delay.cancel(false);
        scheduler.shutdown();
        scheduler.awaitTermination(5, TimeUnit.SECONDS);
    }

    /*
     * -------------------------------------------------------------------------------
     * QUICK SUMMARY
     * -------------------------------------------------------------------------------
     *  Type                         | Kind       | Key idea
     *  -----------------------------+------------+--------------------------------------
     *  Executor                     | interface  | execute(Runnable) only, fire and forget
     *  ExecutorService              | interface  | + submit/Future, invokeAll/Any, shutdown
     *  ScheduledExecutorService     | interface  | + delayed and periodic scheduling
     *  ThreadPoolExecutor           | class      | general pool: core/max/queue/rejection
     *  ForkJoinPool                 | class      | work stealing, divide and conquer, CPU-bound
     *  ScheduledThreadPoolExecutor  | class      | ThreadPoolExecutor + scheduling (DelayedWorkQueue)
     *  Executors                    | util class | factory methods that build the classes above
     * -------------------------------------------------------------------------------
     */
    public static void main(String[] args) throws Exception {
        executorDemo();
        Thread.sleep(100);
        executorServiceDemo();
        threadPoolExecutorDemo();
        forkJoinPoolDemo();
        scheduledDemo();
    }
}
