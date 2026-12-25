package com.thresholdfit;

import com.thresholdfit.algorithm.BinarySearch;
import com.thresholdfit.algorithm.LinearSearch;

import java.util.Random;

/** Run as a Java application; no libraries needed. */
public class PlannerTest {
    static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError("FAILED: " + name);
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) {
        int[] w = {10, 20, 30, 40, 50};
        check("sample answer is 60", BinarySearch.search(w, 3, 50, 150).answer() == 60);
        check("one day needs total weight", BinarySearch.search(w, 1, 50, 150).answer() == 150);
        check("many days needs heaviest parcel", BinarySearch.search(w, 10, 50, 150).answer() == 50);
        check("range too small is INFEASIBLE", BinarySearch.search(w, 3, 1, 59).answer() == -1);

        boolean rejected = false;
        try {
            Planner.validate(new int[0], 3);
        } catch (IllegalArgumentException e) {
            rejected = true;
        }
        check("empty manifest rejected", rejected);

        Random r = new Random(1);
        boolean same = true;
        for (int t = 0; t < 1000; t++) {
            int[] a = r.ints(1 + r.nextInt(30), 1, 100).toArray();
            int d = 1 + r.nextInt(10);
            int hi = (int) Planner.totalWeight(a);
            same &= BinarySearch.search(a, d, 1, hi).answer() == LinearSearch.search(a, d, 1, hi);
        }
        check("binary matches linear on 1000 random cases", same);
    }
}
