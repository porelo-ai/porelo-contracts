import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_CHAR;
import static java.lang.foreign.ValueLayout.JAVA_INT;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.channels.ServerSocketChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryFlag;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.UserPrincipal;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.Callable;

/** Sets a folder's access list for this process's account by its SID, in two ways, and reads it back. */
public final class SidTrial {
    static final Arena ARENA = Arena.global();
    static final Linker LINKER = Linker.nativeLinker();
    static final MemoryLayout STATE = Linker.Option.captureStateLayout();
    static final MemorySegment ERROR = ARENA.allocate(STATE);
    static final int OWNER_AND_LIST = 1 | 4;

    static Object call(String dll, String name, Object result, Object... args) throws Exception {
        final MemoryLayout[] kinds = new MemoryLayout[args.length];
        for (int i = 0; i < args.length; i++) kinds[i] = args[i] instanceof Integer ? JAVA_INT : ADDRESS;
        final MethodHandle handle = LINKER.downcallHandle(
                SymbolLookup.libraryLookup(dll, ARENA).findOrThrow(name),
                FunctionDescriptor.of(result == ADDRESS ? ADDRESS : JAVA_INT, kinds),
                Linker.Option.captureCallState("GetLastError"));
        final Object[] all = new Object[args.length + 1];
        all[0] = ERROR;
        System.arraycopy(args, 0, all, 1, args.length);
        try {
            return handle.invokeWithArguments(all);
        } catch (final Throwable ex) {
            throw new Exception(name + " cannot be called", ex);
        }
    }

    static void yes(String dll, String name, Object... args) throws Exception {
        if ((int) call(dll, name, JAVA_INT, args) == 0) {
            throw new IOException(name + " fails with " + ERROR.get(JAVA_INT, 0));
        }
    }

    static MemorySegment wide(String text) {
        final MemorySegment made = ARENA.allocate(2L * text.length() + 2, 2);
        for (int i = 0; i < text.length(); i++) made.setAtIndex(JAVA_CHAR, i, text.charAt(i));
        return made;
    }

    static String text(MemorySegment at) {
        final MemorySegment all = at.reinterpret(65536);
        final StringBuilder out = new StringBuilder();
        for (int i = 0; all.getAtIndex(JAVA_CHAR, i) != 0; i++) out.append(all.getAtIndex(JAVA_CHAR, i));
        return out.toString();
    }

    static MemorySegment pointer() { return ARENA.allocate(ADDRESS); }

    static MemorySegment ownSid() throws Exception {
        final MemorySegment token = pointer();
        final MemorySegment self = (MemorySegment) call("kernel32", "GetCurrentProcess", ADDRESS);
        yes("advapi32", "OpenProcessToken", self, 8, token);
        final MemorySegment user = ARENA.allocate(256, 8);
        yes("advapi32", "GetTokenInformation", token.get(ADDRESS, 0), 1, user, 256, ARENA.allocate(JAVA_INT));
        return user.get(ADDRESS, 0);
    }

    static String sidText(MemorySegment sid) throws Exception {
        final MemorySegment out = pointer();
        yes("advapi32", "ConvertSidToStringSidW", sid, out);
        return text(out.get(ADDRESS, 0));
    }

    static String fullName(MemorySegment sid) throws Exception {
        final MemorySegment name = ARENA.allocate(1024, 2), domain = ARENA.allocate(1024, 2);
        final MemorySegment n = ARENA.allocateFrom(JAVA_INT, 512), d = ARENA.allocateFrom(JAVA_INT, 512);
        yes("advapi32", "LookupAccountSidW", MemorySegment.NULL, sid, name, n, domain, d, ARENA.allocate(JAVA_INT));
        return text(domain) + "\\" + text(name);
    }

    static String askedBack(String full) throws Exception {
        final MemorySegment sid = ARENA.allocate(256, 8), domain = ARENA.allocate(1024, 2);
        yes("advapi32", "LookupAccountNameW", MemorySegment.NULL, wide(full), sid,
                ARENA.allocateFrom(JAVA_INT, 256), domain, ARENA.allocateFrom(JAVA_INT, 512), ARENA.allocate(JAVA_INT));
        return sidText(sid);
    }

    static MemorySegment descriptor(String sddl) throws Exception {
        final MemorySegment out = pointer();
        yes("advapi32", "ConvertStringSecurityDescriptorToSecurityDescriptorW", wide(sddl), 1, out, MemorySegment.NULL);
        return out.get(ADDRESS, 0);
    }

    static String read(Path file) throws Exception {
        final MemorySegment found = pointer(), out = pointer();
        final int failed = (int) call("advapi32", "GetNamedSecurityInfoW", JAVA_INT, wide(file.toString()), 1,
                OWNER_AND_LIST, pointer(), MemorySegment.NULL, pointer(), MemorySegment.NULL, found);
        if (failed != 0) throw new IOException("GetNamedSecurityInfoW fails with " + failed);
        yes("advapi32", "ConvertSecurityDescriptorToStringSecurityDescriptorW", found.get(ADDRESS, 0), 1,
                OWNER_AND_LIST, out, MemorySegment.NULL);
        return text(out.get(ADDRESS, 0));
    }

    static void write(Path file, String sddl) throws Exception {
        yes("advapi32", "SetFileSecurityW", wide(file.toString()), 4, descriptor(sddl));
    }

    static List<AclEntry> javaList(Path file) throws IOException {
        return Files.getFileAttributeView(file, AclFileAttributeView.class, LinkOption.NOFOLLOW_LINKS).getAcl();
    }

    static void ask(String what, Callable<?> asked) {
        try {
            System.out.println("FACT " + what + ": " + asked.call());
        } catch (final Throwable ex) {
            System.out.println("FACT " + what + ": FAILS " + ex + (ex.getCause() == null ? "" : " / " + ex.getCause()));
        }
    }

    static void socketIn(String way, Path folder) {
        final Path socket = folder.resolve("s.sock");
        ask(way + ", socket", () -> {
            try (ServerSocketChannel server = ServerSocketChannel.open(StandardProtocolFamily.UNIX)) {
                server.bind(UnixDomainSocketAddress.of(socket));
                return "raw " + read(socket) + " | Java " + javaList(socket).size() + " entries, owner "
                        + Files.getOwner(socket, LinkOption.NOFOLLOW_LINKS);
            }
        });
    }

    public static void main(String[] args) throws Exception {
        final Path base = Path.of(args[0]);
        final MemorySegment sid = ownSid();
        final String own = sidText(sid);
        ask("own SID", () -> own);
        ask("full name of the SID", () -> fullName(sid));
        ask("asked back, the same SID", () -> askedBack(fullName(sid)).equals(own));
        final Path first = base.resolve("by-name"), second = base.resolve("by-sid");
        ask("way 1, name by LookupAccountSidW, list by Java", () -> {
            final UserPrincipal self = base.getFileSystem().getUserPrincipalLookupService()
                    .lookupPrincipalByName(fullName(sid));
            final List<AclEntry> list = List.of(AclEntry.newBuilder().setType(AclEntryType.ALLOW).setPrincipal(self)
                    .setPermissions(EnumSet.allOf(AclEntryPermission.class))
                    .setFlags(AclEntryFlag.FILE_INHERIT, AclEntryFlag.DIRECTORY_INHERIT).build());
            Files.createDirectory(first, new FileAttribute<List<AclEntry>>() {
                @Override public String name() { return "acl:acl"; }
                @Override public List<AclEntry> value() { return list; }
            });
            return "raw " + read(first) + " | Java reads the same list " + javaList(first).equals(list)
                    + ", owner is the account " + Files.getOwner(first).equals(self);
        });
        socketIn("way 1", first);
        ask("way 2, Windows' own calls with the SID", () -> {
            final MemorySegment attributes = ARENA.allocate(24, 8);
            attributes.set(JAVA_INT, 0, 24);
            attributes.set(ADDRESS, 8, descriptor("O:" + own + "D:P(A;OICI;FA;;;" + own + ")"));
            yes("kernel32", "CreateDirectoryW", wide(second.toString()), attributes);
            return "raw " + read(second);
        });
        socketIn("way 2", second);
        // What each reader sees of a list that lets others in.
        final Path odd = Files.createDirectory(base.resolve("odd"));
        for (final String more : new String[] {
                "(A;;FA;;;WD)", "(XA;;FA;;;WD;(Member_of {SID(WD)}))", "(A;;GA;;;WD)", "(A;OICIIO;GA;;;WD)", "(D;;FA;;;WD)"}) {
            ask("list with " + more, () -> {
                write(odd, "D:P(A;OICI;FA;;;" + own + ")" + more);
                return "raw " + read(odd) + " | Java " + javaList(odd);
            });
        }
        ask("no list at all", () -> { write(odd, "D:NO_ACCESS_CONTROL"); return "raw " + read(odd) + " | Java " + javaList(odd); });
        ask("an empty list", () -> { write(odd, "D:P"); return "raw " + read(odd) + " | Java " + javaList(odd); });
        ask("put back", () -> { write(odd, "D:P(A;OICI;FA;;;" + own + ")"); return read(odd); });
        for (Path each = Path.of(System.getProperty("java.io.tmpdir")).toRealPath(); each != null; each = each.getParent()) {
            final Path at = each;
            ask("above " + at, () -> read(at));
        }
        for (final String at : new String[] {"C:\\ProgramData", "C:\\Users\\Public", "C:\\Windows\\Temp", System.getenv("LOCALAPPDATA")}) {
            ask("folder " + at, () -> read(Path.of(at)));
        }
    }
}
