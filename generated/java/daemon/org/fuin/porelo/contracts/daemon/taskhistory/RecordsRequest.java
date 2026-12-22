package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Records.
 *
 * @param project The member project.
 * @param since The member since.
 * @param from Where the next page of Records starts: given by the daemon, passed back whole, never
 *     made by a client.
 */
public record RecordsRequest(String project, String since, @Nullable RecordsFrom from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RecordsRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String since = members_.required("since", Shapes.TEXT);
                        final RecordsFrom from = members_.optional("from", RecordsFrom.SHAPE);
                        if (!members_.sound() || project == null || since == null) {
                            return null;
                        }
                        return new RecordsRequest(project, since, from);
                    });

    /** Refuses a missing member and copies the lists. */
    public RecordsRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(since, "since");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RecordsRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("project", this.project);
        document.put("since", this.since);
        if (this.from != null) {
            document.put("from", this.from.toDocument());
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
        return new Builder().project(this.project).since(this.since).from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RecordsRequest[project, since, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String since;
        private @Nullable RecordsFrom from;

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
         * Sets since.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder since(final String value) {
            this.since = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable RecordsFrom value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RecordsRequest build() {
            return new RecordsRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.since, "since"),
                    this.from);
        }
    }
}
