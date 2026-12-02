package edu.course.lab05;

import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class SampleFileLoader {

    public LoadResult load(Path path) {
        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        List<String> lines;

        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        String expectedHeader = "id;label;source;featureCount;status";

        if (lines.isEmpty() || !expectedHeader.equals(lines.get(0))) {
            throw new IllegalArgumentException("Invalid header");
        }

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            int lineNumber = i + 1;

            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split(";", -1);

            if (parts.length != 5) {
                errors.add(new ValidationError(
                    lineNumber, "row", "Invalid number of fields"
                ));
                continue;
            }

            String id = parts[0];
            String label = parts[1];
            String source = parts[2];

            if (id.isBlank()) {
                errors.add(new ValidationError(
                    lineNumber, "id", "Invalid id"
                ));
                continue;
            }

            if (label.isBlank()) {
                errors.add(new ValidationError(
                    lineNumber, "label", "Invalid label"
                ));
                continue;
            }

            if (source.isBlank()) {
                errors.add(new ValidationError(
                    lineNumber, "source", "Invalid source"
                ));
                continue;
            }

            int featureCount;

            try {
                featureCount = Integer.parseInt(parts[3]);
            } catch (NumberFormatException e) {
                errors.add(new ValidationError(
                    lineNumber, "featureCount", "Invalid number"
                ));
                continue;
            }

            if (featureCount <= 0) {
                errors.add(new ValidationError(
                    lineNumber, "featureCount", "Invalid feature count"
                ));
                continue;
            }

            SampleStatus status;

            try {
                status = SampleStatus.valueOf(parts[4]);
            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(
                    lineNumber, "status", "Invalid status"
                ));
                continue;
            }

            DataSample sample = new DataSample(
                id, label, source, featureCount, status
            );

            samples.add(sample);
        }

        return new LoadResult(samples, errors);
    }
}
