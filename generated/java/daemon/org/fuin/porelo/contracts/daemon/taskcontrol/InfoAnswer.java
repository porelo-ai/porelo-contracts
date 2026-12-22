package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * The answer of Info.
 *
 * @param vendor The member vendor.
 * @param product The member product.
 * @param version The daemon's own version, a build version that moves independently of the
 *     contracts' versions. Show it, log it and put it in a bug report, but do not gate features on
 *     it.
 * @param url The member url.
 * @param contracts Every contract this daemon serves.
 */
public record InfoAnswer(
        String vendor, String product, String version, String url, List<ContractVersion> contracts)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<InfoAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String vendor = members_.required("vendor", Shapes.TEXT);
                        final String product = members_.required("product", Shapes.TEXT);
                        final String version = members_.required("version", Shapes.TEXT);
                        final String url = members_.required("url", Shapes.TEXT);
                        final List<ContractVersion> contracts =
                                members_.required("contracts", Shapes.list(ContractVersion.SHAPE));
                        if (!members_.sound()
                                || vendor == null
                                || product == null
                                || version == null
                                || url == null
                                || contracts == null) {
                            return null;
                        }
                        return new InfoAnswer(vendor, product, version, url, contracts);
                    });

    /** Refuses a missing member and copies the lists. */
    public InfoAnswer {
        Objects.requireNonNull(vendor, "vendor");
        Objects.requireNonNull(product, "product");
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(url, "url");
        contracts = List.copyOf(contracts);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<InfoAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("vendor", this.vendor);
        document.put("product", this.product);
        document.put("version", this.version);
        document.put("url", this.url);
        document.put("contracts", Shapes.each(this.contracts, each1 -> each1.toDocument()));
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
                .vendor(this.vendor)
                .product(this.product)
                .version(this.version)
                .url(this.url)
                .contracts(this.contracts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "InfoAnswer[vendor, product, version, url, contracts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String vendor;
        private @Nullable String product;
        private @Nullable String version;
        private @Nullable String url;
        private @Nullable List<ContractVersion> contracts;

        private Builder() {}

        /**
         * Sets vendor.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder vendor(final String value) {
            this.vendor = value;
            return this;
        }

        /**
         * Sets product.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder product(final String value) {
            this.product = value;
            return this;
        }

        /**
         * Sets version.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder version(final String value) {
            this.version = value;
            return this;
        }

        /**
         * Sets url.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder url(final String value) {
            this.url = value;
            return this;
        }

        /**
         * Sets contracts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder contracts(final List<ContractVersion> value) {
            this.contracts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public InfoAnswer build() {
            return new InfoAnswer(
                    Objects.requireNonNull(this.vendor, "vendor"),
                    Objects.requireNonNull(this.product, "product"),
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.url, "url"),
                    Objects.requireNonNull(this.contracts, "contracts"));
        }
    }
}
