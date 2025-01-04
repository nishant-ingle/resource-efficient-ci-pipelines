package com.nishant.testrscci.helper;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileHelper {
    public static void writeToFile(String pathString, String content) throws IOException {
        Path path = Path.of(pathString);
        File file = new File(pathString);
        file.getParentFile().mkdirs();
        Files.writeString(path, content);
    }
}
