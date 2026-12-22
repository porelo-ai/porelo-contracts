package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Work another task of the same project landed in the same repository, for a new task to start on.
 *
 * @param task The task whose landed work it is, by its name.
 * @param branch The branch it landed on, as Landed.branch gives it. Needed only when the task
 *     landed on several.
 * @param commit The full commit the caller expects there, as Landed.commit gives it. When the
 *     landed work is another commit by then, the start is refused with reason "landed_moved" and
 *     nothing is made. Absent, it starts on what is there.
 */
public record LandedBase(String task, @Nullable String branch, @Nullable String commit)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LandedBase> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final String commit = members_.optional("commit", Shapes.TEXT);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new LandedBase(task, branch, commit);
                    });

    /** Refuses a missing member and copies the lists. */
    public LandedBase {
        Objects.requireNonNull(task, "task");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LandedBase> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("task", this.task);
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        if (this.commit != null) {
            document.put("commit", this.commit);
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
        return new Builder().task(this.task).branch(this.branch).commit(this.commit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LandedBase[task, branch, commit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String task;
        private @Nullable String branch;
        private @Nullable String commit;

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
         * Sets branch.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder branch(final @Nullable String value) {
            this.branch = value;
            return this;
        }

        /**
         * Sets commit.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder commit(final @Nullable String value) {
            this.commit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LandedBase build() {
            return new LandedBase(
                    Objects.requireNonNull(this.task, "task"), this.branch, this.commit);
        }
    }
}
