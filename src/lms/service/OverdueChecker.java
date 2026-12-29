package lms.service;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class OverdueChecker implements Runnable
{
    private final IntSupplier counter;
    private final IntConsumer callback;
    private final long intervalMillis;

    public OverdueChecker(IntSupplier counter, IntConsumer callback, long intervalMillis) {
        this.counter = counter;
        this.callback = callback;
        this.intervalMillis = intervalMillis;
    }

    @Override
    public void run()
    {
        while (!Thread.currentThread().isInterrupted())
        {
            try
            {
                callback.accept(counter.getAsInt());
            } catch (RuntimeException e)
            {
                System.err.println("Overdue check failed: " + e.getMessage());
            }
            try

            {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e)
            {
                Thread.currentThread().interrupt();
            }
        }
    }
}