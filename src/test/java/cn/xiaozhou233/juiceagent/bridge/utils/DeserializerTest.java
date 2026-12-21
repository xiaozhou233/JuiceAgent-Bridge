package cn.xiaozhou233.juiceagent.bridge.utils;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeserializerTest {

    @Test
    void parsesBasicKeyValuePairs() {
        Deserializer deserializer = new Deserializer("Name=test;Port=8080;Enabled=true");

        assertEquals("test", deserializer.get("Name", null));
        assertEquals("8080", deserializer.get("Port", null));
        assertEquals("true", deserializer.get("Enabled", null));
        assertEquals(3, deserializer.size());
        assertTrue(deserializer.has("Name"));
        assertFalse(deserializer.has("Missing"));
    }

    @Test
    void preservesInsertionOrder() {
        Deserializer deserializer = new Deserializer("c=3;a=1;b=2");

        assertEquals(
                Arrays.asList("c", "a", "b"),
                Arrays.asList(deserializer.deserialize().keySet().toArray())
        );
    }

    @Test
    void handlesEscapedSeparatorsAndSlashes() {
        Deserializer deserializer = new Deserializer("A=hello\\;world;Eq=x\\=y;Tail=end\\\\");

        assertEquals("hello;world", deserializer.get("A", null));
        assertEquals("x=y", deserializer.get("Eq", null));
        assertEquals("end\\", deserializer.get("Tail", null));
        assertEquals(3, deserializer.size());
    }

    @Test
    void keepsUnescapedEqualsSignsInValue() {
        Deserializer deserializer = new Deserializer("Expr=a=b=c;Other=ok");

        assertEquals("a=b=c", deserializer.get("Expr", null));
        assertEquals("ok", deserializer.get("Other", null));
    }

    @Test
    void keepsTrailingBackslash() {
        Deserializer deserializer = new Deserializer("Key=value\\");

        assertEquals("value\\", deserializer.get("Key", null));
    }

    @Test
    void handlesEmptyAndNullInput() {
        Deserializer nullInput = new Deserializer(null);
        Deserializer emptyInput = new Deserializer("");

        assertTrue(nullInput.isEmpty());
        assertTrue(emptyInput.isEmpty());
        assertEquals(null, emptyInput.get("key", null));
    }

    @Test
    void storesEmptyValues() {
        Deserializer deserializer = new Deserializer("Key=;Next=1");

        assertTrue(deserializer.has("Key"));
        assertEquals("", deserializer.get("Key", "default"));
        assertEquals("1", deserializer.get("Next", null));
        assertEquals(2, deserializer.size());
    }

    @Test
    void duplicateKeysUseLastValue() {
        Deserializer deserializer = new Deserializer("Key=first;Key=second");

        assertEquals("second", deserializer.get("Key", null));
        assertEquals(1, deserializer.size());
    }

    @Test
    void parsesPrimitiveTypesWithFallbackDefaults() {
        Deserializer deserializer = new Deserializer(
                "i=42;l=1234567890123;d=3.14;f=2.5;bad=not-a-number");

        assertEquals(42, deserializer.getInt("i", 0));
        assertEquals(1234567890123L, deserializer.getLong("l", 0L));
        assertEquals(3.14, deserializer.getDouble("d", 0.0));
        assertEquals(2.5f, deserializer.getFloat("f", 0.0f));

        assertEquals(7, deserializer.getInt("bad", 7));
        assertEquals(7L, deserializer.getLong("bad", 7L));
        assertEquals(7.5, deserializer.getDouble("bad", 7.5));
        assertEquals(7.5f, deserializer.getFloat("bad", 7.5f));
        assertEquals(9, deserializer.getInt("missing", 9));
    }

    @Test
    void parsesBooleanValuesWithFallbackDefaults() {
        Deserializer deserializer = new Deserializer("t=true;one=1;f=false;zero=0;upper=TRUE;invalid=yes");

        assertTrue(deserializer.getBoolean("t", false));
        assertTrue(deserializer.getBoolean("one", false));
        assertTrue(deserializer.getBoolean("upper", false));
        assertFalse(deserializer.getBoolean("f", true));
        assertFalse(deserializer.getBoolean("zero", true));
        assertTrue(deserializer.getBoolean("invalid", true));
        assertFalse(deserializer.getBoolean("missing", false));
    }

    @Test
    void supportsClearAndMapView() {
        Deserializer deserializer = new Deserializer("a=1;b=2");

        assertEquals(2, deserializer.asMap().size());
        deserializer.clear();

        assertTrue(deserializer.isEmpty());
        assertEquals(0, deserializer.size());
    }
}
