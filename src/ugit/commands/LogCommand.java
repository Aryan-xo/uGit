package ugit.commands;

import ugit.storage.ObjectStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LogCommand {
    public static void execute() throws IOException {
        Path headPath = Paths.get(".ugit", "HEAD");
        if (!Files.exists(headPath)) {
            System.err.println("fatal: your current branch 'main' does not have any commits yet");
            return;
        }

        String headContent = new String(Files.readAllBytes(headPath)).trim();
        String currentHash = null;

        if (headContent.startsWith("ref: ")) {
            Path branchPath = Paths.get(".ugit").resolve(headContent.substring(5));
            if (Files.exists(branchPath)) {
                currentHash = new String(Files.readAllBytes(branchPath)).trim();
            } else {
                System.err.println("fatal: your current branch does not have any commits yet");
                return;
            }
        } else {
            currentHash = headContent;
        }

        while (currentHash != null && !currentHash.isEmpty()) {
            byte[] rawContent = ObjectStore.readObject(currentHash);
            
            int nullIdx = -1;
            for (int i = 0; i < rawContent.length; i++) {
                if (rawContent[i] == 0) {
                    nullIdx = i;
                    break;
                }
            }
            
            String contentStr = new String(rawContent, nullIdx + 1, rawContent.length - nullIdx - 1);
            String[] lines = contentStr.split("\n");
            
            String parentHash = null;
            String author = null;
            StringBuilder message = new StringBuilder();
            boolean isMessage = false;

            for (String line : lines) {
                if (isMessage) {
                    message.append(line).append("\n");
                } else if (line.isEmpty()) {
                    isMessage = true;
                } else if (line.startsWith("parent ")) {
                    parentHash = line.substring(7).trim();
                } else if (line.startsWith("author ")) {
                    author = line.substring(7).trim();
                }
            }

            System.out.println("commit " + currentHash);
            System.out.println("Author: " + author);
            System.out.println("\n    " + message.toString().trim() + "\n");
            
            currentHash = parentHash;
        }
    }
}
