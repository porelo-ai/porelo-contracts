package org.fuin.porelo.contracts.adapter.issues;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A place in the board's order; issue is given for before and after.
 *
 * @param kind Where an issue is put; before and after name the other issue. One of `first`, `last`,
 *     `before`, `after`.
 * @param issue An issue by its reference, or by the local id a batch gave one it creates; exactly
 *     one is set.
 */
public record Position(PositionKind kind, @Nullable IssueId issue) implements WireRecord {

    /** How it is read. */
    public static final Shape<Position> SHAPE =
            Shapes.object(
                    members_ -> {
                        final PositionKind kind =
                                members_.required("kind", Shapes.word(PositionKind::of));
                        final IssueId issue = members_.optional("issue", IssueId.SHAPE);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new Position(kind, issue);
                    });

    /** Refuses a missing member and copies the lists. */
    public Position {
        Objects.requireNonNull(kind, "kind");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Position> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind.text());
        if (this.issue != null) {
            document.put("issue", this.issue.toDocument());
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
        return new Builder().kind(this.kind).issue(this.issue);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Position[kind, issue]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable PositionKind kind;
        private @Nullable IssueId issue;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final PositionKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable IssueId value) {
            this.issue = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Position build() {
            return new Position(Objects.requireNonNull(this.kind, "kind"), this.issue);
        }
    }
}
