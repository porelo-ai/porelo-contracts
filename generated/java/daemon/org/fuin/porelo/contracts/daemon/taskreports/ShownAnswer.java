package org.fuin.porelo.contracts.daemon.taskreports;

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
 * The answer of Shown.
 *
 * @param drafts The member drafts.
 */
public record ShownAnswer(List<ShownDraft> drafts) implements WireRecord {

    /** How it is read. */
    public static final Shape<ShownAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ShownDraft> drafts =
                                members_.required("drafts", Shapes.list(ShownDraft.SHAPE));
                        if (!members_.sound() || drafts == null) {
                            return null;
                        }
                        return new ShownAnswer(drafts);
                    });

    /** Refuses a missing member and copies the lists. */
    public ShownAnswer {
        drafts = List.copyOf(drafts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ShownAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("drafts", Shapes.each(this.drafts, each1 -> each1.toDocument()));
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
        return new Builder().drafts(this.drafts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ShownAnswer[drafts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ShownDraft> drafts;

        private Builder() {}

        /**
         * Sets drafts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder drafts(final List<ShownDraft> value) {
            this.drafts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ShownAnswer build() {
            return new ShownAnswer(Objects.requireNonNull(this.drafts, "drafts"));
        }
    }
}
