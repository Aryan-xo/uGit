package ugit.commands;

import ugit.model.Commit;
import ugit.storage.IndexStore;
import ugit.storage.ObjectStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class CommitCommand {
    public static void execute(String[] args) throws IOException {
        if (args.length < 3 || !args[1].equals("-m")) {
            System.err.println("Usage: ugit commit -m \"Message\"");
            return;
        }

        String message = args[2];
        
        Map<String, String> index = IndexStore.readIndex();
        String treeHash = WriteTreeCommand.writeTree(index);
        
        Path headPath = Paths.get(".ugit", "HEAD");
        if (!Files.exists(headPath)) {
            System.err.println("fatal: HEAD not found");
            return;
        }
        
        String headContent = new String(Files.readAllBytes(headPath)).trim();
        String parentHash = null;
        Path branchPath = null;
        
        if (headContent.startsWith("ref: ")) {
            String refPath = headContent.substring(5);
            branchPath = Paths.get(".ugit").resolve(refPath);
            if (Files.exists(branchPath)) {
                parentHash = new String(Files.readAllBytes(branchPath)).trim();
            }
        } else {
            // Detached HEAD
            parentHash = headContent;
        }

        long timestamp = System.currentTimeMillis() / 1000;
        String author = "Dev <dev@example.com> " + timestamp;

        Commit commit = new Commit(treeHash, parentHash, author, message);
        String commitHash = ObjectStore.writeObject(commit);

        if (branchPath != null) {
            if (!Files.exists(branchPath.getParent())) {
                Files.createDirectories(branchPath.getParent());
            }
            Files.write(branchPath, (commitHash + "\n").getBytes());
        } else {
            Files.write(headPath, (commitHash + "\n").getBytes());
        }

        System.out.println("[" + commitHash + "] " + message);
    }
}
