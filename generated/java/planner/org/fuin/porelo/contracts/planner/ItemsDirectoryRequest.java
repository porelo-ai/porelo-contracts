package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The directory a local project's stories and issues are kept in, with the versions seen; it has no
 * target. No other member is taken, and no member twice.
 *
 * @param directory The directory, or an explicit null for the default directory.
 * @param seen The versions the person saw, by item id: the edit basis a write is checked against.
 *     The planner determines the write's targets, the items whose own stored state it changes, each
 *     request schema naming them; a target whose version here differs from the one it stands at is
 *     refused (ItemChanged), and a target without an entry is refused (BasisIncomplete), never
 *     taken as one not to check. An entry for an item that is no target is not checked, so a window
 *     may send the version of every item it showed. Always present; `{}` for a write without
 *     targets. At most 2000 entries, so the check of one write never holds an unbounded map: the
 *     most targets a write can name, a full batch of moves each carrying its story's issues, is far
 *     larger, while a window sends the versions of the items it acts on; an object of more entries
 *     is refused like one that names no versions.
 */
public record ItemsDirectoryRequest(@Nullable String directory, Map<String, String> seen)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ItemsDirectoryRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String directory = members_.nullable("directory", Shapes.TEXT);
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        if (!members_.sound() || seen == null) {
                            return null;
                        }
                        return new ItemsDirectoryRequest(directory, seen);
                    });

    /** Refuses a missing member and copies the lists. */
    public ItemsDirectoryRequest {
        seen = Shapes.copy(seen);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ItemsDirectoryRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("directory", this.directory);
        document.put("seen", this.seen);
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
        return new Builder().directory(this.directory).seen(this.seen);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ItemsDirectoryRequest[directory, seen]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param directory As {@link ItemsDirectoryRequest#directory}.
     * @param seen As {@link ItemsDirectoryRequest#seen}.
     */
    public record Draft(@Nullable String directory, @Nullable Map<String, @Nullable String> seen) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.nullable("directory", Shapes.TEXT),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "ItemsDirectoryRequest.Draft[directory, seen]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String directory;
        private @Nullable Map<String, String> seen;

        private Builder() {}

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
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final Map<String, String> value) {
            this.seen = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ItemsDirectoryRequest build() {
            return new ItemsDirectoryRequest(
                    this.directory, Objects.requireNonNull(this.seen, "seen"));
        }
    }
}
