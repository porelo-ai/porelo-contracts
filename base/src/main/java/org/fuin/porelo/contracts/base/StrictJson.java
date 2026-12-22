package org.fuin.porelo.contracts.base;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import org.jspecify.annotations.Nullable;

/**
 * Reads a body from outside as RFC 8259 has it, where {@link Json} is more lenient: bytes that are
 * no UTF-8, a control character inside a text and any whitespace but the four JSON names are
 * refused.
 */
public final class StrictJson {

    private StrictJson() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Parses a document.
     *
     * @param utf8 Its bytes.
     * @return As {@link Json#parseExact(byte[], int)} gives it.
     * @throws JsonException If it is no JSON; the message holds nothing of the document.
     */
    public static @Nullable Object parse(final byte[] utf8) {
        try {
            StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(utf8));
        } catch (final CharacterCodingException ex) {
            throw new JsonException("The document is not UTF-8");
        }
        boolean text = false;
        for (int i = 0; i < utf8.length; i++) {
            final int each = utf8[i];
            if (text && each == '\\') {
                i++;
            } else if (each == '"') {
                text = !text;
            } else if (text ? each >= 0 && each < 0x20 : !plain(each)) {
                throw new JsonException("The document holds a character JSON does not allow there");
            }
        }
        try {
            return Json.parseExact(utf8, utf8.length);
        } catch (final JsonException ex) {
            // Json's own words quote a name or a number; only the place is told on.
            final String told = String.valueOf(ex.getMessage());
            final int place = told.lastIndexOf(" at offset ");
            throw new JsonException(
                    "The document is no JSON" + (place < 0 ? "" : told.substring(place)));
        }
    }

    /** Outside a text JSON is printable ASCII and four kinds of whitespace. */
    private static boolean plain(final int each) {
        return each > 0x20 && each < 0x7F
                || each == ' '
                || each == '\t'
                || each == '\n'
                || each == '\r';
    }
}
