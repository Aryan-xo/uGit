package ugit.model;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public abstract class GitObject {
    public abstract String getType();
    public abstract byte[] getContent();

    public byte[] serialize() {
        byte[] content = getContent();
        String header = getType() + " " + content.length + "\0";
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            baos.write(header.getBytes());
            baos.write(content);
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize object", e);
        }
        return baos.toByteArray();
    }
}
