package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing an image was built with, and where it came from: "project.yml", "porelo" for Porelo's
 * own settings (all of the project default's that no checkout overrides, and the tools of every
 * image), "agent package" for the agent, or the file a repository's own image was read from, as a
 * start names it. Show an unknown one as it comes.
 *
 * @param value The member value.
 * @param source The member source.
 */
public record ImageSetting(String value, String source) implements WireRecord {

    /** How it is read. */
    public static final Shape<ImageSetting> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String value = members_.required("value", Shapes.TEXT);
                        final String source = members_.required("source", Shapes.TEXT);
                        if (!members_.sound() || value == null || source == null) {
                            return null;
                        }
                        return new ImageSetting(value, source);
                    });

    /** Refuses a missing member and copies the lists. */
    public ImageSetting {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(source, "source");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ImageSetting> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("value", this.value);
        document.put("source", this.source);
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
        return new Builder().value(this.value).source(this.source);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ImageSetting[value, source]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String value;
        private @Nullable String source;

        private Builder() {}

        /**
         * Sets value.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder value(final String value) {
            this.value = value;
            return this;
        }

        /**
         * Sets source.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder source(final String value) {
            this.source = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ImageSetting build() {
            return new ImageSetting(
                    Objects.requireNonNull(this.value, "value"),
                    Objects.requireNonNull(this.source, "source"));
        }
    }
}
