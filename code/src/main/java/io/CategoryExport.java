package io;

import model.Category;
import java.io.File;
import java.io.IOException;

public interface CategoryExport {
    void saveCategory(File file, Category category, String password) throws IOException;
}
