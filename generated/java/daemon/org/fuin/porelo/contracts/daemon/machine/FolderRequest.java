package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Folder.
 *
 * @param path The member path.
 * @param hidden Whether folders whose name begins with a dot are listed too. Absent: they are not.
 * @param from The member from.
 */
public record FolderRequest(@Nullable String path, @Nullable Boolean hidden, @Nullable Long from)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<FolderRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.optional("path", Shapes.TEXT);
                        final Boolean hidden = members_.optional("hidden", Shapes.TRUTH);
                        final Long from = members_.optional("from", Shapes.WHOLE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new FolderRequest(path, hidden, from);
                    });

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<FolderRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.path != null) {
            document.put("path", this.path);
        }
        if (this.hidden != null) {
            document.put("hidden", this.hidden);
        }
        if (this.from != null) {
            document.put("from", this.from);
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
        return new Builder().path(this.path).hidden(this.hidden).from(this.from);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "FolderRequest[path, hidden, from]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String path;
        private @Nullable Boolean hidden;
        private @Nullable Long from;

        private Builder() {}

        /**
         * Sets path.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder path(final @Nullable String value) {
            this.path = value;
            return this;
        }

        /**
         * Sets hidden.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder hidden(final @Nullable Boolean value) {
            this.hidden = value;
            return this;
        }

        /**
         * Sets from.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder from(final @Nullable Long value) {
            this.from = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public FolderRequest build() {
            return new FolderRequest(this.path, this.hidden, this.from);
        }
    }
}
