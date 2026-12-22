package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Node.
 *
 * @param id Stable across restarts, and unique to this node. Random, and derived from nothing: it
 *     says only whether two connections lead to the same place. A node is an OS user with a daemon,
 *     not a machine, so two accounts on one host answer differently here - which is the case a
 *     hostname gets wrong.
 * @param matrixPort The port, 1024 to 65535, the person's Matrix client signs in at
 *     (http://localhost:&lt;port&gt;), read at each call from what the local installation set for
 *     this account's person. Absent when it set none, or set it for another person.
 * @param matrixPortRefused Why a port that was set is not answered, naming its file. Absent
 *     otherwise; never beside matrixPort.
 */
public record NodeAnswer(String id, @Nullable Long matrixPort, @Nullable String matrixPortRefused)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NodeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final Long matrixPort = members_.optional("matrixPort", Shapes.WHOLE);
                        final String matrixPortRefused =
                                members_.optional("matrixPortRefused", Shapes.TEXT);
                        if (!members_.sound() || id == null) {
                            return null;
                        }
                        return new NodeAnswer(id, matrixPort, matrixPortRefused);
                    });

    /** Refuses a missing member and copies the lists. */
    public NodeAnswer {
        Objects.requireNonNull(id, "id");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NodeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        if (this.matrixPort != null) {
            document.put("matrixPort", this.matrixPort);
        }
        if (this.matrixPortRefused != null) {
            document.put("matrixPortRefused", this.matrixPortRefused);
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
        return new Builder()
                .id(this.id)
                .matrixPort(this.matrixPort)
                .matrixPortRefused(this.matrixPortRefused);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NodeAnswer[id, matrixPort, matrixPortRefused]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable Long matrixPort;
        private @Nullable String matrixPortRefused;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets matrixPort.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder matrixPort(final @Nullable Long value) {
            this.matrixPort = value;
            return this;
        }

        /**
         * Sets matrixPortRefused.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder matrixPortRefused(final @Nullable String value) {
            this.matrixPortRefused = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NodeAnswer build() {
            return new NodeAnswer(
                    Objects.requireNonNull(this.id, "id"), this.matrixPort, this.matrixPortRefused);
        }
    }
}
