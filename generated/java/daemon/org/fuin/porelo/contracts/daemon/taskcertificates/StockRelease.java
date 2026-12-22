package org.fuin.porelo.contracts.daemon.taskcertificates;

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
 * What the keys of one KeyStock call are released for, signed into each key's certificate as its
 * release&#64;porelo extension. work is what is started, in the words the person read, such as plan
 * "Round 13", at most 300 characters and no control, format or separator character, or empty;
 * Porelo shows it and never compares it. repositories are the keys the project file gives the
 * repositories its tasks may work on, compared exactly, none twice; a repository renamed later is
 * no longer covered. wholeProject lets the released tasks also read every repository of the
 * project; it never lets a task work on a repository outside repositories. repositories may be
 * empty only with wholeProject.
 *
 * @param work The member work.
 * @param repositories The member repositories.
 * @param wholeProject The member wholeProject.
 */
public record StockRelease(String work, List<String> repositories, boolean wholeProject)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StockRelease> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String work = members_.required("work", Shapes.TEXT);
                        final List<String> repositories =
                                members_.required("repositories", Shapes.list(Shapes.TEXT));
                        final Boolean wholeProject =
                                members_.required("wholeProject", Shapes.TRUTH);
                        if (!members_.sound()
                                || work == null
                                || repositories == null
                                || wholeProject == null) {
                            return null;
                        }
                        return new StockRelease(work, repositories, wholeProject);
                    });

    /** Refuses a missing member and copies the lists. */
    public StockRelease {
        Objects.requireNonNull(work, "work");
        repositories = List.copyOf(repositories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StockRelease> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("work", this.work);
        document.put("repositories", this.repositories);
        document.put("wholeProject", this.wholeProject);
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
                .work(this.work)
                .repositories(this.repositories)
                .wholeProject(this.wholeProject);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StockRelease[work, repositories, wholeProject]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String work;
        private @Nullable List<String> repositories;
        private @Nullable Boolean wholeProject;

        private Builder() {}

        /**
         * Sets work.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder work(final String value) {
            this.work = value;
            return this;
        }

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<String> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets wholeProject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wholeProject(final boolean value) {
            this.wholeProject = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StockRelease build() {
            return new StockRelease(
                    Objects.requireNonNull(this.work, "work"),
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.wholeProject, "wholeProject"));
        }
    }
}
