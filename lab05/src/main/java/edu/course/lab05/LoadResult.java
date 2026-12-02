package edu.course.lab05;

import java.util.List;

public final class LoadResult {
    private List<DataSample> samples;
    private List<ValidationError> errors;

    public LoadResult(List<DataSample> samples, List<ValidationError> errors){
        this.samples = samples;
        this.errors = errors;
    }

    public List<DataSample> samples(){
        return samples;
    }

    public List<ValidationError> errors(){
        return errors;
    }
}
