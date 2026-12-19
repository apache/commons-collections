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
package org.apache.commons.collections4.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * JUnit tests.
 *
 * @param <K> The key type.
 * @param <V> The value type.
 */
public class HashedMapTest<K, V> extends AbstractIterableMapTest<K, V> {

    @Override
    public String getCompatibilityVersion() {
        return "4";
    }

    @Override
    public HashedMap<K, V> makeObject() {
        return new HashedMap<>();
    }

    @Test
    @SuppressWarnings("unchecked")
    void testClone() {
        final HashedMap<K, V> map = new HashedMap<>(10);
        map.put((K) "1", (V) "1");
        final HashedMap<K, V> cloned = map.clone();
        assertEquals(map.size(), cloned.size());
        assertSame(map.get("1"), cloned.get("1"));
    }

    /**
     * A crafted stream can carry a load factor the constructor rejects. AbstractHashedMap.doReadObject
     * must reapply that contract on read.
     */
    @ParameterizedTest
    @ValueSource(floats = {0.0f, -1.0f, Float.NaN})
    void testDeserializeRejectsInvalidLoadFactor(final float badLoadFactor) {
        final HashedMap<K, V> map = new HashedMap<>();
        map.loadFactor = badLoadFactor;
        assertThrows(InvalidObjectException.class, () -> serializeDeserialize(map));
    }

    /**
     * A crafted stream can carry a capacity the constructors would never create: not a power of two, or negative.
     * AbstractHashedMap.doReadObject must run the value through calculateNewCapacity() like the constructors do,
     * so the table it allocates stays one the constructors could have built.
     */
    @ParameterizedTest
    @CsvSource({
        "3, 4",
        // calculateNewCapacity(-1) allocates a table of 1; adding the entry then regrows it to 2.
        "-1, 2"
    })
    void testDeserializeNormalizesCapacity(final int craftedCapacity, final int expectedTableLength) throws Exception {
        final HashedMap<K, V> map = new HashedMap<>();
        map.put((K) "1", (V) "1");
        final byte[] bytes = serialize(map);
        final ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes)) {
            private boolean firstInt = true;

            @Override
            public int readInt() throws IOException {
                final int value = super.readInt();
                if (firstInt) {
                    firstInt = false;
                    return craftedCapacity;
                }
                return value;
            }
        };
        @SuppressWarnings("unchecked")
        final HashedMap<K, V> deserialized = (HashedMap<K, V>) in.readObject();
        in.close();
        assertEquals(1, deserialized.size());
        assertEquals("1", deserialized.get("1"));
        assertEquals(expectedTableLength, deserialized.data.length);
    }

    private byte[] serialize(final HashedMap<K, V> map) throws IOException {
        final ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(map);
        }
        return bos.toByteArray();
    }

//    void testCreate() throws Exception {
//        resetEmpty();
//        writeExternalFormToDisk((java.io.Serializable) map, "src/test/resources/data/test/HashedMap.emptyCollection.version4.obj");
//        resetFull();
//        writeExternalFormToDisk((java.io.Serializable) map, "src/test/resources/data/test/HashedMap.fullCollection.version4.obj");
//    }

    /**
     * Test for <a href="https://issues.apache.org/jira/browse/COLLECTIONS-323">COLLECTIONS-323</a>.
     */
    @Test
    void testInitialCapacityZero() {
        final HashedMap<String, String> map = new HashedMap<>(0);
        assertEquals(1, map.data.length);
    }

    @Test
    void testInternalState() {
        final HashedMap<Integer, Integer> map = new HashedMap<>(42, 0.75f);
        assertEquals(0.75f, map.loadFactor, 0.1f);
        assertEquals(0, map.size);
        assertEquals(64, map.data.length);
        assertEquals(48, map.threshold);
        assertEquals(0, map.modCount);

        // contract: the capacity is ensured when too many elements are added
        final HashedMap<Integer, Integer> tmpMap = new HashedMap<>();
        // we need to put at least the "threshold" number of elements
        // in order to double the capacity
        for (int i = 1; i <= map.threshold; i++) {
            tmpMap.put(i, i);
        }
        map.putAll(tmpMap);
        // the threshold has changed due to calling ensureCapacity
        assertEquals(96, map.threshold);
    }
}
