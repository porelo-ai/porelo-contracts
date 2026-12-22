package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of AccountSettings.
 *
 * @param certificateDays How long the person's certification of a task holds
 *     (task.certificate_days, 7).
 * @param cardDays How long a card holds from the day it is made (identity.card_days, 30).
 * @param renewNoticeDays How many days before its end a card is said to be due
 *     (identity.renew_notice_days, 7).
 * @param askedAboutDays How long a sent message is asked about (messages.asked_about_days, 7).
 * @param keptDays How long a task's run records are kept (records.kept_days, 30).
 * @param checkouts Where a new checkout is made when its start names no folder (checkouts.dir), an
 *     absolute path.
 */
public record AccountSettingsAnswer(
        long certificateDays,
        long cardDays,
        long renewNoticeDays,
        long askedAboutDays,
        long keptDays,
        String checkouts)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AccountSettingsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long certificateDays =
                                members_.required("certificateDays", Shapes.WHOLE);
                        final Long cardDays = members_.required("cardDays", Shapes.WHOLE);
                        final Long renewNoticeDays =
                                members_.required("renewNoticeDays", Shapes.WHOLE);
                        final Long askedAboutDays =
                                members_.required("askedAboutDays", Shapes.WHOLE);
                        final Long keptDays = members_.required("keptDays", Shapes.WHOLE);
                        final String checkouts = members_.required("checkouts", Shapes.TEXT);
                        if (!members_.sound()
                                || certificateDays == null
                                || cardDays == null
                                || renewNoticeDays == null
                                || askedAboutDays == null
                                || keptDays == null
                                || checkouts == null) {
                            return null;
                        }
                        return new AccountSettingsAnswer(
                                certificateDays,
                                cardDays,
                                renewNoticeDays,
                                askedAboutDays,
                                keptDays,
                                checkouts);
                    });

    /** Refuses a missing member and copies the lists. */
    public AccountSettingsAnswer {
        Objects.requireNonNull(checkouts, "checkouts");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AccountSettingsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("certificateDays", this.certificateDays);
        document.put("cardDays", this.cardDays);
        document.put("renewNoticeDays", this.renewNoticeDays);
        document.put("askedAboutDays", this.askedAboutDays);
        document.put("keptDays", this.keptDays);
        document.put("checkouts", this.checkouts);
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
                .certificateDays(this.certificateDays)
                .cardDays(this.cardDays)
                .renewNoticeDays(this.renewNoticeDays)
                .askedAboutDays(this.askedAboutDays)
                .keptDays(this.keptDays)
                .checkouts(this.checkouts);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AccountSettingsAnswer[certificateDays, cardDays, renewNoticeDays, askedAboutDays,"
                   + " keptDays, checkouts]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long certificateDays;
        private @Nullable Long cardDays;
        private @Nullable Long renewNoticeDays;
        private @Nullable Long askedAboutDays;
        private @Nullable Long keptDays;
        private @Nullable String checkouts;

        private Builder() {}

        /**
         * Sets certificateDays.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder certificateDays(final long value) {
            this.certificateDays = value;
            return this;
        }

        /**
         * Sets cardDays.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder cardDays(final long value) {
            this.cardDays = value;
            return this;
        }

        /**
         * Sets renewNoticeDays.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder renewNoticeDays(final long value) {
            this.renewNoticeDays = value;
            return this;
        }

        /**
         * Sets askedAboutDays.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder askedAboutDays(final long value) {
            this.askedAboutDays = value;
            return this;
        }

        /**
         * Sets keptDays.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder keptDays(final long value) {
            this.keptDays = value;
            return this;
        }

        /**
         * Sets checkouts.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder checkouts(final String value) {
            this.checkouts = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AccountSettingsAnswer build() {
            return new AccountSettingsAnswer(
                    Objects.requireNonNull(this.certificateDays, "certificateDays"),
                    Objects.requireNonNull(this.cardDays, "cardDays"),
                    Objects.requireNonNull(this.renewNoticeDays, "renewNoticeDays"),
                    Objects.requireNonNull(this.askedAboutDays, "askedAboutDays"),
                    Objects.requireNonNull(this.keptDays, "keptDays"),
                    Objects.requireNonNull(this.checkouts, "checkouts"));
        }
    }
}
