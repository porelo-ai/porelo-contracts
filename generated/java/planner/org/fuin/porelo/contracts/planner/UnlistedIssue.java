package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * An open issue of one of the project's repositories that is no item of the project. Its title is
 * the tracker's text, shown as plain text.
 *
 * @param version An item's own stored edit basis, opaque to the window, which compares it only for
 *     equality: two equal versions of one item mean its own stored state is unchanged. A value it
 *     takes from another item, such as a sub-issue's inherited worker or a story's state its issues
 *     give, is not part of it; neither is a comment or another item's change. 40 or 64 lower-case
 *     hexadecimal characters: a store gives a SHA-256 of the item's own stored state.
 * @param id An issue's identifier in one of two forms: the mock mode's, a prefix and a number, with
 *     a sub-issue's number after a dot, or a tracker reference within the project,
 *     `&lt;repository&gt;#&lt;number&gt;`, the repository's name as Name takes it, without `..`,
 *     and the tracker's number of one to nine digits without a leading zero. A store answers only
 *     its own form.
 * @param repository The name of a project or a repository.
 * @param title The member title.
 * @param kind An open name of what the issue is; a window shows a kind it does not know as an
 *     issue. Known kinds are story, when the tracker's issue type is Story and the issue is in the
 *     project's own repository, and issue otherwise.
 * @param link The issue on the tracker, built from its repository and number.
 * @param author The login of the account that opened the issue, shown as plain text; left out when
 *     the tracker named none of a login's form, as for an account the tracker no longer holds; the
 *     window then shows no author.
 * @param authorAssociation How that account stands to the issue's repository, as the tracker names
 *     it, shown as plain text; left out when the tracker named none of these; the window then shows
 *     none.
 */
public record UnlistedIssue(
        String version,
        String id,
        String repository,
        String title,
        String kind,
        String link,
        @Nullable String author,
        @Nullable String authorAssociation)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<UnlistedIssue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String version = members_.required("version", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String title = members_.required("title", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String link = members_.required("link", Shapes.TEXT);
                        final String author = members_.optional("author", Shapes.TEXT);
                        final String authorAssociation =
                                members_.optional("authorAssociation", Shapes.TEXT);
                        if (!members_.sound()
                                || version == null
                                || id == null
                                || repository == null
                                || title == null
                                || kind == null
                                || link == null) {
                            return null;
                        }
                        return new UnlistedIssue(
                                version,
                                id,
                                repository,
                                title,
                                kind,
                                link,
                                author,
                                authorAssociation);
                    });

    /** Refuses a missing member and copies the lists. */
    public UnlistedIssue {
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(repository, "repository");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(link, "link");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UnlistedIssue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("version", this.version);
        document.put("id", this.id);
        document.put("repository", this.repository);
        document.put("title", this.title);
        document.put("kind", this.kind);
        document.put("link", this.link);
        if (this.author != null) {
            document.put("author", this.author);
        }
        if (this.authorAssociation != null) {
            document.put("authorAssociation", this.authorAssociation);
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
                .version(this.version)
                .id(this.id)
                .repository(this.repository)
                .title(this.title)
                .kind(this.kind)
                .link(this.link)
                .author(this.author)
                .authorAssociation(this.authorAssociation);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UnlistedIssue[version, id, repository, title, kind, link, author,"
                   + " authorAssociation]";
    }

    /** The words {@code authorAssociation} has today; a reader passes over one it does not know. */
    public static final class AuthorAssociationWords {
        /** OWNER. */
        public static final String OWNER = "OWNER";

        /** MEMBER. */
        public static final String MEMBER = "MEMBER";

        /** COLLABORATOR. */
        public static final String COLLABORATOR = "COLLABORATOR";

        /** CONTRIBUTOR. */
        public static final String CONTRIBUTOR = "CONTRIBUTOR";

        /** FIRST_TIME_CONTRIBUTOR. */
        public static final String FIRST_TIME_CONTRIBUTOR = "FIRST_TIME_CONTRIBUTOR";

        /** FIRST_TIMER. */
        public static final String FIRST_TIMER = "FIRST_TIMER";

        /** MANNEQUIN. */
        public static final String MANNEQUIN = "MANNEQUIN";

        /** NONE. */
        public static final String NONE = "NONE";

        private AuthorAssociationWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String version;
        private @Nullable String id;
        private @Nullable String repository;
        private @Nullable String title;
        private @Nullable String kind;
        private @Nullable String link;
        private @Nullable String author;
        private @Nullable String authorAssociation;

        private Builder() {}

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
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets title.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder title(final String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
            return this;
        }

        /**
         * Sets link.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder link(final String value) {
            this.link = value;
            return this;
        }

        /**
         * Sets author.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder author(final @Nullable String value) {
            this.author = value;
            return this;
        }

        /**
         * Sets authorAssociation.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder authorAssociation(final @Nullable String value) {
            this.authorAssociation = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UnlistedIssue build() {
            return new UnlistedIssue(
                    Objects.requireNonNull(this.version, "version"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.title, "title"),
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.link, "link"),
                    this.author,
                    this.authorAssociation);
        }
    }
}
