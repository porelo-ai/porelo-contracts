package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of RemoveProject.
 *
 * @param name The member name.
 * @param dryRun Says what would go, and removes nothing.
 * @param force Removes it although work is waiting for review. That work is destroyed.
 */
public record RemoveProjectRequest(String name, @Nullable Boolean dryRun, @Nullable Boolean force)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RemoveProjectRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Boolean dryRun = members_.optional("dryRun", Shapes.TRUTH);
                        final Boolean force = members_.optional("force", Shapes.TRUTH);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new RemoveProjectRequest(name, dryRun, force);
                    });

    /** Refuses a missing member and copies the lists. */
    public RemoveProjectRequest {
        Objects.requireNonNull(name, "name");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RemoveProjectRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        if (this.dryRun != null) {
            document.put("dryRun", this.dryRun);
        }
        if (this.force != null) {
            document.put("force", this.force);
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
        return new Builder().name(this.name).dryRun(this.dryRun).force(this.force);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RemoveProjectRequest[name, dryRun, force]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable Boolean dryRun;
        private @Nullable Boolean force;

        private Builder() {}

        /**
         * Sets name.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder name(final String value) {
            this.name = value;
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
         * Sets force.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder force(final @Nullable Boolean value) {
            this.force = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RemoveProjectRequest build() {
            return new RemoveProjectRequest(
                    Objects.requireNonNull(this.name, "name"), this.dryRun, this.force);
        }
    }
}
