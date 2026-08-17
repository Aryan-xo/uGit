package ugit.commands;

import ugit.storage.ObjectStore;

import java.io.IOException;

public class CatFileCommand {
    public static void execute(String[] args) throws IOException {
        if (args.length < 3 || !args[1].equals("-p")) {
            System.err.println("Usage: ugit cat-file -p <hash>");
            return;
        }

        String hash = args[2];
        try {
            byte[] rawContent = ObjectStore.readObject(hash);
            
            // Find null byte
            int nullIdx = -1;
            for (int i = 0; i < rawContent.length; i++) {
                if (rawContent[i] == 0) {
                    nullIdx = i;
                    break;
                }
            }
            
            if (nullIdx == -1) {
                throw new IllegalStateException("Corrupt object: missing null byte");
            }
            
            System.out.write(rawContent, nullIdx + 1, rawContent.length - nullIdx - 1);
            
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
        }
    }
}
