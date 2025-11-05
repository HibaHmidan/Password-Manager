package org.example;

import org.apache.commons.io.FileUtils;
import org.apache.commons.text.StringSubstitutor;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        useCommonsIO();
        useCommonsText();
        useCommonsLang();
    }

    public static void useCommonsIO() {
        try {
            File file = new File("example.txt");
            FileUtils.writeStringToFile(file, "Hello, Apache Commons IO!", "UTF-8");
            System.out.println("File written using Commons IO: " + file.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void useCommonsText() {
        String template = "Hello, ${name}!";
        Map<String, String> valuesMap = Map.of("name", "John");

        StringSubstitutor sub = new StringSubstitutor(valuesMap);
        String resolvedString = sub.replace(template);

        System.out.println("Resolved String using Commons Text: " + resolvedString);
    }

    public static void useCommonsLang() {
        String str = "Apache Commons Lang";
        String centeredStr = StringUtils.center(str, 30, "*");

        System.out.println("Centered String using Commons Lang: " + centeredStr);
    }
}
