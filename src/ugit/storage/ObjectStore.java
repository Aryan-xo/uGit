package ugit.storage;

import ugit.model.GitObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

public class ObjectStore {
    private static final Path OBJECTS_DIR = Paths.get(".ugit", "objects");

    public static String hash(GitObject object) {
        return sha1(object.serialize());
    }

    public static String writeObject(GitObject object) throws IOException {
        byte[] data = object.serialize();
        String hash = sha1(data);
        
        Path objectPath = getObjectPath(hash);
        if (!Files.exists(objectPath)) {
            Files.createDirectories(objectPath.getParent());
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                 DeflaterOutputStream deflater = new DeflaterOutputStream(baos)) {
                deflater.write(data);
                deflater.close();
                Files.write(objectPath, baos.toByteArray());
            }
        }
        return hash;
    }

    public static byte[] readObject(String hash) throws IOException {
        Path objectPath = getObjectPath(hash);
        if (!Files.exists(objectPath)) {
            throw new IllegalArgumentException("Object " + hash + " not found.");
        }
        
        try (InputStream is = Files.newInputStream(objectPath);
             InflaterInputStream inflater = new InflaterInputStream(is);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            
            byte[] buffer = new byte[1024];
            int len;
            while ((len = inflater.read(buffer)) > 0) {
                baos.write(buffer, 0, len);
            }
            return baos.toByteArray();
        }
    }

    private static Path getObjectPath(String hash) {
        String dir = hash.substring(0, 2);
        String file = hash.substring(2);
        return OBJECTS_DIR.resolve(dir).resolve(file);
    }

    private static String sha1(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] hashBytes = digest.digest(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-1 algorithm not found", e);
        }
    }
}
