package ugit.model;

public class Blob extends GitObject {
    private final byte[] content;

    public Blob(byte[] content) {
        this.content = content;
    }

    @Override
    public String getType() {
        return "blob";
    }

    @Override
    public byte[] getContent() {
        return content;
    }
}
