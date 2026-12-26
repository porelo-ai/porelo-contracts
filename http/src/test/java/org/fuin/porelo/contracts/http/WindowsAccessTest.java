package org.fuin.porelo.contracts.http;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** Harm: another account reaches the socket because a list that lets it in reads as closed. */
class WindowsAccessTest {

    private static final String OWN = "S-1-5-21-1326781838-1725453237-3268527573-500";

    private static final String OTHER = "S-1-5-21-1326781838-1725453237-3268527573-1001";

    private static final String EVERYONE = "S-1-1-0";

    private static final String SYSTEM = "S-1-5-18";

    private static final String ADMINISTRATORS = "S-1-5-32-544";

    private static final int FULL = 0x1F01FF;

    private static final int DELETE = 0x10000;

    private static final int DELETE_CHILD = 0x40;

    private static final int CONDITIONAL = 9;

    @Test
    void aFolderWithThisAccountsOneEntryIsItsAlone() throws Exception {
        assertThat(folder(OWN, entry(0, 3, FULL, OWN)).isOnlyOf(OWN, 3)).isTrue();
        assertThat(folder(OWN, entry(0, 0x10, FULL, OWN)).isOnlyOf(OWN, 0))
                .as("a file's entry that came from its folder")
                .isTrue();
    }

    @Test
    void anythingElseIsNotThisAccountsAlone() throws Exception {
        assertThat(folder(OWN).isOnlyOf(OWN, 3)).as("an empty list").isFalse();
        assertThat(WindowsAccess.read(descriptor(OWN, false)).isOnlyOf(OWN, 3))
                .as("no list, open to everybody")
                .isFalse();
        assertThat(folder(OTHER, entry(0, 3, FULL, OWN)).isOnlyOf(OWN, 3))
                .as("another owner, who may change the list")
                .isFalse();
        assertThat(folder(OWN, entry(0, 3, FULL, OTHER)).isOnlyOf(OWN, 3))
                .as("another account's entry")
                .isFalse();
        assertThat(folder(OWN, entry(0, 3, FULL, OWN), entry(0, 0, 1, EVERYONE)).isOnlyOf(OWN, 3))
                .as("one entry more, however little it allows")
                .isFalse();
        assertThat(
                        folder(OWN, entry(0, 3, FULL, OWN), entry(CONDITIONAL, 0, FULL, EVERYONE))
                                .isOnlyOf(OWN, 3))
                .as("an entry with a condition, which Java's reader leaves out")
                .isFalse();
        assertThat(folder(OWN, entry(CONDITIONAL, 3, FULL, OWN)).isOnlyOf(OWN, 3)).isFalse();
        assertThat(folder(OWN, entry(1, 3, FULL, OWN)).isOnlyOf(OWN, 3)).as("a denial").isFalse();
        assertThat(folder(OWN, entry(0, 0, FULL, OWN)).isOnlyOf(OWN, 3))
                .as("a folder's entry the socket's file would not get")
                .isFalse();
    }

    @Test
    void aFolderAboveMayBeReadAndAddedToByOthersButNotMovedOrTakenOver() throws Exception {
        assertThat(
                        folder(
                                        SYSTEM,
                                        entry(0, 3, FULL, SYSTEM),
                                        entry(0, 3, FULL, ADMINISTRATORS),
                                        entry(0, 3, FULL, OWN),
                                        entry(0, 0, 0x1200AF, OTHER))
                                .staysWith(OWN))
                .as("others read it and add to it, as in a drive's root")
                .isTrue();
        for (final int mask : new int[] {DELETE, DELETE_CHILD, 0x40000, 0x80000, 0x10000000}) {
            assertThat(folder(OWN, entry(0, 3, FULL, OWN), entry(0, 0, mask, OTHER)).staysWith(OWN))
                    .as("another account allowed %x", mask)
                    .isFalse();
            assertThat(
                            folder(OWN, entry(0, 3, FULL, OWN), entry(0, 0xB, mask, OTHER))
                                    .staysWith(OWN))
                    .as("allowed only in folders made below, each judged itself: %x", mask)
                    .isTrue();
        }
        assertThat(folder(OTHER, entry(0, 3, FULL, OWN)).staysWith(OWN))
                .as("another owner")
                .isFalse();
        assertThat(WindowsAccess.read(descriptor(OWN, false)).staysWith(OWN))
                .as("no list")
                .isFalse();
        assertThat(
                        folder(OWN, entry(1, 0, FULL, EVERYONE), entry(0, 0, DELETE, EVERYONE))
                                .staysWith(OWN))
                .as("a denial is not counted in its favor")
                .isFalse();
        assertThat(folder(OWN, entry(CONDITIONAL, 0, 1, EVERYONE)).staysWith(OWN))
                .as("a kind that is not judged")
                .isFalse();
    }

    @Test
    void bytesThatEndEarlyAreRefused() {
        final byte[] whole = descriptor(OWN, true, entry(0, 3, FULL, OWN));
        for (int length = 0; length < whole.length; length++) {
            final byte[] cut = Arrays.copyOf(whole, length);
            assertThatThrownBy(() -> WindowsAccess.read(cut)).isInstanceOf(IOException.class);
        }
        final byte[] stuck = descriptor(OWN, true, new byte[8]);
        assertThatThrownBy(() -> WindowsAccess.read(stuck)).hasMessageContaining("a broken entry");
    }

    private static WindowsAccess folder(final String owner, final byte[]... entries)
            throws IOException {
        return WindowsAccess.read(descriptor(owner, true, entries));
    }

    /** A self-relative descriptor, laid out as Windows gives it. */
    private static byte[] descriptor(
            final String owner, final boolean listed, final byte[]... entries) {
        final byte[] sid = sid(owner);
        int size = 8;
        for (final byte[] each : entries) {
            size += each.length;
        }
        final ByteBuffer all = bytes(20 + size + sid.length);
        all.put((byte) 1).put((byte) 0).putShort((short) (0x8000 | (listed ? 0x1004 : 0)));
        all.putInt(listed ? 20 + size : 20).putInt(0).putInt(0).putInt(listed ? 20 : 0);
        if (listed) {
            all.put((byte) 2).put((byte) 0).putShort((short) size);
            all.putShort((short) entries.length).putShort((short) 0);
            for (final byte[] each : entries) {
                all.put(each);
            }
        }
        all.put(sid);
        return Arrays.copyOf(all.array(), all.position());
    }

    private static byte[] entry(final int type, final int flags, final int mask, final String who) {
        final byte[] sid = sid(who);
        return bytes(8 + sid.length)
                .put((byte) type)
                .put((byte) flags)
                .putShort((short) (8 + sid.length))
                .putInt(mask)
                .put(sid)
                .array();
    }

    private static byte[] sid(final String text) {
        final String[] parts = text.split("-");
        final ByteBuffer all = bytes(8 + 4 * (parts.length - 3));
        all.put(Byte.parseByte(parts[1])).put((byte) (parts.length - 3));
        all.put(new byte[5]).put(Byte.parseByte(parts[2]));
        for (int i = 3; i < parts.length; i++) {
            all.putInt(Integer.parseUnsignedInt(parts[i]));
        }
        return all.array();
    }

    private static ByteBuffer bytes(final int size) {
        return ByteBuffer.allocate(size).order(ByteOrder.LITTLE_ENDIAN);
    }
}
