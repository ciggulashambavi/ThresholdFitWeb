# ThresholdFit: Multi-Stop Manifest Capacity

## Run in Eclipse
1. Unzip, then File > Import > General > Existing Projects into Workspace.
2. Needs Java 17 or newer.
3. Run `com.thresholdfit.Server` as Java Application and open http://localhost:8080
4. Run `PlannerTest.java` for tests, `Benchmark.java` for console numbers, `Main.java` for the console demo.

## Algorithm
feasible(x): load parcels in order, start a new day when the truck is full, and check days <= D.
It is monotonic (a bigger truck never needs more days), so binary search finds the smallest x.

| | Linear scan | Binary search |
|---|---|---|
| Time | O((x* - LO) * n) | O(n log(HI - LO)) |
| Extra space of the check | O(1) | O(1) |

The search code is in `com.thresholdfit.algorithm`. BinarySearch also stores one timing per check,
O(log range), for the p95 figure.

## Sample
[10,20,30,40,50], D=3, range [50,150] gives 60: [10,20,30] [40] [50].
This code uses 7 binary checks and 11 linear checks. The problem sheet says "about 4" and "101";
101 is the size of the whole range, but a linear scan stops at 60. Quote 7 and 11.

## Sheet exercise (corridor spacing)
Positions [0,2,5,9,14,20], K=3, search [1,20]. Mids tried: 10 no, 5 yes, 13 no, 9 yes, 11 no.
Then 10 is already known to fail, so x* = 9 (chargers at 0, 9, 20).

## Interview questions
1. Monotonic? If capacity x works, x+1 can carry the same daily loads, so it works too.
   The test also compares binary with linear on 1000 random cases.
2. Minimum: hi = mid - 1 after saving a feasible mid, else lo = mid + 1. For a maximum,
   the directions swap: save a feasible mid and set lo = mid + 1.
3. INFEASIBLE: a parcel heavier than HI, or HI too small for D days. Empty manifest,
   non-positive weights and D < 1 are rejected as invalid input.

## Expo plan (3 members)
- Member 1: pitch (0-1 min) and live demo (1-4)
- Member 2: algorithm and complexity (4-6)
- Member 3: benchmark (6-8)
- Everyone: Q&A (8-10)

Pitch: "A delivery company must clear an ordered parcel list in D days (Situation).
We need the smallest truck that can do it (Task). We binary search the capacity and
simulate loading for each guess (Action). At a 10 lakh range we need 20 checks instead
of up to about 9.9 lakh (Result)."
