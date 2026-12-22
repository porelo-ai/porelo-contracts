package org.fuin.porelo.contracts.http.standin;

import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/** The request and the answer of the tests' contract. */
record Text(String text) implements WireRecord {

    static final Shape<Text> SHAPE =
            Shapes.object(
                    members -> {
                        final String text = members.required("text", Shapes.TEXT);
                        return members.sound() && text != null ? new Text(text) : null;
                    });

    static Reading<Text> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        return Map.of("text", text);
    }
}
