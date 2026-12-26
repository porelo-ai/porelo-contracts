package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryFlag;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.UserPrincipal;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** A trial's stand-in: the socket's folder on Windows, with an access list its file takes over. */
final class TrialWindows {

    static final boolean HERE = System.getProperty("os.name").startsWith("Windows");

    /** Who else is let in: closed, folder-closed, file-closed or open. */
    static String kind = "closed";

    private TrialWindows() {}

    static UserPrincipal self() throws IOException {
        return FileSystems.getDefault()
                .getUserPrincipalLookupService()
                .lookupPrincipalByName(System.getProperty("user.name"));
    }

    static UserPrincipal prepare(final Path parent, final Path socket) throws IOException {
        Files.createDirectories(parent);
        final UserPrincipal self = self();
        final Set<AclEntryFlag> both =
                EnumSet.of(AclEntryFlag.FILE_INHERIT, AclEntryFlag.DIRECTORY_INHERIT);
        final List<AclEntry> entries = new ArrayList<>();
        entries.add(entry(self, both));
        if (!kind.equals("closed")) {
            final UserPrincipal everyone =
                    FileSystems.getDefault()
                            .getUserPrincipalLookupService()
                            .lookupPrincipalByName("Everyone");
            entries.add(
                    entry(
                            everyone,
                            switch (kind) {
                                case "folder-closed" ->
                                        EnumSet.of(
                                                AclEntryFlag.FILE_INHERIT,
                                                AclEntryFlag.INHERIT_ONLY);
                                case "file-closed" -> EnumSet.noneOf(AclEntryFlag.class);
                                case "open" -> both;
                                default -> throw new IOException("no such kind: " + kind);
                            }));
        }
        final AclFileAttributeView view =
                Files.getFileAttributeView(
                        parent, AclFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
        view.setAcl(entries);
        Files.deleteIfExists(socket);
        return self;
    }

    private static AclEntry entry(final UserPrincipal who, final Set<AclEntryFlag> flags) {
        return AclEntry.newBuilder()
                .setType(AclEntryType.ALLOW)
                .setPrincipal(who)
                .setPermissions(EnumSet.allOf(AclEntryPermission.class))
                .setFlags(flags)
                .build();
    }
}
