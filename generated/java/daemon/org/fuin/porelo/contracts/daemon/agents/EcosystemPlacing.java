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
 * What one adapter answers for a checkout. Every text an adapter wrote is made printable.
 *
 * @param ecosystem The adapter's name, as in Ecosystem.
 * @param outcome DETECTED (it recognized something), NOT_RECOGNIZED (nothing of its tool is there),
 *     UNREADABLE (a file it needs cannot be read; note says which) or FAILED (it did not answer, or
 *     answered no detection).
 * @param findings What it recognized, as it goes into a first start's draft. Empty unless DETECTED.
 * @param unplaced What it read and can place in no part, with its words. Empty unless DETECTED.
 * @param files The settings files a first start places from it in a task. Empty today: a first
 *     start asks no adapter's Configure.
 * @param note What a first start says of an UNREADABLE or FAILED adapter, or "".
 */
public record EcosystemPlacing(
        String ecosystem,
        String outcome,
        List<EcosystemFinding> findings,
        List<EcosystemUnplaced> unplaced,
        List<EcosystemFile> files,
        String note)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<EcosystemPlacing> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String ecosystem = members_.required("ecosystem", Shapes.TEXT);
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final List<EcosystemFinding> findings =
                                members_.required("findings", Shapes.list(EcosystemFinding.SHAPE));
                        final List<EcosystemUnplaced> unplaced =
                                members_.required("unplaced", Shapes.list(EcosystemUnplaced.SHAPE));
                        final List<EcosystemFile> files =
                                members_.required("files", Shapes.list(EcosystemFile.SHAPE));
                        final String note = members_.required("note", Shapes.TEXT);
                        if (!members_.sound()
                                || ecosystem == null
                                || outcome == null
                                || findings == null
                                || unplaced == null
                                || files == null
                                || note == null) {
                            return null;
                        }
                        return new EcosystemPlacing(
                                ecosystem, outcome, findings, unplaced, files, note);
                    });

    /** Refuses a missing member and copies the lists. */
    public EcosystemPlacing {
        Objects.requireNonNull(ecosystem, "ecosystem");
        Objects.requireNonNull(outcome, "outcome");
        findings = List.copyOf(findings);
        unplaced = List.copyOf(unplaced);
        files = List.copyOf(files);
        Objects.requireNonNull(note, "note");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EcosystemPlacing> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("ecosystem", this.ecosystem);
        document.put("outcome", this.outcome);
        document.put("findings", Shapes.each(this.findings, each1 -> each1.toDocument()));
        document.put("unplaced", Shapes.each(this.unplaced, each1 -> each1.toDocument()));
        document.put("files", Shapes.each(this.files, each1 -> each1.toDocument()));
        document.put("note", this.note);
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
                .ecosystem(this.ecosystem)
                .outcome(this.outcome)
                .findings(this.findings)
                .unplaced(this.unplaced)
                .files(this.files)
                .note(this.note);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EcosystemPlacing[ecosystem, outcome, findings, unplaced, files, note]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String ecosystem;
        private @Nullable String outcome;
        private @Nullable List<EcosystemFinding> findings;
        private @Nullable List<EcosystemUnplaced> unplaced;
        private @Nullable List<EcosystemFile> files;
        private @Nullable String note;

        private Builder() {}

        /**
         * Sets ecosystem.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder ecosystem(final String value) {
            this.ecosystem = value;
            return this;
        }

        /**
         * Sets outcome.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder outcome(final String value) {
            this.outcome = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder findings(final List<EcosystemFinding> value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets unplaced.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unplaced(final List<EcosystemUnplaced> value) {
            this.unplaced = value;
            return this;
        }

        /**
         * Sets files.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder files(final List<EcosystemFile> value) {
            this.files = value;
            return this;
        }

        /**
         * Sets note.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder note(final String value) {
            this.note = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EcosystemPlacing build() {
            return new EcosystemPlacing(
                    Objects.requireNonNull(this.ecosystem, "ecosystem"),
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.findings, "findings"),
                    Objects.requireNonNull(this.unplaced, "unplaced"),
                    Objects.requireNonNull(this.files, "files"),
                    Objects.requireNonNull(this.note, "note"));
        }
    }
}
