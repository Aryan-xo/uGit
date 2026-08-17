package ugit.model;

import java.nio.charset.StandardCharsets;

public class Commit extends GitObject {
    private final String treeHash;
    private final String parentHash;
    private final String author;
    private final String message;

    public Commit(String treeHash, String parentHash, String author, String message) {
        this.treeHash = treeHash;
        this.parentHash = parentHash;
        this.author = author;
        this.message = message;
    }

    @Override
    public String getType() {
        return "commit";
    }

    @Override
    public byte[] getContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("tree ").append(treeHash).append("\n");
        if (parentHash != null && !parentHash.isEmpty()) {
            sb.append("parent ").append(parentHash).append("\n");
        }
        sb.append("author ").append(author).append("\n");
        sb.append("\n");
        sb.append(message).append("\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
    
    public String getTreeHash() { return treeHash; }
    public String getParentHash() { return parentHash; }
    public String getAuthor() { return author; }
    public String getMessage() { return message; }
}
