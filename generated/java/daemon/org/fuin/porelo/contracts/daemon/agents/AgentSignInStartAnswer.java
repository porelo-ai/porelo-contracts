package org.fuin.porelo.contracts.daemon.agents;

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
 * The answer of AgentSignInStart.
 *
 * @param container The login container, to attach to.
 * @param started Whether this call started it.
 * @param attach What to run on that machine to attach to the login.
 */
public record AgentSignInStartAnswer(String container, boolean started, List<String> attach)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AgentSignInStartAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String container = members_.required("container", Shapes.TEXT);
                        final Boolean started = members_.required("started", Shapes.TRUTH);
                        final List<String> attach =
                                members_.required("attach", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || container == null
                                || started == null
                                || attach == null) {
                            return null;
                        }
                        return new AgentSignInStartAnswer(container, started, attach);
                    });

    /** Refuses a missing member and copies the lists. */
    public AgentSignInStartAnswer {
        Objects.requireNonNull(container, "container");
        attach = List.copyOf(attach);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AgentSignInStartAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("container", this.container);
        document.put("started", this.started);
        document.put("attach", this.attach);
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
        return new Builder().container(this.container).started(this.started).attach(this.attach);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AgentSignInStartAnswer[container, started, attach]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String container;
        private @Nullable Boolean started;
        private @Nullable List<String> attach;

        private Builder() {}

        /**
         * Sets container.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder container(final String value) {
            this.container = value;
            return this;
        }

        /**
         * Sets started.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder started(final boolean value) {
            this.started = value;
            return this;
        }

        /**
         * Sets attach.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder attach(final List<String> value) {
            this.attach = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AgentSignInStartAnswer build() {
            return new AgentSignInStartAnswer(
                    Objects.requireNonNull(this.container, "container"),
                    Objects.requireNonNull(this.started, "started"),
                    Objects.requireNonNull(this.attach, "attach"));
        }
    }
}
