package org.fuin.porelo.contracts.daemon.egress;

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
 * The request of NarrowTask.
 *
 * @param task Task name, as List reports it.
 * @param domains Names to take back. Anything not currently granted to this run is ignored, not an
 *     error.
 * @param scope RUN or RUN_AND_PROJECT. Required; there is no default.
 * @param dryRun Reports what it would take back, having changed nothing.
 */
public record NarrowTaskRequest(
        String task, List<String> domains, Scope scope, @Nullable Boolean dryRun)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<NarrowTaskRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final List<String> domains =
                                members_.required("domains", Shapes.list(Shapes.TEXT));
                        final Scope scope = members_.required("scope", Shapes.word(Scope::of));
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        if (!members_.sound() || task == null || domains == null || scope == null) {
                            return null;
                        }
                        return new NarrowTaskRequest(task, domains, scope, dryRun);
                    });

    /** Refuses a missing member and copies the lists. */
    public NarrowTaskRequest {
        Objects.requireNonNull(task, "task");
        domains = List.copyOf(domains);
        Objects.requireNonNull(scope, "scope");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NarrowTaskRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        document.put("domains", this.domains);
        document.put("scope", this.scope.text());
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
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
                .task(this.task)
                .domains(this.domains)
                .scope(this.scope)
                .dryRun(this.dryRun);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NarrowTaskRequest[task, domains, scope, dryRun]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable List<String> domains;
        private @Nullable Scope scope;
        private @Nullable Boolean dryRun;

        private Builder() {}

        /**
         * Sets task.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder task(final String value) {
            this.task = value;
            return this;
        }

        /**
         * Sets domains.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder domains(final List<String> value) {
            this.domains = value;
            return this;
        }

        /**
         * Sets scope.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder scope(final Scope value) {
            this.scope = value;
            return this;
        }

        /**
         * Sets dryRun.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder dryRun(final @Nullable Boolean value) {
            this.dryRun = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NarrowTaskRequest build() {
            return new NarrowTaskRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.domains, "domains"),
                    Objects.requireNonNull(this.scope, "scope"),
                    this.dryRun);
        }
    }
}
