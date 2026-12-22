package org.fuin.porelo.contracts.http;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request and the answer of the tests' contract, in the form generated records have.
 *
 * @param text A required text.
 * @param secret An optional one.
 */
record Text(String text, @Nullable String secret) implements WireRecord {

    static final Shape<Text> SHAPE =
            Shapes.object(
                    members -> {
                        final String text = members.required("text", Shapes.TEXT);
                        final String secret = members.optional("secret", Shapes.TEXT);
                        return members.sound() && text != null ? new Text(text, secret) : null;
                    });

    Text(final String text) {
        this(text, null);
    }

    static Reading<Text> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("text", text);
        if (secret != null) {
            document.put("secret", secret);
        }
        return document;
    }
}
