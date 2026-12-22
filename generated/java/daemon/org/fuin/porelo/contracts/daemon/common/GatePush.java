package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A push at the gate. Its threads follow the task's container and the push's name, whatever its
 * head.
 *
 * @param repository The project's repository; absent for the task's own.
 * @param name The push's name, which is its task's name (PendingPush.name).
 * @param commit The full commit (40 or 64 lower-case hex digits) the push's head must still be, for
 *     another task's waiting push only: a start that tries reviewed work names the commit reviewed,
 *     and is refused as PlaceUnreadable MovedSinceReview when the head has moved since. Absent:
 *     whatever its head is.
 */
public record GatePush(@Nullable String repository, String name, @Nullable String commit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<GatePush> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.optional("commit", Shapes.TEXT);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new GatePush(repository, name, commit);
                    });

    /** Refuses a missing member and copies the lists. */
    public GatePush {
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<GatePush> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("name", this.name);
        if (this.commit != null) {
            document.put("commit", this.commit);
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
        return new Builder().repository(this.repository).name(this.name).commit(this.commit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "GatePush[repository, name, commit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable String name;
        private @Nullable String commit;

        private Builder() {}

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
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
         * Sets commit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commit(final @Nullable String value) {
            this.commit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public GatePush build() {
            return new GatePush(
                    this.repository, Objects.requireNonNull(this.name, "name"), this.commit);
        }
    }
}
