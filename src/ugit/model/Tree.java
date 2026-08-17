package ugit.model;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Tree extends GitObject {
    
    public static class TreeEntry {
        public String mode;
        public String name;
        public String hash;
        
        public TreeEntry(String mode, String hash, String name) {
            this.mode = mode;
            this.hash = hash;
            this.name = name;
        }
    }

    private final List<TreeEntry> entries = new ArrayList<>();

    public void addEntry(String mode, String hash, String name) {
        entries.add(new TreeEntry(mode, hash, name));
    }

    @Override
    public String getType() {
        return "tree";
    }

    @Override
    public byte[] getContent() {
        StringBuilder sb = new StringBuilder();
        for (TreeEntry entry : entries) {
            String type = entry.mode.equals("040000") ? "tree" : "blob";
            sb.append(entry.mode).append(" ").append(type).append(" ").append(entry.hash).append(" ").append(entry.name).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
    
    public List<TreeEntry> getEntries() {
        return entries;
    }
}
