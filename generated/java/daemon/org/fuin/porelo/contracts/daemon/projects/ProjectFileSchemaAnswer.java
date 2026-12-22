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
 * The answer of ProjectFileSchema.
 *
 * @param sections The member sections.
 * @param open The member open.
 * @param keys The member keys.
 */
public record ProjectFileSchemaAnswer(
        Map<String, List<String>> sections, List<String> open, List<ProjectFileKey> keys)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectFileSchemaAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Map<String, List<String>> sections =
                                members_.required("sections", Shapes.map(Shapes.list(Shapes.TEXT)));
                        final List<String> open =
                                members_.required("open", Shapes.list(Shapes.TEXT));
                        final List<ProjectFileKey> keys =
                                members_.required("keys", Shapes.list(ProjectFileKey.SHAPE));
                        if (!members_.sound() || sections == null || open == null || keys == null) {
                            return null;
                        }
                        return new ProjectFileSchemaAnswer(sections, open, keys);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectFileSchemaAnswer {
        sections = Shapes.copy(sections);
        open = List.copyOf(open);
        keys = List.copyOf(keys);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProjectFileSchemaAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("sections", this.sections);
        document.put("open", this.open);
        document.put("keys", Shapes.each(this.keys, each1 -> each1.toDocument()));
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
        return new Builder().sections(this.sections).open(this.open).keys(this.keys);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectFileSchemaAnswer[sections, open, keys]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Map<String, List<String>> sections;
        private @Nullable List<String> open;
        private @Nullable List<ProjectFileKey> keys;

        private Builder() {}

        /**
         * Sets sections.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder sections(final Map<String, List<String>> value) {
            this.sections = value;
            return this;
        }

        /**
         * Sets open.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder open(final List<String> value) {
            this.open = value;
            return this;
        }

        /**
         * Sets keys.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keys(final List<ProjectFileKey> value) {
            this.keys = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProjectFileSchemaAnswer build() {
            return new ProjectFileSchemaAnswer(
                    Objects.requireNonNull(this.sections, "sections"),
                    Objects.requireNonNull(this.open, "open"),
                    Objects.requireNonNull(this.keys, "keys"));
        }
    }
}
