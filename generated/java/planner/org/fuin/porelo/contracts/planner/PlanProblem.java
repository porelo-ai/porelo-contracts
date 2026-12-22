package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A refusal of the plans and runs, which may also name what a refusal of the board names.
 *
 * @param type The member type.
 * @param title The member title.
 * @param status The member status.
 * @param detail The planner's words for the refusal, never a credential or a local path.
 * @param parameters The member parameters.
 */
public record PlanProblem(
        String type, String title, long status, String detail, PlanProblemParameters parameters)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanProblem> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String type = members_.required("type", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final Long status = members_.required("status", Shapes.WHOLE);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final PlanProblemParameters parameters =
                                members_.required("parameters", PlanProblemParameters.SHAPE);
                        if (!members_.sound()
                                || type == null
                                || title == null
                                || status == null
                                || detail == null
                                || parameters == null) {
                            return null;
                        }
                        return new PlanProblem(type, title, status, detail, parameters);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanProblem {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(parameters, "parameters");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanProblem> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("type", this.type);
        document.put("title", this.title);
        document.put("status", this.status);
        document.put("detail", this.detail);
        document.put("parameters", this.parameters.toDocument());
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
                .type(this.type)
                .title(this.title)
                .status(this.status)
                .detail(this.detail)
                .parameters(this.parameters);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanProblem[type, title, status, detail, parameters]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String type;
        private @Nullable String title;
        private @Nullable Long status;
        private @Nullable String detail;
        private @Nullable PlanProblemParameters parameters;

        private Builder() {}

        /**
         * Sets type.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder type(final String value) {
            this.type = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets status.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder status(final long value) {
            this.status = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets parameters.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder parameters(final PlanProblemParameters value) {
            this.parameters = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanProblem build() {
            return new PlanProblem(
                    Objects.requireNonNull(this.type, "type"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.status, "status"),
                    Objects.requireNonNull(this.detail, "detail"),
                    Objects.requireNonNull(this.parameters, "parameters"));
        }
    }
}
