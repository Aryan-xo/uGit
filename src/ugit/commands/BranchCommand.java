package ugit.commands;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class BranchCommand {
    public static void execute(String[] args) throws IOException {
        Path headsDir = Paths.get(".ugit", "refs", "heads");
        Path headPath = Paths.get(".ugit", "HEAD");
        
        if (!Files.exists(headPath)) {
            System.err.println("fatal: not a ugit repository");
            return;
        }

        String headContent = new String(Files.readAllBytes(headPath)).trim();
        String currentBranch = null;
        if (headContent.startsWith("ref: refs/heads/")) {
            currentBranch = headContent.substring(16);
        }

        if (args.length == 1) {
            // List branches
            if (!Files.exists(headsDir)) return;
            final String finalCurrentBranch = currentBranch;
            try (Stream<Path> paths = Files.list(headsDir)) {
                paths.forEach(p -> {
                    String branchName = p.getFileName().toString();
                    if (branchName.equals(finalCurrentBranch)) {
                        System.out.println("* " + branchName);
                    } else {
                        System.out.println("  " + branchName);
                    }
                });
            }
        } else {
            // Create branch
            String newBranch = args[1];
            String commitHash;
            if (currentBranch != null) {
                Path currentBranchPath = headsDir.resolve(currentBranch);
                if (!Files.exists(currentBranchPath)) {
                    System.err.println("fatal: not a valid object name: '" + currentBranch + "'");
                    return;
                }
                commitHash = new String(Files.readAllBytes(currentBranchPath)).trim();
            } else {
                commitHash = headContent; // detached head
            }
            
            Path newBranchPath = headsDir.resolve(newBranch);
            if (!Files.exists(newBranchPath.getParent())) {
                Files.createDirectories(newBranchPath.getParent());
            }
            Files.write(newBranchPath, (commitHash + "\n").getBytes());
        }
    }
}
