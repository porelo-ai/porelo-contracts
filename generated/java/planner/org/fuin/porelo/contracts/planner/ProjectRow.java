package org.fuin.porelo.contracts.planner;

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
 * One project of Porelo's list and where the planner stands to it.
 *
 * @param name The project's name.
 * @param state open, opening, unreadable and vaultLocked are those of a project planned here;
 *     elsewhere, one another host carries; unknown, one whose host Porelo has not said yet;
 *     noRepository, one Porelo lists without a repository, which is not planned since it needs one.
 * @param needsYou How many items ask the person: the issues a run of the planner raised for the
 *     person, from its work record, each open analysis that asks, once however many stories it has,
 *     each running plan that reached its usage bound, plus the lines of the project's held saves as
 *     listHeldSaves answers them, from its outbox, with no board read; only for an open project,
 *     and absent while either cannot be read. An issue a person took over by hand since counts
 *     until the project's board is read.
 * @param atWork How many runs of the planner are at work in the project, from its work record, with
 *     no board read; only for an open project.
 * @param host The name Porelo's list gives the host that carries the project; only for elsewhere.
 * @param analyses Each open analysis of the project, from its making until it is accepted or ended,
 *     the oldest first, answered with no board read; only for an open project, empty where it has
 *     none, and absent while they cannot be read.
 */
public record ProjectRow(
        String name,
        String state,
        @Nullable Long needsYou,
        @Nullable Long atWork,
        @Nullable String host,
        @Nullable List<OpenAnalysis> analyses)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ProjectRow> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String state = members_.required("state", Shapes.TEXT);
                        final Long needsYou = members_.optional("needsYou", Shapes.WHOLE);
                        final Long atWork = members_.optional("atWork", Shapes.WHOLE);
                        final String host = members_.optional("host", Shapes.TEXT);
                        final List<OpenAnalysis> analyses =
                                members_.optional("analyses", Shapes.list(OpenAnalysis.SHAPE));
                        if (!members_.sound() || name == null || state == null) {
                            return null;
                        }
                        return new ProjectRow(name, state, needsYou, atWork, host, analyses);
                    });

    /** Refuses a missing member and copies the lists. */
    public ProjectRow {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(state, "state");
        analyses = analyses == null ? null : List.copyOf(analyses);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ProjectRow> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("state", this.state);
        if (this.needsYou != null) {
            document.put("needsYou", this.needsYou);
        }
        if (this.atWork != null) {
            document.put("atWork", this.atWork);
        }
        if (this.host != null) {
            document.put("host", this.host);
        }
        if (this.analyses != null) {
            document.put("analyses", Shapes.each(this.analyses, each1 -> each1.toDocument()));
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
                .name(this.name)
                .state(this.state)
                .needsYou(this.needsYou)
                .atWork(this.atWork)
                .host(this.host)
                .analyses(this.analyses);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ProjectRow[name, state, needsYou, atWork, host, analyses]";
    }

    /** The words {@code state} has today; a reader passes over one it does not know. */
    public static final class StateWords {
        /** open. */
        public static final String OPEN = "open";

        /** opening. */
        public static final String OPENING = "opening";

        /** unreadable. */
        public static final String UNREADABLE = "unreadable";

        /** vaultLocked. */
        public static final String VAULT_LOCKED = "vaultLocked";

        /** elsewhere. */
        public static final String ELSEWHERE = "elsewhere";

        /** unknown. */
        public static final String UNKNOWN = "unknown";

        /** noRepository. */
        public static final String NO_REPOSITORY = "noRepository";

        private StateWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String state;
        private @Nullable Long needsYou;
        private @Nullable Long atWork;
        private @Nullable String host;
        private @Nullable List<OpenAnalysis> analyses;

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
         * Sets state.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder state(final String value) {
            this.state = value;
            return this;
        }

        /**
         * Sets needsYou.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder needsYou(final @Nullable Long value) {
            this.needsYou = value;
            return this;
        }

        /**
         * Sets atWork.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder atWork(final @Nullable Long value) {
            this.atWork = value;
            return this;
        }

        /**
         * Sets host.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder host(final @Nullable String value) {
            this.host = value;
            return this;
        }

        /**
         * Sets analyses.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder analyses(final @Nullable List<OpenAnalysis> value) {
            this.analyses = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ProjectRow build() {
            return new ProjectRow(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.state, "state"),
                    this.needsYou,
                    this.atWork,
                    this.host,
                    this.analyses);
        }
    }
}
