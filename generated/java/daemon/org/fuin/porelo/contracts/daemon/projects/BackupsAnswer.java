package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Backups.
 *
 * @param backups The member backups.
 */
public record BackupsAnswer(List<Backup> backups) implements WireRecord {

    /** How it is read. */
    public static final Shape<BackupsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Backup> backups =
                                members_.required("backups", Shapes.list(Backup.SHAPE));
                        if (!members_.sound() || backups == null) {
                            return null;
                        }
                        return new BackupsAnswer(backups);
                    });

    /** Refuses a missing member and copies the lists. */
    public BackupsAnswer {
        backups = List.copyOf(backups);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BackupsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("backups", Shapes.each(this.backups, each1 -> each1.toDocument()));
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
        return new Builder().backups(this.backups);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BackupsAnswer[backups]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Backup> backups;

        private Builder() {}

        /**
         * Sets backups.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder backups(final List<Backup> value) {
            this.backups = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BackupsAnswer build() {
            return new BackupsAnswer(Objects.requireNonNull(this.backups, "backups"));
        }
    }
}
