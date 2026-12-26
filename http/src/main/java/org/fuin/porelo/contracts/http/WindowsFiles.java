package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.file.Path;
import org.jspecify.annotations.Nullable;

/** What the guard asks of Windows itself, since Java answers it by names or not at all. */
interface WindowsFiles {

    /**
     * A file or folder itself, never what a link leads to, all read from one opened handle.
     *
     * @param folder Whether it is a folder.
     * @param link The kind of link or special file it is (its reparse tag), or 0 for a plain one.
     * @param volume The volume it lies on.
     * @param number Its number there, which no other file has while it exists.
     * @param access Who may do what with it.
     */
    record Found(boolean folder, int link, int volume, long number, WindowsAccess access) {}

    /**
     * Gives this process's account.
     *
     * @return Its identifier (SID).
     * @throws IOException If Windows does not say.
     */
    String ownSid() throws IOException;

    /**
     * Looks at a file or folder.
     *
     * @param path Where, absolute.
     * @return What stands there, or {@code null} for nothing.
     * @throws IOException If it cannot be read.
     */
    @Nullable Found look(Path path) throws IOException;

    /**
     * Makes a folder that has its owner and list from its first moment.
     *
     * @param path Where, absolute.
     * @param descriptor Owner and list, in Windows' text form.
     * @throws IOException If it cannot be made; not when something stands there already.
     */
    void makeFolder(Path path, String descriptor) throws IOException;

    /**
     * Gives a file or folder itself an owner and a list.
     *
     * @param path Where, absolute.
     * @param descriptor Owner and list, in Windows' text form.
     * @throws IOException If it cannot be done.
     */
    void set(Path path, String descriptor) throws IOException;
}
