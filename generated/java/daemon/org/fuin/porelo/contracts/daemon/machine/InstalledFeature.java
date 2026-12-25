package org.fuin.porelo.contracts.daemon.machine;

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
 * One feature of the installation.
 *
 * @param name The member name.
 * @param state installed all of it is there (before says whether Porelo set it up) absent not
 *     there: never installed, or its removal ended installing a run that holds the installation
 *     lock is installing it removing a run that holds the installation lock is taking it out
 *     partial part of it is there: a run stopped halfway (stopped says where), or, without stopped,
 *     Porelo set nothing up there yet, the filter's package is not wholly installed, or gVisor's
 *     release is older than this Porelo accepts unread it cannot be known: the entry failed, a
 *     record, the holders or the package database could not be read, or gVisor's files could not or
 *     are not root's alone (reason says why); never taken for absent
 * @param stopped For partial after a run that stopped halfway: installing or removing, what the
 *     stopped run was doing.
 * @param reason For unread: why, naming what could not be read.
 * @param before Whether every part of it stood on this machine before Porelo, which then takes
 *     nothing of it out. Always false where no entry is installed.
 * @param missing For partial: the parts that are not there, in words to show; empty for every other
 *     state.
 * @param holders Every process that holds the feature's lock, as porelo feature holders --json
 *     gives them; empty unless installed.
 */
public record InstalledFeature(
        String name,
        String state,
        @Nullable String stopped,
        @Nullable String reason,
        boolean before,
        List<String> missing,
        List<FeatureHolder> holders)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<InstalledFeature> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final String stopped = members_.optional("stopped", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final Boolean before = members_.required("before", Shapes.TRUTH);
                        final List<String> missing =
                                members_.required("missing", Shapes.list(Shapes.TEXT));
                        final List<FeatureHolder> holders =
                                members_.required("holders", Shapes.list(FeatureHolder.SHAPE));
                        if (!members_.sound()
                                || name == null
                                || state == null
                                || before == null
                                || missing == null
                                || holders == null) {
                            return null;
                        }
                        return new InstalledFeature(
                                name, state, stopped, reason, before, missing, holders);
                    });

    /** Refuses a missing member and copies the lists. */
    public InstalledFeature {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(state, "state");
        missing = List.copyOf(missing);
        holders = List.copyOf(holders);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<InstalledFeature> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("state", this.state);
        if (this.stopped != null) {
            document.put("stopped", this.stopped);
        }
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        document.put("before", this.before);
        document.put("missing", this.missing);
        document.put("holders", Shapes.each(this.holders, each1 -> each1.toDocument()));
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
                .name(this.name)
                .state(this.state)
                .stopped(this.stopped)
                .reason(this.reason)
                .before(this.before)
                .missing(this.missing)
                .holders(this.holders);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InstalledFeature[name, state, stopped, reason, before, missing, holders]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String state;
        private @Nullable String stopped;
        private @Nullable String reason;
        private @Nullable Boolean before;
        private @Nullable List<String> missing;
        private @Nullable List<FeatureHolder> holders;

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
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets stopped.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder stopped(final @Nullable String value) {
            this.stopped = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets before.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder before(final boolean value) {
            this.before = value;
            return this;
        }

        /**
         * Sets missing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder missing(final List<String> value) {
            this.missing = value;
            return this;
        }

        /**
         * Sets holders.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder holders(final List<FeatureHolder> value) {
            this.holders = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public InstalledFeature build() {
            return new InstalledFeature(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.state, "state"),
                    this.stopped,
                    this.reason,
                    Objects.requireNonNull(this.before, "before"),
                    Objects.requireNonNull(this.missing, "missing"),
                    Objects.requireNonNull(this.holders, "holders"));
        }
    }
}
