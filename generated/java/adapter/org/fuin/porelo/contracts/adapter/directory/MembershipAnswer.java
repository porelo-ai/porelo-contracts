package org.fuin.porelo.contracts.adapter.directory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Membership.
 *
 * @param role How a person stands in an organization. One of `owner`, `member`, `none`.
 */
public record MembershipAnswer(MembershipRole role) implements WireRecord {

    /** How it is read. */
    public static final Shape<MembershipAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final MembershipRole role =
                                members_.required("role", Shapes.word(MembershipRole::of));
                        if (!members_.sound() || role == null) {
                            return null;
                        }
                        return new MembershipAnswer(role);
                    });

    /** Refuses a missing member and copies the lists. */
    public MembershipAnswer {
        Objects.requireNonNull(role, "role");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MembershipAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("role", this.role.text());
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
        return new Builder().role(this.role);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MembershipAnswer[role]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable MembershipRole role;

        private Builder() {}

        /**
         * Sets role.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder role(final MembershipRole value) {
            this.role = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MembershipAnswer build() {
            return new MembershipAnswer(Objects.requireNonNull(this.role, "role"));
        }
    }
}
