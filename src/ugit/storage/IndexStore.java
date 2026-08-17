package ugit.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class IndexStore {
    private static final Path INDEX_FILE = Paths.get(".ugit", "index.json");

    // Parses a very simple JSON format: string-to-string mapping
    public static Map<String, String> readIndex() throws IOException {
        Map<String, String> index = new HashMap<>();
        if (!Files.exists(INDEX_FILE)) {
            return index;
        }

        String content = new String(Files.readAllBytes(INDEX_FILE)).trim();
        if (content.equals("{}")) return index;
        
        // Remove { and }
        content = content.replaceAll("^\\s*\\{\\s*", "").replaceAll("\\s*\\}\\s*$", "");
        if (content.isEmpty()) return index;

        String[] lines = content.split(",");
        for (String line : lines) {
            String[] parts = line.split(":", 2);
            if (parts.length == 2) {
                String key = parts[0].trim().replaceAll("^\"|\"$", "");
                String value = parts[1].trim().replaceAll("^\"|\"$", "");
                index.put(key, value);
            }
        }
        return index;
    }

    public static void writeIndex(Map<String, String> index) throws IOException {
        StringBuilder sb = new StringBuilder("{\n");
        int count = 0;
        for (Map.Entry<String, String> entry : index.entrySet()) {
            sb.append(String.format("  \"%s\": \"%s\"", entry.getKey().replace("\\", "\\\\").replace("\"", "\\\""), 
                                                          entry.getValue().replace("\"", "\\\"")));
            if (++count < index.size()) {
                sb.append(",\n");
            } else {
                sb.append("\n");
            }
        }
        sb.append("}");
        Files.write(INDEX_FILE, sb.toString().getBytes());
    }
}
