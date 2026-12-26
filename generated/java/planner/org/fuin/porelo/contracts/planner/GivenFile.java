package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record GivenFile.
 *
 * @param name A plain file name made from the id of an issue the task owns, with .md; a character a
 *     file name does not take, and a `.` at the id's end, is written as `-`, such as `web-12.md`
 *     for `web#12`. Two ids of one order never give one name.
 * @param text The issue's text, at most 65536 UTF-8 bytes.
 */
public record GivenFile(String name, String text) implements WireRecord {

    /** How it is read. */
    public static final Shape<GivenFile> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        if (!members_.sound() || name == null || text == null) {
                            return null;
                        }
                        return new GivenFile(name, text);
                    });

    /** Refuses a missing member and copies the lists. */
    public GivenFile {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<GivenFile> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("text", this.text);
        return document;
    }

    /**
     * Starts a builder with nothing set.
     *
     * @return The builder.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Starts a builder with this record's members.
     *
     * @return The builder.
     */
    public Builder toBuilder() {
        return new Builder().name(this.name).text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "GivenFile[name, text]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String text;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public GivenFile build() {
            return new GivenFile(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.text, "text"));
        }
    }
}
