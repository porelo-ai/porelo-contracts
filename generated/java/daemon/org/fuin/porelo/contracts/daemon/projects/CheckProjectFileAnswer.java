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
 * The answer of CheckProjectFile.
 *
 * @param refused The member refused.
 * @param refusedHere The member refusedHere.
 * @param warnings The member warnings.
 */
public record CheckProjectFileAnswer(
        List<String> refused, List<String> refusedHere, List<String> warnings)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CheckProjectFileAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> refused =
                                members_.required("refused", Shapes.list(Shapes.TEXT));
                        final List<String> refusedHere =
                                members_.required("refusedHere", Shapes.list(Shapes.TEXT));
                        final List<String> warnings =
                                members_.required("warnings", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || refused == null
                                || refusedHere == null
                                || warnings == null) {
                            return null;
                        }
                        return new CheckProjectFileAnswer(refused, refusedHere, warnings);
                    });

    /** Refuses a missing member and copies the lists. */
    public CheckProjectFileAnswer {
        refused = List.copyOf(refused);
        refusedHere = List.copyOf(refusedHere);
        warnings = List.copyOf(warnings);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CheckProjectFileAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("refused", this.refused);
        document.put("refusedHere", this.refusedHere);
        document.put("warnings", this.warnings);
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
                .refused(this.refused)
                .refusedHere(this.refusedHere)
                .warnings(this.warnings);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CheckProjectFileAnswer[refused, refusedHere, warnings]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> refused;
        private @Nullable List<String> refusedHere;
        private @Nullable List<String> warnings;

        private Builder() {}

        /**
         * Sets refused.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refused(final List<String> value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets refusedHere.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refusedHere(final List<String> value) {
            this.refusedHere = value;
            return this;
        }

        /**
         * Sets warnings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder warnings(final List<String> value) {
            this.warnings = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CheckProjectFileAnswer build() {
            return new CheckProjectFileAnswer(
                    Objects.requireNonNull(this.refused, "refused"),
                    Objects.requireNonNull(this.refusedHere, "refusedHere"),
                    Objects.requireNonNull(this.warnings, "warnings"));
        }
    }
}
