package il.cshaifasweng.OCSFMediatorExample.entities;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

public final class Invite {
    public record Frame(long session, int sequence, byte[] data) {}

    private static final SecureRandom RANDOM = new SecureRandom();
    private final SecretKeySpec key;

    private Invite(byte[] secret) {
        key = new SecretKeySpec(secret, "AES");
    }

    public static Invite create() {
        byte[] secret = new byte[16];
        RANDOM.nextBytes(secret);
        return new Invite(secret);
    }

    public String code() {
        return "L7-" + Base64.getUrlEncoder().withoutPadding().encodeToString(key.getEncoded());
    }

    public static Invite parse(String text) {
        String code = text.strip();
        if (code.matches("L7-[A-Za-z0-9_-]{22}")) {
            Invite invite = new Invite(Base64.getUrlDecoder().decode(code.substring(3)));
            if (invite.code().equals(code)) return invite;
        }
        throw new IllegalArgumentException("Paste the full L7- invite from the server.");
    }

    public String topic() throws GeneralSecurityException {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(key.getEncoded());
        return "lab7/v1/" + HexFormat.of().formatHex(hash);
    }

    private Cipher cipher(int mode, boolean fromHost, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, key, new GCMParameterSpec(128, iv));
        cipher.updateAAD(new byte[]{(byte) (fromHost ? 1 : 0)});
        return cipher;
    }

    public byte[] seal(boolean fromHost, long session, int sequence, byte[] data) throws GeneralSecurityException {
        byte[] iv = new byte[12];
        RANDOM.nextBytes(iv);
        byte[] plain = ByteBuffer.allocate(12 + data.length).putLong(session).putInt(sequence).put(data).array();
        byte[] encrypted = cipher(Cipher.ENCRYPT_MODE, fromHost, iv).doFinal(plain);
        return ByteBuffer.allocate(iv.length + encrypted.length).put(iv).put(encrypted).array();
    }

    public Frame open(boolean fromHost, byte[] payload) throws GeneralSecurityException {
        if (payload.length < 40 || payload.length > 40 + 4096) throw new GeneralSecurityException();
        byte[] iv = new byte[12];
        ByteBuffer.wrap(payload).get(iv);
        var cipher = cipher(Cipher.DECRYPT_MODE, fromHost, iv);
        ByteBuffer plain = ByteBuffer.wrap(cipher.doFinal(payload, iv.length, payload.length - iv.length));
        long session = plain.getLong();
        int sequence = plain.getInt();
        byte[] data = new byte[plain.remaining()];
        plain.get(data);
        return new Frame(session, sequence, data);
    }
}
