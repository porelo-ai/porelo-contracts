package org.fuin.porelo.contracts.daemon.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One thing a clearing handled: of a project, the account or the vault.
 *
 * @param kind task, mirror, image, conversation, transport, deploy key, signer, vault, keyring,
 *     grant and the like.
 * @param what Which one, for a person.
 * @param status REMOVED, WOULD_REMOVE, NOT_REMOVED, or FOR_A_PERSON: only a person's credentials
 *     can remove it.
 * @param why Why, where it was not removed or is left for a person; "" otherwise.
 * @param transport The transport whose account of a project it is, for a reader that acts on it; ""
 *     for anything else.
 * @param project The project whose account it is; "" for anything not a project's account.
 */
public record ClearedItem(
        String kind, String what, String status, String why, String transport, String project)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ClearedItem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String what = members_.required("what", Shapes.TEXT);
                        final String status = members_.required("status", Shapes.TEXT);
                        final String why = members_.required("why", Shapes.TEXT);
                        final String transport = members_.required("transport", Shapes.TEXT);
                        final String project = members_.required("project", Shapes.TEXT);
                        if (!members_.sound()
                                || kind == null
                                || what == null
                                || status == null
                                || why == null
                                || transport == null
                                || project == null) {
                            return null;
                        }
                        return new ClearedItem(kind, what, status, why, transport, project);
                    });

    /** Refuses a missing member and copies the lists. */
    public ClearedItem {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(what, "what");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(why, "why");
        Objects.requireNonNull(transport, "transport");
        Objects.requireNonNull(project, "project");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ClearedItem> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("what", this.what);
        document.put("status", this.status);
        document.put("why", this.why);
        document.put("transport", this.transport);
        document.put("project", this.project);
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
                .kind(this.kind)
                .what(this.what)
                .status(this.status)
                .why(this.why)
                .transport(this.transport)
                .project(this.project);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ClearedItem[kind, what, status, why, transport, project]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String what;
        private @Nullable String status;
        private @Nullable String why;
        private @Nullable String transport;
        private @Nullable String project;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets what.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder what(final String value) {
            this.what = value;
            return this;
        }

        /**
         * Sets status.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder status(final String value) {
            this.status = value;
            return this;
        }

        /**
         * Sets why.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder why(final String value) {
            this.why = value;
            return this;
        }

        /**
         * Sets transport.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder transport(final String value) {
            this.transport = value;
            return this;
        }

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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ClearedItem build() {
            return new ClearedItem(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.what, "what"),
                    Objects.requireNonNull(this.status, "status"),
                    Objects.requireNonNull(this.why, "why"),
                    Objects.requireNonNull(this.transport, "transport"),
                    Objects.requireNonNull(this.project, "project"));
        }
    }
}
