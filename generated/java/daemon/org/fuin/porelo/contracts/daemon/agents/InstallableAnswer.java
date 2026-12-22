package org.fuin.porelo.contracts.daemon.agents;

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
 * The answer of Installable.
 *
 * @param packages The member packages.
 */
public record InstallableAnswer(List<Installable> packages) implements WireRecord {

    /** How it is read. */
    public static final Shape<InstallableAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Installable> packages =
                                members_.required("packages", Shapes.list(Installable.SHAPE));
                        if (!members_.sound() || packages == null) {
                            return null;
                        }
                        return new InstallableAnswer(packages);
                    });

    /** Refuses a missing member and copies the lists. */
    public InstallableAnswer {
        packages = List.copyOf(packages);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<InstallableAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("packages", Shapes.each(this.packages, each1 -> each1.toDocument()));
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
        return new Builder().packages(this.packages);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InstallableAnswer[packages]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Installable> packages;

        private Builder() {}

        /**
         * Sets packages.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder packages(final List<Installable> value) {
            this.packages = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public InstallableAnswer build() {
            return new InstallableAnswer(Objects.requireNonNull(this.packages, "packages"));
        }
    }
}
