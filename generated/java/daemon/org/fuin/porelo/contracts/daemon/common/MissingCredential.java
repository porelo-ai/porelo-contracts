package org.fuin.porelo.contracts.daemon.common;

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
 * A credential this machine lacks for something beside the agent: what it is for, what is needed,
 * and what to run ON THAT MACHINE to make it. storeCommand reads nothing on standard input.
 *
 * @param for_ "builds" for now; show an unknown one as it comes.
 * @param credential The id of the credential that answers the need and whose value this machine
 *     does not hold, or that the project file names. Absent when no credential answers the need.
 * @param need What is needed: the instance of the adapter that reads the builds, the service
 *     "build" and the function "read-status", the holder (the person), as a credential is found by.
 * @param forge The adapter that reads the builds, by the name the project's builds.adapter gives it
 *     ("forge-a" for one); "" for a task whose record was kept before this field.
 * @param storeCommand The member storeCommand.
 * @param afterStore What it takes after storeCommand ran: "ask-again" (CanStart answers anew) or
 *     "restart" (a running task follows its builds only from its next start). Show an unknown one
 *     as it comes.
 */
public record MissingCredential(
        String for_,
        @Nullable String credential,
        Need need,
        String forge,
        List<String> storeCommand,
        String afterStore)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MissingCredential> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String for_ = members_.required("for", Shapes.TEXT);
                        final String credential = members_.optional("credential", Shapes.TEXT);
                        final Need need = members_.required("need", Need.SHAPE);
                        final String forge = members_.required("forge", Shapes.TEXT);
                        final List<String> storeCommand =
                                members_.required("storeCommand", Shapes.list(Shapes.TEXT));
                        final String afterStore = members_.required("afterStore", Shapes.TEXT);
                        if (!members_.sound()
                                || for_ == null
                                || need == null
                                || forge == null
                                || storeCommand == null
                                || afterStore == null) {
                            return null;
                        }
                        return new MissingCredential(
                                for_, credential, need, forge, storeCommand, afterStore);
                    });

    /** Refuses a missing member and copies the lists. */
    public MissingCredential {
        Objects.requireNonNull(for_, "for");
        Objects.requireNonNull(need, "need");
        Objects.requireNonNull(forge, "forge");
        storeCommand = List.copyOf(storeCommand);
        Objects.requireNonNull(afterStore, "afterStore");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MissingCredential> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("for", this.for_);
        if (this.credential != null) {
            document.put("credential", this.credential);
        }
        document.put("need", this.need.toDocument());
        document.put("forge", this.forge);
        document.put("storeCommand", this.storeCommand);
        document.put("afterStore", this.afterStore);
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
                .for_(this.for_)
                .credential(this.credential)
                .need(this.need)
                .forge(this.forge)
                .storeCommand(this.storeCommand)
                .afterStore(this.afterStore);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MissingCredential[for_, credential, need, forge, storeCommand, afterStore]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String for_;
        private @Nullable String credential;
        private @Nullable Need need;
        private @Nullable String forge;
        private @Nullable List<String> storeCommand;
        private @Nullable String afterStore;

        private Builder() {}

        /**
         * Sets for_.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder for_(final String value) {
            this.for_ = value;
            return this;
        }

        /**
         * Sets credential.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder credential(final @Nullable String value) {
            this.credential = value;
            return this;
        }

        /**
         * Sets need.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder need(final Need value) {
            this.need = value;
            return this;
        }

        /**
         * Sets forge.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder forge(final String value) {
            this.forge = value;
            return this;
        }

        /**
         * Sets storeCommand.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder storeCommand(final List<String> value) {
            this.storeCommand = value;
            return this;
        }

        /**
         * Sets afterStore.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder afterStore(final String value) {
            this.afterStore = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MissingCredential build() {
            return new MissingCredential(
                    Objects.requireNonNull(this.for_, "for"),
                    this.credential,
                    Objects.requireNonNull(this.need, "need"),
                    Objects.requireNonNull(this.forge, "forge"),
                    Objects.requireNonNull(this.storeCommand, "storeCommand"),
                    Objects.requireNonNull(this.afterStore, "afterStore"));
        }
    }
}
