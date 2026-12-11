package com.liam.bikes.model;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Tiny JSON helper so the WAR needs no third-party libraries. */
public final class Json {
    private Json() {}

    public static String q(String s) {
        if (s == null) return "null";
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"':  b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default:
                    if (c < 0x20) b.append(String.format("\\u%04x", (int) c)); else b.append(c);
            }
        }
        return b.append('"').toString();
    }

    public static <T> String array(List<T> items, Function<T, String> f) {
        return items.stream().map(f).collect(Collectors.joining(",", "[", "]"));
    }
}
