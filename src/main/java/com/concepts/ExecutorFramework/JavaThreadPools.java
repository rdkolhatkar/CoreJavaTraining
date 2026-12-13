package com.concepts.ExecutorFramework;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
public class JavaThreadPools {
/**
 * =====================================================================================
 *  JavaThreadPools : how java.util.concurrent.ThreadPoolExecutor works internally
 * =====================================================================================
 *
 *  1. THE BIG PICTURE
 *  ------------------
 *  A ThreadPoolExecutor has three main parts:
 *    a) a set of WORKER threads (HashSet<Worker> workers), split into
 *         - "core" threads   : kept alive even when idle (up to corePoolSize)
 *         - "extra" threads  : created only when the queue is full, up to
 *                              maximumPoolSize, and killed after keepAliveTime idle
 *    b) a BlockingQueue<Runnable> workQueue that holds tasks waiting for a free worker
 *    c) a RejectedExecutionHandler that decides what happens when it cannot accept a task
 *
 *                               execute(task)
 *                                    |
 *                                    v
 *              +-------------------------------------------+
 *              | STEP 1: workers < corePoolSize ?          |--- YES ---> addWorker(task, core=true)
 *              +-------------------------------------------+             new thread runs task directly
 *                                    | NO
 *                                    v
 *              +-------------------------------------------+
 *              | STEP 2: workQueue.offer(task) succeeds ?  |--- YES ---> task waits in the queue
 *              +-------------------------------------------+             (an idle worker picks it up)
 *                                    | NO (queue full)
 *                                    v
 *              +-------------------------------------------+
 *              | STEP 3: workers < maximumPoolSize ?       |--- YES ---> addWorker(task, core=false)
 *              +-------------------------------------------+             extra thread runs task directly
 *                                    | NO
 *                                    v
 *                     RejectedExecutionHandler.rejectedExecution()
 *                  (AbortPolicy | CallerRunsPolicy | DiscardPolicy |
 *                   DiscardOldestPolicy | your own handler)
 *
 *
 *     Producer threads                 ThreadPoolExecutor
 *   +-----------------+    +-----------------------------------------------------+
 *   | main thread     |    |   workQueue (BlockingQueue)                          |
 *   |  execute(T1..Tn)|--->|   +----+----+----+                                   |
 *   +-----------------+    |   | T3 | T4 | .. |  <-- tasks waiting                 |
 *                          |   +----+----+----+                                   |
 *                          |        |  take() / poll(keepAlive)                   |
 *                          |        v                                             |
 *                          |   +----------+ +----------+ +----------+ +---------+ |
 *                          |   | Worker 1 | | Worker 2 | | Worker 3 | | Worker 4| |
 *                          |   | (core)   | | (core)   | | (extra)  | | (extra) | |
 *                          |   +----------+ +----------+ +----------+ +---------+ |
 *                          |     each Worker loops: runWorker() -> getTask()       |
 *                          +-----------------------------------------------------+
 *
 *
 *  2. THE "ctl" FIELD : ONE ATOMIC INTEGER, TWO PIECES OF STATE
 *  -----------------------------------------------------------
 *  private final AtomicInteger ctl = new AtomicInteger(ctlOf(RUNNING, 0));
 *
 *       31 30 29 | 28 ............................................ 0
 *      [ runState ][                workerCount                    ]
 *        3 bits                       29 bits (max ~536 million)
 *
 *  Packing both into one int lets the pool check "am I RUNNING and how many workers
 *  do I have?" and update them together with a single compareAndSet, with no lock.
 *
 *  Run states (lifecycle only moves forward):
 *    RUNNING    : accepts new tasks and processes queued tasks
 *    SHUTDOWN   : shutdown() called -> no new tasks, but queued tasks still finish
 *    STOP       : shutdownNow() called -> no new tasks, queue drained, workers interrupted
 *    TIDYING    : all workers gone, queue empty -> terminated() hook is about to run
 *    TERMINATED : terminated() has finished; awaitTermination() returns
 *
 *    RUNNING --shutdown()--> SHUTDOWN --(queue & pool empty)--> TIDYING --> TERMINATED
 *       \                       |                                  ^
 *        \--shutdownNow()-->  STOP --------(pool empty)------------/
 *
 *
 *  3. THE WORKER CLASS
 *  -------------------
 *  private final class Worker extends AbstractQueuedSynchronizer implements Runnable {
 *      final Thread thread;      // the real OS thread, made by the ThreadFactory
 *      Runnable firstTask;       // task given at creation (may be null)
 *      volatile long completedTasks;
 *  }
 *  - A Worker IS the Runnable that its own thread runs: thread = factory.newThread(this)
 *  - It extends AQS as a simple non-reentrant lock. A worker holds the lock while it
 *    runs a task, so shutdown() can tell idle workers (lock free -> safe to interrupt)
 *    from busy ones (lock held -> leave alone).
 *
 *
 *  4. THE WORKER LOOP : runWorker() + getTask()
 *  --------------------------------------------
 *    runWorker(w):
 *        task = w.firstTask
 *        while (task != null || (task = getTask()) != null) {
 *            w.lock()
 *            beforeExecute(thread, task)     // overridable hook
 *            task.run()                      // YOUR code runs here
 *            afterExecute(task, exception)   // overridable hook
 *            w.unlock()
 *        }
 *        processWorkerExit(w)                // getTask() returned null -> thread dies
 *
 *    getTask():
 *        timed = allowCoreThreadTimeOut || workerCount > corePoolSize
 *        task  = timed ? workQueue.poll(keepAliveTime)   // extra thread: wait limited time
 *                      : workQueue.take()                // core thread: wait forever
 *        if timed and poll() returned null -> return null -> thread exits (pool shrinks)
 *
 *  So threads are NOT tied to a task. A thread is reused: it keeps pulling tasks from
 *  the queue until getTask() returns null. That reuse is the whole point of a pool.
 *
 *
 *  5. A COMMON SURPRISE
 *  --------------------
 *  Extra threads (above core) are created ONLY when the queue is FULL.
 *  With an unbounded queue (new LinkedBlockingQueue<>()), the queue is never full, so
 *  the pool never grows past corePoolSize and maximumPoolSize is ignored.
 *  That is what Executors.newFixedThreadPool(n) does (core = max = n, unbounded queue).
 *
 * =====================================================================================
 *  THE DEMO BELOW
 *    corePoolSize = 2, maximumPoolSize = 4, queue capacity = 2, keepAlive = 2 seconds
 *    Submitting 7 slow tasks hits every branch of execute():
 *      Task-1, Task-2 -> STEP 1 (core threads)
 *      Task-3, Task-4 -> STEP 2 (queued)
 *      Task-5, Task-6 -> STEP 3 (extra threads)
 *      Task-7         -> REJECTED
 * =====================================================================================
 */

    /** Start time, so every log line can show elapsed milliseconds. */
    private static final long START = System.currentTimeMillis();

    /** Thread-safe logger: [elapsed ms] [thread name] message */
    private static synchronized void log(String msg) {
        long elapsed = System.currentTimeMillis() - START;
        System.out.printf("[%5d ms] %-14s | %s%n", elapsed, Thread.currentThread().getName(), msg);
    }

    /**
     * Custom ThreadFactory.
     * The pool calls newThread() inside addWorker() every time it needs a new Worker.
     * Naming threads makes it easy to see which worker ran which task.
     */
    static class NamedThreadFactory implements ThreadFactory {
        private final AtomicInteger counter = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable workerRunnable) {
            // workerRunnable is the internal Worker object, not your task
            Thread t = new Thread(workerRunnable, "pool-worker-" + counter.getAndIncrement());
            log("ThreadFactory created " + t.getName());
            return t;
        }
    }

    /**
     * Custom RejectedExecutionHandler.
     * Called in STEP 3 when the queue is full AND the pool already has maximumPoolSize threads,
     * and also for any task submitted after shutdown().
     * Here it only logs the rejection. The default (AbortPolicy) would throw
     * RejectedExecutionException instead.
     */
    static class LoggingRejectHandler implements RejectedExecutionHandler {
        @Override
        public void rejectedExecution(Runnable task, ThreadPoolExecutor executor) {
            // Two different reasons lead here, so report the right one
            if (executor.isShutdown()) {
                log("REJECTED " + task + " -> pool is shut down, no new tasks accepted");
            } else {
                log("REJECTED " + task + " -> queue full and pool at max ("
                        + executor.getPoolSize() + " threads)");
            }
        }
    }

    /**
     * A task that simulates work by sleeping.
     * toString() is overridden so the reject handler can print the task's name.
     */
    static class SleepyTask implements Runnable {
        private final String name;
        private final long workMillis;

        SleepyTask(String name, long workMillis) {
            this.name = name;
            this.workMillis = workMillis;
        }

        @Override
        public void run() {
            log("START  " + name);
            try {
                Thread.sleep(workMillis);   // pretend to do work
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();  // keep the interrupt flag set
            }
            log("FINISH " + name);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Subclass that overrides the hooks runWorker() calls around every task,
     * and the terminated() hook called when the pool reaches TIDYING -> TERMINATED.
     */
    static class TracingThreadPool extends ThreadPoolExecutor {
        TracingThreadPool(int core, int max, long keepAlive, TimeUnit unit,
                          BlockingQueue<Runnable> queue, ThreadFactory factory,
                          RejectedExecutionHandler handler) {
            super(core, max, keepAlive, unit, queue, factory, handler);
        }

        @Override
        protected void beforeExecute(Thread t, Runnable r) {
            // Runs on the worker thread, just before r.run()
            super.beforeExecute(t, r);
        }

        @Override
        protected void afterExecute(Runnable r, Throwable t) {
            // Runs on the worker thread, just after r.run() (t != null if the task threw)
            super.afterExecute(r, t);
        }

        @Override
        protected void terminated() {
            // Runs once, after the queue is empty and every worker has exited
            log("terminated() hook: pool is now TERMINATED");
            super.terminated();
        }
    }

    /** Prints a snapshot of the pool's internal counters. */
    private static void printState(ThreadPoolExecutor pool, String label) {
        log(String.format("STATE %-22s poolSize=%d active=%d queued=%d completed=%d",
                label, pool.getPoolSize(), pool.getActiveCount(),
                pool.getQueue().size(), pool.getCompletedTaskCount()));
    }

    public static void main(String[] args) throws Exception {

        // ---------------------------------------------------------------
        // 1. Build the pool with explicit parameters
        // ---------------------------------------------------------------
        int corePoolSize = 2;                      // threads kept even when idle
        int maximumPoolSize = 4;                   // hard upper limit on threads
        long keepAliveSeconds = 2;                 // idle time before an extra thread dies
        BlockingQueue<Runnable> queue =
                new ArrayBlockingQueue<>(2);       // BOUNDED queue: holds at most 2 tasks

        ThreadPoolExecutor pool = new TracingThreadPool(
                corePoolSize, maximumPoolSize,
                keepAliveSeconds, TimeUnit.SECONDS,
                queue,
                new NamedThreadFactory(),
                new LoggingRejectHandler());

        log("Pool created (no threads yet; threads start lazily on first execute())");
        printState(pool, "after construction");

        // ---------------------------------------------------------------
        // 2. Submit 7 tasks, one at a time, and print the state after each
        //    so you can see which branch of execute() was taken
        // ---------------------------------------------------------------
        System.out.println("\n----- Submitting 7 tasks (each takes 1000 ms) -----");
        for (int i = 1; i <= 7; i++) {
            SleepyTask task = new SleepyTask("Task-" + i, 1000);
            log("execute(" + task + ")");
            pool.execute(task);
            Thread.sleep(50);   // small pause so log lines appear in a readable order
            printState(pool, "after " + task);
        }

        // ---------------------------------------------------------------
        // 3. Wait for the first batch to finish; queued tasks get picked up
        //    by whichever worker becomes free first (thread reuse)
        // ---------------------------------------------------------------
        System.out.println("\n----- Waiting for running tasks; queued tasks get picked up -----");
        Thread.sleep(2200);
        printState(pool, "all tasks done");

        // ---------------------------------------------------------------
        // 4. keepAliveTime in action: the 2 extra threads have been idle
        //    longer than 2 s, so poll(keepAlive) returns null and they exit.
        //    The pool shrinks back to corePoolSize.
        // ---------------------------------------------------------------
        System.out.println("\n----- Idle for longer than keepAliveTime (2 s) -----");
        Thread.sleep(2500);
        printState(pool, "after keepAlive");

        // ---------------------------------------------------------------
        // 5. submit() a Callable: the pool wraps it in a FutureTask, so you
        //    get a result back through Future.get()
        // ---------------------------------------------------------------
        System.out.println("\n----- submit(Callable) returns a Future -----");
        Future<Integer> future = pool.submit(() -> {
            log("computing 6 * 7 inside the pool");
            return 6 * 7;
        });
        log("Future.get() = " + future.get());   // blocks until the result is ready

        // ---------------------------------------------------------------
        // 6. Orderly shutdown: RUNNING -> SHUTDOWN -> TIDYING -> TERMINATED
        // ---------------------------------------------------------------
        System.out.println("\n----- Shutdown -----");
        pool.shutdown();   // no new tasks; already-queued tasks still run
        log("shutdown() called, isShutdown=" + pool.isShutdown());

        // A task submitted after shutdown() goes straight to the reject handler
        pool.execute(new SleepyTask("Task-late", 100));

        boolean finished = pool.awaitTermination(5, TimeUnit.SECONDS);
        log("awaitTermination returned " + finished + ", isTerminated=" + pool.isTerminated());
        printState(pool, "final");
    }
}
