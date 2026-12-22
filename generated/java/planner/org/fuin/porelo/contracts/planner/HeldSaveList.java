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
 * The saves the project's outbox keeps refused or held for the person, as `GET
 * /projects/{project}/saves` answers them.
 *
 * @param saves Every held save, in line order; empty when none is held.
 */
public record HeldSaveList(List<HeldSave> saves) implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldSaveList> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<HeldSave> saves =
                                members_.required("saves", Shapes.list(HeldSave.SHAPE));
                        if (!members_.sound() || saves == null) {
                            return null;
                        }
                        return new HeldSaveList(saves);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldSaveList {
        saves = List.copyOf(saves);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldSaveList> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("saves", Shapes.each(this.saves, each1 -> each1.toDocument()));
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
        return new Builder().saves(this.saves);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldSaveList[saves]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<HeldSave> saves;

        private Builder() {}

        /**
         * Sets saves.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder saves(final List<HeldSave> value) {
            this.saves = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldSaveList build() {
            return new HeldSaveList(Objects.requireNonNull(this.saves, "saves"));
        }
    }
}
