package com.gatherly.service;

import com.gatherly.model.User;

import java.util.List;
import java.util.concurrent.*;

/**
 * MULTITHREADING (second example, different technique from TicketService):
 * a fixed thread pool (ExecutorService) sends a notification to many
 * recipients at once instead of one at a time in a loop. For a mailing
 * list of hundreds of attendees this is the difference between "instant"
 * and "visibly slow."
 *
 * POLYMORPHISM: this class only ever calls user.notify(message) — it has
 * no idea whether `user` is an Admin, Organizer or Attendee, or that an
 * Attendee might silently return null because they opted out. Each
 * Future<String> below holds whatever that specific subclass's notify()
 * produced.
 */
public class NotificationService {

    private final ExecutorService pool = Executors.newFixedThreadPool(4);

    /** Sends `message` to every user in `recipients` concurrently and returns how many actually received it. */
    public int broadcast(List<User> recipients, String message) throws InterruptedException {
        List<Future<String>> futures = new java.util.ArrayList<>();
        for (User recipient : recipients) {
            // Each submit() runs on a pool thread, not the caller's thread.
            futures.add(pool.submit(() -> recipient.notify(message)));
        }

        int delivered = 0;
        for (Future<String> future : futures) {
            try {
                String result = future.get(5, TimeUnit.SECONDS); // EXCEPTION HANDLING: bounded wait, won't hang forever
                if (result != null) delivered++;
            } catch (ExecutionException | TimeoutException e) {
                // One recipient failing shouldn't stop the rest from being counted.
                System.err.println("Notification failed for one recipient: " + e.getMessage());
            }
        }
        return delivered;
    }

    /** Call once when the application shuts down so the pool's threads don't linger. */
    public void shutdown() {
        pool.shutdown();
    }
}
