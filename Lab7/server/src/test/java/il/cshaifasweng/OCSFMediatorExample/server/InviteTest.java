package il.cshaifasweng.OCSFMediatorExample.server;

import il.cshaifasweng.OCSFMediatorExample.entities.Invite;
import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import static org.junit.jupiter.api.Assertions.*;

class InviteTest {
    @Test void onlyTheMatchingInviteAndDirectionCanReadGameData() throws Exception {
        Invite host = Invite.create();
        Invite guest = Invite.parse("  " + host.code() + "  ");
        assertEquals(host.topic(), guest.topic());
        assertFalse(host.topic().contains(host.code().substring(3)));
        byte[] data = "game stream".getBytes(StandardCharsets.UTF_8);
        byte[] frame = guest.seal(false, 42, 7, data);
        var decoded = host.open(false, frame);
        assertArrayEquals(data, decoded.data());
        assertEquals(42, decoded.session());
        assertEquals(7, decoded.sequence());
        assertThrows(GeneralSecurityException.class, () -> host.open(true, frame));
        assertThrows(GeneralSecurityException.class, () -> Invite.create().open(false, frame));
        frame[frame.length - 1] ^= 1;
        assertThrows(GeneralSecurityException.class, () -> host.open(false, frame));
    }

    @Test void rejectsInvalidInvitesAndFrames() {
        Invite room = Invite.create();
        for (String input : new String[]{"", "L7-", "L7-???", room.code() + "x", room.code().substring(3)}) {
            assertThrows(IllegalArgumentException.class, () -> Invite.parse(input));
        }
        for (int size : new int[]{0, 12, 39, 5000}) {
            assertThrows(GeneralSecurityException.class, () -> room.open(false, new byte[size]));
        }
    }
}
