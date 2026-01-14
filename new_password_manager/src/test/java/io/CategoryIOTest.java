package io;

import gui.MainFrame;
import model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.GeneralSecurityException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CategoryIOTest {

    private CategoryIO categoryIO;
    private File tempFile;

    @BeforeEach
    void setUp() throws IOException {
        categoryIO = new CategoryIO();
        tempFile = File.createTempFile("test", ".json");
        tempFile.deleteOnExit();
    }

    @Test
    void testSaveAndLoadCategory() throws IOException, GeneralSecurityException {
        Category category = new Category("TestCategory");
        category.addChild(new Category("ChildCategory"));
        String masterPassword = "test";

        categoryIO.saveCategory(tempFile, category,masterPassword);
        assertTrue(tempFile.exists());

        Category loadedCategory = categoryIO.loadCategory(tempFile,masterPassword);
        assertNotNull(loadedCategory);
        assertEquals("TestCategory", loadedCategory.getName());
        assertEquals(1, loadedCategory.getChildren().size());
        assertEquals("ChildCategory", loadedCategory.getChildren().get(0).getName());
    }
/*
    @Test
    void testLoadCategoryWithWrongPassword() throws IOException, GeneralSecurityException {
        Category category = new Category("TestCategory");
        categoryIO.saveCategory(tempFile, category);

        assertThrows(GeneralSecurityException.class, () -> categoryIO.loadCategory(tempFile));
        //assertThrows(IOException.class, () -> categoryIO.loadCategory(tempFile, wrongPassword));
    }*/


    @Test
    void testSaveCategoryWithInvalidFile() throws IOException {
        Category category = new Category("TestCategory");
        char[] password = "securePassword".toCharArray();
        File invalidFile = File.createTempFile("invalid", null);
        invalidFile.delete();
        invalidFile.mkdir(); // Jetzt ist es ein Verzeichnis
        String masterPassword = "test";

        assertThrows(IOException.class, () -> categoryIO.saveCategory(invalidFile, category,masterPassword));
    }

    @Test
    void testLoadCategoryWithInvalidFile() {
        char[] password = "securePassword".toCharArray();
        File invalidFile = new File(UUID.randomUUID().toString());
        String masterPassword = "test";

        assertThrows(IOException.class, () -> categoryIO.loadCategory(invalidFile,masterPassword));
    }
/*
    @Test
    void testEncryptionUtilsIntegration() throws GeneralSecurityException {
        String plaintext = "Hello, World!";
        char[] password = "securePassword".toCharArray();

        byte[] encrypted = EncryptionUtils.encrypt(plaintext.getBytes(), password);
        assertNotNull(encrypted);

        byte[] decrypted = EncryptionUtils.decrypt(encrypted, password);
        assertNotNull(decrypted);
        assertEquals(plaintext, new String(decrypted));
    }*/


    /*@Test
    void testSaveCategoryWithEmptyPasswordThrowsGeneralSecurityException() throws IOException {
        Category category = new Category("EmptyPasswordCategory");
        char[] emptyPassword = new char[0];
        File file = File.createTempFile("emptypass", ".json");
        file.deleteOnExit();

        assertThrows(GeneralSecurityException.class, () -> categoryIO.saveCategory(file, category, emptyPassword));
    }*/
}
