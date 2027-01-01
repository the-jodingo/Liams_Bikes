package com.liam.bikes;

import static org.junit.Assert.assertEquals;

import com.liam.bikes.model.Json;
import org.junit.Test;

public class JsonTest {

    @Test public void quotesAndBackslashesCannotEndTheText() {
        assertEquals("\"a\\\"b\\\\c\"", Json.q("a\"b\\c"));
    }

    @Test public void controlCharactersAreEscaped() {
        assertEquals("\"a\\n\\u0001\"", Json.q("a\n\u0001"));
    }

    @Test public void nullStaysNull() {
        assertEquals("null", Json.q(null));
    }
}
