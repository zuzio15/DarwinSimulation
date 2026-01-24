package main.config;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;

public class PresetParser {

    /**
     * Parses a preset file containing simple key=value pairs
     * @param file the file to be parsed
     * @return a map of parsed key-value pairs, or null if the file cannot be read
     */
    public HashMap<String, String> parse(File file) {

        try {
            HashMap<String, String> data = new HashMap<>();
            for (String line : Files.readAllLines(file.toPath())) { // read file line by line and extract key=value pairs
                if (!line.contains("=")) continue;
                String[] parts = line.split("=", 2); // split into key and value (limit=2 ensures values may contain '=')
                data.put(parts[0].trim(), parts[1].trim());
            }
            return data;

        } catch (IOException e) { // file cannot be accessed
            return null;
        }
    }
}
