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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Map;

import org.apache.commons.collections4.MapIterator;
import org.junit.jupiter.api.Test;

/**
 * JUnit tests.
 */
public class DualTreeBidiMapTest<K extends Comparable<K>, V extends Comparable<V>> extends AbstractSortedBidiMapTest<K, V> {

    /**
     * {@inheritDoc}
     */
    @Override
    public DualTreeBidiMap<K, V> makeObject() {
        return new DualTreeBidiMap<>();
    }

    @Test
    void testNextKeyAbsentKey() {
        final DualTreeBidiMap<String, Integer> map = new DualTreeBidiMap<>();
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // an absent key inside the key range must not return the successor
        assertNull(map.nextKey("b"));
        // an absent key past the last key must not throw
        assertNull(map.nextKey("z"));
        assertEquals("c", map.nextKey("a"));
        assertNull(map.nextKey("e"));
    }

    @Test
    void testSetValueAfterNaturallyEquivalentKeyPut() {
        final DualTreeBidiMap<BigDecimal, Integer> map = new DualTreeBidiMap<>();
        final BigDecimal first = new BigDecimal("1.0");
        final BigDecimal second = new BigDecimal("1.00");
        map.put(first, 1);
        map.put(second, 2);
        final Map.Entry<BigDecimal, Integer> entry = map.entrySet().iterator().next();

        assertEquals(2, entry.setValue(2));
        assertEquals(1, map.size());
        assertEquals(2, map.get(second));
        assertEquals(0, first.compareTo(map.getKey(2)));
    }

    @Test
    void testSetValueRejectsReassignedReverseMapping() {
        final String owner = "a";
        final String staleKey = new String(owner);
        final Comparator<String> comparator = Comparator.comparingInt(key -> key == staleKey ? 0 : 1);
        final DualTreeBidiMap<String, Integer> map = new DualTreeBidiMap<>(comparator, null);
        map.put(owner, 3);
        // Simulate a stale entry without changing the reverse mapping or relying on a submap bug.
        map.normalMap.put(staleKey, 3);
        final MapIterator<String, Integer> it = map.mapIterator();
        assertSame(staleKey, it.next());
        assertEquals(3, it.getValue());
        assertSame(owner, map.getKey(3));

        assertThrows(IllegalArgumentException.class, () -> it.setValue(3));
        assertEquals(2, map.size());
        assertEquals(3, map.get(owner));
        assertEquals(3, map.get(staleKey));
        assertSame(owner, map.getKey(3));
        assertEquals(1, map.inverseBidiMap().size());
    }

    @Test
    void testSetValueRejectsValueOfEqualKeyDistinguishedByComparator() {
        final String first = "a";
        final String second = new String(first);
        // Order the first instance before all other instances, even equal ones.
        final Comparator<String> comparator = Comparator.comparingInt(key -> key == first ? 0 : 1);
        final DualTreeBidiMap<String, Integer> map = new DualTreeBidiMap<>(comparator, null);
        map.put(first, 1);
        map.put(second, 2);
        assertEquals(2, map.size());
        final MapIterator<String, Integer> it = map.mapIterator();
        assertSame(first, it.next());

        assertThrows(IllegalArgumentException.class, () -> it.setValue(2));
        assertEquals(2, map.size());
        assertEquals(1, map.get(first));
        assertEquals(2, map.get(second));
        assertSame(first, map.getKey(1));
        assertSame(second, map.getKey(2));
    }

    @Test
    void testSetValueWithEquivalentKeysAndValues() {
        final DualTreeBidiMap<String, BigDecimal> map = new DualTreeBidiMap<>(String.CASE_INSENSITIVE_ORDER, null);
        final BigDecimal current = new BigDecimal("1.0");
        final BigDecimal replacement = new BigDecimal("1.00");
        map.put("a", BigDecimal.ZERO);
        map.put("A", current);
        map.put("z", BigDecimal.TEN);
        final MapIterator<String, BigDecimal> it = map.mapIterator();
        assertEquals(0, map.comparator().compare("a", it.next()));

        assertSame(current, it.setValue(replacement));
        assertSame(replacement, map.get("A"));
        assertEquals(0, map.comparator().compare("a", map.getKey(current)));
        assertThrows(IllegalArgumentException.class, () -> it.setValue(BigDecimal.TEN));
        assertEquals("z", it.next());
        assertEquals(2, map.size());
        assertSame(replacement, map.get("a"));
        assertEquals(BigDecimal.TEN, map.get("z"));
        assertEquals("z", map.getKey(BigDecimal.TEN));
    }

    @Test
    void testSubMapEntrySetValueAfterEqualKeyPut() {
        final DualTreeBidiMap<String, Integer> map = new DualTreeBidiMap<>();
        map.put("a", 1);
        map.put(new String("a"), 2);
        map.put("z", 3);
        final Map.Entry<String, Integer> entry = map.subMap("a", "z").entrySet().iterator().next();

        assertEquals(2, entry.setValue(2));
        assertThrows(IllegalArgumentException.class, () -> entry.setValue(3));
        assertEquals(2, map.size());
        assertEquals(2, map.get("a"));
        assertEquals("a", map.getKey(2));
        assertEquals(3, map.get("z"));
        assertEquals("z", map.getKey(3));
    }

//    void testCreate() throws Exception {
//        resetEmpty();
//        writeExternalFormToDisk((java.io.Serializable) map, "src/test/resources/data/test/DualTreeBidiMap.emptyCollection.version4.obj");
//        resetFull();
//        writeExternalFormToDisk((java.io.Serializable) map, "src/test/resources/data/test/DualTreeBidiMap.fullCollection.version4.obj");
//    }
}
