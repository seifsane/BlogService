package com.example.resource.Control;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

public class FileService {
    public static String encodeFileToBase64(String filePath) throws Exception {
        byte[] fileBytes = Files.readAllBytes(Path.of(filePath));
        return Base64.getEncoder().encodeToString(fileBytes);
    }
    public byte[] decodeBase64(String base64Data) {
        return Base64.getDecoder().decode(base64Data);
    }
}
