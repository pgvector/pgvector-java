package com.pgvector;

import java.sql.SQLException;
import java.util.Arrays;
import com.pgvector.PGhalfvec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PGhalfvecTest {
    @Test
    void testArrayConstructor() {
        PGhalfvec vec = new PGhalfvec(new float[] {1, 2, 3});
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testListConstructor() {
        Float[] a = new Float[] {Float.valueOf(1), Float.valueOf(2), Float.valueOf(3)};
        PGhalfvec vec = new PGhalfvec(Arrays.asList(a));
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testListConstructorDouble() {
        Double[] a = new Double[] {Double.valueOf(1), Double.valueOf(2), Double.valueOf(3)};
        PGhalfvec vec = new PGhalfvec(Arrays.asList(a));
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testStringConstructor() throws SQLException {
        PGhalfvec vec = new PGhalfvec("[1,2,3]");
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testStringConstructorZeroDimensions() throws SQLException {
        PGhalfvec vec = new PGhalfvec("[]");
        assertArrayEquals(new float[] {}, vec.toArray());
    }

    @Test
    void testStringConstructorEmptyString() {
        SQLException e = assertThrows(SQLException.class, () -> new PGhalfvec(""));
        assertEquals("malformed halfvec literal", e.getMessage());
    }

    @Test
    void testStringConstructorOpenBracket() {
        SQLException e = assertThrows(SQLException.class, () -> new PGhalfvec("{1]"));
        assertEquals("malformed halfvec literal", e.getMessage());
    }

    @Test
    void testStringConstructorCloseBracket() {
        SQLException e = assertThrows(SQLException.class, () -> new PGhalfvec("[1}"));
        assertEquals("malformed halfvec literal", e.getMessage());
    }

    @Test
    void testStringConstructorTrailingComma() {
        assertThrows(NumberFormatException.class, () -> new PGhalfvec("[1,2,]"));
    }

    @Test
    void testStringConstructorNonNumber() {
        assertThrows(NumberFormatException.class, () -> new PGhalfvec("[a]"));
    }

    @Test
    void testSetValue() throws SQLException {
        PGhalfvec vec = new PGhalfvec();
        vec.setValue("[1.0,2.0,3.0]");
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }

    @Test
    void testSetValueNull() throws SQLException {
        PGhalfvec vec = new PGhalfvec();
        vec.setValue(null);
        assertNull(vec.getValue());
    }

    @Test
    void testGetValue() {
        PGhalfvec vec = new PGhalfvec(new float[] {1, 2, 3});
        assertEquals("[1.0,2.0,3.0]", vec.getValue());
    }

    @Test
    void testToArray() throws SQLException {
        PGhalfvec vec = new PGhalfvec("[1,2,3]");
        assertArrayEquals(new float[] {1, 2, 3}, vec.toArray());
    }
}
