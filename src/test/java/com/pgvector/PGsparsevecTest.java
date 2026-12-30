package com.pgvector;

import java.nio.ByteBuffer;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import com.pgvector.PGsparsevec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PGsparsevecTest {
    @Test
    void testArrayConstructor() {
        PGsparsevec vec = new PGsparsevec(new float[] {1, 0, 2, 0, 3, 0});
        assertArrayEquals(new float[] {1, 0, 2, 0, 3, 0}, vec.toArray());
    }

    @Test
    void testArrayConstructorNull() {
        PGsparsevec vec = new PGsparsevec((float[]) null);
        assertNull(vec.toArray());
        assertNull(vec.getValue());
        assertEquals(0, vec.lengthInBytes());
    }

    @Test
    void testListConstructor() {
        Float[] a = new Float[] {Float.valueOf(1), Float.valueOf(2), Float.valueOf(3)};
        PGsparsevec vec = new PGsparsevec(Arrays.asList(a));
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testListConstructorDouble() {
        Double[] a = new Double[] {Double.valueOf(1), Double.valueOf(2), Double.valueOf(3)};
        PGsparsevec vec = new PGsparsevec(Arrays.asList(a));
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testMapConstructor() {
        Map<Integer, Float> map = new HashMap<Integer, Float>();
        map.put(Integer.valueOf(2), Float.valueOf(2));
        map.put(Integer.valueOf(4), Float.valueOf(3));
        map.put(Integer.valueOf(0), Float.valueOf(1));
        map.put(Integer.valueOf(3), Float.valueOf(0));
        PGsparsevec vec = new PGsparsevec(map, 6);
        assertArrayEquals(new float[] {1, 0, 2, 0, 3, 0}, vec.toArray());
        assertArrayEquals(new int[] {0, 2, 4}, vec.getIndices());
    }

    @Test
    void testMapConstructorNull() {
        PGsparsevec vec = new PGsparsevec(null, 3);
        assertNull(vec.toArray());
        assertNull(vec.getValue());
        assertEquals(0, vec.lengthInBytes());
    }

    @Test
    void testMapConstructorEmpty() {
        PGsparsevec vec = new PGsparsevec(new HashMap<Integer, Float>(), 3);
        assertArrayEquals(new float[] {0, 0, 0}, vec.toArray());
        assertEquals("{}/3", vec.getValue());
        assertEquals(12, vec.lengthInBytes());
    }

    @Test
    void testMapConstructorDouble() {
        Map<Integer, Double> map = new HashMap<Integer, Double>();
        map.put(Integer.valueOf(2), Double.valueOf(2));
        map.put(Integer.valueOf(4), Double.valueOf(3));
        map.put(Integer.valueOf(0), Double.valueOf(1));
        map.put(Integer.valueOf(3), Double.valueOf(0));
        PGsparsevec vec = new PGsparsevec(map, 6);
        assertArrayEquals(new float[] {1, 0, 2, 0, 3, 0}, vec.toArray());
        assertArrayEquals(new int[] {0, 2, 4}, vec.getIndices());
    }

    @Test
    void testMapConstructorLowIndex() {
        Map<Integer, Float> map = new HashMap<Integer, Float>();
        map.put(Integer.valueOf(-1), Float.valueOf(0));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PGsparsevec(map, 1));
        assertEquals("index out of bounds", e.getMessage());
    }

    @Test
    void testMapConstructorHighIndex() {
        Map<Integer, Float> map = new HashMap<Integer, Float>();
        map.put(Integer.valueOf(1), Float.valueOf(0));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PGsparsevec(map, 1));
        assertEquals("index out of bounds", e.getMessage());
    }

    @Test
    void testMapConstructorNegativeDimensions() {
        Map<Integer, Float> map = new HashMap<Integer, Float>();
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PGsparsevec(map, -1));
        assertEquals("negative dimensions", e.getMessage());
    }

    @Test
    void testStringConstructor() throws SQLException {
        PGsparsevec vec = new PGsparsevec("{1:1,3:2,5:3}/6");
        assertArrayEquals(new float[] {1, 0, 2, 0, 3, 0}, vec.toArray());
    }

    @Test
    void testStringConstructorZeroElements() throws SQLException {
        PGsparsevec vec = new PGsparsevec("{}/1");
        assertArrayEquals(new float[] {0}, vec.toArray());
    }

    @Test
    void testStringConstructorEmptyString() {
        SQLException e = assertThrows(SQLException.class, () -> new PGsparsevec(""));
        assertEquals("malformed sparsevec literal", e.getMessage());
    }

    @Test
    void testStringConstructorOpenBrace() {
        SQLException e = assertThrows(SQLException.class, () -> new PGsparsevec("[1:1}/1"));
        assertEquals("malformed sparsevec literal", e.getMessage());
    }

    @Test
    void testStringConstructorCloseBrace() {
        SQLException e = assertThrows(SQLException.class, () -> new PGsparsevec("{1:1]/1"));
        assertEquals("malformed sparsevec literal", e.getMessage());
    }

    @Test
    void testStringConstructorNoSeparator() {
        SQLException e = assertThrows(SQLException.class, () -> new PGsparsevec("{0}/1"));
        assertEquals("malformed sparsevec literal", e.getMessage());
    }

    @Test
    void testStringConstructorTrailingComma() {
        assertThrows(SQLException.class, () -> new PGsparsevec("{1:1,2:2,}/3"));
    }

    @Test
    void testStringConstructorNoIndex() {
        assertThrows(NumberFormatException.class, () -> new PGsparsevec("{:1}/1"));
    }

    @Test
    void testStringConstructorNoValue() {
        assertThrows(NumberFormatException.class, () -> new PGsparsevec("{1:}/1"));
    }

    @Test
    void testStringConstructorNonNumberIndex() {
        assertThrows(NumberFormatException.class, () -> new PGsparsevec("{a:1}/1"));
    }

    @Test
    void testStringConstructorNonNumberValue() {
        assertThrows(NumberFormatException.class, () -> new PGsparsevec("{1:a}/1"));
    }

    @Test
    void testStringConstructorLowIndex() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PGsparsevec("{0:1}/1"));
        assertEquals("index out of bounds", e.getMessage());
    }

    @Test
    void testStringConstructorHighIndex() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PGsparsevec("{2:1}/1"));
        assertEquals("index out of bounds", e.getMessage());
    }

    @Test
    void testStringConstructorDuplicateIndex() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PGsparsevec("{1:0,1:0}/1"));
        assertEquals("duplicate index", e.getMessage());
    }

    @Test
    void testStringConstructorZeroValue() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PGsparsevec("{1:0}/1"));
        assertEquals("zero value", e.getMessage());
    }

    @Test
    void testStringConstructorNegativeDimensions() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PGsparsevec("{}/-1"));
        assertEquals("negative dimensions", e.getMessage());
    }

    @Test
    void testStringConstructorNonNumberDimensions() {
        assertThrows(NumberFormatException.class, () -> new PGsparsevec("{}/a"));
    }

    @Test
    void testSetValue() throws SQLException {
        PGsparsevec vec = new PGsparsevec();
        vec.setValue("{1:1.0,3:2.0,5:3.0}/6");
        assertArrayEquals(new float[] {1, 0, 2, 0, 3, 0}, vec.toArray());
    }

    @Test
    void testSetValueNull() throws SQLException {
        PGsparsevec vec = new PGsparsevec();
        vec.setValue(null);
        assertNull(vec.getValue());
    }

    @Test
    void testGetValue() {
        PGsparsevec vec = new PGsparsevec(new float[] {1, 0, 2, 0, 3, 0});
        assertEquals("{1:1.0,3:2.0,5:3.0}/6", vec.getValue());
    }

    @Test
    void testLengthInBytes() {
        PGsparsevec vec = new PGsparsevec(new float[] {1, 0, 2, 0, 3, 0});
        assertEquals(36, vec.lengthInBytes());
    }

    @Test
    void testSetByteValue() throws SQLException {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(40);
        buffer.putInt(-1);
        buffer.putInt(6);
        buffer.putInt(3);
        buffer.putInt(0);
        buffer.putInt(0);
        buffer.putInt(2);
        buffer.putInt(4);
        buffer.putFloat(1);
        buffer.putFloat(2);
        buffer.putFloat(3);
        vec.setByteValue(buffer.array(), 4);
        assertArrayEquals(new float[] {1, 0, 2, 0, 3, 0}, vec.toArray());
    }

    @Test
    void testSetByteValueNegativeDimensions() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(12);
        buffer.putInt(-1);
        buffer.putInt(0);
        buffer.putInt(0);
        SQLException e = assertThrows(SQLException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("negative dimensions", e.getMessage());
    }

    @Test
    void testSetByteValueNegativeNnz() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(12);
        buffer.putInt(3);
        buffer.putInt(-1);
        buffer.putInt(0);
        SQLException e = assertThrows(SQLException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("negative number of elements", e.getMessage());
    }

    @Test
    void testSetByteValueNonZeroUnused() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(12);
        buffer.putInt(0);
        buffer.putInt(0);
        buffer.putInt(1);
        SQLException e = assertThrows(SQLException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("expected unused to be 0", e.getMessage());
    }

    @Test
    void testSetByteValueLowIndex() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(20);
        buffer.putInt(1);
        buffer.putInt(1);
        buffer.putInt(0);
        buffer.putInt(-1);
        buffer.putFloat(0);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("index out of bounds", e.getMessage());
    }

    @Test
    void testSetByteValueHighIndex() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(20);
        buffer.putInt(1);
        buffer.putInt(1);
        buffer.putInt(0);
        buffer.putInt(1);
        buffer.putFloat(0);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("index out of bounds", e.getMessage());
    }

    @Test
    void testSetByteValueDuplicateIndex() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(28);
        buffer.putInt(1);
        buffer.putInt(2);
        buffer.putInt(0);
        buffer.putInt(0);
        buffer.putInt(0);
        buffer.putFloat(1);
        buffer.putFloat(1);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("duplicate index", e.getMessage());
    }

    @Test
    void testSetByteValueZeroValue() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(20);
        buffer.putInt(1);
        buffer.putInt(1);
        buffer.putInt(0);
        buffer.putInt(0);
        buffer.putFloat(0);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("zero value", e.getMessage());
    }

    @Test
    void testSetByteValueNoData() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 0));
    }

    @Test
    void testSetByteValueMissingData() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(12);
        buffer.putInt(1);
        buffer.putInt(1);
        buffer.putInt(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 0));
    }

    @Test
    void testSetByteValueNegativeOffset() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), -1));
    }

    @Test
    void testSetByteValueHighOffset() {
        PGsparsevec vec = new PGsparsevec();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 1));
    }

    @Test
    void testToBytes() {
        PGsparsevec vec = new PGsparsevec(new float[] {1, 0, 2, 0, 3, 0});
        byte[] bytes = new byte[40];
        vec.toBytes(bytes, 4);
        ByteBuffer buffer = ByteBuffer.allocate(40);
        buffer.putInt(0);
        buffer.putInt(6);
        buffer.putInt(3);
        buffer.putInt(0);
        buffer.putInt(0);
        buffer.putInt(2);
        buffer.putInt(4);
        buffer.putFloat(1);
        buffer.putFloat(2);
        buffer.putFloat(3);
        assertArrayEquals(buffer.array(), bytes);
    }

    @Test
    void testToBytesEmptyBuffer() {
        PGsparsevec vec = new PGsparsevec(new float[] {});
        byte[] bytes = new byte[0];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.toBytes(bytes, 0));
    }

    @Test
    void testToBytesNegativeOffset() {
        PGsparsevec vec = new PGsparsevec(new float[] {});
        byte[] bytes = new byte[12];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.toBytes(bytes, -1));
    }

    @Test
    void testToArray() {
        Map<Integer, Float> map = new HashMap<Integer, Float>();
        map.put(Integer.valueOf(0), Float.valueOf(1));
        map.put(Integer.valueOf(2), Float.valueOf(2));
        map.put(Integer.valueOf(4), Float.valueOf(3));
        PGsparsevec vec = new PGsparsevec(map, 6);
        assertArrayEquals(new float[] {1, 0, 2, 0, 3, 0}, vec.toArray());
    }

    @Test
    void testGetDimensions() {
        PGsparsevec vec = new PGsparsevec(new float[] {1, 0, 2, 0, 3, 0});
        assertEquals(6, vec.getDimensions());
    }

    @Test
    void testGetIndices() {
        PGsparsevec vec = new PGsparsevec(new float[] {1, 0, 2, 0, 3, 0});
        assertArrayEquals(new int[] {0, 2, 4}, vec.getIndices());
    }

    @Test
    void testGetValues() {
        PGsparsevec vec = new PGsparsevec(new float[] {1, 0, 2, 0, 3, 0});
        assertArrayEquals(new float[] {1, 2, 3}, vec.getValues());
    }
}
