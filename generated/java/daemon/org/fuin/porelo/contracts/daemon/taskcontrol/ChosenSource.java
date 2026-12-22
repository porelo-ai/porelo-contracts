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
 * A task can work on several repositories at once, each a directory of its checkout added with git
 * subtree and --squash. A source is one such repository, its directory its prefix in the checkout,
 * with no slash at its end.
 *
 * <p>One repository chosen for a new checkout: where it comes from and which branch is added.
 *
 * @param address Its https or ssh address, as the forge or project.yml gives it; for a project's
 *     repository its name in the project instead, with project set on the call.
 * @param branch The branch that is added. Absent: the repository's default branch.
 * @param directory Its directory in the checkout, one path component. Absent: the repository's name
 *     after its address. Two sources that would share one, case ignored, are each refused as
 *     DIRECTORY_TAKEN.
 */
public record ChosenSource(String address, @Nullable String branch, @Nullable String directory)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ChosenSource> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String address = members_.required("address", Shapes.TEXT);
                        final String branch = members_.optional("branch", Shapes.TEXT);
                        final String directory = members_.optional("directory", Shapes.TEXT);
                        if (!members_.sound() || address == null) {
                            return null;
                        }
                        return new ChosenSource(address, branch, directory);
                    });

    /** Refuses a missing member and copies the lists. */
    public ChosenSource {
        Objects.requireNonNull(address, "address");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ChosenSource> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("address", this.address);
        if (this.branch != null) {
            document.put("branch", this.branch);
        }
        if (this.directory != null) {
            document.put("directory", this.directory);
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
        return new Builder().address(this.address).branch(this.branch).directory(this.directory);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ChosenSource[address, branch, directory]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String address;
        private @Nullable String branch;
        private @Nullable String directory;

        private Builder() {}

        /**
         * Sets address.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder address(final String value) {
            this.address = value;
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
         * Sets directory.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder directory(final @Nullable String value) {
            this.directory = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ChosenSource build() {
            return new ChosenSource(
                    Objects.requireNonNull(this.address, "address"), this.branch, this.directory);
        }
    }
}
