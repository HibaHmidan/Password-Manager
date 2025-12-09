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
    // Magic bytes - identifies our file format
    private static final byte[] MAGIC = new byte[] { 'C','A','T','1' };
    // Version number for future compatibility
    private static final int VERSION = 1;
    // Secure random generator for salt and IV
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    // Salt size: 16 bytes = 128 bits
    private static final int SALT_LENGTH = 16;
    // IV size: 12 bytes = 96 bits
    private static final int IV_LENGTH = 12;
    // PBKDF2 iterations
    private static final int PBKDF2_ITERATIONS = 65536;

    // utility class - no instances allowed
    private EncryptionUtils() {}

    public static byte[] encrypt(byte[] plaintext, char[] password) throws GeneralSecurityException {
        // step 1: generate random salt
        // Salt prevents attackers from using precomputed password tables (rainbow tables)
        // Each encryption gets a unique salt, so same password → different key each time
        byte[] salt = new byte[SALT_LENGTH];
        SECURE_RANDOM.nextBytes(salt);

        // Step 2: Generate random IV (initialization vector)
        // IV ensures encrypting the same data twice produces different ciphertext
        // This prevents attackers from spotting patterns or repeated data
        byte[] iv = new byte[IV_LENGTH];
        SECURE_RANDOM.nextBytes(iv);

        // step 3: Convert password into actual encryption key
        // Uses PBKDF2 with salt and many iterations to slow down brute-force attacks
        SecretKey key = deriveKey(password, salt);

        // Step 4: Set up the AES cipher in GCM mode
        // GCM provides both encryption and authentication
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        // 128-bit authentication tag length
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        // Step 5: encrypt the data
        // Result includes both ciphertext and authentication tag
        byte[] ciphertext = cipher.doFinal(plaintext);

        // Step 6: Package everything into a single byte array
        // We store: magic bytes, version, salt, IV, and ciphertext
        // All these components are needed to decrypt later
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        DataOutputStream dataOutput = new DataOutputStream(outputStream);
        try {
            // Write header
            dataOutput.write(MAGIC);           // identifies our format
            dataOutput.writeInt(VERSION);      // for future compatibility

            // Write salt (needed to regenerate the key)
            dataOutput.writeInt(salt.length);
            dataOutput.write(salt);

            // Write IV (needed for decryption)
            dataOutput.writeInt(iv.length);
            dataOutput.write(iv);

            // Write the encrypted data
            dataOutput.writeInt(ciphertext.length);
            dataOutput.write(ciphertext);

            dataOutput.flush();
            return outputStream.toByteArray();
        } catch (java.io.IOException ex) {
            throw new GeneralSecurityException("IO error during packaging", ex);
        }
    }

    public static byte[] decrypt(byte[] packaged, char[] password) throws GeneralSecurityException {
        // Wrap the byte array in a stream for easy reading
        try (DataInputStream dataInput = new DataInputStream(new ByteArrayInputStream(packaged))) {

            // step 1: Verify magic bytes
            // Make sure this is actually our encrypted format
            byte[] magic = new byte[4];
            dataInput.readFully(magic);
            for (int i=0; i<4; i++) {
                if (magic[i] != MAGIC[i]) {
                    throw new GeneralSecurityException("Invalid file format (magic mismatch)");
                }
            }

            // Step 2: Check version
            // Ensures we know how to decrypt this format
            int version = dataInput.readInt();
            if (version != VERSION) {
                throw new GeneralSecurityException("Unsupported version: " + version);
            }

            // Step 3: Read the salt
            // We need the exact same salt to regenerate the key
            int saltLength = dataInput.readInt();
            byte[] salt = new byte[saltLength];
            dataInput.readFully(salt);

            // Step 4: Read the IV
            // GCM needs the same IV that was used during encryption
            int ivLength = dataInput.readInt();
            byte[] iv = new byte[ivLength];
            dataInput.readFully(iv);

            // Step 5: Read the ciphertext
            // This includes both encrypted data and the authentication tag
            int ciphertextLength = dataInput.readInt();
            byte[] ciphertext = new byte[ciphertextLength];
            dataInput.readFully(ciphertext);

            // Step 6: Regenerate the key
            // Using the same password and salt produces the same key
            SecretKey key = deriveKey(password, salt);

            // Step 7: Set up cipher for decryption
            // Must use the same IV that was used for encryption
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);

            // Step 8: Decrypt and verify
            // GCM automatically checks the authentication tag
            // If password is wrong or data was modified, this throws an exception
            return cipher.doFinal(ciphertext);

        } catch (java.io.IOException ex) {
            throw new GeneralSecurityException("IO error during unpacking", ex);
        }
    }

    /**
     * Derives a strong encryption key from a password.
     * Uses PBKDF2 with many iterations to make password cracking expensive.
     */
    private static SecretKey deriveKey(char[] password, byte[] salt) throws GeneralSecurityException {
        // Set up PBKDF2 parameters
        // password: user's password
        // salt: random bytes to make each derivation unique
        // 65536 iterations: makes brute-force attacks very slow
        // 256: output key size in bits
        PBEKeySpec keySpec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, 256);

        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        // Derive the actual key bytes
        byte[] keyBytes = keyFactory.generateSecret(keySpec).getEncoded();

        // Wrap the bytes as an AES key
        return new SecretKeySpec(keyBytes, "AES");
    }
}
