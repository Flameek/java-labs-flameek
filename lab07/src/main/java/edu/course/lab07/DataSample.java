package edu.course.lab07;

public record DataSample(String id, String label, String source,
                         int featureCount, SampleStatus status) {
    public DataSample {
        if (id == null || id.isBlank() || label == null || label.isBlank()
                || source == null || source.isBlank() || featureCount <= 0 || status == null) {
            throw new IllegalArgumentException("Invalid sample");
        }
    }
}
