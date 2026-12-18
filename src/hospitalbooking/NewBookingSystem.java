package hospitalbooking;

import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class NewBookingSystem {

    // Minimum and maximum service delay
    private static final int MIN_DELAY_MS = 200;
    private static final int MAX_DELAY_MS = 2000;

    // 3% chance of service failure
    private static final double SERVICE_FAILURE_PROBABILITY = 0.03;

    // Print individual booking results or not
    private static final boolean PRINT_INDIVIDUAL_RESULTS = true;

    // Custom exception for service failures
    private static class ServiceException extends Exception {

        private static final long serialVersionUID = 1L;

        public ServiceException(String message) {
            super(message);
        }
    }

    // Shared booking statistics
    private final BookingStats stats;

    // Constructor
    public NewBookingSystem(BookingStats stats) {
        this.stats = stats;
    }

    /**
     * Processes all patient bookings at the same time.
     * Creates a virtual thread for each booking.
     */
    public void processAllBookings(int numberOfPatients) {

        System.out.println(
                "Processing " + numberOfPatients +
                        " booking requests concurrently..."
        );

        // Start the timer
        stats.startTimer();

        // Create one virtual thread for each task
        ExecutorService executor =
                Executors.newVirtualThreadPerTaskExecutor();

        try {

            // Submit all booking tasks
            for (int patientId = 1;
                 patientId <= numberOfPatients;
                 patientId++) {

                final int id = patientId;

                executor.submit(() -> processBooking(id));
            }

            // Stop accepting new tasks
            executor.shutdown();

            // Wait until all tasks finish (maximum one hour)
            boolean completed = executor.awaitTermination(
                    1, TimeUnit.HOURS
            );

            // Check whether all tasks finished
            if (!completed) {

                System.err.println(
                        "Timeout: Not all bookings completed within one hour."
                );

                // Try to stop unfinished tasks
                executor.shutdownNow();

                // Wait a little longer for tasks to stop
                if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                    System.err.println(
                            "Some booking tasks may still be running."
                    );
                }
            }

        } catch (InterruptedException e) {

            // Stop tasks if the main thread is interrupted
            executor.shutdownNow();

            // Restore the interrupt status
            Thread.currentThread().interrupt();

            System.err.println(
                    "Booking process was interrupted."
            );

        } catch (Exception e) {

            // Handle unexpected errors
            executor.shutdownNow();

            System.err.println(
                    "Error while processing bookings: " +
                            e.getMessage()
            );

        } finally {

            // Stop the timer
            stats.stopTimer();
        }
    }

    /**
     * Processes one patient's booking.
     * Contacts all three external services.
     */
    private void processBooking(int patientId) {

        try {

            // Contact the patient records database
            callPatientRecordsDatabase(patientId);

            // Contact the clinic scheduling system
            callClinicSchedulingSystem(patientId);

            // Send booking confirmation
            callConfirmationService(patientId);

            // Record a successful booking
            stats.recordSuccess();

            log(
                    "Patient " + patientId +
                            ": Booking CONFIRMED"
            );

        } catch (ServiceException e) {

            // Record a failed booking
            stats.recordFailure();

            log(
                    "Patient " + patientId +
                            ": Booking FAILED - " + e.getMessage()
            );

        } catch (InterruptedException e) {

            // Restore the interrupt status
            Thread.currentThread().interrupt();

            // Record the failed booking
            stats.recordFailure();

            log(
                    "Patient " + patientId +
                            ": Booking FAILED - Interrupted"
            );

        } catch (Exception e) {

            // Record any unexpected booking error
            stats.recordFailure();

            log(
                    "Patient " + patientId +
                            ": Booking FAILED - Unexpected error: " +
                            e.getMessage()
            );
        }
    }

    // Simulate contacting the patient database
    private void callPatientRecordsDatabase(int patientId)
            throws ServiceException, InterruptedException {

        simulateExternalCall("Patient records database");
    }

    // Simulate contacting the clinic scheduling system
    private void callClinicSchedulingSystem(int patientId)
            throws ServiceException, InterruptedException {

        simulateExternalCall("Clinic scheduling system");
    }

    // Simulate sending an SMS or email confirmation
    private void callConfirmationService(int patientId)
            throws ServiceException, InterruptedException {

        simulateExternalCall("SMS/email confirmation service");
    }

    /**
     * Simulates an external service call.
     * Waits for a random time and may fail.
     */
    private void simulateExternalCall(String serviceName)
            throws ServiceException, InterruptedException {

        // Generate a random delay
        ThreadLocalRandom random = ThreadLocalRandom.current();

        int delay = random.nextInt(
                MIN_DELAY_MS,
                MAX_DELAY_MS + 1
        );

        // Wait for the service response
        Thread.sleep(delay);

        // Check whether the service fails
        if (random.nextDouble() < SERVICE_FAILURE_PROBABILITY) {

            throw new ServiceException(
                    serviceName +
                            " timed out after " + delay + " ms"
            );
        }
    }

    // Print the booking result if enabled
    private void log(String message) {

        if (PRINT_INDIVIDUAL_RESULTS) {
            System.out.println(message);
        }
    }

    /**
     * Main method.
     * Runs tests with 10,000 and 250,000 patients.
     */
    public static void main(String[] args) {

        // Get booking numbers from command-line arguments
        int[] runs;

        if (args.length > 0) {

            runs = Arrays.stream(args)
                    .mapToInt(Integer::parseInt)
                    .toArray();

        } else {

            // Default booking numbers
            runs = new int[]{10_000, 250_000};
        }

        // Run each test separately
        for (int patients : runs) {

            System.out.println(
                    "\n########## RUN: " +
                            patients +
                            " PATIENTS ##########"
            );

            // Create a new statistics object
            BookingStats stats = new BookingStats();

            // Create the booking system
            NewBookingSystem system =
                    new NewBookingSystem(stats);

            // Process all bookings
            system.processAllBookings(patients);

            // Display final booking results
            stats.displayResults();
        }
    }
}