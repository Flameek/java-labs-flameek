package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {
    private final DataSample a = new DataSample("S-103", " Cat ", "camera-1", 128, SampleStatus.READY);
    private final DataSample b = new DataSample("S-102", "DOG", "camera-2", 64, SampleStatus.NEW);
    private final DataSample c = new DataSample("S-101", "Bird", "camera-1", 128, SampleStatus.READY);
    private final DataSample d = new DataSample("S-104", "Tree", "camera-3", 256, SampleStatus.REJECT);

    @Test
    void preparation() {
        var input = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        var copy = List.copyOf(input);
        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), DataAnalytics.prepareWords(input));
        assertEquals(copy, input);
    }

    @Test
    void empty() {
        List<DataSample> input = List.of();
        assertTrue(DataAnalytics.filterByStatus(input, SampleStatus.READY).isEmpty());
        assertTrue(DataAnalytics.normalizedLabels(input).isEmpty());
        assertTrue(DataAnalytics.countBySource(input).isEmpty());
        assertTrue(DataAnalytics.maxFeatures(input).isEmpty());
        assertTrue(DataAnalytics.sortedSamples(input).isEmpty());
        assertTrue(DataAnalytics.averageFeaturesBySource(input).isEmpty());
    }

    @Test
    void singleton() {
        assertEquals(List.of(a), DataAnalytics.sortedSamples(List.of(a)));
        assertEquals(a, DataAnalytics.maxFeatures(List.of(a)).orElseThrow());
        assertEquals(Map.of("camera-1", 1L), DataAnalytics.countBySource(List.of(a)));
    }

    @Test
    void analyticsAndInputUnchanged() {
        var input = new ArrayList<>(List.of(a,b,d,c));
        var copy = List.copyOf(input);
        assertEquals(List.of(a,c), DataAnalytics.filterByStatus(input, SampleStatus.READY));
        assertTrue(DataAnalytics.filterByStatus(List.of(a), SampleStatus.REJECT).isEmpty());
        assertEquals(List.of("bird","cat","dog","tree"), DataAnalytics.normalizedLabels(input));
        assertEquals(Map.of("camera-1",2L,"camera-2",1L,"camera-3",1L), DataAnalytics.countBySource(input));
        assertEquals(d, DataAnalytics.maxFeatures(input).orElseThrow());
        assertEquals(List.of(b,c,a,d), DataAnalytics.sortedSamples(input));
        assertEquals(Map.of("camera-1",128.0,"camera-2",64.0,"camera-3",256.0),
                DataAnalytics.averageFeaturesBySource(input));
        assertEquals(copy, input);
    }
}
