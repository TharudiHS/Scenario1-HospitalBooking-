package hospitalbooking;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class BookingStats {

    // Thread-safe counters for booking results
    private final AtomicInteger successfulBookings =
            new AtomicInteger(0);

    private final AtomicInteger failedBookings =
            new AtomicInteger(0);

    // Store the starting and ending time of the booking process
    // volatile ensures visibility of updated values between threads
    private volatile long startTimeNanos;
    private volatile long endTimeNanos;


    // Starts the booking execution timer
    public void startTimer() {

        startTimeNanos = System.nanoTime();
    }


    // Stops the booking execution timer
    public void stopTimer() {

        endTimeNanos = System.nanoTime();
    }


    // Records one successful booking
    public void recordSuccess() {

        // Atomically increase the successful booking counter
        successfulBookings.incrementAndGet();
    }


    // Records one failed booking
    public void recordFailure() {

        // Atomically increase the failed booking counter
        failedBookings.incrementAndGet();
    }


    // Returns the number of successful bookings
    public int getSuccessfulBookings() {

        return successfulBookings.get();
    }


    // Returns the number of failed bookings
    public int getFailedBookings() {

        return failedBookings.get();
    }


    // Calculates and returns the total number of processed patients
    public int getTotalProcessed() {

        return successfulBookings.get() + failedBookings.get();
    }


    // Calculates total execution time in milliseconds
    public long getTotalTimeMillis() {

        // Calculate the difference between ending and starting time
        // Convert nanoseconds into milliseconds
        return TimeUnit.NANOSECONDS.toMillis(
                endTimeNanos - startTimeNanos
        );
    }


    // Calculates the booking success rate as a percentage
    public double getSuccessRate() {

        // Get the current counter values
        int success = successfulBookings.get();
        int failed = failedBookings.get();

        // Calculate total processed patients
        int totalPatients = success + failed;

        // Calculate success rate
        double successRate = 0;

        if (totalPatients > 0) {
            successRate =
                    (success * 100.0) / totalPatients;
        }

        return successRate;
    }


    // Displays the final booking statistics
    public void displayResults() {

        // Get the final counter values
        int success = successfulBookings.get();
        int failed = failedBookings.get();

        // Calculate total processed patients
        int totalPatients = success + failed;

        // Calculate success rate
        double successRate = 0;

        if (totalPatients > 0) {
            successRate =
                    (success * 100.0) / totalPatients;
        }

        // Get total execution time
        long millis = getTotalTimeMillis();


        // Display booking statistics
        System.out.println();

        System.out.println("=========== BOOKING SUMMARY ===========");

        System.out.printf(
                "Total time taken         : %d ms (%.2f seconds)%n",
                millis,
                millis / 1000.0
        );

        System.out.printf(
                "Total patients processed : %d%n",
                totalPatients
        );

        System.out.printf(
                "Successful bookings      : %d%n",
                success
        );

        System.out.printf(
                "Failed bookings          : %d%n",
                failed
        );

        System.out.printf(
                "Success rate             : %.2f%%%n",
                successRate
        );

        System.out.println("=======================================");
    }
}