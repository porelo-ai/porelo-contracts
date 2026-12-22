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
 * One key a project file may hold, described.
 *
 * @param section Where it sits, as in 'sections': "" for the top level, 'mail.peers.&lt;peer&gt;'
 *     and 'repositories.&lt;repository&gt;' for each named one.
 * @param name The member name.
 * @param describe What it means, in one sentence.
 * @param type string, boolean, integer, list or map.
 * @param values The values it takes when they are a fixed set, such as security_class's; empty
 *     otherwise.
 * @param default_ What it is when the file does not say, spelt as the file would; "" for nothing.
 * @param required Whether a project file without it is refused.
 */
public record ProjectFileKey(
        String section,
        String name,
        String describe,
        String type,
        List<String> values,
        String default_,
        boolean required)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectFileKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String section = members_.required("section", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String describe = members_.required("describe", Shapes.TEXT);
                        final String type = members_.required("type", Shapes.TEXT);
                        final List<String> values =
                                members_.required("values", Shapes.list(Shapes.TEXT));
                        final String default_ = members_.required("default", Shapes.TEXT);
                        final Boolean required = members_.required("required", Shapes.TRUTH);
                        if (!members_.sound()
                                || section == null
                                || name == null
                                || describe == null
                                || type == null
                                || values == null
                                || default_ == null
                                || required == null) {
                            return null;
                        }
                        return new ProjectFileKey(
                                section, name, describe, type, values, default_, required);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectFileKey {
        Objects.requireNonNull(section, "section");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(describe, "describe");
        Objects.requireNonNull(type, "type");
        values = List.copyOf(values);
        Objects.requireNonNull(default_, "default");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProjectFileKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("section", this.section);
        document.put("name", this.name);
        document.put("describe", this.describe);
        document.put("type", this.type);
        document.put("values", this.values);
        document.put("default", this.default_);
        document.put("required", this.required);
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
                .section(this.section)
                .name(this.name)
                .describe(this.describe)
                .type(this.type)
                .values(this.values)
                .default_(this.default_)
                .required(this.required);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectFileKey[section, name, describe, type, values, default_, required]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String section;
        private @Nullable String name;
        private @Nullable String describe;
        private @Nullable String type;
        private @Nullable List<String> values;
        private @Nullable String default_;
        private @Nullable Boolean required;

        private Builder() {}

        /**
         * Sets section.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder section(final String value) {
            this.section = value;
            return this;
        }

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
            return this;
        }

        /**
         * Sets describe.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder describe(final String value) {
            this.describe = value;
            return this;
        }

        /**
         * Sets type.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder type(final String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets values.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder values(final List<String> value) {
            this.values = value;
            return this;
        }

        /**
         * Sets default_.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder default_(final String value) {
            this.default_ = value;
            return this;
        }

        /**
         * Sets required.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder required(final boolean value) {
            this.required = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProjectFileKey build() {
            return new ProjectFileKey(
                    Objects.requireNonNull(this.section, "section"),
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.describe, "describe"),
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.values, "values"),
                    Objects.requireNonNull(this.default_, "default"),
                    Objects.requireNonNull(this.required, "required"));
        }
    }
}
