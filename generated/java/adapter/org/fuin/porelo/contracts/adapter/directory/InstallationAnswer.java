package org.fuin.porelo.contracts.adapter.directory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Installation.
 *
 * @param seesRepositories The member seesRepositories.
 */
public record InstallationAnswer(boolean seesRepositories) implements WireRecord {

    /** How it is read. */
    public static final Shape<InstallationAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean seesRepositories =
                                members_.required("seesRepositories", Shapes.TRUTH);
                        if (!members_.sound() || seesRepositories == null) {
                            return null;
                        }
                        return new InstallationAnswer(seesRepositories);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<InstallationAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("seesRepositories", this.seesRepositories);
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
        return new Builder().seesRepositories(this.seesRepositories);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InstallationAnswer[seesRepositories]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean seesRepositories;

        private Builder() {}

        /**
         * Sets seesRepositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seesRepositories(final boolean value) {
            this.seesRepositories = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public InstallationAnswer build() {
            return new InstallationAnswer(
                    Objects.requireNonNull(this.seesRepositories, "seesRepositories"));
        }
    }
}
