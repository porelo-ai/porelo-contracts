package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A held comment's file on one side: exactly one of content and withheld is there.
 *
 * @param content The whole file's bytes, standard base64, "" for an empty file. Nothing says their
 *     encoding, or that they are text.
 * @param withheld tooLarge: above 1048576 bytes, or git's own limit of memory or time ended the
 *     reading, so it promises no size. notARegularFile: a link, a submodule or a directory, or a
 *     path whose parent is a link; none is followed. commitGone: the mirror no longer holds that
 *     side's commit, or, for old, the base is not known.
 */
public record HeldItemFileSide(@Nullable String content, @Nullable String withheld)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldItemFileSide> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String content = members_.optional("content", Shapes.TEXT);
                        final String withheld = members_.optional("withheld", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new HeldItemFileSide(content, withheld);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldItemFileSide> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.content != null) {
            document.put("content", this.content);
        }
        if (this.withheld != null) {
            document.put("withheld", this.withheld);
        }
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
        return new Builder().content(this.content).withheld(this.withheld);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldItemFileSide[content, withheld]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String content;
        private @Nullable String withheld;

        private Builder() {}

        /**
         * Sets content.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder content(final @Nullable String value) {
            this.content = value;
            return this;
        }

        /**
         * Sets withheld.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder withheld(final @Nullable String value) {
            this.withheld = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldItemFileSide build() {
            return new HeldItemFileSide(this.content, this.withheld);
        }
    }
}
