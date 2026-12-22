package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Where a new checkout is made.
 *
 * @param folder An existing directory on the machine. Absent: the machine's place for checkouts
 *     (AccountSettings.checkouts).
 * @param name The checkout's directory in it, which also names its repository: lowercase letters,
 *     digits and inner hyphens.
 */
public record NewCheckout(@Nullable String folder, String name) implements WireRecord {

    /** How it is read. */
    public static final Shape<NewCheckout> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String folder = members_.optional("folder", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new NewCheckout(folder, name);
                    });

    /** Refuses a missing member and copies the lists. */
    public NewCheckout {
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NewCheckout> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.folder != null) {
            document.put("folder", this.folder);
        }
        document.put("name", this.name);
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
        return new Builder().folder(this.folder).name(this.name);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NewCheckout[folder, name]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String folder;
        private @Nullable String name;

        private Builder() {}

        /**
         * Sets folder.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder folder(final @Nullable String value) {
            this.folder = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NewCheckout build() {
            return new NewCheckout(this.folder, Objects.requireNonNull(this.name, "name"));
        }
    }
}
