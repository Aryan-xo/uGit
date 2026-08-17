package ugit.commands;

import ugit.storage.IndexStore;
import ugit.storage.ObjectStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

public class CheckoutCommand {
    public static void execute(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("Usage: ugit checkout <commit_hash/branch>");
            return;
        }

        String target = args[1];
        String commitHash = target;

        // Check if it's a branch
        Path branchPath = Paths.get(".ugit", "refs", "heads", target);
        if (Files.exists(branchPath)) {
            commitHash = new String(Files.readAllBytes(branchPath)).trim();
            // Update HEAD to point to branch
            Files.write(Paths.get(".ugit", "HEAD"), ("ref: refs/heads/" + target + "\n").getBytes());
        } else {
            // Detached HEAD
            Files.write(Paths.get(".ugit", "HEAD"), (commitHash + "\n").getBytes());
        }

        // Clean working directory (excluding .ugit and src)
        // Note: keeping src and our own source files for simplicity so we don't delete our own code!
        // But normally git checkout clears tracked files.
        try (Stream<Path> paths = Files.walk(Paths.get(""))) {
            paths.filter(Files::isRegularFile)
                 .filter(p -> {
                     String str = p.toString();
                     return !str.contains(".ugit") && !str.contains("src") && !str.contains(".class") && !str.endsWith(".ps1") && !str.endsWith(".bat");
                 })
                 .forEach(p -> {
                     try {
                         Files.delete(p);
                     } catch (IOException e) {
                         System.err.println("Failed to delete " + p);
                     }
                 });
        }
        
        // delete empty directories except .ugit and src
        try (Stream<Path> paths = Files.walk(Paths.get(""))) {
             paths.filter(Files::isDirectory)
                  .filter(p -> {
                      String str = p.toString();
                      return !str.contains(".ugit") && !str.contains("src") && !str.isEmpty();
                  })
                  .forEach(p -> {
                       try {
                           if (Files.list(p).count() == 0) {
                               Files.delete(p);
                           }
                       } catch (IOException e) {}
                  });
        }

        // Read commit object to get tree hash
        byte[] commitRaw = ObjectStore.readObject(commitHash);
        int commitNullIdx = -1;
        for (int i = 0; i < commitRaw.length; i++) {
            if (commitRaw[i] == 0) {
                commitNullIdx = i;
                break;
            }
        }
        String commitStr = new String(commitRaw, commitNullIdx + 1, commitRaw.length - commitNullIdx - 1);
        String treeHash = commitStr.split("\n")[0].substring(5).trim();

        // Recursively unpack tree and build new index
        Map<String, String> newIndex = new HashMap<>();
        unpackTree(treeHash, "", newIndex);
        
        IndexStore.writeIndex(newIndex);
    }

    private static void unpackTree(String treeHash, String prefix, Map<String, String> newIndex) throws IOException {
        byte[] treeRaw = ObjectStore.readObject(treeHash);
        int nullIdx = -1;
        for (int i = 0; i < treeRaw.length; i++) {
            if (treeRaw[i] == 0) {
                nullIdx = i;
                break;
            }
        }
        
        String treeStr = new String(treeRaw, nullIdx + 1, treeRaw.length - nullIdx - 1);
        if (treeStr.isEmpty()) return;

        String[] lines = treeStr.split("\n");
        for (String line : lines) {
            if (line.isEmpty()) continue;
            String[] parts = line.split(" ", 4);
            if (parts.length < 4) continue;
            // 100644 blob hash name
            String mode = parts[0];
            String type = parts[1];
            String hash = parts[2];
            String name = parts[3];

            String path = prefix.isEmpty() ? name : prefix + "/" + name;

            if (type.equals("tree")) {
                unpackTree(hash, path, newIndex);
            } else {
                // Blob
                byte[] blobRaw = ObjectStore.readObject(hash);
                int blobNullIdx = -1;
                for (int i = 0; i < blobRaw.length; i++) {
                    if (blobRaw[i] == 0) {
                        blobNullIdx = i;
                        break;
                    }
                }
                
                Path targetPath = Paths.get(path);
                if (targetPath.getParent() != null) {
                    Files.createDirectories(targetPath.getParent());
                }
                
                byte[] content = new byte[blobRaw.length - blobNullIdx - 1];
                System.arraycopy(blobRaw, blobNullIdx + 1, content, 0, content.length);
                Files.write(targetPath, content);
                
                newIndex.put(path, hash);
            }
        }
    }
}
