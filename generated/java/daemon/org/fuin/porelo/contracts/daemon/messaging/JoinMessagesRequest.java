package org.fuin.porelo.contracts.daemon.messaging;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of JoinMessages.
 *
 * @param project The member project.
 * @param conversation The conversation, as the starts of its tasks named it.
 * @param person Whom the account is for, as MessageMembers lists them.
 */
public record JoinMessagesRequest(String project, String conversation, String person)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<JoinMessagesRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String conversation = members_.required("conversation", Shapes.TEXT);
                        final String person = members_.required("person", Shapes.TEXT);
                        if (!members_.sound()
                                || project == null
                                || conversation == null
                                || person == null) {
                            return null;
                        }
                        return new JoinMessagesRequest(project, conversation, person);
                    });

    /** Refuses a missing member and copies the lists. */
    public JoinMessagesRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(conversation, "conversation");
        Objects.requireNonNull(person, "person");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<JoinMessagesRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("conversation", this.conversation);
        document.put("person", this.person);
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
                .project(this.project)
                .conversation(this.conversation)
                .person(this.person);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "JoinMessagesRequest[project, conversation, person]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String conversation;
        private @Nullable String person;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets conversation.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder conversation(final String value) {
            this.conversation = value;
            return this;
        }

        /**
         * Sets person.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder person(final String value) {
            this.person = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public JoinMessagesRequest build() {
            return new JoinMessagesRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.conversation, "conversation"),
                    Objects.requireNonNull(this.person, "person"));
        }
    }
}
