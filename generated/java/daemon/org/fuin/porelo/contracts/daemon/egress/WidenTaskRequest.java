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
 * The request of WidenTask.
 *
 * @param task Container name, from Task.name.
 * @param domains Host names to grant. A grant covers what is under it, as the resolver does.
 * @param scope Required. RUN or RUN_AND_PROJECT.
 * @param dryRun Stop before changing anything and report what would happen.
 */
public record WidenTaskRequest(
        String task, List<String> domains, Scope scope, @Nullable Boolean dryRun)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<WidenTaskRequest> SHAPE =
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
                        return new WidenTaskRequest(task, domains, scope, dryRun);
                    });

    /** Refuses a missing member and copies the lists. */
    public WidenTaskRequest {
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
    public static Reading<WidenTaskRequest> read(final @Nullable Object document) {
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
        return "WidenTaskRequest[task, domains, scope, dryRun]";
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
        public WidenTaskRequest build() {
            return new WidenTaskRequest(
                    Objects.requireNonNull(this.task, "task"),
                    Objects.requireNonNull(this.domains, "domains"),
                    Objects.requireNonNull(this.scope, "scope"),
                    this.dryRun);
        }
    }
}
