package com.thresholdfit;

import java.util.ArrayList;
import java.util.List;

/** Input validation and the day-by-day plan. The search is in the algorithm package. */
public class Planner {

    public static void validate(int[] weights, int days) {
        if (weights == null || weights.length == 0) throw new IllegalArgumentException("Manifest is empty");
        if (days < 1) throw new IllegalArgumentException("Days must be at least 1");
        for (int w : weights)
            if (w <= 0) throw new IllegalArgumentException("Every weight must be positive");
    }

    public static long maxWeight(int[] weights) {
        long max = 0;
        for (int w : weights) max = Math.max(max, w);
        return max;
    }

    public static long totalWeight(int[] weights) {
        long sum = 0;
        for (int w : weights) sum += w;
        return sum;
    }

    /** Parcels carried on each day for a feasible capacity. */
    public static List<List<Integer>> schedule(int[] weights, long capacity) {
        List<List<Integer>> plan = new ArrayList<>();
        List<Integer> day = new ArrayList<>();
        long load = 0;
        for (int w : weights) {
            if (load + w > capacity) {
                plan.add(day);
                day = new ArrayList<>();
                load = 0;
            }
            day.add(w);
            load += w;
        }
        plan.add(day);
        return plan;
    }
}
