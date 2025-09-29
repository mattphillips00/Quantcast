package org.example;

import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.slf4j.LoggerFactory.getLogger;

public class CookieLogProcessor {
    private static final Logger LOG = getLogger(CookieLogProcessor.class);
    private final String fileName;

    public CookieLogProcessor(String fileName) {
        this.fileName = fileName;
    }

    /**
     * Returns a list of cookies with the highest frequency on the given date.
     *
     * @param targetDate date in YYYY-MM-DD format
     * @return list of most active cookies
     */
    public List<String> getMostActiveCookies(String targetDate) {
        final var cookieFreq = new HashMap<String, Integer>();
        final var mostActiveCookies = new ArrayList<String>();
        int maxFreq = 0;

        try (var reader = new BufferedReader(new FileReader(fileName))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                final var parts = line.split(",", 2);
                if (parts.length < 2) {
                    LOG.warn("Skipping invalid line: {}", line);
                    continue;
                }

                final var cookie = parts[0].trim();
                final var timestamp = parts[1].trim();

                if (timestamp.startsWith(targetDate)) {
                    int freq = cookieFreq.getOrDefault(cookie, 0) + 1;
                    cookieFreq.put(cookie, freq);

                    if (freq > maxFreq) {
                        maxFreq = freq;
                        mostActiveCookies.clear();
                        mostActiveCookies.add(cookie);
                    } else if (freq == maxFreq) {
                        mostActiveCookies.add(cookie);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + e.getMessage(), e);
        }

        return mostActiveCookies;
    }
}
