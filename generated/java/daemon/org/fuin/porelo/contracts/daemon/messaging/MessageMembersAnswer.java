package org.fuin.porelo.contracts.daemon.messaging;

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
 * The answer of MessageMembers.
 *
 * @param members The member members.
 */
public record MessageMembersAnswer(List<MessageMember> members) implements WireRecord {

    /** How it is read. */
    public static final Shape<MessageMembersAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<MessageMember> members =
                                members_.required("members", Shapes.list(MessageMember.SHAPE));
                        if (!members_.sound() || members == null) {
                            return null;
                        }
                        return new MessageMembersAnswer(members);
                    });

    /** Refuses a missing member and copies the lists. */
    public MessageMembersAnswer {
        members = List.copyOf(members);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MessageMembersAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("members", Shapes.each(this.members, each1 -> each1.toDocument()));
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
        return new Builder().members(this.members);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MessageMembersAnswer[members]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<MessageMember> members;

        private Builder() {}

        /**
         * Sets members.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder members(final List<MessageMember> value) {
            this.members = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MessageMembersAnswer build() {
            return new MessageMembersAnswer(Objects.requireNonNull(this.members, "members"));
        }
    }
}
