package org.fuin.porelo.contracts.adapter.ecosystem;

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
 * The answer of Detect.
 *
 * @param findings The member findings.
 * @param unplaced The member unplaced.
 * @param kind The kind of project an adapter recognized.
 * @param tools The tools as far as they are known without a lookup.
 */
public record DetectAnswer(
        List<Finding> findings, List<Unplaced> unplaced, ProjectKind kind, List<Tool> tools)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<DetectAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<Finding> findings =
                                members_.required("findings", Shapes.list(Finding.SHAPE));
                        final List<Unplaced> unplaced =
                                members_.required("unplaced", Shapes.list(Unplaced.SHAPE));
                        final ProjectKind kind = members_.required("kind", ProjectKind.SHAPE);
                        final List<Tool> tools =
                                members_.required("tools", Shapes.list(Tool.SHAPE));
                        if (!members_.sound()
                                || findings == null
                                || unplaced == null
                                || kind == null
                                || tools == null) {
                            return null;
                        }
                        return new DetectAnswer(findings, unplaced, kind, tools);
                    });

    /** Refuses a missing member and copies the lists. */
    public DetectAnswer {
        findings = List.copyOf(findings);
        unplaced = List.copyOf(unplaced);
        Objects.requireNonNull(kind, "kind");
        tools = List.copyOf(tools);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DetectAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
        document.put("unplaced", Shapes.each(this.unplaced, each1 -> each1.toDocument()));
        document.put("kind", this.kind.toDocument());
        document.put("tools", Shapes.each(this.tools, each1 -> each1.toDocument()));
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
                .findings(this.findings)
                .unplaced(this.unplaced)
                .kind(this.kind)
                .tools(this.tools);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DetectAnswer[findings, unplaced, kind, tools]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<Finding> findings;
        private @Nullable List<Unplaced> unplaced;
        private @Nullable ProjectKind kind;
        private @Nullable List<Tool> tools;

        private Builder() {}

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final List<Finding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets unplaced.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unplaced(final List<Unplaced> value) {
            this.unplaced = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final ProjectKind value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets tools.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tools(final List<Tool> value) {
            this.tools = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DetectAnswer build() {
            return new DetectAnswer(
                    Objects.requireNonNull(this.findings, "findings"),
                    Objects.requireNonNull(this.unplaced, "unplaced"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.tools, "tools"));
        }
    }
}
