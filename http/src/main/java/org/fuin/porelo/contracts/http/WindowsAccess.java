package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Who may do what with a file on Windows: its security descriptor, read from the bytes Windows
 * gives. Java's own reader is not used, since it leaves out entries of the kinds it does not know
 * and shows a file without any list, which is open to everybody, like one with an empty list.
 *
 * @param owner The owner's identifier (SID), or "" when it has none.
 * @param listed Whether there is a list at all; without one everybody may do everything.
 * @param entries The list's entries.
 */
record WindowsAccess(String owner, boolean listed, List<Entry> entries) {

    /** Everything one may do with a file. */
    static final int FULL = 0x1F01FF;

    /** An entry's flags for the files and the folders made below. */
    static final int INHERITED_BELOW = 0x3;

    private static final int INHERIT_ONLY = 0x8;

    private static final int CAME_FROM_ABOVE = 0x10;

    private static final int ALLOW = 0;

    private static final int DENY = 1;

    /** Delete it, delete what is in it, change its list, take it over, or everything. */
    private static final int MOVE_OR_TAKE_OVER = 0x10000 | 0x40 | 0x40000 | 0x80000 | 0x10000000;

    /** The system, the administrators and Windows' installer, whom nothing here can keep out. */
    private static final Set<String> TRUSTED =
            Set.of(
                    "S-1-5-18",
                    "S-1-5-32-544",
                    "S-1-5-80-956008885-3418522649-1831038044-1853292631-2271478464");

    /**
     * One entry of a list.
     *
     * @param type What it does: allow, deny, or one of the kinds not judged here.
     * @param flags How it is inherited.
     * @param mask What it is about.
     * @param sid Whom it is about; "" for a kind not judged here.
     */
    record Entry(int type, int flags, int mask, String sid) {}

    WindowsAccess {
        entries = List.copyOf(entries);
    }

    /**
     * Reads a self-relative security descriptor.
     *
     * @param bytes What Windows gave.
     * @return Who may do what.
     * @throws IOException If the bytes are none.
     */
    static WindowsAccess read(final byte[] bytes) throws IOException {
        try {
            final ByteBuffer all = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
            final int control = all.getShort(2);
            final int owner = all.getInt(4);
            final int list = all.getInt(16);
            final boolean listed = (control & 0x4) != 0 && list != 0;
            return new WindowsAccess(
                    owner == 0 ? "" : sid(all, owner),
                    listed,
                    listed ? entries(all, list) : List.of());
        } catch (final IndexOutOfBoundsException | BufferUnderflowException ex) {
            throw new IOException("Windows gave a security descriptor that ends early", ex);
        }
    }

    private static List<Entry> entries(final ByteBuffer all, final int list) throws IOException {
        final int count = Short.toUnsignedInt(all.getShort(list + 4));
        final List<Entry> found = new ArrayList<>();
        int at = list + 8;
        for (int i = 0; i < count; i++) {
            final int type = Byte.toUnsignedInt(all.get(at));
            final int size = Short.toUnsignedInt(all.getShort(at + 2));
            if (size < 8) {
                throw new IOException("Windows gave an access list with a broken entry");
            }
            final boolean plain = type == ALLOW || type == DENY;
            found.add(
                    new Entry(
                            type,
                            Byte.toUnsignedInt(all.get(at + 1)),
                            all.getInt(at + 4),
                            plain ? sid(all, at + 8) : ""));
            at += size;
        }
        return found;
    }

    private static String sid(final ByteBuffer all, final int at) {
        final int parts = Byte.toUnsignedInt(all.get(at + 1));
        long authority = 0;
        for (int i = 2; i < 8; i++) {
            authority = authority << 8 | Byte.toUnsignedLong(all.get(at + i));
        }
        final StringBuilder text =
                new StringBuilder("S-")
                        .append(Byte.toUnsignedInt(all.get(at)))
                        .append('-')
                        .append(authority);
        for (int i = 0; i < parts; i++) {
            text.append('-').append(Integer.toUnsignedLong(all.getInt(at + 8 + 4 * i)));
        }
        return text.toString();
    }

    /**
     * Whether this is one account's file or folder and nobody else is named in its list.
     *
     * @param sid The account.
     * @param flags How its one entry is inherited: {@link #INHERITED_BELOW} for a folder, else 0.
     * @return Whether it is.
     */
    boolean isOnlyOf(final String sid, final int flags) {
        return owner.equals(sid)
                && listed
                && entries.size() == 1
                && entries.getFirst().type() == ALLOW
                && (entries.getFirst().flags() & ~CAME_FROM_ABOVE) == flags
                && entries.getFirst().mask() == FULL
                && entries.getFirst().sid().equals(sid);
    }

    /**
     * Whether nobody but an account and those who can do everything anyway may delete, rename or
     * take over this folder, or what is in it. An entry that denies is not counted in its favor.
     * Others may write to it and add to it: Windows turns no folder into a link that has something
     * in it, and once the socket's folder is made, each one above holds another.
     *
     * @param sid The account.
     * @return Whether it is so.
     */
    boolean staysWith(final String sid) {
        if (!listed || !trusted(owner, sid)) {
            return false;
        }
        for (final Entry entry : entries) {
            if ((entry.flags() & INHERIT_ONLY) != 0 || entry.type() == DENY) {
                continue;
            }
            // A kind not judged here, such as one with a condition, may let anybody in.
            if (entry.type() != ALLOW
                    || (entry.mask() & MOVE_OR_TAKE_OVER) != 0 && !trusted(entry.sid(), sid)) {
                return false;
            }
        }
        return true;
    }

    private static boolean trusted(final String who, final String own) {
        return who.equals(own) || TRUSTED.contains(who);
    }
}
