package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * How the transport is kept: the arguments that run each command, 1 to 16 of them, with the literal
 * `&lt;dir&gt;` for the directory. Porelo runs neither.
 *
 * @param backup The member backup.
 * @param restore The member restore.
 */
public record Keeps(@Nullable List<String> backup, @Nullable List<String> restore)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Keeps> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> backup =
                                members_.optional("backup", Shapes.list(Shapes.TEXT));
                        final List<String> restore =
                                members_.optional("restore", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Keeps(backup, restore);
                    });

    /** Refuses a missing member and copies the lists. */
    public Keeps {
        backup = backup == null ? null : List.copyOf(backup);
        restore = restore == null ? null : List.copyOf(restore);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Keeps> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.backup != null) {
            document.put("backup", this.backup);
        }
        if (this.restore != null) {
            document.put("restore", this.restore);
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
        return new Builder().backup(this.backup).restore(this.restore);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Keeps[backup, restore]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> backup;
        private @Nullable List<String> restore;

        private Builder() {}

        /**
         * Sets backup.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder backup(final @Nullable List<String> value) {
            this.backup = value;
            return this;
        }

        /**
         * Sets restore.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder restore(final @Nullable List<String> value) {
            this.restore = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Keeps build() {
            return new Keeps(this.backup, this.restore);
        }
    }
}
