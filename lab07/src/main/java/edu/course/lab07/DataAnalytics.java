package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {
    private DataAnalytics() {}

    public static List<String> prepareWords(List<String> words) {
        return words.stream()
                .filter(word -> !word.isEmpty())
                .map(word -> word.toUpperCase(Locale.ROOT))
                .sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()))
                .toList();
    }

    public static List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        return samples.stream().filter(sample -> sample.status() == status).toList();
    }

    public static List<String> normalizedLabels(List<DataSample> samples) {
        return samples.stream()
                .map(sample -> sample.label().strip().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public static Map<String, Long> countBySource(List<DataSample> samples) {
        return samples.stream().collect(Collectors.groupingBy(DataSample::source, Collectors.counting()));
    }

    public static Optional<DataSample> maxFeatures(List<DataSample> samples) {
        return samples.stream().max(Comparator.comparingInt(DataSample::featureCount)
                .thenComparing(DataSample::id));
    }

    public static List<DataSample> sortedSamples(List<DataSample> samples) {
        return samples.stream().sorted(Comparator.comparingInt(DataSample::featureCount)
                .thenComparing(DataSample::id)).toList();
    }

    public static Map<String, Double> averageFeaturesBySource(List<DataSample> samples) {
        return samples.stream().collect(Collectors.groupingBy(DataSample::source,
                Collectors.averagingInt(DataSample::featureCount)));
    }
}
