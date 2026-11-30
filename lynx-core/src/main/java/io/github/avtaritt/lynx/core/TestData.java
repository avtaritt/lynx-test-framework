package io.github.avtaritt.lynx.core;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class TestData {

    private static final String LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules();

    private TestData() {
    }

    public static String uniqueId() {
        return UUID.randomUUID().toString();
    }

    public static String randomText(int length) {
        StringBuilder text = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            text.append(LETTERS.charAt(ThreadLocalRandom.current().nextInt(LETTERS.length())));
        }
        return text.toString();
    }

    public static int randomNumber(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public static String randomEmail() {
        return "lynx-" + uniqueId() + "@example.com";
    }

    public static String today(String pattern) {
        return daysFromToday(0, pattern);
    }

    public static String daysFromToday(int days, String pattern) {
        return LocalDate.now().plusDays(days).format(DateTimeFormatter.ofPattern(pattern));
    }

    public static String readFile(String classpathFile) {
        try (InputStream in = open(classpathFile)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + classpathFile, e);
        }
    }

    public static <T> T readJson(String classpathFile, Class<T> type) {
        try (InputStream in = open(classpathFile)) {
            return JSON.readValue(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read JSON from " + classpathFile, e);
        }
    }

    public static <T> T readJsonEntry(String classpathFile, String entry, Class<T> type) {
        try (InputStream in = open(classpathFile)) {
            JsonNode node = JSON.readTree(in).get(entry);
            if (node == null) {
                throw new IllegalArgumentException("No entry '" + entry + "' in " + classpathFile);
            }
            return JSON.treeToValue(node, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read JSON from " + classpathFile, e);
        }
    }

    public static Path createTempFile(String fileName, String content) {
        try {
            Path file = Files.createTempDirectory("lynx-").resolve(fileName);
            Files.writeString(file, content, StandardCharsets.UTF_8);
            file.toFile().deleteOnExit();
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create " + fileName, e);
        }
    }

    private static InputStream open(String classpathFile) {
        String name = classpathFile.startsWith("/") ? classpathFile.substring(1) : classpathFile;
        InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(name);
        if (in == null) {
            throw new IllegalArgumentException("No file '" + name + "' on the classpath");
        }
        return in;
    }
}
