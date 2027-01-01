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
package org.apache.commons.collections4;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * This class is left over from the JUnit 3 implementation.
 */
public class BulkTest {

    /** Path to test data resources. */
    protected static final String TEST_DATA_PATH = "src/test/resources/org/apache/commons/collections4/data/test/";

    /** Path to test properties resources. */
    public static final String TEST_PROPERTIES_PATH = "src/test/resources/org/apache/commons/collections4/properties/";

    @SuppressWarnings("unchecked")
    public static <T> T deserialize(final byte[] serialized) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(serialized))) {
            return (T) in.readObject();
        }
    }

    public static Object deserialize(final Path path) throws IOException, ClassNotFoundException {
        return deserialize(Files.readAllBytes(path));
    }

    protected static void replaceInt(final byte[] bytes, final int from, final int to) {
        for (int i = 0; i + 4 <= bytes.length; i++) {
            if (((bytes[i] & 0xFF) << 24 | (bytes[i + 1] & 0xFF) << 16
                    | (bytes[i + 2] & 0xFF) << 8 | bytes[i + 3] & 0xFF) == from) {
                bytes[i] = (byte) (to >>> 24);
                bytes[i + 1] = (byte) (to >>> 16);
                bytes[i + 2] = (byte) (to >>> 8);
                bytes[i + 3] = (byte) to;
                return;
            }
        }
        throw new IllegalStateException("marker not found in stream");
    }

    public static byte[] serialize(final Object object) throws IOException {
        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(object);
        }
        return baos.toByteArray();
    }

    public static <T> T serializeDeserialize(final T obj) throws IOException, ClassNotFoundException {
        return deserialize(serialize(obj));
    }

    /**
     * The full name of this bulk test instance.
     */
    private final String verboseName;

    /**
     * The name of the simple test method.
     */
    private final String name;

    /**
     * Constructs a new {@code BulkTest} instance that will run the specified simple test.
     */
    public BulkTest() {
        this.name = getClass().getSimpleName();
        this.verboseName = getClass().getName();
    }

    /**
     * Gets the name of the simple test method of this {@code BulkTest}.
     *
     * @return The name of the simple test method of this {@code BulkTest}.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the display name of this {@code BulkTest}.
     *
     * @return The display name of this {@code BulkTest}.
     */
    @Override
    public String toString() {
        return getName() + "(" + verboseName + ") ";
    }

}
