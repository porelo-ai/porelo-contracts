package org.fuin.porelo.contracts.daemon.egress;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.daemon.common.RemovedSetting;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Egress.
 *
 * @param hosts The member hosts.
 * @param refused Hosts an agent declares it asks for and is deliberately not given. Distinguishable
 *     from a host nobody added, which is the distinction the firewall itself cannot make.
 * @param removed What the repository's porelo.yml or the person's .porelo.yml beside it took away,
 *     in 'default', each with the file that did: from the project's egress or from what the
 *     checked-in file added. Empty outside 'default' and without a repository.
 */
public record EgressAnswer(
        List<EgressHost> hosts, List<String> refused, List<RemovedSetting> removed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<EgressAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<EgressHost> hosts =
                                members_.required("hosts", Shapes.list(EgressHost.SHAPE));
                        final List<String> refused =
                                members_.required("refused", Shapes.list(Shapes.TEXT));
                        final List<RemovedSetting> removed =
                                members_.required("removed", Shapes.list(RemovedSetting.SHAPE));
                        if (!members_.sound()
                                || hosts == null
                                || refused == null
                                || removed == null) {
                            return null;
                        }
                        return new EgressAnswer(hosts, refused, removed);
                    });

    /** Refuses a missing member and copies the lists. */
    public EgressAnswer {
        hosts = List.copyOf(hosts);
        refused = List.copyOf(refused);
        removed = List.copyOf(removed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<EgressAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("hosts", Shapes.each(this.hosts, each1 -> each1.toDocument()));
        document.put("refused", this.refused);
        document.put("removed", Shapes.each(this.removed, each1 -> each1.toDocument()));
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
        return new Builder().hosts(this.hosts).refused(this.refused).removed(this.removed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "EgressAnswer[hosts, refused, removed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<EgressHost> hosts;
        private @Nullable List<String> refused;
        private @Nullable List<RemovedSetting> removed;

        private Builder() {}

        /**
         * Sets hosts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder hosts(final List<EgressHost> value) {
            this.hosts = value;
            return this;
        }

        /**
         * Sets refused.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder refused(final List<String> value) {
            this.refused = value;
            return this;
        }

        /**
         * Sets removed.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removed(final List<RemovedSetting> value) {
            this.removed = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public EgressAnswer build() {
            return new EgressAnswer(
                    Objects.requireNonNull(this.hosts, "hosts"),
                    Objects.requireNonNull(this.refused, "refused"),
                    Objects.requireNonNull(this.removed, "removed"));
        }
    }
}
