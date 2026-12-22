package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.MachineDeployKey;
import org.jspecify.annotations.Nullable;

/**
 * The answer of RemoveProject.
 *
 * @param outcome DELETED, PREVIEWED, HOLDS_WORK, TASKS_RUNNING or FAILED.
 * @param unreviewed Refs nobody reviewed, with HOLDS_WORK and with force - it is what force
 *     destroys.
 * @param running Tasks that are up, with TASKS_RUNNING.
 * @param removes What goes: the mirrors, the task image, the build directory, the registry entry,
 *     the recorded distance, the project's file and every task. Filled for a REFUSAL too, so the
 *     cost stands beside the reason.
 * @param keeps What is deliberately NOT touched - the real upstream above all. Named so a
 *     confirmation never lists the operator's own things among the casualties.
 * @param detail The member detail.
 * @param keys This machine's deploy keys for the project, which it forgot with it: remove each at
 *     the forge by its title and fingerprint - that is what grants access. Empty with a refusal and
 *     a preview.
 * @param signer This machine's message key, whose line the project's machine-signers should lose.
 */
public record RemoveProjectAnswer(
        String outcome,
        List<String> unreviewed,
        List<String> running,
        List<Removal> removes,
        List<String> keeps,
        String detail,
        List<MachineDeployKey> keys,
        MachineKey signer)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<RemoveProjectAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final List<String> unreviewed =
                                members_.required("unreviewed", Shapes.list(Shapes.TEXT));
                        final List<String> running =
                                members_.required("running", Shapes.list(Shapes.TEXT));
                        final List<Removal> removes =
                                members_.required("removes", Shapes.list(Removal.SHAPE));
                        final List<String> keeps =
                                members_.required("keeps", Shapes.list(Shapes.TEXT));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final List<MachineDeployKey> keys =
                                members_.required("keys", Shapes.list(MachineDeployKey.SHAPE));
                        final MachineKey signer = members_.required("signer", MachineKey.SHAPE);
                        if (!members_.sound()
                                || outcome == null
                                || unreviewed == null
                                || running == null
                                || removes == null
                                || keeps == null
                                || detail == null
                                || keys == null
                                || signer == null) {
                            return null;
                        }
                        return new RemoveProjectAnswer(
                                outcome, unreviewed, running, removes, keeps, detail, keys, signer);
                    });

    /** Refuses a missing member and copies the lists. */
    public RemoveProjectAnswer {
        Objects.requireNonNull(outcome, "outcome");
        unreviewed = List.copyOf(unreviewed);
        running = List.copyOf(running);
        removes = List.copyOf(removes);
        keeps = List.copyOf(keeps);
        Objects.requireNonNull(detail, "detail");
        keys = List.copyOf(keys);
        Objects.requireNonNull(signer, "signer");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<RemoveProjectAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("outcome", this.outcome);
        document.put("unreviewed", this.unreviewed);
        document.put("running", this.running);
        document.put("removes", Shapes.each(this.removes, each1 -> each1.toDocument()));
        document.put("keeps", this.keeps);
        document.put("detail", this.detail);
        document.put("keys", Shapes.each(this.keys, each1 -> each1.toDocument()));
        document.put("signer", this.signer.toDocument());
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
                .outcome(this.outcome)
                .unreviewed(this.unreviewed)
                .running(this.running)
                .removes(this.removes)
                .keeps(this.keeps)
                .detail(this.detail)
                .keys(this.keys)
                .signer(this.signer);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "RemoveProjectAnswer[outcome, unreviewed, running, removes, keeps, detail, keys,"
                   + " signer]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String outcome;
        private @Nullable List<String> unreviewed;
        private @Nullable List<String> running;
        private @Nullable List<Removal> removes;
        private @Nullable List<String> keeps;
        private @Nullable String detail;
        private @Nullable List<MachineDeployKey> keys;
        private @Nullable MachineKey signer;

        private Builder() {}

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
         * Sets unreviewed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder unreviewed(final List<String> value) {
            this.unreviewed = value;
            return this;
        }

        /**
         * Sets running.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder running(final List<String> value) {
            this.running = value;
            return this;
        }

        /**
         * Sets removes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removes(final List<Removal> value) {
            this.removes = value;
            return this;
        }

        /**
         * Sets keeps.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keeps(final List<String> value) {
            this.keeps = value;
            return this;
        }

        /**
         * Sets detail.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder detail(final String value) {
            this.detail = value;
            return this;
        }

        /**
         * Sets keys.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keys(final List<MachineDeployKey> value) {
            this.keys = value;
            return this;
        }

        /**
         * Sets signer.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder signer(final MachineKey value) {
            this.signer = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public RemoveProjectAnswer build() {
            return new RemoveProjectAnswer(
                    Objects.requireNonNull(this.outcome, "outcome"),
                    Objects.requireNonNull(this.unreviewed, "unreviewed"),
                    Objects.requireNonNull(this.running, "running"),
                    Objects.requireNonNull(this.removes, "removes"),
                    Objects.requireNonNull(this.keeps, "keeps"),
                    Objects.requireNonNull(this.detail, "detail"),
                    Objects.requireNonNull(this.keys, "keys"),
                    Objects.requireNonNull(this.signer, "signer"));
        }
    }
}
