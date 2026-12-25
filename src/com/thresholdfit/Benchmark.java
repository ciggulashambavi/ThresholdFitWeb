package com.thresholdfit;

import com.thresholdfit.algorithm.BinarySearch;
import com.thresholdfit.algorithm.FeasibilityCheck;
import com.thresholdfit.algorithm.LinearSearch;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Benchmark {
    static final int M = 50_000, DAYS = 100, RUNS = 5, SAMPLES = 200;
    static final double LINEAR_BUDGET_MS = 3000;

    /** Random parcels whose answer lands close to the target capacity. */
    static int[] generate(long target) {
        int mean = (int) Math.max(1, target * DAYS / M);
        Random r = new Random(42);
        int[] w = new int[M];
        for (int i = 0; i < M; i++) w[i] = 1 + r.nextInt(Math.max(1, 2 * mean - 1));
        return w;
    }

    static double p95(List<Long> nanos) {
        List<Long> s = new ArrayList<>(nanos);
        Collections.sort(s);
        return s.get((int) Math.ceil(0.95 * s.size()) - 1) / 1e6;
    }

    static String run(long range, double fraction) {
        int[] w = generate((long) (range * fraction));

        // warm up the JVM so the first run is not unfairly slow
        for (int i = 0; i < 20; i++) BinarySearch.search(w, DAYS, 1, (int) range);

        List<Long> times = new ArrayList<>();
        BinarySearch.Result result = null;
        long total = 0;
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            result = BinarySearch.search(w, DAYS, 1, (int) range);
            total += System.nanoTime() - start;
            times.addAll(result.checkNanos());
        }
        double binaryMs = total / 1e6 / RUNS;
        int answer = result.answer();
        if (answer < 0) throw new IllegalStateException("Benchmark case is infeasible");

        // Predict linear time from checks spread evenly over [1, answer]
        long start = System.nanoTime();
        for (int i = 1; i <= SAMPLES; i++) FeasibilityCheck.isFeasible(w, DAYS, (int) Math.max(1, (long) answer * i / SAMPLES));
        double linearMs = (System.nanoTime() - start) / 1e6 / SAMPLES * answer;

        boolean estimated = linearMs > LINEAR_BUDGET_MS;
        if (!estimated) {
            long sum = 0;
            for (int i = 0; i < RUNS; i++) {
                start = System.nanoTime();
                int naive = LinearSearch.search(w, DAYS, 1, (int) range);
                sum += System.nanoTime() - start;
                if (naive != answer) throw new IllegalStateException("Linear and binary disagree");
            }
            linearMs = sum / 1e6 / RUNS;
        }

        return String.format(Locale.US,
            "{\"range\":%d,\"percent\":%d,\"answer\":%d,\"binaryChecks\":%d,\"linearChecks\":%d,"
            + "\"binaryMs\":%.4f,\"linearMs\":%.2f,\"estimated\":%b,\"p95Ms\":%.4f,\"solvesPerSec\":%.1f}",
            range, Math.round(fraction * 100), answer, result.checks(), answer,
            binaryMs, linearMs, estimated, p95(times), 1000 / binaryMs);
    }

    public static String runAll() {
        List<String> cases = new ArrayList<>(), scaling = new ArrayList<>();
        for (double f : new double[] {0.01, 0.50, 0.99}) cases.add(run(1_000_000, f));
        for (long range : new long[] {1_000, 10_000, 100_000, 1_000_000}) scaling.add(run(range, 0.50));
        return "{\"cases\":[" + String.join(",", cases) + "],\"scaling\":[" + String.join(",", scaling) + "]}";
    }

    public static void main(String[] args) {
        System.out.println(runAll().replace("},{", "},\n{"));
    }
}
