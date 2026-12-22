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
 * How far the token reaches for one need.
 *
 * @param need A thing a move asks of the token. One of `members`, `administration`, `contents`,
 *     `workflows`.
 * @param permission The member permission.
 * @param state Whether the token has the permission. One of `ready`, `missing`, `unknown`.
 */
public record TokenReach(ReachNeed need, String permission, ReachState state)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TokenReach> SHAPE =
            Shapes.object(
                    members_ -> {
                        final ReachNeed need =
                                members_.required("need", Shapes.word(ReachNeed::of));
                        final String permission = members_.required("permission", Shapes.TEXT);
                        final ReachState state =
                                members_.required("state", Shapes.word(ReachState::of));
                        if (!members_.sound()
                                || need == null
                                || permission == null
                                || state == null) {
                            return null;
                        }
                        return new TokenReach(need, permission, state);
                    });

    /** Refuses a missing member and copies the lists. */
    public TokenReach {
        Objects.requireNonNull(need, "need");
        Objects.requireNonNull(permission, "permission");
        Objects.requireNonNull(state, "state");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TokenReach> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("need", this.need.text());
        document.put("permission", this.permission);
        document.put("state", this.state.text());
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
        return new Builder().need(this.need).permission(this.permission).state(this.state);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TokenReach[need, permission, state]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable ReachNeed need;
        private @Nullable String permission;
        private @Nullable ReachState state;

        private Builder() {}

        /**
         * Sets need.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder need(final ReachNeed value) {
            this.need = value;
            return this;
        }

        /**
         * Sets permission.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder permission(final String value) {
            this.permission = value;
            return this;
        }

        /**
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final ReachState value) {
            this.state = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TokenReach build() {
            return new TokenReach(
                    Objects.requireNonNull(this.need, "need"),
                    Objects.requireNonNull(this.permission, "permission"),
                    Objects.requireNonNull(this.state, "state"));
        }
    }
}
