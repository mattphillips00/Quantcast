package org.example;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static java.io.File.createTempFile;
import static org.assertj.core.api.Assertions.assertThat;

class CookieLogProcessorTest {
    private static final String PREFIX = "cookie_log";
    private static final String SUFFIX = ".csv";
    private static final String HEADER = "cookie,timestamp";
    private static final String COOKIE_1 = "AtY0laUfhglK3lC7";
    private static final String COOKIE_2 = "SAZuXPGUrfbcn5UA";
    private static final String COOKIE_3 = "5UAVanZf6UtGyKVS";
    private static final String DATE_1 = "2025-09-29T12:00:00+00:00";
    private static final String DATE_2 = "2025-09-30T12:00:00+00:00";
    private static final String INVALID_LINE = "invalid line";

    @Test
    void shouldReturnMostActiveCookie() throws IOException {
        final var testFile = createTestFile(
            HEADER,
            COOKIE_1 + "," + DATE_1,
            COOKIE_2 + "," + DATE_1,
            COOKIE_3 + "," + DATE_1,
            COOKIE_1 + "," + DATE_1
        );

        assertThat(new CookieLogProcessor(testFile.getAbsolutePath())
            .getMostActiveCookies(DATE_1))
            .containsExactly(COOKIE_1);
    }

    @Test
    void shouldReturnMultipleMostActiveCookiesWhenTied() throws IOException {
        final var testFile = createTestFile(
            HEADER,
            COOKIE_1 + "," + DATE_1,
            COOKIE_2 + "," + DATE_1,
            COOKIE_3 + "," + DATE_1,
            COOKIE_2 + "," + DATE_1,
            COOKIE_1 + "," + DATE_1
        );

        assertThat(new CookieLogProcessor(testFile.getAbsolutePath())
            .getMostActiveCookies(DATE_1))
            .containsExactlyInAnyOrder(COOKIE_1, COOKIE_2);
    }

    @Test
    void shouldReturnEmptyListWhenNoCookiesFoundOnGivenDate() throws IOException {
        final var testFile = createTestFile(
            HEADER,
            COOKIE_1 + "," + DATE_1,
            COOKIE_2 + "," + DATE_1,
            COOKIE_3 + "," + DATE_1
        );

        assertThat(new CookieLogProcessor(testFile.getAbsolutePath())
            .getMostActiveCookies(DATE_2))
            .isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenFileIsEmpty() throws IOException {
        final var testFile = createTestFile();

        assertThat(new CookieLogProcessor(testFile.getAbsolutePath())
            .getMostActiveCookies(DATE_1))
            .isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenFileOnlyContainsHeader() throws IOException {
        final var testFile = createTestFile(HEADER);

        assertThat(new CookieLogProcessor(testFile.getAbsolutePath())
            .getMostActiveCookies(DATE_1))
            .isEmpty();
    }

    @Test
    void shouldSkipInvalidLines() throws IOException {
        final var testFile = createTestFile(
            HEADER,
            COOKIE_1 + "," + DATE_1,
            COOKIE_2 + "," + DATE_1,
            COOKIE_3 + "," + DATE_1,
            COOKIE_1 + "," + DATE_1,
            INVALID_LINE
        );

        assertThat(new CookieLogProcessor(testFile.getAbsolutePath())
            .getMostActiveCookies(DATE_1))
            .containsExactly(COOKIE_1);
    }

    private File createTestFile(String... lines) throws IOException {
        final var file = createTempFile(PREFIX, SUFFIX);
        file.deleteOnExit();

        try (var writer = new FileWriter(file)) {
            for (var line : lines) {
                writer.write(line + "\n");
            }
        }
        return file;
    }
}
