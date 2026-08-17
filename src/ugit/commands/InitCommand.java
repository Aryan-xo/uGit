package ugit.commands;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;

import ugit.storage.IndexStore;

public class InitCommand {
    public static void execute() throws IOException {
        Path ugitDir = Paths.get(".ugit");
        if (Files.exists(ugitDir)) {
            System.out.println("ugit already initialized");
            return;
        }

        Files.createDirectories(ugitDir.resolve("objects"));
        Files.createDirectories(ugitDir.resolve("refs").resolve("heads"));
        
        Path headPath = ugitDir.resolve("HEAD");
        Files.write(headPath, "ref: refs/heads/main\n".getBytes());

        IndexStore.writeIndex(new HashMap<>());

        System.out.println("Initialized empty ugit repository");
    }
}
