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
 * What `settings` prints: every finding at once.
 *
 * @param refused Why the settings are refused, one text for each finding; empty when they are not.
 * @param warnings What a person should know of settings that are taken.
 * @param instance The server the settings point at, equal for equal servers: 1 to 128 characters,
 *     no control character. Porelo keeps the account `setup` made for each instance apart.
 * @param feature The installation feature the conversation needs, `[a-z][a-z0-9-]{0,31}`; absent
 *     when it needs none that can be taken out alone.
 * @param lent Each credential the transport borrows, by the name its describe gives, to the
 *     instance it is borrowed at: `https://&lt;host&gt;/`, or plain `http` on this machine's
 *     loopback.
 * @param person The instance a person's access token is held at.
 */
public record SettingsAnswer(
        @Nullable List<String> refused,
        @Nullable List<String> warnings,
        @Nullable String instance,
        @Nullable String feature,
        @Nullable Map<String, String> lent,
        @Nullable String person)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<SettingsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> refused =
                                members_.optional("refused", Shapes.list(Shapes.TEXT));
                        final List<String> warnings =
                                members_.optional("warnings", Shapes.list(Shapes.TEXT));
                        final String instance = members_.optional("instance", Shapes.TEXT);
                        final String feature = members_.optional("feature", Shapes.TEXT);
                        final Map<String, String> lent =
                                members_.optional("lent", Shapes.map(Shapes.TEXT));
                        final String person = members_.optional("person", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new SettingsAnswer(
                                refused, warnings, instance, feature, lent, person);
                    });

    /** Refuses a missing member and copies the lists. */
    public SettingsAnswer {
        refused = refused == null ? null : List.copyOf(refused);
        warnings = warnings == null ? null : List.copyOf(warnings);
        lent = lent == null ? null : Shapes.copy(lent);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SettingsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.refused != null) {
            document.put("refused", this.refused);
        }
        if (this.warnings != null) {
            document.put("warnings", this.warnings);
        }
        if (this.instance != null) {
            document.put("instance", this.instance);
        }
        if (this.feature != null) {
            document.put("feature", this.feature);
        }
        if (this.lent != null) {
            document.put("lent", this.lent);
        }
        if (this.person != null) {
            document.put("person", this.person);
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
        return new Builder()
                .refused(this.refused)
                .warnings(this.warnings)
                .instance(this.instance)
                .feature(this.feature)
                .lent(this.lent)
                .person(this.person);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SettingsAnswer[refused, warnings, instance, feature, lent, person]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> refused;
        private @Nullable List<String> warnings;
        private @Nullable String instance;
        private @Nullable String feature;
        private @Nullable Map<String, String> lent;
        private @Nullable String person;

        private Builder() {}

        /**
         * Sets refused.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refused(final @Nullable List<String> value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets warnings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder warnings(final @Nullable List<String> value) {
            this.warnings = value;
            return this;
        }

        /**
         * Sets instance.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder instance(final @Nullable String value) {
            this.instance = value;
            return this;
        }

        /**
         * Sets feature.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder feature(final @Nullable String value) {
            this.feature = value;
            return this;
        }

        /**
         * Sets lent.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lent(final @Nullable Map<String, String> value) {
            this.lent = value;
            return this;
        }

        /**
         * Sets person.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder person(final @Nullable String value) {
            this.person = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SettingsAnswer build() {
            return new SettingsAnswer(
                    this.refused,
                    this.warnings,
                    this.instance,
                    this.feature,
                    this.lent,
                    this.person);
        }
    }
}
