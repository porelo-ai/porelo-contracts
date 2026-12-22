package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The author an agent's commits are attributed to. Neither is blank.
 *
 * @param name The member name.
 * @param email The member email.
 */
public record GitIdentity(String name, String email) implements WireRecord {

    /** How it is read. */
    public static final Shape<GitIdentity> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String email = members_.required("email", Shapes.TEXT);
                        if (!members_.sound() || name == null || email == null) {
                            return null;
                        }
                        return new GitIdentity(name, email);
                    });

    /** Refuses a missing member and copies the lists. */
    public GitIdentity {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(email, "email");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<GitIdentity> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("email", this.email);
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
        return new Builder().name(this.name).email(this.email);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "GitIdentity[name, email]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String email;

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
         * Sets email.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder email(final String value) {
            this.email = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public GitIdentity build() {
            return new GitIdentity(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.email, "email"));
        }
    }
}
