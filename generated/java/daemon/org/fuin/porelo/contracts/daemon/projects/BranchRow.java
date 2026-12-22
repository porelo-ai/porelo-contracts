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
 * One branch and the commit it names.
 *
 * @param name The member name.
 * @param commit The member commit.
 */
public record BranchRow(String name, String commit) implements WireRecord {

    /** How it is read. */
    public static final Shape<BranchRow> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        if (!members_.sound() || name == null || commit == null) {
                            return null;
                        }
                        return new BranchRow(name, commit);
                    });

    /** Refuses a missing member and copies the lists. */
    public BranchRow {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(commit, "commit");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BranchRow> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("name", this.name);
        document.put("commit", this.commit);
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
        return new Builder().name(this.name).commit(this.commit);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BranchRow[name, commit]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String name;
        private @Nullable String commit;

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
         * Sets commit.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder commit(final String value) {
            this.commit = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BranchRow build() {
            return new BranchRow(
                    Objects.requireNonNull(this.name, "name"),
                    Objects.requireNonNull(this.commit, "commit"));
        }
    }
}
