package lms;

public class RaceDemo
{
    private static final int TIMES = 1_000_000;
    private static volatile int unsafeCount;
    private static volatile int safeCount;

    private static synchronized void incrementSafely()
    {
        safeCount++;
    }

    private static void runInTwoThreads(Runnable increment) throws InterruptedException {
        Runnable loop = () -> {
            for (int i = 0; i < TIMES; i++)
            {
                increment.run();
            }
        };
        Thread first = new Thread(loop);
        Thread second = new Thread(loop);
        first.start();
        second.start();
        first.join();
        second.join();
    }

    public static void main(String[] args) throws InterruptedException
    {
        runInTwoThreads(() -> unsafeCount++);
        runInTwoThreads(RaceDemo::incrementSafely);
        System.out.println("Expected      : " + 2 * TIMES);
        System.out.println("Unsynchronized: " + unsafeCount);
        System.out.println("Synchronized  : " + safeCount);
    }
}