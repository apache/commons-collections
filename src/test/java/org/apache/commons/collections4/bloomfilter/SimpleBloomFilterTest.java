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
package org.apache.commons.collections4.bloomfilter;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link SimpleBloomFilter}.
 */
class SimpleBloomFilterTest extends AbstractBloomFilterTest<SimpleBloomFilter> {

    @Override
    protected SimpleBloomFilter createEmptyFilter(final Shape shape) {
        return new SimpleBloomFilter(shape);
    }

    @Test
    void testMergeShortBitMapExtractor() {
        final SimpleBloomFilter filter = createEmptyFilter(getTestShape());
        // create a bitMapExtractor that returns too few values
        // shape expects 2 longs we are sending 1.
        final BitMapExtractor bitMapExtractor = p -> p.test(2L);
        assertTrue(filter.merge(bitMapExtractor));
        assertEquals(1, filter.cardinality());
    }

    @Test
    void testRejectedIndexMergeKeepsCardinalityConsistent() {
        final SimpleBloomFilter filter = createEmptyFilter(Shape.fromKM(3, 100));
        assertEquals(0, filter.cardinality());
        final int limit = filter.getShape().getNumberOfBits();
        assertThrows(IllegalArgumentException.class, () -> filter.merge(IndexExtractor.fromIndexArray(1, 2, limit)));
        // The valid indices before the bad one were merged, so the cached cardinality must reflect them.
        assertEquals(2, filter.cardinality());
        assertFalse(filter.isEmpty());
    }

    @Test
    void testRejectedBitMapMergeDoesNotSetBitsBeyondShape() {
        final SimpleBloomFilter filter = createEmptyFilter(Shape.fromKM(3, 100));
        assertEquals(0, filter.cardinality());
        // Bit 104 is not a valid index for a 100 bit shape.
        final BitMapExtractor extractor = BitMapExtractor.fromBitMapArray(1L, 1L << 40);
        assertThrows(IllegalArgumentException.class, () -> filter.merge(extractor));
        assertArrayEquals(new long[] {1L, 0L}, filter.asBitMapArray());
        assertEquals(1, filter.cardinality());
    }
}
