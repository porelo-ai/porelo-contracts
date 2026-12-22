package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One path tighten did not change.
 *
 * @param path The member path.
 * @param reason LINK it is a link by now, and changing it would follow the link REFUSED another uid
 *     owns it, or the file system refused GONE it went away after it was found, which leaves
 *     nothing to read
 */
public record LeftLoose(String path, String reason) implements WireRecord {

    /** How it is read. */
    public static final Shape<LeftLoose> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        if (!members_.sound() || path == null || reason == null) {
                            return null;
                        }
                        return new LeftLoose(path, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public LeftLoose {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(reason, "reason");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LeftLoose> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("path", this.path);
        document.put("reason", this.reason);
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
        return new Builder().path(this.path).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LeftLoose[path, reason]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable String reason;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LeftLoose build() {
            return new LeftLoose(
                    Objects.requireNonNull(this.path, "path"),
                    Objects.requireNonNull(this.reason, "reason"));
        }
    }
}
