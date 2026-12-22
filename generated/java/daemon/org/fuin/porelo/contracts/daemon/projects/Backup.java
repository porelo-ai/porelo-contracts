package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One backup of a repository's mirror.
 *
 * @param taken When it was written, ISO-8601.
 * @param bundle Absolute path on the daemon's machine.
 * @param refs How many pushes were waiting for review when it was taken. What a restore would bring
 *     back.
 * @param present Whether that file is still there. A record is not the bundle: the file can be
 *     moved, deleted or replaced afterwards and nothing here would know, so an absent one is shown
 *     rather than quietly dropped - somebody moved it, and that is worth seeing.
 * @param bytes Its size now, or 0 when it is gone. Not what it was when taken: this is read from
 *     disk, and claiming a size for a file that is not there would be inventing one.
 */
public record Backup(String taken, String bundle, long refs, boolean present, long bytes)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Backup> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String taken = members_.required("taken", Shapes.TEXT);
                        final String bundle = members_.required("bundle", Shapes.TEXT);
                        final Long refs = members_.required("refs", Shapes.WHOLE);
                        final Boolean present = members_.required("present", Shapes.TRUTH);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        if (!members_.sound()
                                || taken == null
                                || bundle == null
                                || refs == null
                                || present == null
                                || bytes == null) {
                            return null;
                        }
                        return new Backup(taken, bundle, refs, present, bytes);
                    });

    /** Refuses a missing member and copies the lists. */
    public Backup {
        Objects.requireNonNull(taken, "taken");
        Objects.requireNonNull(bundle, "bundle");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Backup> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("taken", this.taken);
        document.put("bundle", this.bundle);
        document.put("refs", this.refs);
        document.put("present", this.present);
        document.put("bytes", this.bytes);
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
                .taken(this.taken)
                .bundle(this.bundle)
                .refs(this.refs)
                .present(this.present)
                .bytes(this.bytes);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Backup[taken, bundle, refs, present, bytes]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String taken;
        private @Nullable String bundle;
        private @Nullable Long refs;
        private @Nullable Boolean present;
        private @Nullable Long bytes;

        private Builder() {}

        /**
         * Sets taken.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder taken(final String value) {
            this.taken = value;
            return this;
        }

        /**
         * Sets bundle.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bundle(final String value) {
            this.bundle = value;
            return this;
        }

        /**
         * Sets refs.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refs(final long value) {
            this.refs = value;
            return this;
        }

        /**
         * Sets present.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder present(final boolean value) {
            this.present = value;
            return this;
        }

        /**
         * Sets bytes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder bytes(final long value) {
            this.bytes = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Backup build() {
            return new Backup(
                    Objects.requireNonNull(this.taken, "taken"),
                    Objects.requireNonNull(this.bundle, "bundle"),
                    Objects.requireNonNull(this.refs, "refs"),
                    Objects.requireNonNull(this.present, "present"),
                    Objects.requireNonNull(this.bytes, "bytes"));
        }
    }
}
