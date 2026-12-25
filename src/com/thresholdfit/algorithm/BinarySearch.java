package com.thresholdfit.algorithm;

import java.util.ArrayList;
import java.util.List;

public class BinarySearch {

    /** answer is -1 when INFEASIBLE; checkNanos is the time of each check. */
    public record Result(int answer, int checks, List<Long> checkNanos) {}

    public static int findMinimumCapacity(
            int[] weights, int days) {

        int low = 0;
        int high = 0;

        // Calculate search boundaries
        for (int weight : weights) {
            low = Math.max(low, weight);
            high += weight;
        }

        Result result = search(weights, days, low, high);

        System.out.println(
            "Binary Search Checks: " + result.checks()
        );

        return result.answer();
    }

    /** Same loop, with a chosen range. Used by the web app. */
    public static Result search(
            int[] weights, int days, int low, int high) {

        int answer = -1;
        List<Long> times = new ArrayList<>();

        while (low <= high) {

            int mid = low + (high - low) / 2;

            long start = System.nanoTime();
            boolean ok = FeasibilityCheck.isFeasible(weights, days, mid);
            times.add(System.nanoTime() - start);

            if (ok) {

                answer = mid;
                high = mid - 1;

            } else {

                low = mid + 1;
            }
        }

        return new Result(answer, times.size(), times);
    }
}
