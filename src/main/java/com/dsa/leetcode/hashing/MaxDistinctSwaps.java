package com.dsa.leetcode.hashing;

import java.util.*;

public class MaxDistinctSwaps {

    public static int[] maxDistinct(int[] A, int[] B) {
        Map<Integer, Integer> freqA = new HashMap<>();
        for (int val : A) {
            freqA.merge(val, 1, Integer::sum);
        }

        // LinkedHashMap preserves insertion order like Python's Counter/dict
        Map<Integer, Integer> freqB = new LinkedHashMap<>();
        for (int val : B) {
            freqB.merge(val, 1, Integer::sum);
        }

        Set<Integer> have = new HashSet<>();
        for (int val : A) {
            have.add(val);
        }

        int swaps = 0;

        // Snapshot initial keys so newly added donors aren't re-iterated
        Integer[] keysA = freqA.keySet().toArray(new Integer[0]);

        for (int val : keysA) {
            int cnt = freqA.get(val);
            int needed = cnt - 1;

            while (needed > 0) {
                Integer donor = null;
                for (Map.Entry<Integer, Integer> entry : freqB.entrySet()) {
                    int candidate = entry.getKey();
                    if (!have.contains(candidate) && entry.getValue() > 0) {
                        donor = candidate;
                        break;
                    }
                }

                if (donor == null) {
                    return new int[]{have.size(), swaps};
                }

                freqA.put(val, freqA.get(val) - 1);
                freqB.put(donor, freqB.get(donor) - 1);
                freqA.merge(donor, 1, Integer::sum);
                have.add(donor);
                swaps++;
                needed--;
            }
        }

        return new int[]{have.size(), swaps};
    }

    // O(n) cross-index donor variant using a single iterator over B's unique keys
    public static int[] maxDistinctFast(int[] A, int[] B) {
        Map<Integer, Integer> freqA = new HashMap<>();
        for (int val : A) {
            freqA.merge(val, 1, Integer::sum);
        }

        Set<Integer> have = new HashSet<>();
        for (int val : A) {
            have.add(val);
        }

        Set<Integer> seenB = new LinkedHashSet<>();
        for (int val : B) {
            seenB.add(val);
        }

        Iterator<Integer> donorIter = seenB.iterator();
        int swaps = 0;

        for (Map.Entry<Integer, Integer> entry : freqA.entrySet()) {
            int needed = entry.getValue() - 1;
            while (needed > 0) {
                Integer donor = null;
                while (donorIter.hasNext()) {
                    int candidate = donorIter.next();
                    if (!have.contains(candidate)) {
                        donor = candidate;
                        break;
                    }
                }
                if (donor == null) {
                    return new int[]{have.size(), swaps};
                }
                have.add(donor);
                swaps++;
                needed--;
            }
        }

        return new int[]{have.size(), swaps};
    }

    public static void main(String[] args) {
        int[] A = {1, 1, 2, 3};
        int[] B = {4, 2, 5, 1};

        int[] res = maxDistinct(A, B);
        System.out.println("maxDistinct=" + res[0] + ", swaps=" + res[1]);
    }
}