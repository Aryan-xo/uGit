package ugit.commands;

import ugit.model.Blob;
import ugit.storage.IndexStore;
import ugit.storage.ObjectStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class StatusCommand {
    public static void execute() throws IOException {
        Path headPath = Paths.get(".ugit", "HEAD");
        if (!Files.exists(headPath)) {
            System.err.println("fatal: not a ugit repository");
            return;
        }

        String headContent = new String(Files.readAllBytes(headPath)).trim();
        String currentHash = null;
        String currentBranch = null;

        if (headContent.startsWith("ref: refs/heads/")) {
            currentBranch = headContent.substring(16);
            Path branchPath = Paths.get(".ugit", "refs", "heads", currentBranch);
            if (Files.exists(branchPath)) {
                currentHash = new String(Files.readAllBytes(branchPath)).trim();
            }
        } else {
            currentHash = headContent;
        }

        if (currentBranch != null) {
            System.out.println("On branch " + currentBranch);
        } else {
            System.out.println("HEAD detached at " + currentHash);
        }

        Map<String, String> index = IndexStore.readIndex();
        Map<String, String> headTree = new HashMap<>();

        if (currentHash != null) {
            byte[] commitRaw = ObjectStore.readObject(currentHash);
            int commitNullIdx = -1;
            for (int i = 0; i < commitRaw.length; i++) {
                if (commitRaw[i] == 0) {
                    commitNullIdx = i;
                    break;
                }
            }
            String commitStr = new String(commitRaw, commitNullIdx + 1, commitRaw.length - commitNullIdx - 1);
            String treeHash = commitStr.split("\n")[0].substring(5).trim();
            readTreeFlattened(treeHash, "", headTree);
        }

        Set<String> untracked = new HashSet<>();
        Set<String> modified = new HashSet<>();
        Map<String, String> diskFiles = new HashMap<>();

        try (Stream<Path> paths = Files.walk(Paths.get(""))) {
            paths.filter(Files::isRegularFile)
                 .filter(p -> {
                     String str = p.toString();
                     return !str.contains(".ugit") && !str.endsWith(".class");
                 })
                 .forEach(p -> {
                     try {
                         String relativePath = Paths.get("").toAbsolutePath().relativize(p.toAbsolutePath()).toString().replace("\\", "/");
                         if (relativePath.isEmpty()) {
                             relativePath = p.getFileName().toString();
                         }
                         byte[] content = Files.readAllBytes(p);
                         String hash = ObjectStore.hash(new Blob(content));
                         diskFiles.put(relativePath, hash);

                         if (!index.containsKey(relativePath)) {
                             untracked.add(relativePath);
                         } else if (!index.get(relativePath).equals(hash)) {
                             modified.add(relativePath);
                         }
                     } catch (IOException e) {
                         System.err.println("Failed to read " + p);
                     }
                 });
        }

        Set<String> staged = new HashSet<>();
        for (Map.Entry<String, String> entry : index.entrySet()) {
            String path = entry.getKey();
            String hash = entry.getValue();
            if (!headTree.containsKey(path) || !headTree.get(path).equals(hash)) {
                staged.add(path);
            }
        }

        if (!staged.isEmpty()) {
            System.out.println("Changes to be committed:");
            for (String file : staged) {
                if (headTree.containsKey(file)) {
                    System.out.println("\tmodified:   " + file);
                } else {
                    System.out.println("\tnew file:   " + file);
                }
            }
            System.out.println();
        }

        if (!modified.isEmpty()) {
            System.out.println("Changes not staged for commit:");
            for (String file : modified) {
                System.out.println("\tmodified:   " + file);
            }
            System.out.println();
        }

        if (!untracked.isEmpty()) {
            System.out.println("Untracked files:");
            for (String file : untracked) {
                System.out.println("\t" + file);
            }
            System.out.println();
        }
        
        if (staged.isEmpty() && modified.isEmpty() && untracked.isEmpty()) {
            System.out.println("nothing to commit, working tree clean");
        }
    }

    private static void readTreeFlattened(String treeHash, String prefix, Map<String, String> output) throws IOException {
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
            String type = parts[1];
            String hash = parts[2];
            String name = parts[3];

            String path = prefix.isEmpty() ? name : prefix + "/" + name;

            if (type.equals("tree")) {
                readTreeFlattened(hash, path, output);
            } else {
                output.put(path, hash);
            }
        }
    }
}
