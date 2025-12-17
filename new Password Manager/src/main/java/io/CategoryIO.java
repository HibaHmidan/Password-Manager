package io;

import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import gui.MainFrame;
import model.Category;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
//import util.CryptoUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.GeneralSecurityException;

/**
 * Implementation of CategoryImport and CategoryExport.
 *
 * Notes:
 * - Assumes Model.* classes exist on the classpath.
 * - Uses Jackson with polymorphic typing so Category/Entity/Element hierarchies serialize/deserialize correctly.
 */
public class CategoryIO implements CategoryImport, CategoryExport {

    private final ObjectMapper mapper;

    public CategoryIO() {
        this.mapper = new ObjectMapper();
        // Configure polymorphic typing for Model package types
        //BasicPolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
         //       .allowIfSubType("Model")
         //       .build();
        //mapper.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        mapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                com.fasterxml.jackson.annotation.JsonTypeInfo.As.PROPERTY
        );
    }
    /*
    public void saveCategory(Category category, File file) throws Exception {
        String masterPassword = MainFrame.getMasterPassword();
        String json = serializeCategory(category); // Annahme: Methode serialisiert Kategorie als String
        String encrypted = CryptoUtil.encrypt(json, masterPassword);
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(encrypted);
        }
    }

    public Category loadCategory(File file) throws Exception {
        String masterPassword = MainFrame.getMasterPassword();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        String decrypted = CryptoUtil.decrypt(sb.toString(), masterPassword);
        return deserializeCategory(decrypted); // Annahme: Methode deserialisiert Kategorie aus String
    }*/

    @Override
    public Category loadCategory(File file, String password) throws GeneralSecurityException,IOException {

        try {
            byte[] encrypted = Files.readAllBytes(file.toPath());
            byte[] json = EncryptionUtils.decrypt(encrypted, password.toCharArray());
            return mapper.readValue(json, Category.class);
        } catch (GeneralSecurityException ex) {
            throw new GeneralSecurityException("Decryption error", ex);
        } catch (IOException ex) {
            throw new IOException("File read error", ex);}
    }

    @Override
    public void saveCategory(File file, Category category, String password) throws IOException {
        //String masterPassword = MainFrame.getMasterPassword();
        try {
            byte[] json = mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(category);
            byte[] encrypted = EncryptionUtils.encrypt(json, password.toCharArray());
            Files.write(file.toPath(), encrypted);
        } catch (GeneralSecurityException ex) {
            throw new IOException("Encryption error", ex);
        } catch (IOException ex) {
            throw new IOException("File write error", ex);
        }
    }


}

