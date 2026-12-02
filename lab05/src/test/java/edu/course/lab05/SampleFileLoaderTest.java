package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SampleFileLoaderTest {
    private static final String HEADER = "id;label;source;featureCount;status";

    @TempDir
    Path tempDir;

    private Path createFile(String... rows) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (String row : rows) {
            lines.add(row);
        }
        Path file = tempDir.resolve("samples.txt");
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    private void assertError(String row, String field) throws IOException {
        LoadResult result = new SampleFileLoader().load(createFile(row));
        assertTrue(result.samples().isEmpty());
        assertEquals(1, result.errors().size());
        ValidationError error = result.errors().get(0);
        assertEquals(2, error.lineNumber());
        assertEquals(field, error.field());
        assertFalse(error.message().isBlank());
    }

    @Test
    void readsNumbersFile() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(List.of("10", "bad", "20"), lines);

        List<Integer> numbers = new ArrayList<>();
        for (String line : lines) {
            try {
                numbers.add(Integer.parseInt(line));
            } catch (NumberFormatException e) {
                // Skip the invalid number and continue reading.
            }
        }
        assertEquals(List.of(10, 20), numbers);
    }

    @Test
    void invalidNumberThrows() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertThrows(NumberFormatException.class, () -> Integer.parseInt(lines.get(1)));
    }

    @Test
    void loadsValidFile() throws IOException {
        LoadResult result = new SampleFileLoader().load(createFile(
                "S-101;cat;camera-1;128;READY",
                "S-102;dog;camera-2;256;READY"));
        assertEquals(2, result.samples().size());
        assertTrue(result.errors().isEmpty());
        DataSample sample = result.samples().get(0);
        assertEquals("S-101", sample.id());
        assertEquals("cat", sample.label());
        assertEquals("camera-1", sample.source());
        assertEquals(128, sample.featureCount());
        assertEquals(SampleStatus.READY, sample.status());
        assertEquals("S-102", result.samples().get(1).id());
    }

    @Test
    void readsUnicode() throws IOException {
        LoadResult result = new SampleFileLoader().load(createFile(
                "S-101;кошка;камера-1;128;READY"));
        assertTrue(result.errors().isEmpty());
        assertEquals(1, result.samples().size());
        assertEquals("кошка", result.samples().get(0).label());
        assertEquals("камера-1", result.samples().get(0).source());
    }

    @Test
    void rejectsBlankField() throws IOException {
        assertError("S-101; ;camera-1;128;READY", "label");
    }

    @Test
    void rejectsInvalidNumber() throws IOException {
        assertError("S-101;cat;camera-1;bad;READY", "featureCount");
    }

    @Test
    void rejectsNonPositiveFeatureCount() throws IOException {
        assertError("S-101;cat;camera-1;0;READY", "featureCount");
        assertError("S-101;cat;camera-1;-128;READY", "featureCount");
    }

    @Test
    void rejectsUnknownStatus() throws IOException {
        assertError("S-101;cat;camera-1;128;UNKNOWN_STATUS", "status");
    }

    @Test
    void preservesEmptyLastField() throws IOException {
        assertError("S-101;cat;camera-1;128;", "status");
    }

    @Test
    void rejectsWrongFieldCount() throws IOException {
        assertError("S-101;cat;128", "row");
        assertError("S-101;cat;camera-1;128;READY;extra", "row");
    }

    @Test
    void keepsValidRowsAfterErrorsAndSkipsBlankLines() throws IOException {
        LoadResult result = new SampleFileLoader().load(createFile(
                "S-101;cat;camera-1;128;READY",
                "S-102;dog;camera-2;bad;READY",
                "",
                "S-103;bird;camera-3;64;UNKNOWN_STATUS",
                "S-104;fish;camera-4;256;READY"));
        assertEquals(2, result.samples().size());
        assertEquals("S-101", result.samples().get(0).id());
        assertEquals("S-104", result.samples().get(1).id());
        assertEquals(2, result.errors().size());
        assertEquals(3, result.errors().get(0).lineNumber());
        assertEquals("featureCount", result.errors().get(0).field());
        assertEquals(5, result.errors().get(1).lineNumber());
        assertEquals("status", result.errors().get(1).field());
    }

    @Test
    void missingFilePreservesCause() {
        Path missing = tempDir.resolve("missing.txt");
        DataLoadingException error = assertThrows(DataLoadingException.class,
                () -> new SampleFileLoader().load(missing));
        assertInstanceOf(IOException.class, error.getCause());
        assertTrue(error.getMessage().contains(missing.toString()));
    }

    @Test
    void rejectsInvalidHeader() throws IOException {
        Path file = tempDir.resolve("bad-header.txt");
        Files.write(file, List.of("wrong;header", "S-101;cat;camera-1;128;READY"),
                StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> new SampleFileLoader().load(file));
    }

    @Test
    void rejectsEmptyFile() throws IOException {
        Path file = Files.createFile(tempDir.resolve("empty.txt"));
        assertThrows(IllegalArgumentException.class, () -> new SampleFileLoader().load(file));
    }

    @Test
    void acceptsHeaderOnly() throws IOException {
        LoadResult result = new SampleFileLoader().load(createFile());
        assertTrue(result.samples().isEmpty());
        assertTrue(result.errors().isEmpty());
    }
}
