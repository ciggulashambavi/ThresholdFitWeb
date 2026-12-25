# 🚚 ThresholdFit: Multi-Stop Manifest Capacity

Finds the **smallest truck capacity** that ships all parcels, in order, within D days.

**Live app:** https://thresholdfitweb-1.onrender.com

## Features
- Minimum capacity with a day-by-day loading plan
- INFEASIBLE result when no capacity in the range works
- Linear vs binary search benchmark with graphs

## Algorithm
Binary search on the answer with a monotonic feasibility check.

| Approach | Time complexity |
|---|---|
| Linear search | O((x* - LO) × n) |
| Binary search | O(n log(HI - LO)) |

x* = answer, n = number of parcels

## Example
Input: `[10, 20, 30, 40, 50]`, D = 3
Output: **60**, loaded as [10, 20, 30], [40], [50]

## Benchmark (50,000 parcels)
| Answer at | Linear checks | Binary checks | Linear time | Binary time |
|---|---|---|---|---|
| 1% | 9,947 | 20 | 407 ms | 0.97 ms |
| 50% | 499,822 | 20 | 20.0 s* | 0.73 ms |
| 99% | 991,173 | 20 | 40.9 s* | 0.72 ms |

\* estimated

## Run locally
1. Import into Eclipse (Java 17+).
2. Run `com.thresholdfit.Server`.
3. Open http://localhost:8080

## Team
- Shambavi
- Sushritha
- Kavya
