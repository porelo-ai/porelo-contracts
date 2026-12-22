package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Given;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One holder of a feature's lock. A holder that wrote no record has holder, since and why null and
 * comm set; one that has ended has user, start and comm null too.
 *
 * @param holder The member holder.
 * @param user The member user.
 * @param pid The member pid.
 * @param start The member start.
 * @param since The member since.
 * @param why The member why.
 * @param comm The member comm.
 */
public record FeatureHolder(
        @Nullable String holder,
        @Nullable String user,
        long pid,
        @Nullable Long start,
        @Nullable String since,
        @Nullable String why,
        @Nullable Given<String> comm)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FeatureHolder> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String holder = members_.nullable("holder", Shapes.TEXT);
                        final String user = members_.nullable("user", Shapes.TEXT);
                        final Long pid = members_.required("pid", Shapes.WHOLE);
                        final Long start = members_.nullable("start", Shapes.WHOLE);
                        final String since = members_.nullable("since", Shapes.TEXT);
                        final String why = members_.nullable("why", Shapes.TEXT);
                        final Given<String> comm = members_.given("comm", Shapes.TEXT);
                        if (!members_.sound() || pid == null) {
                            return null;
                        }
                        return new FeatureHolder(holder, user, pid, start, since, why, comm);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FeatureHolder> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("holder", this.holder);
        document.put("user", this.user);
        document.put("pid", this.pid);
        document.put("start", this.start);
        document.put("since", this.since);
        document.put("why", this.why);
        if (this.comm != null) {
            document.put("comm", Shapes.given(this.comm, each0 -> each0));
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
                .holder(this.holder)
                .user(this.user)
                .pid(this.pid)
                .start(this.start)
                .since(this.since)
                .why(this.why)
                .comm(this.comm);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FeatureHolder[holder, user, pid, start, since, why, comm]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String holder;
        private @Nullable String user;
        private @Nullable Long pid;
        private @Nullable Long start;
        private @Nullable String since;
        private @Nullable String why;
        private @Nullable Given<String> comm;

        private Builder() {}

        /**
         * Sets holder.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder holder(final @Nullable String value) {
            this.holder = value;
            return this;
        }

        /**
         * Sets user.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder user(final @Nullable String value) {
            this.user = value;
            return this;
        }

        /**
         * Sets pid.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder pid(final long value) {
            this.pid = value;
            return this;
        }

        /**
         * Sets start.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder start(final @Nullable Long value) {
            this.start = value;
            return this;
        }

        /**
         * Sets since.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder since(final @Nullable String value) {
            this.since = value;
            return this;
        }

        /**
         * Sets why.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder why(final @Nullable String value) {
            this.why = value;
            return this;
        }

        /**
         * Sets comm.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder comm(final @Nullable Given<String> value) {
            this.comm = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FeatureHolder build() {
            return new FeatureHolder(
                    this.holder,
                    this.user,
                    Objects.requireNonNull(this.pid, "pid"),
                    this.start,
                    this.since,
                    this.why,
                    this.comm);
        }
    }
}
