package org.fuin.porelo.contracts.daemon.setup;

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
 * What stands before Porelo is taken off, as --take-off --show prints it and --take-off where it
 * does not go on. The five lists are always there, each empty where it has nothing to say.
 *
 * @param v The version of a document's form: 1.
 * @param blocks What blocks the taking off; while it holds anything, nothing is changed.
 * @param lost What is lost for good.
 * @param goes What is removed from the machine.
 * @param stays What stays on the machine, and why.
 * @param undo What is undone only when it is asked for, and can be undone now.
 */
public record TakeOffAnswer(
        long v,
        List<Blocking> blocks,
        List<Losing> lost,
        List<Going> goes,
        List<Staying> stays,
        List<String> undo)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<TakeOffAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long v = members_.required("v", Shapes.WHOLE);
                        final List<Blocking> blocks =
                                members_.required("blocks", Shapes.list(Blocking.SHAPE));
                        final List<Losing> lost =
                                members_.required("lost", Shapes.list(Losing.SHAPE));
                        final List<Going> goes =
                                members_.required("goes", Shapes.list(Going.SHAPE));
                        final List<Staying> stays =
                                members_.required("stays", Shapes.list(Staying.SHAPE));
                        final List<String> undo =
                                members_.required("undo", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || v == null
                                || blocks == null
                                || lost == null
                                || goes == null
                                || stays == null
                                || undo == null) {
                            return null;
                        }
                        return new TakeOffAnswer(v, blocks, lost, goes, stays, undo);
                    });

    /** Refuses a missing member and copies the lists. */
    public TakeOffAnswer {
        blocks = List.copyOf(blocks);
        lost = List.copyOf(lost);
        goes = List.copyOf(goes);
        stays = List.copyOf(stays);
        undo = List.copyOf(undo);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<TakeOffAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("v", this.v);
        document.put("blocks", Shapes.each(this.blocks, each1 -> each1.toDocument()));
        document.put("lost", Shapes.each(this.lost, each1 -> each1.toDocument()));
        document.put("goes", Shapes.each(this.goes, each1 -> each1.toDocument()));
        document.put("stays", Shapes.each(this.stays, each1 -> each1.toDocument()));
        document.put("undo", this.undo);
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
                .v(this.v)
                .blocks(this.blocks)
                .lost(this.lost)
                .goes(this.goes)
                .stays(this.stays)
                .undo(this.undo);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "TakeOffAnswer[v, blocks, lost, goes, stays, undo]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long v;
        private @Nullable List<Blocking> blocks;
        private @Nullable List<Losing> lost;
        private @Nullable List<Going> goes;
        private @Nullable List<Staying> stays;
        private @Nullable List<String> undo;

        private Builder() {}

        /**
         * Sets v.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder v(final long value) {
            this.v = value;
            return this;
        }

        /**
         * Sets blocks.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder blocks(final List<Blocking> value) {
            this.blocks = value;
            return this;
        }

        /**
         * Sets lost.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lost(final List<Losing> value) {
            this.lost = value;
            return this;
        }

        /**
         * Sets goes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder goes(final List<Going> value) {
            this.goes = value;
            return this;
        }

        /**
         * Sets stays.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stays(final List<Staying> value) {
            this.stays = value;
            return this;
        }

        /**
         * Sets undo.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder undo(final List<String> value) {
            this.undo = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public TakeOffAnswer build() {
            return new TakeOffAnswer(
                    Objects.requireNonNull(this.v, "v"),
                    Objects.requireNonNull(this.blocks, "blocks"),
                    Objects.requireNonNull(this.lost, "lost"),
                    Objects.requireNonNull(this.goes, "goes"),
                    Objects.requireNonNull(this.stays, "stays"),
                    Objects.requireNonNull(this.undo, "undo"));
        }
    }
}
