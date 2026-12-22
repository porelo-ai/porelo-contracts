package org.fuin.porelo.contracts.adapter.ecosystem;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A credential the settings hold that is not offered, and why, so the person sees what was left
 * out: reason is in the adapter's words and never what the settings hold. file, line and origin are
 * as for Offer.
 *
 * @param id The member id.
 * @param reason The member reason.
 * @param file The member file.
 * @param line The member line.
 * @param origin Whose settings hold a credential. One of `YOURS`, `MACHINE`.
 */
public record NotOffered(String id, String reason, String file, long line, SettingsOrigin origin)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NotOffered> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String file = members_.required("file", Shapes.TEXT);
                        final Long line = members_.required("line", Shapes.WHOLE);
                        final SettingsOrigin origin =
                                members_.required("origin", Shapes.word(SettingsOrigin::of));
                        if (!members_.sound()
                                || id == null
                                || reason == null
                                || file == null
                                || line == null
                                || origin == null) {
                            return null;
                        }
                        return new NotOffered(id, reason, file, line, origin);
                    });

    /** Refuses a missing member and copies the lists. */
    public NotOffered {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(reason, "reason");
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(origin, "origin");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NotOffered> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("reason", this.reason);
        document.put("file", this.file);
        document.put("line", this.line);
        document.put("origin", this.origin.text());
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
        return new Builder()
                .id(this.id)
                .reason(this.reason)
                .file(this.file)
                .line(this.line)
                .origin(this.origin);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NotOffered[id, reason, file, line, origin]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String reason;
        private @Nullable String file;
        private @Nullable Long line;
        private @Nullable SettingsOrigin origin;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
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
         * Sets file.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder file(final String value) {
            this.file = value;
            return this;
        }

        /**
         * Sets line.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder line(final long value) {
            this.line = value;
            return this;
        }

        /**
         * Sets origin.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder origin(final SettingsOrigin value) {
            this.origin = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NotOffered build() {
            return new NotOffered(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.reason, "reason"),
                    Objects.requireNonNull(this.file, "file"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.origin, "origin"));
        }
    }
}
