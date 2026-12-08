package edu.course.lab06;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SampleAnalytics {
    public static Map<SampleStatus, Integer> countByStatus(List<DataSample> samples) {
        Map<SampleStatus, Integer> counts = new HashMap<>();
        for (DataSample sample : samples) {
            SampleStatus status = sample.status();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return counts;
    }

    public static Set<String> uniqueSources(List<DataSample> samples) {
        Set<String> sources = new HashSet<>();
        for (DataSample sample : samples) {
            sources.add(sample.source());
        }
        return sources;
    }

    public static List<DataSample> sortedSamples(List<DataSample> samples) {
        List<DataSample> result = new ArrayList<>(samples);
        result.sort(new SampleComparator());
        return result;
    }
}
