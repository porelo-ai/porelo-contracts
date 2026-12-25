package org.fuin.porelo.contracts.daemon.machine;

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
 * The answer of Installation.
 *
 * @param kind minimal (no host.yml), local or host.
 * @param features Each feature this Porelo knows once, in a fixed order: matrix, forge, kvm,
 *     vm-pool, filter and gvisor. A later Porelo may know more, and one from before knows fewer:
 *     pass over a name you do not know.
 */
public record InstallationAnswer(String kind, List<InstalledFeature> features)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<InstallationAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final List<InstalledFeature> features =
                                members_.required("features", Shapes.list(InstalledFeature.SHAPE));
                        if (!members_.sound() || kind == null || features == null) {
                            return null;
                        }
                        return new InstallationAnswer(kind, features);
                    });

    /** Refuses a missing member and copies the lists. */
    public InstallationAnswer {
        Objects.requireNonNull(kind, "kind");
        features = List.copyOf(features);
    }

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
        document.put("kind", this.kind);
        document.put("features", Shapes.each(this.features, each1 -> each1.toDocument()));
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
        return new Builder().kind(this.kind).features(this.features);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InstallationAnswer[kind, features]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable List<InstalledFeature> features;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets features.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder features(final List<InstalledFeature> value) {
            this.features = value;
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
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.features, "features"));
        }
    }
}
