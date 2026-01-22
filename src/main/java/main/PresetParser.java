package main;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;

public class PresetParser {
    public HashMap<String, String> parse(File file) {

        try {
            HashMap<String, String> data = new HashMap<>();
            for (String line : Files.readAllLines(file.toPath())) {
                if (!line.contains("=")) continue;
                String[] parts = line.split("=", 2);
                data.put(parts[0].trim(), parts[1].trim());
            }

            return data;
        } catch (IOException e) {
            return null;
        }
    }
}
