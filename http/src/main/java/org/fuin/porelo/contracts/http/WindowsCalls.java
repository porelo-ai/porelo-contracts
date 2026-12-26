package org.fuin.porelo.contracts.http;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_BYTE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

/**
 * Windows' own calls. Each shape of a call stands in this module's reachability-metadata.json too,
 * without which a native image refuses it.
 */
final class WindowsCalls implements WindowsFiles {

    private static final int OWNER = 0x1;

    private static final int LIST = 0x4;

    private static final int READ_CONTROL = 0x20000;

    private static final int WRITE_LIST_AND_OWNER = 0x40000 | 0x80000;

    private static final int READ_ATTRIBUTES = 0x80;

    private static final int FOLDER = 0x10;

    private static final int REPARSE_POINT = 0x400;

    /** Others may go on reading, writing and deleting it meanwhile. */
    private static final int SHARED = 0x7;

    private static final int OPEN_EXISTING = 3;

    /** The file itself and not where a link leads, folders too. */
    private static final int ITSELF = 0x00200000 | 0x02000000;

    private static final int FILE_NOT_FOUND = 2;

    private static final int PATH_NOT_FOUND = 3;

    private static final int INSUFFICIENT_BUFFER = 122;

    private static final int ALREADY_EXISTS = 183;

    /** The calls, looked up once and only on Windows. */
    private static final class Calls {
        static final MethodHandle CURRENT_PROCESS = find("kernel32", "GetCurrentProcess", ADDRESS);
        static final MethodHandle CLOSE = find("kernel32", "CloseHandle", JAVA_INT, ADDRESS);
        static final MethodHandle FREE = find("kernel32", "LocalFree", ADDRESS, ADDRESS);
        static final MethodHandle OPEN =
                find(
                        "kernel32",
                        "CreateFileW",
                        ADDRESS,
                        ADDRESS,
                        JAVA_INT,
                        JAVA_INT,
                        ADDRESS,
                        JAVA_INT,
                        JAVA_INT,
                        ADDRESS);
        static final MethodHandle INFORMATION =
                find("kernel32", "GetFileInformationByHandle", JAVA_INT, ADDRESS, ADDRESS);
        static final MethodHandle INFORMATION_OF_KIND =
                find(
                        "kernel32",
                        "GetFileInformationByHandleEx",
                        JAVA_INT,
                        ADDRESS,
                        JAVA_INT,
                        ADDRESS,
                        JAVA_INT);
        static final MethodHandle MAKE_FOLDER =
                find("kernel32", "CreateDirectoryW", JAVA_INT, ADDRESS, ADDRESS);
        static final MethodHandle OPEN_TOKEN =
                find("advapi32", "OpenProcessToken", JAVA_INT, ADDRESS, JAVA_INT, ADDRESS);
        static final MethodHandle TOKEN_INFORMATION =
                find(
                        "advapi32",
                        "GetTokenInformation",
                        JAVA_INT,
                        ADDRESS,
                        JAVA_INT,
                        ADDRESS,
                        JAVA_INT,
                        ADDRESS);
        static final MethodHandle SID_TEXT =
                find("advapi32", "ConvertSidToStringSidW", JAVA_INT, ADDRESS, ADDRESS);
        static final MethodHandle DESCRIPTOR =
                find(
                        "advapi32",
                        "ConvertStringSecurityDescriptorToSecurityDescriptorW",
                        JAVA_INT,
                        ADDRESS,
                        JAVA_INT,
                        ADDRESS,
                        ADDRESS);
        static final MethodHandle READ_SECURITY =
                find(
                        "advapi32",
                        "GetKernelObjectSecurity",
                        JAVA_INT,
                        ADDRESS,
                        JAVA_INT,
                        ADDRESS,
                        JAVA_INT,
                        ADDRESS);
        static final MethodHandle SET_SECURITY =
                find("advapi32", "SetKernelObjectSecurity", JAVA_INT, ADDRESS, JAVA_INT, ADDRESS);

        private static MethodHandle find(
                final String library,
                final String name,
                final MemoryLayout result,
                final MemoryLayout... arguments) {
            return Linker.nativeLinker()
                    .downcallHandle(
                            SymbolLookup.libraryLookup(library, Arena.global()).findOrThrow(name),
                            FunctionDescriptor.of(result, arguments),
                            Linker.Option.captureCallState("GetLastError"));
        }
    }

    /** One question's memory, and the error the last call left. */
    private static final class Asked implements AutoCloseable {
        final Arena arena = Arena.ofConfined();
        final MemorySegment error = arena.allocate(Linker.Option.captureStateLayout());

        Object call(final MethodHandle handle, final Object... arguments) {
            final Object[] all = new Object[arguments.length + 1];
            all[0] = error;
            System.arraycopy(arguments, 0, all, 1, arguments.length);
            try {
                return handle.invokeWithArguments(all);
            } catch (final RuntimeException | Error ex) {
                throw ex;
            } catch (final Throwable ex) {
                throw new IllegalStateException("A call of Windows cannot be made", ex);
            }
        }

        boolean yes(final MethodHandle handle, final Object... arguments) {
            return (int) call(handle, arguments) != 0;
        }

        void must(final String name, final MethodHandle handle, final Object... arguments)
                throws IOException {
            if (!yes(handle, arguments)) {
                throw failed(name);
            }
        }

        int code() {
            return error.get(JAVA_INT, 0);
        }

        IOException failed(final String name) {
            return new IOException("Windows' " + name + " fails with error " + code());
        }

        MemorySegment text(final String text) {
            return arena.allocateFrom(text, StandardCharsets.UTF_16LE);
        }

        MemorySegment pointer() {
            return arena.allocate(ADDRESS);
        }

        @Override
        public void close() {
            arena.close();
        }
    }

    @Override
    public String ownSid() throws IOException {
        try (Asked asked = new Asked()) {
            final MemorySegment token = asked.pointer();
            // 8: to ask the token who it is of.
            asked.must(
                    "OpenProcessToken",
                    Calls.OPEN_TOKEN,
                    asked.call(Calls.CURRENT_PROCESS),
                    8,
                    token);
            try {
                // A pointer, attributes, and behind them the identifier of at most 68 bytes.
                final MemorySegment user = asked.arena.allocate(256, 8);
                asked.must(
                        "GetTokenInformation",
                        Calls.TOKEN_INFORMATION,
                        token.get(ADDRESS, 0),
                        1,
                        user,
                        256,
                        asked.arena.allocate(JAVA_INT));
                final MemorySegment text = asked.pointer();
                asked.must("ConvertSidToStringSidW", Calls.SID_TEXT, user.get(ADDRESS, 0), text);
                try {
                    return text.get(ADDRESS, 0)
                            .reinterpret(512)
                            .getString(0, StandardCharsets.UTF_16LE);
                } finally {
                    asked.call(Calls.FREE, text.get(ADDRESS, 0));
                }
            } finally {
                asked.call(Calls.CLOSE, token.get(ADDRESS, 0));
            }
        }
    }

    @Override
    public @Nullable Found look(final Path path) throws IOException {
        try (Asked asked = new Asked()) {
            final MemorySegment file = open(asked, path, READ_CONTROL | READ_ATTRIBUTES);
            if (file == null) {
                return null;
            }
            try {
                // Attributes, three times, volume, size, links, number.
                final MemorySegment about = asked.arena.allocate(52, 4);
                asked.must("GetFileInformationByHandle", Calls.INFORMATION, file, about);
                final int attributes = about.get(JAVA_INT, 0);
                int link = 0;
                if ((attributes & REPARSE_POINT) != 0) {
                    final MemorySegment tag = asked.arena.allocate(8, 4);
                    asked.must(
                            "GetFileInformationByHandleEx",
                            Calls.INFORMATION_OF_KIND,
                            file,
                            9,
                            tag,
                            8);
                    link = tag.get(JAVA_INT, 4);
                }
                return new Found(
                        (attributes & FOLDER) != 0,
                        link,
                        about.get(JAVA_INT, 28),
                        Integer.toUnsignedLong(about.get(JAVA_INT, 44)) << 32
                                | Integer.toUnsignedLong(about.get(JAVA_INT, 48)),
                        WindowsAccess.read(security(asked, file)));
            } finally {
                asked.call(Calls.CLOSE, file);
            }
        }
    }

    private static byte[] security(final Asked asked, final MemorySegment file) throws IOException {
        final MemorySegment needed = asked.arena.allocate(JAVA_INT);
        int size = 1024;
        while (true) {
            final MemorySegment found = asked.arena.allocate(size, 8);
            if (asked.yes(Calls.READ_SECURITY, file, OWNER | LIST, found, size, needed)) {
                return found.toArray(JAVA_BYTE);
            }
            if (asked.code() != INSUFFICIENT_BUFFER || needed.get(JAVA_INT, 0) <= size) {
                throw asked.failed("GetKernelObjectSecurity");
            }
            size = needed.get(JAVA_INT, 0);
        }
    }

    /** Opens the file itself, or gives {@code null} when nothing stands there. */
    private static @Nullable MemorySegment open(
            final Asked asked, final Path path, final int rights) throws IOException {
        final MemorySegment file =
                (MemorySegment)
                        asked.call(
                                Calls.OPEN,
                                asked.text(path.toString()),
                                rights,
                                SHARED,
                                MemorySegment.NULL,
                                OPEN_EXISTING,
                                ITSELF,
                                MemorySegment.NULL);
        if (file.address() != -1) {
            return file;
        }
        if (asked.code() == FILE_NOT_FOUND || asked.code() == PATH_NOT_FOUND) {
            return null;
        }
        throw asked.failed("CreateFileW");
    }

    @Override
    public void makeFolder(final Path path, final String descriptor) throws IOException {
        try (Asked asked = new Asked()) {
            final MemorySegment given = descriptor(asked, descriptor);
            try {
                final MemorySegment attributes = asked.arena.allocate(24, 8);
                attributes.set(JAVA_INT, 0, 24);
                attributes.set(ADDRESS, 8, given);
                if (!asked.yes(Calls.MAKE_FOLDER, asked.text(path.toString()), attributes)
                        && asked.code() != ALREADY_EXISTS) {
                    throw asked.failed("CreateDirectoryW");
                }
            } finally {
                asked.call(Calls.FREE, given);
            }
        }
    }

    @Override
    public void set(final Path path, final String descriptor) throws IOException {
        try (Asked asked = new Asked()) {
            final MemorySegment file = open(asked, path, WRITE_LIST_AND_OWNER);
            if (file == null) {
                throw new IOException("What is to be kept to this account is gone");
            }
            try {
                final MemorySegment given = descriptor(asked, descriptor);
                try {
                    asked.must(
                            "SetKernelObjectSecurity",
                            Calls.SET_SECURITY,
                            file,
                            OWNER | LIST,
                            given);
                } finally {
                    asked.call(Calls.FREE, given);
                }
            } finally {
                asked.call(Calls.CLOSE, file);
            }
        }
    }

    private static MemorySegment descriptor(final Asked asked, final String text)
            throws IOException {
        final MemorySegment made = asked.pointer();
        asked.must(
                "ConvertStringSecurityDescriptorToSecurityDescriptorW",
                Calls.DESCRIPTOR,
                asked.text(text),
                1,
                made,
                MemorySegment.NULL);
        return made.get(ADDRESS, 0);
    }
}
