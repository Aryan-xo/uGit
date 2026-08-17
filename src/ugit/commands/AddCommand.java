package ugit.commands;

import ugit.model.Blob;
import ugit.storage.IndexStore;
import ugit.storage.ObjectStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.stream.Stream;

public class AddCommand {
    public static void execute(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("Usage: ugit add <file/dir>");
            return;
        }

        Path target = Paths.get(args[1]);
        if (!Files.exists(target)) {
            System.err.println("fatal: pathspec '" + args[1] + "' did not match any files");
            return;
        }

        Map<String, String> index = IndexStore.readIndex();
        
        if (Files.isRegularFile(target)) {
            addFile(target, index);
        } else if (Files.isDirectory(target)) {
            try (Stream<Path> paths = Files.walk(target)) {
                paths.filter(Files::isRegularFile)
                     .filter(p -> !p.toString().contains(".ugit"))
                     .forEach(p -> {
                         try {
                             addFile(p, index);
                         } catch (IOException e) {
                             System.err.println("Error adding file: " + p);
                         }
                     });
            }
        }

        IndexStore.writeIndex(index);
    }

    private static void addFile(Path path, Map<String, String> index) throws IOException {
        byte[] content = Files.readAllBytes(path);
        Blob blob = new Blob(content);
        String hash = ObjectStore.writeObject(blob);
        
        // normalize path to use forward slashes and relative to current dir
        String relativePath = Paths.get("").toAbsolutePath().relativize(path.toAbsolutePath()).toString().replace("\\", "/");
        if (relativePath.isEmpty()) {
            relativePath = path.getFileName().toString();
        }
        index.put(relativePath, hash);
    }
}
