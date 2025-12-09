package cypto;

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
    // Cipher transformation string used in both encrypt and decrypt
    private static final String CIPHER_TRANSFORMATION = "AES/GCM/NoPadding";
    // GCM authentication tag length in bits
    private static final int GCM_TAG_LENGTH = 128;

    // utility class - no instances allowed
    private EncryptionUtils() {}

    public static byte[] encrypt(byte[] plaintext, char[] password) throws GeneralSecurityException {
        // Generate random salt and IV
        byte[] salt = generateRandomBytes(SALT_LENGTH);
        byte[] iv = generateRandomBytes(IV_LENGTH);

        // Encrypt the data with derived key
        byte[] ciphertext = performEncryption(plaintext, password, salt, iv);

        // Package all components for storage
        return packageEncryptedData(salt, iv, ciphertext);
    }

    public static byte[] decrypt(byte[] packaged, char[] password) throws GeneralSecurityException {
        try (DataInputStream dataInput = new DataInputStream(new ByteArrayInputStream(packaged))) {
            // Verify file format and version
            verifyFileHeader(dataInput);

            // Read all components from packaged data
            byte[] salt = readByteArray(dataInput);
            byte[] iv = readByteArray(dataInput);
            byte[] ciphertext = readByteArray(dataInput);

            // Decrypt and return plaintext
            return performDecryption(ciphertext, password, salt, iv);

        } catch (java.io.IOException ex) {
            throw new GeneralSecurityException("IO error during unpacking", ex);
        }
    }

    /**
     * Generates cryptographically secure random bytes.
     *
     * @param length Number of bytes to generate
     * @return Array of random bytes
     */
    private static byte[] generateRandomBytes(int length) {
        byte[] randomBytes = new byte[length];
        SECURE_RANDOM.nextBytes(randomBytes);
        return randomBytes;
    }

    /**
     * Performs AES-GCM encryption on plaintext data.
     *
     * @param plaintext The data to encrypt
     * @param password Password for key derivation
     * @param salt Salt for key derivation
     * @param iv Initialization vector for GCM mode
     * @return Encrypted ciphertext with authentication tag
     * @throws GeneralSecurityException if encryption fails
     */
    private static byte[] performEncryption(byte[] plaintext, char[] password,
                                            byte[] salt, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt),
                new GCMParameterSpec(GCM_TAG_LENGTH, iv));
        return cipher.doFinal(plaintext);
    }

    /**
     * Performs AES-GCM decryption on ciphertext data.
     *
     * @param ciphertext The encrypted data to decrypt
     * @param password Password for key derivation
     * @param salt Salt used during encryption
     * @param iv Initialization vector used during encryption
     * @return Decrypted plaintext
     * @throws GeneralSecurityException if decryption or authentication fails
     */
    private static byte[] performDecryption(byte[] ciphertext, char[] password,
                                            byte[] salt, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(CIPHER_TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt),
                new GCMParameterSpec(GCM_TAG_LENGTH, iv));
        return cipher.doFinal(ciphertext);
    }

    /**
     * Verifies the file header contains correct magic bytes and version.
     *
     * @param dataInput Stream to read header from
     * @throws GeneralSecurityException if magic bytes or version are invalid
     * @throws java.io.IOException if reading fails
     */
    private static void verifyFileHeader(DataInputStream dataInput)
            throws GeneralSecurityException, java.io.IOException {
        // Check magic bytes
        byte[] magic = new byte[4];
        dataInput.readFully(magic);
        for (int i = 0; i < 4; i++) {
            if (magic[i] != MAGIC[i]) {
                throw new GeneralSecurityException("Invalid file format (magic mismatch)");
            }
        }

        // Check version
        int version = dataInput.readInt();
        if (version != VERSION) {
            throw new GeneralSecurityException("Unsupported version: " + version);
        }
    }

    /**
     * Reads a length-prefixed byte array from input stream.
     *
     * @param dataInput Stream to read from
     * @return The byte array read from stream
     * @throws java.io.IOException if reading fails
     */
    private static byte[] readByteArray(DataInputStream dataInput) throws java.io.IOException {
        int length = dataInput.readInt();
        byte[] data = new byte[length];
        dataInput.readFully(data);
        return data;
    }

    /**
     * Packages encryption components into a structured binary format.
     *
     * @param salt Salt used for key derivation
     * @param iv Initialization vector used for encryption
     * @param ciphertext Encrypted data with authentication tag
     * @return Complete packaged byte array with header
     * @throws GeneralSecurityException if packaging fails
     */
    private static byte[] packageEncryptedData(byte[] salt, byte[] iv, byte[] ciphertext)
            throws GeneralSecurityException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        DataOutputStream dataOutput = new DataOutputStream(outputStream);
        try {
            // Write header
            dataOutput.write(MAGIC);
            dataOutput.writeInt(VERSION);

            // Write all components with length prefixes
            writeByteArray(dataOutput, salt);
            writeByteArray(dataOutput, iv);
            writeByteArray(dataOutput, ciphertext);

            dataOutput.flush();
            return outputStream.toByteArray();
        } catch (java.io.IOException ex) {
            throw new GeneralSecurityException("IO error during packaging", ex);
        }
    }

    /**
     * Writes a byte array with length prefix to output stream.
     *
     * @param dataOutput Stream to write to
     * @param data Byte array to write
     * @throws java.io.IOException if writing fails
     */
    private static void writeByteArray(DataOutputStream dataOutput, byte[] data)
            throws java.io.IOException {
        dataOutput.writeInt(data.length);
        dataOutput.write(data);
    }

    /**
     * Derives a strong encryption key from a password.
     * Uses PBKDF2 with many iterations to make password cracking expensive.
     *
     * @param password User's password
     * @param salt Random salt for key derivation
     * @return Derived AES-256 secret key
     * @throws GeneralSecurityException if key derivation fails
     */
    private static SecretKey deriveKey(char[] password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec keySpec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, 256);
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] keyBytes = keyFactory.generateSecret(keySpec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }
}
