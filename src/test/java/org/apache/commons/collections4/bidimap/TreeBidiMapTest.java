/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.commons.collections4.bidimap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.TreeMap;

import org.apache.commons.collections4.BidiMap;
import org.junit.jupiter.api.Test;

/**
 * JUnit tests.
 */
public class TreeBidiMapTest<K extends Comparable<K>, V extends Comparable<V>> extends AbstractOrderedBidiMapTest<K, V> {

    private static final class CountingComparable implements Comparable<CountingComparable> {
        private final int value;
        private final int[] comparisons;

        private CountingComparable(final int value, final int[] comparisons) {
            this.value = value;
            this.comparisons = comparisons;
        }

        @Override
        public int compareTo(final CountingComparable other) {
            comparisons[0]++;
            return Integer.compare(this.value, other.value);
        }

        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof CountingComparable)) {
                return false;
            }
            return value == ((CountingComparable) obj).value;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(value);
        }
    }

    @Override
    public String getCompatibilityVersion() {
        return "4";
    }

    @Override
    public boolean isAllowNullKey() {
        return false;
    }

    @Override
    public boolean isAllowNullValueGet() {
        return false;
    }

    @Override
    public boolean isAllowNullValuePut() {
        return false;
    }

    @Override
    public boolean isSetValueSupported() {
        return false;
    }

    @Override
    public TreeMap<K, V> makeConfirmedMap() {
        return new TreeMap<>();
    }

    @Override
    public BidiMap<K, V> makeObject() {
        return new TreeBidiMap<>();
    }

    @Test
    void testZigZagInsertMaintainsRedBlackBalance() {
        final int[] keyComparisons = { 0 };
        final int[] valueComparisons = { 0 };
        final TreeBidiMap<CountingComparable, CountingComparable> bidiMap = new TreeBidiMap<>();
        final int n = 1024;
        for (int i = 0; i < n / 2; i++) {
            final int low = i;
            final int high = n - 1 - i;
            bidiMap.put(
                    new CountingComparable(low, keyComparisons),
                    new CountingComparable(low, valueComparisons));
            bidiMap.put(
                    new CountingComparable(high, keyComparisons),
                    new CountingComparable(high, valueComparisons));
        }

        assertEquals(n, bidiMap.size());

        // A valid Red-Black tree with n = 1024 has height <= 2 * log2(n + 1) <= 20,
        // so lookup requires at most 21 comparisons (versus O(n) = 1024 if unbalanced).
        keyComparisons[0] = 0;
        final CountingComparable foundValue = bidiMap.get(new CountingComparable(n / 2, keyComparisons));
        assertEquals(n / 2, foundValue.value);
        assertTrue(keyComparisons[0] <= 21,
                () -> "Expected O(log n) key lookup comparisons (<= 21), got " + keyComparisons[0]);

        valueComparisons[0] = 0;
        final CountingComparable foundKey = bidiMap.getKey(new CountingComparable(n / 2, valueComparisons));
        assertEquals(n / 2, foundKey.value);
        assertTrue(valueComparisons[0] <= 21,
                () -> "Expected O(log n) value lookup comparisons (<= 21), got " + valueComparisons[0]);
    }

//    void testCreate() throws Exception {
//        resetEmpty();
//        writeExternalFormToDisk((java.io.Serializable) map, "src/test/resources/data/test/TreeBidiMap.emptyCollection.version4.obj");
//        resetFull();
//        writeExternalFormToDisk((java.io.Serializable) map, "src/test/resources/data/test/TreeBidiMap.fullCollection.version4.obj");
//    }

}
