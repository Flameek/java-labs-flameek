package edu.course.lab06;

public class DataSample {
    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final SampleStatus status;

    public DataSample(String id, String label, String source,
                      int featureCount, SampleStatus status) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Invalid id");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("Invalid label");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Invalid source");
        }
        if (featureCount <= 0) {
            throw new IllegalArgumentException("Invalid feature count");
        }
        if (status == null) {
            throw new IllegalArgumentException("Invalid status");
        }
        this.id = id;
        this.label = label;
        this.source = source;
        this.featureCount = featureCount;
        this.status = status;
    }

    public String id() {
        return id;
    }

    public String label() {
        return label;
    }

    public String source() {
        return source;
    }

    public int featureCount() {
        return featureCount;
    }

    public SampleStatus status() {
        return status;
    }
}
