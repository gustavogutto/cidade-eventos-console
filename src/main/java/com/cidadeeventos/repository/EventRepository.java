package com.cidadeeventos.repository;

import com.cidadeeventos.model.Category;
import com.cidadeeventos.model.Event;
import com.cidadeeventos.util.DateTimeUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class EventRepository {
    private final Path filePath;

    public EventRepository(String fileName) {
        this.filePath = Path.of(fileName);
    }

    public List<Event> loadAll() {
        List<Event> events = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return events;
        }
        try (BufferedReader br = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                // id|name|address|category|time|description|city|participants(;)
                String[] parts = splitPreserveEmpty(line, '|', 8);
                if (parts.length < 7) continue;
                String id = parts[0];
                String name = unescape(parts[1]);
                String address = unescape(parts[2]);
                Category category = Category.valueOf(parts[3]);
                LocalDateTime time = DateTimeUtils.parse(parts[4]);
                String description = unescape(parts[5]);
                String city = unescape(parts[6]);
                Event ev = new Event(id, name, address, category, time, description, city);
                if (parts.length >= 8 && parts[7] != null && !parts[7].isBlank()) {
                    String[] emails = parts[7].split(";");
                    for (String e : emails) {
                        if (!e.isBlank()) ev.addParticipant(e.trim());
                    }
                }
                events.add(ev);
            }
        } catch (Exception e) {
            System.err.println("Falha ao carregar events.data: " + e.getMessage());
        }
        return events;
    }

    public void saveAll(Collection<Event> events) {
        try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            bw.write("# id|name|address|category|time|description|city|participants(separados por ;)\n");
            for (Event e : events) {
                String participants = String.join(";", e.getParticipants());
                String line = String.join("|",
                        e.getId(),
                        escape(e.getName()),
                        escape(e.getAddress()),
                        e.getCategory().name(),
                        DateTimeUtils.format(e.getTime()),
                        escape(e.getDescription()),
                        escape(e.getCity()),
                        participants
                );
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Falha ao salvar events.data: " + e.getMessage());
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\n", "\\n").replace("|", "\\|");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        return s.replace("\\n", "\n").replace("\\|", "|");
    }

    // Split keeping empty fields and without regex quirks
    private static String[] splitPreserveEmpty(String line, char sep, int expected) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean escape = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escape) {
                cur.append(c);
                escape = false;
            } else if (c == '\\') {
                escape = true;
            } else if (c == sep) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        // pad to expected columns
        while (out.size() < expected) out.add("");
        return out.toArray(new String[0]);
    }
}
