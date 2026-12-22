package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A certified key left in a stock, by the task name it will give, the end of its certificate,
 * ISO-8601 UTC, and the release its certificate carries, absent for a key certified before
 * releases, which starts a task in any repository of the project until it ends.
 *
 * @param name The member name.
 * @param until The member until.
 * @param release What the keys of one KeyStock call are released for, signed into each key's
 *     certificate as its release&#64;porelo extension. work is what is started, in the words the
 *     person read, such as plan "Round 13", at most 300 characters and no control, format or
 *     separator character, or empty; Porelo shows it and never compares it. repositories are the
 *     keys the project file gives the repositories its tasks may work on, compared exactly, none
 *     twice; a repository renamed later is no longer covered. wholeProject lets the released tasks
 *     also read every repository of the project; it never lets a task work on a repository outside
 *     repositories. repositories may be empty only with wholeProject.
 */
public record StockLeftKey(String name, String until, @Nullable StockRelease release)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StockLeftKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String until = members_.required("until", Shapes.TEXT);
                        final StockRelease release =
                                members_.optional("release", StockRelease.SHAPE);
                        if (!members_.sound() || name == null || until == null) {
                            return null;
                        }
                        return new StockLeftKey(name, until, release);
                    });

    /** Refuses a missing member and copies the lists. */
    public StockLeftKey {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(until, "until");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StockLeftKey> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("until", this.until);
        if (this.release != null) {
            document.put("release", this.release.toDocument());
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
        return new Builder().name(this.name).until(this.until).release(this.release);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StockLeftKey[name, until, release]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String until;
        private @Nullable StockRelease release;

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
         * Sets until.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder until(final String value) {
            this.until = value;
            return this;
        }

        /**
         * Sets release.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder release(final @Nullable StockRelease value) {
            this.release = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StockLeftKey build() {
            return new StockLeftKey(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.until, "until"),
                    this.release);
        }
    }
}
