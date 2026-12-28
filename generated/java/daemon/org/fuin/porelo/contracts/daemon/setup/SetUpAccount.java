package org.fuin.porelo.contracts.daemon.setup;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An account Porelo runs for.
 *
 * @param name The member name.
 * @param vault Whether its vault is set up; absent where that cannot be read, which is never read
 *     as no.
 */
public record SetUpAccount(String name, @Nullable Boolean vault) implements WireRecord {

    /** How it is read. */
    public static final Shape<SetUpAccount> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Boolean vault = members_.optional("vault", Shapes.TRUTH);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new SetUpAccount(name, vault);
                    });

    /** Refuses a missing member and copies the lists. */
    public SetUpAccount {
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<SetUpAccount> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        if (this.vault != null) {
            document.put("vault", this.vault);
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
        return new Builder().name(this.name).vault(this.vault);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "SetUpAccount[name, vault]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Boolean vault;

        private Builder() {}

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
         * Sets vault.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder vault(final @Nullable Boolean value) {
            this.vault = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public SetUpAccount build() {
            return new SetUpAccount(Objects.requireNonNull(this.name, "name"), this.vault);
        }
    }
}
