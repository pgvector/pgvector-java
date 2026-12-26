package com.pgvector;

import java.nio.ByteBuffer;
import java.sql.SQLException;
import java.util.Arrays;
import com.pgvector.PGvector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PGvectorTest {
    @Test
    void testArrayConstructor() {
        PGvector vec = new PGvector(new float[] {1, 2, 3});
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testListConstructor() {
        Float[] a = new Float[] {Float.valueOf(1), Float.valueOf(2), Float.valueOf(3)};
        PGvector vec = new PGvector(Arrays.asList(a));
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testListConstructorDouble() {
        Double[] a = new Double[] {Double.valueOf(1), Double.valueOf(2), Double.valueOf(3)};
        PGvector vec = new PGvector(Arrays.asList(a));
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testStringConstructor() throws SQLException {
        PGvector vec = new PGvector("[1,2,3]");
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testStringConstructorZeroDimensions() throws SQLException {
        PGvector vec = new PGvector("[]");
        assertArrayEquals(new float[] {}, vec.toArray());
    }

    @Test
    void testStringConstructorEmptyString() {
        SQLException e = assertThrows(SQLException.class, () -> new PGvector(""));
        assertEquals("malformed vector literal", e.getMessage());
    }

    @Test
    void testStringConstructorOpenBracket() {
        SQLException e = assertThrows(SQLException.class, () -> new PGvector("{1]"));
        assertEquals("malformed vector literal", e.getMessage());
    }

    @Test
    void testStringConstructorCloseBracket() {
        SQLException e = assertThrows(SQLException.class, () -> new PGvector("[1}"));
        assertEquals("malformed vector literal", e.getMessage());
    }

    @Test
    void testStringConstructorTrailingComma() {
        assertThrows(NumberFormatException.class, () -> new PGvector("[1,2,]"));
    }

    @Test
    void testStringConstructorNonNumber() {
        assertThrows(NumberFormatException.class, () -> new PGvector("[a]"));
    }

    @Test
    void testSetValue() throws SQLException {
        PGvector vec = new PGvector();
        vec.setValue("[1.0,2.0,3.0]");
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testSetValueNull() throws SQLException {
        PGvector vec = new PGvector();
        vec.setValue(null);
        assertNull(vec.getValue());
    }

    @Test
    void testGetValue() {
        PGvector vec = new PGvector(new float[] {1, 2, 3});
        assertEquals("[1.0,2.0,3.0]", vec.getValue());
    }

    @Test
    void testLengthInBytes() {
        PGvector vec = new PGvector(new float[] {1, 2, 3});
        assertEquals(16, vec.lengthInBytes());
    }

    @Test
    void testSetByteValue() throws SQLException {
        PGvector vec = new PGvector();
        ByteBuffer buffer = ByteBuffer.allocate(20);
        buffer.putInt(-1);
        buffer.putShort((short) 3);
        buffer.putShort((short) 0);
        buffer.putFloat(1);
        buffer.putFloat(2);
        buffer.putFloat(3);
        vec.setByteValue(buffer.array(), 4);
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testSetByteValueNegativeDimensions() {
        PGvector vec = new PGvector();
        ByteBuffer buffer = ByteBuffer.allocate(4);
        buffer.putShort((short) -1);
        buffer.putShort((short) 0);
        SQLException e = assertThrows(SQLException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("negative dimensions", e.getMessage());
    }

    @Test
    void testSetByteValueNonZeroUnused() {
        PGvector vec = new PGvector();
        ByteBuffer buffer = ByteBuffer.allocate(4);
        buffer.putShort((short) 0);
        buffer.putShort((short) 1);
        SQLException e = assertThrows(SQLException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("expected unused to be 0", e.getMessage());
    }

    @Test
    void testSetByteValueNoData() {
        PGvector vec = new PGvector();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 0));
    }

    @Test
    void testSetByteValueMissingData() {
        PGvector vec = new PGvector();
        ByteBuffer buffer = ByteBuffer.allocate(4);
        buffer.putShort((short) 1);
        buffer.putShort((short) 0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 0));
    }

    @Test
    void testSetByteValueNegativeOffset() {
        PGvector vec = new PGvector();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), -1));
    }

    @Test
    void testSetByteValueHighOffset() {
        PGvector vec = new PGvector();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 1));
    }

    @Test
    void testToBytes() {
        PGvector vec = new PGvector(new float[] {1, 2, 3});
        byte[] bytes = new byte[20];
        vec.toBytes(bytes, 4);
        ByteBuffer buffer = ByteBuffer.allocate(20);
        buffer.putInt(0);
        buffer.putShort((short) 3);
        buffer.putShort((short) 0);
        buffer.putFloat(1);
        buffer.putFloat(2);
        buffer.putFloat(3);
        assertArrayEquals(buffer.array(), bytes);
    }

    @Test
    void testToBytesHighDimensions() {
        float[] arr = new float[32768];
        PGvector vec = new PGvector(arr);
        byte[] bytes = new byte[0];
        RuntimeException e = assertThrows(RuntimeException.class, () -> vec.toBytes(bytes, 0));
        assertEquals("too many dimensions", e.getMessage());
    }

    @Test
    void testToBytesEmptyBuffer() {
        PGvector vec = new PGvector(new float[] {1, 2, 3});
        byte[] bytes = new byte[0];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.toBytes(bytes, 0));
    }

    @Test
    void testToBytesNegativeOffset() {
        PGvector vec = new PGvector(new float[] {1, 2, 3});
        byte[] bytes = new byte[16];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.toBytes(bytes, -1));
    }

    @Test
    void testToArray() throws SQLException {
        PGvector vec = new PGvector("[1,2,3]");
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }
}
