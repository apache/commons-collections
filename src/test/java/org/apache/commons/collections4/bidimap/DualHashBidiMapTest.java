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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.apache.commons.collections4.BidiMap;
import org.apache.commons.collections4.MapIterator;
import org.apache.commons.collections4.collection.AbstractCollectionTest;
import org.junit.jupiter.api.Test;

/**
 * JUnit tests.
 *
 * @param <K> The key type.
 * @param <V> The value type.
 */
public class DualHashBidiMapTest<K, V> extends AbstractBidiMapTest<K, V> {

    @Override
    protected int getIterationBehaviour() {
        return AbstractCollectionTest.UNORDERED;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DualHashBidiMap<K, V> makeObject() {
        return new DualHashBidiMap<>();
    }

    @Test
    void testEntrySetValueRejectsDifferentReverseOwners() {
        final DualHashBidiMap<String, Integer> map = new DualHashBidiMap<>();
        map.put(null, 1);
        map.put("a", 2);
        // Only change the forward entry. The requested value still belongs to "a", but the current value belongs to the null key.
        map.normalMap.put("a", 1);
        final Map.Entry<String, Integer> entry = map.entrySet().stream().filter(e -> "a".equals(e.getKey())).findFirst().get();
        assertEquals(1, entry.getValue());
        assertTrue(map.containsValue(1));
        assertNull(map.getKey(1));
        assertEquals("a", map.getKey(2));

        assertThrows(IllegalArgumentException.class, () -> entry.setValue(2));
        assertEquals(2, map.size());
        assertEquals(1, map.get(null));
        assertEquals(1, map.get("a"));
        assertTrue(map.containsValue(1));
        assertNull(map.getKey(1));
        assertEquals("a", map.getKey(2));
    }

    @Test
    void testEntrySetValueWithMissingReverseMappingForNullKey() {
        final DualHashBidiMap<String, Integer> map = new DualHashBidiMap<>();
        map.put(null, 1);
        // Keep the old reverse mapping so the entry key and both reverse lookups are null.
        map.normalMap.put(null, 2);
        final Map.Entry<String, Integer> entry = map.entrySet().iterator().next();
        assertEquals(2, entry.getValue());
        assertFalse(map.containsValue(2));
        assertTrue(map.containsValue(1));

        assertThrows(IllegalArgumentException.class, () -> entry.setValue(1));
        assertEquals(2, map.get(null));
        assertFalse(map.containsValue(2));
        assertTrue(map.containsValue(1));
        assertNull(map.getKey(1));
    }

    @Test
    void testInverseEntrySetValueAfterEqualKeyPut() {
        final DualHashBidiMap<Integer, String> map = new DualHashBidiMap<>();
        final BidiMap<String, Integer> inverse = map.inverseBidiMap();
        inverse.put("a", 1);
        inverse.put(new String("a"), null);
        final Map.Entry<String, Integer> entry = inverse.entrySet().iterator().next();

        assertNull(entry.setValue(null));
        assertEquals(1, map.size());
        assertEquals("a", map.get(null));
        assertTrue(inverse.containsKey("a"));
        assertNull(inverse.get("a"));
    }

    @Test
    void testIteratorSetValueAfterEqualKeyPut() {
        final DualHashBidiMap<String, Integer> map = new DualHashBidiMap<>();
        map.put("a", 1);
        map.put(new String("a"), 2);
        final MapIterator<String, Integer> it = map.mapIterator();
        assertEquals("a", it.next());

        assertEquals(2, it.setValue(2));
        assertEquals(1, map.size());
        assertEquals(2, map.get("a"));
        assertEquals("a", map.getKey(2));
        assertFalse(map.containsValue(1));
    }

//    void testCreate() throws Exception {
//        resetEmpty();
//        writeExternalFormToDisk((java.io.Serializable) map, "src/test/resources/data/test/DualHashBidiMap.emptyCollection.version4.obj");
//        resetFull();
//        writeExternalFormToDisk((java.io.Serializable) map, "src/test/resources/data/test/DualHashBidiMap.fullCollection.version4.obj");
//    }

}
