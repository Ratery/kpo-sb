package com.hse.finance.template;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A minimal JSON parser that supports the subset of JSON structures required by the
 * finance application: objects, arrays, strings, numbers, booleans and null values.
 *
 * <p>The implementation intentionally avoids external dependencies so the project can
 * be built in restricted environments where downloading libraries is not possible.</p>
 */
public final class JsonParser {
    private final String text;
    private int position;

    private JsonParser(String text) {
        this.text = text;
    }

    public static Object parse(String text) {
        Objects.requireNonNull(text, "text");
        JsonParser parser = new JsonParser(text);
        Object value = parser.parseValue();
        parser.skipWhitespace();
        if (!parser.isEnd()) {
            throw new IllegalArgumentException("Unexpected trailing characters in JSON");
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String text) {
        Object value = parse(text);
        if (value instanceof Map<?, ?> map) {
            return (Map<String, Object>) map;
        }
        throw new IllegalArgumentException("JSON root is not an object");
    }

    @SuppressWarnings("unchecked")
    public static List<Object> parseArray(String text) {
        Object value = parse(text);
        if (value instanceof List<?> list) {
            return (List<Object>) list;
        }
        throw new IllegalArgumentException("JSON root is not an array");
    }

    private Object parseValue() {
        skipWhitespace();
        if (isEnd()) {
            throw new IllegalArgumentException("Unexpected end of JSON input");
        }
        char ch = current();
        return switch (ch) {
            case '{' -> parseObject();
            case '[' -> parseArray();
            case '"' -> parseString();
            case 't', 'f' -> parseBoolean();
            case 'n' -> parseNull();
            default -> parseNumber();
        };
    }

    private Map<String, Object> parseObject() {
        expect('{');
        skipWhitespace();
        Map<String, Object> result = new LinkedHashMap<>();
        if (peek('}')) {
            expect('}');
            return result;
        }
        while (true) {
            String key = parseString();
            skipWhitespace();
            expect(':');
            Object value = parseValue();
            result.put(key, value);
            skipWhitespace();
            if (peek('}')) {
                expect('}');
                break;
            }
            expect(',');
            skipWhitespace();
        }
        return result;
    }

    private List<Object> parseArray() {
        expect('[');
        skipWhitespace();
        List<Object> result = new ArrayList<>();
        if (peek(']')) {
            expect(']');
            return result;
        }
        while (true) {
            Object value = parseValue();
            result.add(value);
            skipWhitespace();
            if (peek(']')) {
                expect(']');
                break;
            }
            expect(',');
            skipWhitespace();
        }
        return result;
    }

    private String parseString() {
        expect('"');
        StringBuilder builder = new StringBuilder();
        while (!isEnd()) {
            char ch = next();
            if (ch == '"') {
                return builder.toString();
            }
            if (ch == '\\') {
                if (isEnd()) {
                    throw new IllegalArgumentException("Invalid escape sequence in string");
                }
                char escaped = next();
                builder.append(switch (escaped) {
                    case '"' -> '"';
                    case '\\' -> '\\';
                    case '/' -> '/';
                    case 'b' -> '\b';
                    case 'f' -> '\f';
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    case 't' -> '\t';
                    case 'u' -> parseUnicode();
                    default -> throw new IllegalArgumentException("Unsupported escape sequence: \\" + escaped);
                });
            } else {
                builder.append(ch);
            }
        }
        throw new IllegalArgumentException("Unterminated string literal");
    }

    private char parseUnicode() {
        if (position + 4 > text.length()) {
            throw new IllegalArgumentException("Incomplete unicode escape sequence");
        }
        int codePoint = 0;
        for (int i = 0; i < 4; i++) {
            char hex = text.charAt(position++);
            codePoint <<= 4;
            if (hex >= '0' && hex <= '9') {
                codePoint |= hex - '0';
            } else if (hex >= 'a' && hex <= 'f') {
                codePoint |= 10 + (hex - 'a');
            } else if (hex >= 'A' && hex <= 'F') {
                codePoint |= 10 + (hex - 'A');
            } else {
                throw new IllegalArgumentException("Invalid unicode escape character: " + hex);
            }
        }
        return (char) codePoint;
    }

    private Object parseBoolean() {
        if (peek("true")) {
            position += 4;
            return Boolean.TRUE;
        } else if (peek("false")) {
            position += 5;
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Invalid boolean literal");
    }

    private Object parseNull() {
        if (peek("null")) {
            position += 4;
            return null;
        }
        throw new IllegalArgumentException("Invalid null literal");
    }

    private Object parseNumber() {
        int start = position;
        if (peek('-')) {
            position++;
        }
        if (peek('0')) {
            position++;
        } else {
            parseDigits();
        }
        if (peek('.')) {
            position++;
            parseDigits();
        }
        if (peek('e') || peek('E')) {
            position++;
            if (peek('+') || peek('-')) {
                position++;
            }
            parseDigits();
        }
        String number = text.substring(start, position);
        try {
            return new BigDecimal(number);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number: " + number, e);
        }
    }

    private void parseDigits() {
        if (!Character.isDigit(current())) {
            throw new IllegalArgumentException("Invalid number format");
        }
        while (!isEnd() && Character.isDigit(current())) {
            position++;
        }
    }

    private boolean peek(String literal) {
        return text.regionMatches(position, literal, 0, literal.length());
    }

    private void expect(char expected) {
        if (isEnd() || current() != expected) {
            throw new IllegalArgumentException("Expected '" + expected + "' but found '" + (isEnd() ? "<eof>" : current()) + "'");
        }
        position++;
    }

    private boolean peek(char expected) {
        return !isEnd() && current() == expected;
    }

    private char next() {
        if (isEnd()) {
            throw new IllegalArgumentException("Unexpected end of JSON input");
        }
        return text.charAt(position++);
    }

    private char current() {
        if (isEnd()) {
            throw new IllegalArgumentException("Unexpected end of JSON input");
        }
        return text.charAt(position);
    }

    private void skipWhitespace() {
        while (!isEnd() && Character.isWhitespace(current())) {
            position++;
        }
    }

    private boolean isEnd() {
        return position >= text.length();
    }
}
