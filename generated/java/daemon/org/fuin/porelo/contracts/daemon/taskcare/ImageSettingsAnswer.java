package org.fuin.porelo.contracts.daemon.taskcare;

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
 * The answer of ImageSettings.
 *
 * @param known Whether the image recorded its settings.
 * @param baseImage One thing an image was built with, and where it came from: "project.yml",
 *     "porelo" for Porelo's own settings (all of the project default's that no checkout overrides,
 *     and the tools of every image), "agent package" for the agent, or the file a repository's own
 *     image was read from, as a start names it. Show an unknown one as it comes.
 * @param packages What the install commands (apt-get, apt, dnf, yum, microdnf, apk) in the build
 *     lines' RUN lines name, as written, each with its line's source. Read from those lines, never
 *     run: an installer counts as a command's own word, and a word after an option not known to
 *     stand alone is left out. What they fetch some other way is in lines and not here.
 * @param tools What Porelo asks for in every image, source "porelo". A base image may bring its own
 *     instead.
 * @param lines The project's or repository's own build lines, each with its own source: an image's
 *     lines can come from several places. As written, except that an ENV line (from image.env or a
 *     snippet) holds its names and "&lt;withheld&gt;" for each value, and so does a URL's user and
 *     password (https://&lt;withheld&gt;&#64;host). That catches nothing else: a secret written
 *     into a snippet in any other way is shown as written. A record over 64 KiB loses lines from
 *     the end, and its last line then says, with source "porelo", that it was cut.
 * @param agent The agent whose tooling it carries. value "" for an image with none.
 * @param agentVersion That agent's version; "" when its definition names none, or names anything
 *     that is not a version. From the same source as agent.
 * @param securityClass offline, guarded or online.
 * @param recorded When the image was built, ISO-8601. A later start that changed nothing reuses the
 *     image and keeps this.
 * @param removed What a repository's porelo.yml or the local override took away from the project's
 *     image. Empty for an image that recorded none, and for every image built before the allowance
 *     of a repository's settings.
 */
public record ImageSettingsAnswer(
        boolean known,
        ImageSetting baseImage,
        List<ImageSetting> packages,
        List<ImageSetting> tools,
        List<ImageSetting> lines,
        ImageSetting agent,
        String agentVersion,
        ImageSetting securityClass,
        String recorded,
        List<RemovedSetting> removed)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ImageSettingsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Boolean known = members_.required("known", Shapes.TRUTH);
                        final ImageSetting baseImage =
                                members_.required("baseImage", ImageSetting.SHAPE);
                        final List<ImageSetting> packages =
                                members_.required("packages", Shapes.list(ImageSetting.SHAPE));
                        final List<ImageSetting> tools =
                                members_.required("tools", Shapes.list(ImageSetting.SHAPE));
                        final List<ImageSetting> lines =
                                members_.required("lines", Shapes.list(ImageSetting.SHAPE));
                        final ImageSetting agent = members_.required("agent", ImageSetting.SHAPE);
                        final String agentVersion = members_.required("agentVersion", Shapes.TEXT);
                        final ImageSetting securityClass =
                                members_.required("securityClass", ImageSetting.SHAPE);
                        final String recorded = members_.required("recorded", Shapes.TEXT);
                        final List<RemovedSetting> removed =
                                members_.required("removed", Shapes.list(RemovedSetting.SHAPE));
                        if (!members_.sound()
                                || known == null
                                || baseImage == null
                                || packages == null
                                || tools == null
                                || lines == null
                                || agent == null
                                || agentVersion == null
                                || securityClass == null
                                || recorded == null
                                || removed == null) {
                            return null;
                        }
                        return new ImageSettingsAnswer(
                                known,
                                baseImage,
                                packages,
                                tools,
                                lines,
                                agent,
                                agentVersion,
                                securityClass,
                                recorded,
                                removed);
                    });

    /** Refuses a missing member and copies the lists. */
    public ImageSettingsAnswer {
        Objects.requireNonNull(baseImage, "baseImage");
        packages = List.copyOf(packages);
        tools = List.copyOf(tools);
        lines = List.copyOf(lines);
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(agentVersion, "agentVersion");
        Objects.requireNonNull(securityClass, "securityClass");
        Objects.requireNonNull(recorded, "recorded");
        removed = List.copyOf(removed);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ImageSettingsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("known", this.known);
        document.put("baseImage", this.baseImage.toDocument());
        document.put("packages", Shapes.each(this.packages, each1 -> each1.toDocument()));
        document.put("tools", Shapes.each(this.tools, each1 -> each1.toDocument()));
        document.put("lines", Shapes.each(this.lines, each1 -> each1.toDocument()));
        document.put("agent", this.agent.toDocument());
        document.put("agentVersion", this.agentVersion);
        document.put("securityClass", this.securityClass.toDocument());
        document.put("recorded", this.recorded);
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
        return new Builder()
                .known(this.known)
                .baseImage(this.baseImage)
                .packages(this.packages)
                .tools(this.tools)
                .lines(this.lines)
                .agent(this.agent)
                .agentVersion(this.agentVersion)
                .securityClass(this.securityClass)
                .recorded(this.recorded)
                .removed(this.removed);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ImageSettingsAnswer[known, baseImage, packages, tools, lines, agent, agentVersion,"
                   + " securityClass, recorded, removed]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Boolean known;
        private @Nullable ImageSetting baseImage;
        private @Nullable List<ImageSetting> packages;
        private @Nullable List<ImageSetting> tools;
        private @Nullable List<ImageSetting> lines;
        private @Nullable ImageSetting agent;
        private @Nullable String agentVersion;
        private @Nullable ImageSetting securityClass;
        private @Nullable String recorded;
        private @Nullable List<RemovedSetting> removed;

        private Builder() {}

        /**
         * Sets known.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder known(final boolean value) {
            this.known = value;
            return this;
        }

        /**
         * Sets baseImage.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder baseImage(final ImageSetting value) {
            this.baseImage = value;
            return this;
        }

        /**
         * Sets packages.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder packages(final List<ImageSetting> value) {
            this.packages = value;
            return this;
        }

        /**
         * Sets tools.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tools(final List<ImageSetting> value) {
            this.tools = value;
            return this;
        }

        /**
         * Sets lines.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder lines(final List<ImageSetting> value) {
            this.lines = value;
            return this;
        }

        /**
         * Sets agent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agent(final ImageSetting value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets agentVersion.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agentVersion(final String value) {
            this.agentVersion = value;
            return this;
        }

        /**
         * Sets securityClass.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder securityClass(final ImageSetting value) {
            this.securityClass = value;
            return this;
        }

        /**
         * Sets recorded.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder recorded(final String value) {
            this.recorded = value;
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
        public ImageSettingsAnswer build() {
            return new ImageSettingsAnswer(
                    Objects.requireNonNull(this.known, "known"),
                    Objects.requireNonNull(this.baseImage, "baseImage"),
                    Objects.requireNonNull(this.packages, "packages"),
                    Objects.requireNonNull(this.tools, "tools"),
                    Objects.requireNonNull(this.lines, "lines"),
                    Objects.requireNonNull(this.agent, "agent"),
                    Objects.requireNonNull(this.agentVersion, "agentVersion"),
                    Objects.requireNonNull(this.securityClass, "securityClass"),
                    Objects.requireNonNull(this.recorded, "recorded"),
                    Objects.requireNonNull(this.removed, "removed"));
        }
    }
}
