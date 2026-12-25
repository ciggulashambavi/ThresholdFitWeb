package com.thresholdfit;

import com.thresholdfit.algorithm.LinearSearch;
import com.thresholdfit.algorithm.BinarySearch;

public class Main {

    public static void main(String[] args) {

        int[][] testCases = {
            {10, 20, 30, 40, 50},
            {5, 5, 5, 5, 5},
            {15, 25, 35, 45, 55}
        };

        int[] daysArray = {3, 2, 3};

        for (int i = 0; i < testCases.length; i++) {

            System.out.println("\n===== TEST CASE " + (i + 1) + " =====");

            int linear = LinearSearch.findMinimumCapacity(
                testCases[i], daysArray[i]);

            int binary = BinarySearch.findMinimumCapacity(
                testCases[i], daysArray[i]);

            System.out.println("Linear Result: " + linear);
            System.out.println("Binary Result: " + binary);
            System.out.println("Match: " + (linear == binary));
        }
    }
}
