package org.fuin.porelo.contracts.planner;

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
 * What is wrong in one of the project's repositories itself, rather than in a story or an issue:
 * for TopicLabels, its labels differ from the topic labels every repository of a project carries -
 * documentation, security, tests, build, dependencies, performance, usability, windows and macos,
 * each with its color and description - or it still carries one of the labels the forge gives a new
 * repository, as the tracker's adapter names them. Its own labels, those of neither list, are no
 * part of it. It holds back no item and no work.
 *
 * @param repository The name of a project or a repository.
 * @param kind An open name of what is wrong; a window shows a kind it does not know with its
 *     repository alone. The known kind is TopicLabels.
 * @param missing The topic labels the repository lacks, in the topic labels' order.
 * @param defaults The labels the forge gives a new repository that it still carries, less the topic
 *     labels, in the order the tracker's adapter names them; empty where it names none.
 * @param differing The topic labels the repository carries with another color or description, in
 *     the topic labels' order.
 * @param correction The change the store offers to set the repository right, a Labels with no
 *     choices, or null when it offers none.
 */
public record RepositoryWarning(
        String repository,
        String kind,
        List<String> missing,
        List<String> defaults,
        List<String> differing,
        @Nullable Correction correction)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RepositoryWarning> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final List<String> missing =
                                members_.required("missing", Shapes.list(Shapes.TEXT));
                        final List<String> defaults =
                                members_.required("defaults", Shapes.list(Shapes.TEXT));
                        final List<String> differing =
                                members_.required("differing", Shapes.list(Shapes.TEXT));
                        final Correction correction =
                                members_.nullable("correction", Correction.SHAPE);
                        if (!members_.sound()
                                || repository == null
                                || kind == null
                                || missing == null
                                || defaults == null
                                || differing == null) {
                            return null;
                        }
                        return new RepositoryWarning(
                                repository, kind, missing, defaults, differing, correction);
                    });

    /** Refuses a missing member and copies the lists. */
    public RepositoryWarning {
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(kind, "kind");
        missing = List.copyOf(missing);
        defaults = List.copyOf(defaults);
        differing = List.copyOf(differing);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RepositoryWarning> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("repository", this.repository);
        document.put("kind", this.kind);
        document.put("missing", this.missing);
        document.put("defaults", this.defaults);
        document.put("differing", this.differing);
        document.put("correction", this.correction == null ? null : this.correction.toDocument());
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
                .repository(this.repository)
                .kind(this.kind)
                .missing(this.missing)
                .defaults(this.defaults)
                .differing(this.differing)
                .correction(this.correction);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RepositoryWarning[repository, kind, missing, defaults, differing, correction]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable String kind;
        private @Nullable List<String> missing;
        private @Nullable List<String> defaults;
        private @Nullable List<String> differing;
        private @Nullable Correction correction;

        private Builder() {}

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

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
         * Sets missing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder missing(final List<String> value) {
            this.missing = value;
            return this;
        }

        /**
         * Sets defaults.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder defaults(final List<String> value) {
            this.defaults = value;
            return this;
        }

        /**
         * Sets differing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder differing(final List<String> value) {
            this.differing = value;
            return this;
        }

        /**
         * Sets correction.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder correction(final @Nullable Correction value) {
            this.correction = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RepositoryWarning build() {
            return new RepositoryWarning(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.missing, "missing"),
                    Objects.requireNonNull(this.defaults, "defaults"),
                    Objects.requireNonNull(this.differing, "differing"),
                    this.correction);
        }
    }
}
