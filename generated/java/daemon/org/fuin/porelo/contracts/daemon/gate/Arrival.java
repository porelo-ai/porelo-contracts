package org.fuin.porelo.contracts.daemon.gate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One row of a repository's arrival ledger, as the host wrote it.
 *
 * @param verdict accepted, migrated or armed; armed marks the installation of the hook.
 * @param arrived When it arrived, UTC.
 * @param commit The commit, 40 or 64 lower-case hex digits; absent for armed.
 * @param ref The ref it arrived at; of an accepted row alone, and absent there for a reader who may
 *     not see it.
 * @param signer Who signed it; of an accepted row alone, and absent there for a reader who may not
 *     see it.
 */
public record Arrival(
        String verdict,
        String arrived,
        @Nullable String commit,
        @Nullable String ref,
        @Nullable ArrivalSigner signer)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Arrival> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String verdict = members_.required("verdict", Shapes.TEXT);
                        final String arrived = members_.required("arrived", Shapes.TEXT);
                        final String commit = members_.optional("commit", Shapes.TEXT);
                        final String ref = members_.optional("ref", Shapes.TEXT);
                        final ArrivalSigner signer =
                                members_.optional("signer", ArrivalSigner.SHAPE);
                        if (!members_.sound() || verdict == null || arrived == null) {
                            return null;
                        }
                        return new Arrival(verdict, arrived, commit, ref, signer);
                    });

    /** Refuses a missing member and copies the lists. */
    public Arrival {
        Objects.requireNonNull(verdict, "verdict");
        Objects.requireNonNull(arrived, "arrived");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Arrival> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("verdict", this.verdict);
        document.put("arrived", this.arrived);
        if (this.commit != null) {
            document.put("commit", this.commit);
        }
        if (this.ref != null) {
            document.put("ref", this.ref);
        }
        if (this.signer != null) {
            document.put("signer", this.signer.toDocument());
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
                .verdict(this.verdict)
                .arrived(this.arrived)
                .commit(this.commit)
                .ref(this.ref)
                .signer(this.signer);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Arrival[verdict, arrived, commit, ref, signer]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String verdict;
        private @Nullable String arrived;
        private @Nullable String commit;
        private @Nullable String ref;
        private @Nullable ArrivalSigner signer;

        private Builder() {}

        /**
         * Sets verdict.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder verdict(final String value) {
            this.verdict = value;
            return this;
        }

        /**
         * Sets arrived.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder arrived(final String value) {
            this.arrived = value;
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
         * Sets ref.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder ref(final @Nullable String value) {
            this.ref = value;
            return this;
        }

        /**
         * Sets signer.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder signer(final @Nullable ArrivalSigner value) {
            this.signer = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Arrival build() {
            return new Arrival(
                    Objects.requireNonNull(this.verdict, "verdict"),
                    Objects.requireNonNull(this.arrived, "arrived"),
                    this.commit,
                    this.ref,
                    this.signer);
        }
    }
}
