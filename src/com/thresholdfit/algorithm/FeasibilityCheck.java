package com.thresholdfit.algorithm;

public class FeasibilityCheck {

    public static boolean isFeasible(
            int[] weights, int days, int capacity) {

        int daysRequired = 1;
        int currentLoad = 0;

        for (int weight : weights) {

            // A package cannot exceed truck capacity
            if (weight > capacity) {
                return false;
            }

            if (currentLoad + weight <= capacity) {
                currentLoad += weight;
            } else {
                daysRequired++;
                currentLoad = weight;
            }
        }

        return daysRequired <= days;
    }
}
