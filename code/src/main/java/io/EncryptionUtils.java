package io;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

/**
 * Utility methods to encrypt/decrypt byte[] using password-based AES-256-GCM.
 *
 * File binary layout (written by encrypt):
 *  - 4 bytes magic 'C','A','T','1'
 *  - int (4 bytes) version (1)
 *  - int salt length
 *  - salt bytes
 *  - int iv length
 *  - iv bytes
 *  - int ciphertext length
 *  - ciphertext bytes
 *
 * Uses PBKDF2WithHmacSHA256 with a random salt and 65536 iterations to derive a 256-bit key.
 */
public final class EncryptionUtils {
    private static final byte[] MAGIC = new byte[] { 'C','A','T','1' };
    private static final int VERSION = 1;
    private static final SecureRandom RAND = new SecureRandom();
    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12; // recommended for GCM
    private static final int PBKDF2_ITERATIONS = 65536;

    private EncryptionUtils() {}

    public static byte[] encrypt(byte[] plaintext, char[] password) throws GeneralSecurityException {
        byte[] salt = new byte[SALT_LEN];
        RAND.nextBytes(salt);
        byte[] iv = new byte[IV_LEN];
        RAND.nextBytes(iv);

        SecretKey key = deriveKey(password, salt);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] ciphertext = cipher.doFinal(plaintext);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        try {
            dos.write(MAGIC);
            dos.writeInt(VERSION);
            dos.writeInt(salt.length);
            dos.write(salt);
            dos.writeInt(iv.length);
            dos.write(iv);
            dos.writeInt(ciphertext.length);
            dos.write(ciphertext);
            dos.flush();
            return baos.toByteArray();
        } catch (java.io.IOException ex) {
            throw new GeneralSecurityException("IO error during packaging", ex);
        }
    }

    public static byte[] decrypt(byte[] packaged, char[] password) throws GeneralSecurityException {
        try (DataInputStream dis = new DataInputStream(new ByteArrayInputStream(packaged))) {
            byte[] magic = new byte[4];
            dis.readFully(magic);
            for (int i=0;i<4;i++) {
                if (magic[i] != MAGIC[i]) {
                    throw new GeneralSecurityException("Invalid file format (magic mismatch)");
                }
            }
            int version = dis.readInt();
            if (version != VERSION) {
                throw new GeneralSecurityException("Unsupported version: " + version);
            }
            int saltLen = dis.readInt();
            byte[] salt = new byte[saltLen];
            dis.readFully(salt);
            int ivLen = dis.readInt();
            byte[] iv = new byte[ivLen];
            dis.readFully(iv);
            int ctLen = dis.readInt();
            byte[] ciphertext = new byte[ctLen];
            dis.readFully(ciphertext);

            SecretKey key = deriveKey(password, salt);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            return cipher.doFinal(ciphertext);
        } catch (java.io.IOException ex) {
            throw new GeneralSecurityException("IO error during unpacking", ex);
        }
    }

    private static SecretKey deriveKey(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, 256);
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] keyBytes = skf.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }
}
