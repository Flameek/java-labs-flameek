package edu.course.lab06;

import java.util.Comparator;

public class SampleComparator implements Comparator<DataSample> {
    @Override
    public int compare(DataSample first, DataSample second) {
        int result = Integer.compare(first.featureCount(), second.featureCount());
        if (result != 0) {
            return result;
        }
        return first.id().compareTo(second.id());
    }
}
