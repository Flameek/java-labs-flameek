package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SampleAnalyticsTest {
    private final DataSample a = new DataSample("S-103", "cat", "camera-1", 128, SampleStatus.READY);
    private final DataSample b = new DataSample("S-102", "dog", "camera-2", 64, SampleStatus.NEW);
    private final DataSample c = new DataSample("S-101", "bird", "camera-1", 128, SampleStatus.READY);
    private final DataSample d = new DataSample("S-104", "tree", "camera-3", 256, SampleStatus.REJECT);

    @Test
    void countsSamplesByStatus() {
        assertEquals(Map.of(SampleStatus.READY, 2, SampleStatus.NEW, 1,
                SampleStatus.REJECT, 1), SampleAnalytics.countByStatus(List.of(a, b, c, d)));
    }

    @Test
    void removesDuplicateSources() {
        assertEquals(Set.of("camera-1", "camera-2", "camera-3"),
                SampleAnalytics.uniqueSources(List.of(a, b, c, d)));
    }

    @Test
    void sortsByFeatureCountThenIdWithoutChangingOriginal() {
        List<DataSample> input = new ArrayList<>(List.of(a, b, d, c));
        List<DataSample> sorted = SampleAnalytics.sortedSamples(input);
        assertEquals(List.of(b, c, a, d), sorted);
        assertEquals(List.of(a, b, d, c), input);
        assertNotSame(input, sorted);
    }

    @Test
    void acceptsUnmodifiableList() {
        List<DataSample> input = List.of(a, b);
        assertEquals(List.of(b, a), SampleAnalytics.sortedSamples(input));
        assertEquals(List.of(a, b), input);
    }

    @Test
    void handlesEmptyInput() {
        List<DataSample> empty = List.of();
        assertTrue(SampleAnalytics.countByStatus(empty).isEmpty());
        assertTrue(SampleAnalytics.uniqueSources(empty).isEmpty());
        assertTrue(SampleAnalytics.sortedSamples(empty).isEmpty());
    }
}
