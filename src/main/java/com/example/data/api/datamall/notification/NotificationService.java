package com.example.data.api.datamall.notification;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Runs PollScheduler periodically using a ScheduledExecutorService.
 */
public class NotificationService {

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();
    private final PollScheduler poller = new PollScheduler();

    /** Start polling every 2 minutes */
    public void start() {
        Runnable task = () -> {
            try {
                poller.pollOnce();
            } catch (IOException e) {
                System.err.println("Error during LTA polling: " + e.getMessage());
            }
        };

        scheduler.scheduleAtFixedRate(task, 0, 2, TimeUnit.MINUTES);
    }

    /** Stop the scheduler */
    public void stop() {
        scheduler.shutdownNow();
    }
}
