package org.fuin.porelo.contracts.daemon.gate;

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
 * One adapter as it describes itself, or why it was refused.
 *
 * @param adapter The member adapter.
 * @param builtIn True only for Porelo's own adapter "git", which has no executable.
 * @param services Empty for a refused adapter.
 * @param gitAddresses The address forms under which its instances host git, each ending in "/";
 *     "https://&lt;host&gt;/" stands for an instance's own host.
 * @param instances The member instances.
 * @param refused The refusal's words, naming the adapter, where its describe was refused; absent
 *     otherwise.
 */
public record AdapterInfo(
        String adapter,
        boolean builtIn,
        List<AdapterService> services,
        List<String> gitAddresses,
        List<AdapterInstance> instances,
        @Nullable String refused)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AdapterInfo> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        final Boolean builtIn = members_.required("builtIn", Shapes.TRUTH);
                        final List<AdapterService> services =
                                members_.required("services", Shapes.list(AdapterService.SHAPE));
                        final List<String> gitAddresses =
                                members_.required("gitAddresses", Shapes.list(Shapes.TEXT));
                        final List<AdapterInstance> instances =
                                members_.required("instances", Shapes.list(AdapterInstance.SHAPE));
                        final String refused = members_.optional("refused", Shapes.TEXT);
                        if (!members_.sound()
                                || adapter == null
                                || builtIn == null
                                || services == null
                                || gitAddresses == null
                                || instances == null) {
                            return null;
                        }
                        return new AdapterInfo(
                                adapter, builtIn, services, gitAddresses, instances, refused);
                    });

    /** Refuses a missing member and copies the lists. */
    public AdapterInfo {
        Objects.requireNonNull(adapter, "adapter");
        services = List.copyOf(services);
        gitAddresses = List.copyOf(gitAddresses);
        instances = List.copyOf(instances);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AdapterInfo> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("adapter", this.adapter);
        document.put("builtIn", this.builtIn);
        document.put("services", Shapes.each(this.services, each1 -> each1.toDocument()));
        document.put("gitAddresses", this.gitAddresses);
        document.put("instances", Shapes.each(this.instances, each1 -> each1.toDocument()));
        if (this.refused != null) {
            document.put("refused", this.refused);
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
        return new Builder()
                .adapter(this.adapter)
                .builtIn(this.builtIn)
                .services(this.services)
                .gitAddresses(this.gitAddresses)
                .instances(this.instances)
                .refused(this.refused);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AdapterInfo[adapter, builtIn, services, gitAddresses, instances, refused]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String adapter;
        private @Nullable Boolean builtIn;
        private @Nullable List<AdapterService> services;
        private @Nullable List<String> gitAddresses;
        private @Nullable List<AdapterInstance> instances;
        private @Nullable String refused;

        private Builder() {}

        /**
         * Sets adapter.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder adapter(final String value) {
            this.adapter = value;
            return this;
        }

        /**
         * Sets builtIn.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder builtIn(final boolean value) {
            this.builtIn = value;
            return this;
        }

        /**
         * Sets services.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder services(final List<AdapterService> value) {
            this.services = value;
            return this;
        }

        /**
         * Sets gitAddresses.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder gitAddresses(final List<String> value) {
            this.gitAddresses = value;
            return this;
        }

        /**
         * Sets instances.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder instances(final List<AdapterInstance> value) {
            this.instances = value;
            return this;
        }

        /**
         * Sets refused.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder refused(final @Nullable String value) {
            this.refused = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AdapterInfo build() {
            return new AdapterInfo(
                    Objects.requireNonNull(this.adapter, "adapter"),
                    Objects.requireNonNull(this.builtIn, "builtIn"),
                    Objects.requireNonNull(this.services, "services"),
                    Objects.requireNonNull(this.gitAddresses, "gitAddresses"),
                    Objects.requireNonNull(this.instances, "instances"),
                    this.refused);
        }
    }
}
