package com.pgvector;

import java.nio.ByteBuffer;
import java.sql.SQLException;
import java.util.Arrays;
import com.pgvector.PGbit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PGbitTest {
    @Test
    void testArrayConstructor() {
        PGbit vec = new PGbit(new boolean[] {false, true, false, true, false, false, false, false, true});
        assertEquals(9, vec.length());
        assertArrayEquals(new byte[] {(byte) 0b01010000, (byte) 0b10000000}, vec.toByteArray());
        assertArrayEquals(new boolean[] {false, true, false, true, false, false, false, false, true}, vec.toArray());
    }

    void testArrayConstructorEmpty() {
        PGbit vec = new PGbit(new boolean[] {});
        assertEquals(0, vec.length());
        assertArrayEquals(new byte[] {}, vec.toByteArray());
        assertArrayEquals(new boolean[] {}, vec.toArray());
    }

    @Test
    void testArrayConstructorNull() {
        PGbit vec = new PGbit((boolean[]) null);
        assertNull(vec.toArray());
        assertNull(vec.toByteArray());
        assertNull(vec.getValue());
        assertEquals(0, vec.lengthInBytes());
    }

    void testByteArrayConstructor() {
        PGbit vec = new PGbit(new byte[] {(byte) 0b10101010});
        assertEquals(8, vec.length());
        assertArrayEquals(new boolean[] {true, false, true, false, true, false, true, false}, vec.toArray());
    }

    @Test
    void testByteArrayConstructorNull() {
        PGbit vec = new PGbit((byte[]) null);
        assertNull(vec.toArray());
        assertNull(vec.toByteArray());
        assertNull(vec.getValue());
        assertEquals(0, vec.lengthInBytes());
    }

    @Test
    void testStringConstructor() throws SQLException {
        PGbit vec = new PGbit("010100001");
        assertEquals(9, vec.length());
        assertArrayEquals(new byte[] {(byte) 0b01010000, (byte) 0b10000000}, vec.toByteArray());
        assertArrayEquals(new boolean[] {false, true, false, true, false, false, false, false, true}, vec.toArray());
    }

    @Test
    void testStringConstructorNonBinary() throws SQLException {
        SQLException e = assertThrows(SQLException.class, () -> new PGbit("2"));
        assertEquals("invalid bit", e.getMessage());
    }

    @Test
    void testSetValue() throws SQLException {
        PGbit vec = new PGbit();
        vec.setValue("010100001");
        assertArrayEquals(new boolean[] {false, true, false, true, false, false, false, false, true}, vec.toArray());
    }

    @Test
    void testSetValueNull() throws SQLException {
        PGbit vec = new PGbit();
        vec.setValue(null);
        assertNull(vec.getValue());
    }

    @Test
    void testGetValue() {
        PGbit vec = new PGbit(new boolean[] {false, true, false, true, false, false, false, false, true});
        assertEquals("010100001", vec.getValue());
    }

    @Test
    void testLengthInBytes() throws SQLException {
        PGbit vec = new PGbit("010100001");
        assertEquals(6, vec.lengthInBytes());
    }

    @Test
    void testSetByteValue() throws SQLException {
        PGbit vec = new PGbit();
        ByteBuffer buffer = ByteBuffer.allocate(9);
        buffer.putInt(-1);
        buffer.putInt(3);
        buffer.put((byte) (5 << 5));
        vec.setByteValue(buffer.array(), 4);
        assertArrayEquals(new boolean[] {true, false, true}, vec.toArray());
    }

    @Test
    void testSetByteValueUnusedBits() throws SQLException {
        PGbit vec = new PGbit();
        byte[] input = {0, 0, 0, 0, 9, 0x50, (byte) 0xff};
        vec.setByteValue(input, 1);
        assertEquals("010100001", vec.getValue());
        assertArrayEquals(new byte[] {0x50, (byte) 0x80}, vec.toByteArray());
        assertEquals((byte) 0xff, input[6]);
    }

    @Test
    void testSetByteValueNoData() {
        PGbit vec = new PGbit();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 0));
    }

    @Test
    void testSetByteValueMissingData() {
        PGbit vec = new PGbit();
        ByteBuffer buffer = ByteBuffer.allocate(4);
        buffer.putInt(1);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 0));
    }

    @Test
    void testSetByteValueNegativeOffset() {
        PGbit vec = new PGbit();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), -1));
    }

    @Test
    void testSetByteValueHighOffset() {
        PGbit vec = new PGbit();
        ByteBuffer buffer = ByteBuffer.allocate(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> vec.setByteValue(buffer.array(), 1));
    }

    @Test
    void testSetByteValueNegativeLength() throws SQLException {
        PGbit vec = new PGbit("101");
        ByteBuffer buffer = ByteBuffer.allocate(4);
        buffer.putInt(-1);
        SQLException e = assertThrows(SQLException.class, () -> vec.setByteValue(buffer.array(), 0));
        assertEquals("negative length", e.getMessage());
        assertEquals("101", vec.getValue());
    }

    @Test
    void testToBytes() {
        PGbit vec = new PGbit(new boolean[] {true, false, true});
        byte[] bytes = new byte[9];
        vec.toBytes(bytes, 4);
        ByteBuffer buffer = ByteBuffer.allocate(9);
        buffer.putInt(0);
        buffer.putInt(3);
        buffer.put((byte) (5 << 5));
        assertArrayEquals(buffer.array(), bytes);
    }

    @Test
    void testLength() throws SQLException {
        PGbit vec = new PGbit("101");
        assertEquals(3, vec.length());
    }

    @Test
    void testToByteArray() throws SQLException {
        PGbit vec = new PGbit("101");
        assertArrayEquals(new byte[] {(byte) 0b10100000}, vec.toByteArray());
    }

    @Test
    void testToArray() throws SQLException {
        PGbit vec = new PGbit("101");
        assertArrayEquals(new boolean[] {true, false, true}, vec.toArray());
    }
}
