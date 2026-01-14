package io;

import model.Category;
import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;

public interface CategoryImport {
    Category loadCategory(File file, String password) throws IOException, GeneralSecurityException;
}
