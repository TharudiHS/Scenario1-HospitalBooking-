package hospitalbooking;

import java.util.Arrays;

public class Main {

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

            // Display final statistics
            stats.displayResults();
        }
    }
}