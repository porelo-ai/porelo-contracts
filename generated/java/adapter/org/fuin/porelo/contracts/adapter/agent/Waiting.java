package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * What waiting for a person looks like in the agent's own output. Literals, never expressions.
 *
 * @param screen What the attached agent's screen shows while it waits for the person; any one
 *     matching means waiting.
 * @param notItsScreen What shows that the screen is not the agent's own, a pager or a transcript
 *     viewer open over it. Any one matching means the screen says nothing about the agent.
 * @param lastMessage Where a finished unattended run's last message is in its machine-readable
 *     output.
 */
public record Waiting(
        @Nullable List<ScreenRule> screen,
        @Nullable List<ScreenRule> notItsScreen,
        @Nullable LastMessage lastMessage)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Waiting> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<ScreenRule> screen =
                                members_.optional("screen", Shapes.list(ScreenRule.SHAPE));
                        final List<ScreenRule> notItsScreen =
                                members_.optional("notItsScreen", Shapes.list(ScreenRule.SHAPE));
                        final LastMessage lastMessage =
                                members_.optional("lastMessage", LastMessage.SHAPE);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new Waiting(screen, notItsScreen, lastMessage);
                    });

    /** Refuses a missing member and copies the lists. */
    public Waiting {
        screen = screen == null ? null : List.copyOf(screen);
        notItsScreen = notItsScreen == null ? null : List.copyOf(notItsScreen);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Waiting> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        if (this.screen != null) {
            document.put("screen", Shapes.each(this.screen, each1 -> each1.toDocument()));
        }
        if (this.notItsScreen != null) {
            document.put(
                    "notItsScreen", Shapes.each(this.notItsScreen, each1 -> each1.toDocument()));
        }
        if (this.lastMessage != null) {
            document.put("lastMessage", this.lastMessage.toDocument());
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
                .screen(this.screen)
                .notItsScreen(this.notItsScreen)
                .lastMessage(this.lastMessage);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Waiting[screen, notItsScreen, lastMessage]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<ScreenRule> screen;
        private @Nullable List<ScreenRule> notItsScreen;
        private @Nullable LastMessage lastMessage;

        private Builder() {}

        /**
         * Sets screen.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder screen(final @Nullable List<ScreenRule> value) {
            this.screen = value;
            return this;
        }

        /**
         * Sets notItsScreen.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder notItsScreen(final @Nullable List<ScreenRule> value) {
            this.notItsScreen = value;
            return this;
        }

        /**
         * Sets lastMessage.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lastMessage(final @Nullable LastMessage value) {
            this.lastMessage = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Waiting build() {
            return new Waiting(this.screen, this.notItsScreen, this.lastMessage);
        }
    }
}
