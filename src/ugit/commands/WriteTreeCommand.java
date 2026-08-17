package ugit.commands;

import ugit.model.Tree;
import ugit.storage.IndexStore;
import ugit.storage.ObjectStore;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class WriteTreeCommand {
    
    public static void execute() throws IOException {
        Map<String, String> index = IndexStore.readIndex();
        String rootHash = writeTreeRecursive(index, "");
        System.out.println(rootHash);
    }

    public static String writeTree(Map<String, String> index) throws IOException {
        return writeTreeRecursive(index, "");
    }

    private static String writeTreeRecursive(Map<String, String> index, String prefix) throws IOException {
        Tree tree = new Tree();
        
        // Find immediate children of current prefix
        Map<String, String> files = new HashMap<>();
        Map<String, Map<String, String>> subdirs = new HashMap<>();

        for (Map.Entry<String, String> entry : index.entrySet()) {
            String path = entry.getKey();
            if (prefix.isEmpty() || path.startsWith(prefix + "/")) {
                String relativePath = prefix.isEmpty() ? path : path.substring(prefix.length() + 1);
                int slashIndex = relativePath.indexOf('/');
                
                if (slashIndex == -1) {
                    // It's a file in this directory
                    files.put(relativePath, entry.getValue());
                } else {
                    // It's in a subdirectory
                    String dirName = relativePath.substring(0, slashIndex);
                    subdirs.computeIfAbsent(dirName, k -> new HashMap<>()).put(path, entry.getValue());
                }
            }
        }

        // Add subdirs to tree (recursively process)
        for (Map.Entry<String, Map<String, String>> entry : subdirs.entrySet()) {
            String dirName = entry.getKey();
            String newPrefix = prefix.isEmpty() ? dirName : prefix + "/" + dirName;
            String subdirHash = writeTreeRecursive(index, newPrefix);
            tree.addEntry("040000", subdirHash, dirName);
        }

        // Add files to tree
        for (Map.Entry<String, String> entry : files.entrySet()) {
            tree.addEntry("100644", entry.getValue(), entry.getKey());
        }

        return ObjectStore.writeObject(tree);
    }
}
