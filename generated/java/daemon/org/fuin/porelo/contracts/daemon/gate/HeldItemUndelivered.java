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
 * How the release of an outgoing item ended when it did not arrive at its place. Such an item does
 * not lapse: it stays in HeldItems over later runs until a person decides it, or until its task is
 * removed.
 *
 * @param outcome refused: it was not written, and may be released, edited or refused again.
 *     unknown: it was sent and no answer came, so it may stand at its place; release and EditItem
 *     are refused as AlreadyDecided, and refuse takes it off the list, while what may stand at the
 *     place stays there.
 * @param reason Why, by rule; never the forge's own text. Always there for refused, absent for
 *     unknown. A text and no list of words: it begins with a rule's name, or is a whole sentence,
 *     and a client shows what it does not know as it stands. The names: NotInProfile,
 *     NoSuchPullRequest, NoSuchThread, CredentialRefused, Unreachable and any other refusal of the
 *     forge's adapter; MovedSinceReview, NoSuchPush, PlaceUnreachable, ResolveUnsupported,
 *     MissingForgeToken, ForgeAdapterMissing and any other reason why a place cannot be read; at a
 *     waiting push also TextRefused, TooLarge, AnchorOutsideBlob, NotARegularFile,
 *     FixOutsideAnchor, OldSideFix and IdReused. A name may be followed by ": " and a detail. Where
 *     the task lost a right, or its project no longer lets the item go at once, it is a whole
 *     sentence instead.
 */
public record HeldItemUndelivered(String outcome, @Nullable String reason) implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldItemUndelivered> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        if (!members_.sound() || outcome == null) {
                            return null;
                        }
                        return new HeldItemUndelivered(outcome, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldItemUndelivered {
        Objects.requireNonNull(outcome, "outcome");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldItemUndelivered> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        if (this.reason != null) {
            document.put("reason", this.reason);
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
        return new Builder().outcome(this.outcome).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldItemUndelivered[outcome, reason]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable String reason;

        private Builder() {}

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldItemUndelivered build() {
            return new HeldItemUndelivered(
                    Objects.requireNonNull(this.outcome, "outcome"), this.reason);
        }
    }
}
