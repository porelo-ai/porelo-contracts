package org.fuin.porelo.contracts.daemon.gate;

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
 * The request of VerifyCommitSignature.
 *
 * @param commit The member commit.
 * @param allowedSigners The member allowedSigners.
 */
public record VerifyCommitSignatureRequest(String commit, List<String> allowedSigners)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<VerifyCommitSignatureRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final List<String> allowedSigners =
                                members_.required("allowedSigners", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || commit == null || allowedSigners == null) {
                            return null;
                        }
                        return new VerifyCommitSignatureRequest(commit, allowedSigners);
                    });

    /** Refuses a missing member and copies the lists. */
    public VerifyCommitSignatureRequest {
        Objects.requireNonNull(commit, "commit");
        allowedSigners = List.copyOf(allowedSigners);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<VerifyCommitSignatureRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("commit", this.commit);
        document.put("allowedSigners", this.allowedSigners);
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
        return new Builder().commit(this.commit).allowedSigners(this.allowedSigners);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "VerifyCommitSignatureRequest[commit, allowedSigners]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String commit;
        private @Nullable List<String> allowedSigners;

        private Builder() {}

        /**
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Sets allowedSigners.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder allowedSigners(final List<String> value) {
            this.allowedSigners = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public VerifyCommitSignatureRequest build() {
            return new VerifyCommitSignatureRequest(
                    Objects.requireNonNull(this.commit, "commit"),
                    Objects.requireNonNull(this.allowedSigners, "allowedSigners"));
        }
    }
}
