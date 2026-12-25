package com.thresholdfit.algorithm;

public class LinearSearch {

    public static int findMinimumCapacity(
            int[] weights, int days) {

        int maxWeight = 0;
        int totalWeight = 0;

        for (int weight : weights) {
            maxWeight = Math.max(maxWeight, weight);
            totalWeight += weight;
        }

        int capacity = search(weights, days, maxWeight, totalWeight);

        if (capacity != -1) {
            System.out.println(
                "Linear Search Checks: " + (capacity - maxWeight + 1)
            );
        }

        return capacity;
    }

    /** Check every capacity one by one in [low, high]. */
    public static int search(
            int[] weights, int days, int low, int high) {

        for (int capacity = low;
             capacity <= high;
             capacity++) {

            if (FeasibilityCheck.isFeasible(
                    weights, days, capacity)) {

                return capacity;
            }
        }

        return -1;
    }
}
